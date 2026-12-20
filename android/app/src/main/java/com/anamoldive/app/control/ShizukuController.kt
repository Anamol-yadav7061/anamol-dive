package com.anamoldive.app.control

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

/**
 * Device control via Shizuku (ADB-level). Uses `input` and `screencap` shell commands.
 * Requires Shizuku running and permission granted.
 */
class ShizukuController(private val context: Context) {

    fun isAvailable(): Boolean = try {
        val cls = Class.forName("rikka.shizuku.Shizuku")
        val ping = cls.getMethod("pingBinder").invoke(null) as Boolean
        val perm = cls.getMethod("checkSelfPermission").invoke(null) as Int
        ping && perm == 0
    } catch (_: Throwable) { false }

    suspend fun tap(x: Int, y: Int): Result<Unit> = runCommand("input", "tap", x.toString(), y.toString())

    suspend fun swipe(startX: Int, startY: Int, endX: Int, endY: Int, durationMs: Int = 300): Result<Unit> =
        runCommand("input", "swipe", startX.toString(), startY.toString(), endX.toString(), endY.toString(), durationMs.toString())

    suspend fun type(text: String): Result<Unit> {
        // `input text` does not handle spaces; replace with %s. Keep it simple/safe.
        val safe = text.replace(" ", "%s").replace("'", "").replace("\"", "")
        return runCommand("input", "text", safe)
    }

    suspend fun keyEvent(keyCode: Int): Result<Unit> = runCommand("input", "keyevent", keyCode.toString())

    suspend fun back(): Result<Unit> = keyEvent(4)

    /** Capture screenshot to a cache file; returns the file path on success. */
    suspend fun screenshot(): Result<String> = withContext(Dispatchers.IO) {
        val out = File(context.cacheDir, "anamol_screen.png")
        val res = runCommand("screencap", "-p", out.absolutePath)
        res.map { out.absolutePath }
    }

    private suspend fun runCommand(vararg args: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val process = newShizukuProcess(args.toList())
            val exit = process.waitFor()
            val err = runCatching { BufferedReader(InputStreamReader(process.errorStream)).readText() }.getOrDefault("")
            if (exit == 0) Result.success(Unit)
            else Result.failure(IllegalStateException("Command failed ($exit): ${err.take(200)}"))
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    /**
     * Create a process via Shizuku.newProcess if available, else fall back to Runtime.exec
     * (which will only work in environments where the app already has shell privileges).
     */
    private fun newShizukuProcess(command: List<String>): Process {
        return try {
            val cls = Class.forName("rikka.shizuku.Shizuku")
            val method = cls.getMethod("newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java)
            method.invoke(null, command.toTypedArray(), null, null) as Process
        } catch (_: Throwable) {
            // Fallback: plain exec (useful in demo/dev; not privileged on normal devices).
            Runtime.getRuntime().exec(command.toTypedArray())
        }
    }
}
