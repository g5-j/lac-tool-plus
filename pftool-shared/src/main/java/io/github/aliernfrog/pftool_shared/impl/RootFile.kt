package io.github.aliernfrog.pftool_shared.impl

import java.io.FilterOutputStream
import java.io.InputStream
import java.io.OutputStream

class RootFile(val path: String) {
    val name: String get() = path.trimEnd('/').substringAfterLast('/')
    val parentPath: String? get() = path.trimEnd('/').substringBeforeLast('/', "").ifEmpty { null }

    private fun command(value: String) = RootAccessManager().execute(value)
    private fun quotedPath() = RootAccessManager.quote(path)

    fun mkdirs(): Boolean = command("mkdir -p -- ${quotedPath()}").isSuccess

    fun canReadWrite(): Boolean {
        if (!isDirectory()) return false
        val probe = path.trimEnd('/') + "/.lactool_root_probe_" + System.nanoTime()
        val quotedProbe = RootAccessManager.quote(probe)
        val token = "lactool-root-access"
        val shell = "printf %s ${RootAccessManager.quote(token)} > ${quotedProbe} && test \"\$(cat ${quotedProbe})\" = ${RootAccessManager.quote(token)}"
        val result = command("$shell; status=\$?; rm -f -- ${quotedProbe}; exit \$status")
        return result.isSuccess
    }

    fun exists(): Boolean = command("test -e ${quotedPath()}").isSuccess
    fun isFile(): Boolean = command("test -f ${quotedPath()}").isSuccess
    fun isDirectory(): Boolean = command("test -d ${quotedPath()}").isSuccess

    fun size(): Long {
        val result = command("stat -c %s -- ${quotedPath()}")
        return if (result.isSuccess) result.stdout.trim().toLongOrNull() ?: 0L else 0L
    }

    fun lastModified(): Long {
        val result = command("stat -c %Y -- ${quotedPath()}")
        return if (result.isSuccess) (result.stdout.trim().toLongOrNull() ?: 0L) * 1000L else 0L
    }

    fun listFiles(): List<RootFile> {
        val result = command("find ${quotedPath()} -mindepth 1 -maxdepth 1 -print")
        if (!result.isSuccess) return emptyList()
        return result.stdout.lineSequence()
            .filter { it.isNotBlank() }
            .map(::RootFile)
            .toList()
    }

    fun findFile(name: String): RootFile? =
        RootFile(path.trimEnd('/') + "/" + name).takeIf { it.exists() }

    fun createFile(name: String): RootFile? {
        val target = RootFile(path.trimEnd('/') + "/" + name)
        val result = command("touch -- ${RootAccessManager.quote(target.path)}")
        return target.takeIf { result.isSuccess && it.isFile() }
    }

    fun createDirectory(name: String): RootFile? {
        val target = RootFile(path.trimEnd('/') + "/" + name)
        val result = command("mkdir -p -- ${RootAccessManager.quote(target.path)}")
        return target.takeIf { result.isSuccess && it.isDirectory() }
    }

    fun rename(newName: String): RootFile? {
        val target = RootFile((parentPath?.plus("/") ?: "") + newName)
        val result = command("mv -- ${quotedPath()} ${RootAccessManager.quote(target.path)}")
        return target.takeIf { result.isSuccess && it.exists() }
    }

    fun delete(): Boolean = command("rm -rf -- ${quotedPath()}").isSuccess

    fun inputStream(): InputStream? {
        if (!exists()) return null
        return try {
            val process = ProcessBuilder("su", "-c", "cat -- ${quotedPath()}").start()
            Thread {
                process.errorStream.use { input ->
                    val buffer = ByteArray(4096)
                    while (input.read(buffer) >= 0) Unit
                }
            }.start()
            object : java.io.FilterInputStream(process.inputStream) {
                override fun close() {
                    super.close()
                    process.waitFor()
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun outputStream(): OutputStream? {
        val parent = parentPath ?: return null
        val shellCommand = "mkdir -p -- ${RootAccessManager.quote(parent)} && cat > ${quotedPath()}"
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
                    if (process.exitValue() != 0) {
                        throw java.io.IOException("Root write failed: exit ${process.exitValue()}")
                    }
                }
            }
        } catch (_: Exception) {
            null
        }
    }
}
