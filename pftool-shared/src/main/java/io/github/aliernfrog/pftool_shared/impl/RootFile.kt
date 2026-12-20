package io.github.aliernfrog.pftool_shared.impl

import java.io.FilterOutputStream
import java.io.InputStream
import java.io.OutputStream

private data class RootMetadata(val isFile: Boolean, val isDirectory: Boolean, val size: Long, val lastModified: Long)

class RootFile(val path: String) {
    val name: String get() = path.trimEnd('/').substringAfterLast('/')
    val parentPath: String? get() = path.trimEnd('/').substringBeforeLast('/', "").ifEmpty { null }

    @Volatile private var cachedMetadata: RootMetadata? = null
    private fun command(value: String) = RootAccessManager().execute(value)
    private fun quotedPath() = RootAccessManager.quote(path)

    private fun setMetadata(isFile: Boolean, isDirectory: Boolean, size: Long = 0L, modified: Long = 0L) {
        cachedMetadata = RootMetadata(isFile, isDirectory, size, modified)
    }

    private fun metadata(): RootMetadata? {
        cachedMetadata?.let { return it }
        val target = quotedPath()
        val result = command("if [ -f " + target + " ]; then kind=F; elif [ -d " + target +
            " ]; then kind=D; elif [ -e " + target + " ]; then kind=O; else exit 1; fi; " +
            "bytes=$(stat -c %s -- " + target + " 2>/dev/null || echo 0); " +
            "modified=$(stat -c %Y -- " + target + " 2>/dev/null || echo 0); " +
            "printf '%s\\t%s\\t%s\\n' \\"\\$kind\\" \\"\\$bytes\\" \\"\\$modified\\"")
        if (!result.isSuccess) return null
        val values = result.stdout.trim().split('\\t')
        if (values.size < 3) return null
        return RootMetadata(values[0] == "F", values[0] == "D",
            values[1].toLongOrNull() ?: 0L, (values[2].toLongOrNull() ?: 0L) * 1000L)
            .also { cachedMetadata = it }
    }

    fun mkdirs(): Boolean {
        val success = command("mkdir -p -- " + quotedPath()).isSuccess
        if (success) setMetadata(false, true)
        return success
    }

    fun canReadWrite(): Boolean {
        if (!isDirectory()) return false
        val probe = path.trimEnd('/') + "/.lactool_root_probe_" + System.nanoTime()
        val quotedProbe = RootAccessManager.quote(probe)
        val token = "lactool-root-access"
        val shell = "printf %s " + RootAccessManager.quote(token) + " > " + quotedProbe +
            " && test \\"\\$(cat " + quotedProbe + ")\\" = " + RootAccessManager.quote(token)
        return command(shell + "; status=\\$?; rm -f -- " + quotedProbe + "; exit \\$status").isSuccess
    }

    fun exists(): Boolean = metadata() != null
    fun isFile(): Boolean = metadata()?.isFile == true
    fun isDirectory(): Boolean = metadata()?.isDirectory == true
    fun size(): Long = metadata()?.size ?: 0L
    fun lastModified(): Long = metadata()?.lastModified ?: 0L

    fun listFiles(): List<RootFile> {
        val dir = quotedPath()
        val result = command("for entry in " + dir + "/* " + dir + "/.[!.]* " + dir + "/..?*; do " +
            "[ -e \\"\\$entry\\" ] || [ -L \\"\\$entry\\" ] || continue; " +
            "if [ -f \\"\\$entry\\" ]; then kind=F; elif [ -d \\"\\$entry\\" ]; then kind=D; else kind=O; fi; " +
            "bytes=$(stat -c %s -- \\"\\$entry\\" 2>/dev/null || echo 0); " +
            "modified=$(stat -c %Y -- \\"\\$entry\\" 2>/dev/null || echo 0); " +
            "printf '%s\\t%s\\t%s\\t%s\\n' \\"\\$entry\\" \\"\\$kind\\" \\"\\$bytes\\" \\"\\$modified\\"; done")
        if (!result.isSuccess) return emptyList()
        return result.stdout.lineSequence().mapNotNull { line ->
            val fields = line.split('\\t')
            if (fields.size < 4) return@mapNotNull null
            RootFile(fields[0]).apply {
                setMetadata(fields[1] == "F", fields[1] == "D",
                    fields[2].toLongOrNull() ?: 0L, (fields[3].toLongOrNull() ?: 0L) * 1000L)
            }
        }.toList()
    }

    fun findFile(name: String): RootFile? = RootFile(path.trimEnd('/') + "/" + name).takeIf { it.exists() }

    fun createFile(name: String): RootFile? {
        val target = RootFile(path.trimEnd('/') + "/" + name)
        if (!command("touch -- " + RootAccessManager.quote(target.path)).isSuccess) return null
        target.setMetadata(true, false)
        return target
    }

    fun createDirectory(name: String): RootFile? {
        val target = RootFile(path.trimEnd('/') + "/" + name)
        if (!command("mkdir -p -- " + RootAccessManager.quote(target.path)).isSuccess) return null
        target.setMetadata(false, true)
        return target
    }

    fun rename(newName: String): RootFile? {
        val target = RootFile((parentPath?.plus("/") ?: "") + newName)
        if (!command("mv -- " + quotedPath() + " " + RootAccessManager.quote(target.path)).isSuccess) return null
        cachedMetadata?.let { target.setMetadata(it.isFile, it.isDirectory, it.size, it.lastModified) }
        cachedMetadata = null
        return target
    }

    fun delete(): Boolean {
        val success = command("rm -rf -- " + quotedPath()).isSuccess
        if (success) cachedMetadata = null
        return success
    }

    fun inputStream(): InputStream? {
        if (!exists()) return null
        return try {
            val process = ProcessBuilder("su", "-c", "cat -- " + quotedPath()).start()
            Thread {
                process.errorStream.use { input ->
                    val buffer = ByteArray(4096)
                    while (input.read(buffer) >= 0) Unit
                }
            }.start()
            object : java.io.FilterInputStream(process.inputStream) {
                override fun close() { super.close(); process.waitFor() }
            }
        } catch (_: Exception) { null }
    }

    fun outputStream(): OutputStream? {
        val parent = parentPath ?: return null
        val shellCommand = "mkdir -p -- " + RootAccessManager.quote(parent) + " && cat > " + quotedPath()
        cachedMetadata = null
        return try {
            val process = ProcessBuilder("su", "-c", shellCommand).start()
            Thread {
                process.errorStream.use { input ->
                    val buffer = ByteArray(4096)
                    while (input.read(buffer) >= 0) Unit
                }
            }.start()
            object : FilterOutputStream(process.outputStream) {
                override fun close() {
                    super.close()
                    process.waitFor()
                    if (process.exitValue() != 0) throw java.io.IOException("Root write failed: exit " + process.exitValue())
                }
            }
        } catch (_: Exception) { null }
    }
}
