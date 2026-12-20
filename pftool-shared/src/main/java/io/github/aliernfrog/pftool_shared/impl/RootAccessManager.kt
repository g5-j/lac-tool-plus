package io.github.aliernfrog.pftool_shared.impl

import android.util.Log
import io.github.aliernfrog.shared.util.TAG
import java.io.BufferedReader
import java.io.InputStreamReader

data class RootCommandResult(val exitCode: Int, val stdout: String, val stderr: String) {
    val isSuccess: Boolean get() = exitCode == 0
}

class RootAccessManager {
    fun execute(command: String): RootCommandResult = try {
        val process = ProcessBuilder("su", "-c", command).start()
        val stdout = StringBuilder()
        val stderr = StringBuilder()
        val outThread = Thread {
            BufferedReader(InputStreamReader(process.inputStream)).useLines { lines ->
                lines.forEach { stdout.append(it).append('\n') }
            }
        }
        val errThread = Thread {
            BufferedReader(InputStreamReader(process.errorStream)).useLines { lines ->
                lines.forEach { stderr.append(it).append('\n') }
            }
        }
        outThread.start()
        errThread.start()
        val exitCode = process.waitFor()
        outThread.join()
        errThread.join()
        RootCommandResult(exitCode, stdout.toString().trimEnd(), stderr.toString().trimEnd())
    } catch (e: Exception) {
        Log.e(TAG, "Root command failed", e)
        RootCommandResult(-1, "", e.message ?: e.javaClass.simpleName)
    }

    fun isAvailable(): Boolean {
        val result = execute("id -u")
        return result.isSuccess && result.stdout.trim() == "0"
    }

    companion object {
        fun quote(value: String): String = "'" + value.replace("'", "'\\''") + "'"
    }
}
