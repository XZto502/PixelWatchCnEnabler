package io.github.pixelwatchcnenabler.xposed

import android.util.Log
import de.robv.android.xposed.XposedBridge
import java.util.concurrent.ConcurrentHashMap

object HookLogger {
    private const val TAG = "PixelWatchCN"
    private val lastLoggedMs = ConcurrentHashMap<String, Long>()
    private const val RATE_LIMIT_MS = 10_000L

    fun info(message: String) {
        val line = "[$TAG] $message"
        runCatching { XposedBridge.log(line) }
        runCatching { Log.i(TAG, message) }
    }

    fun verbose(enabled: Boolean, dedupeKey: String, message: String) {
        if (!enabled) return
        val now = System.currentTimeMillis()
        val prev = lastLoggedMs[dedupeKey]
        if (prev != null && now - prev < RATE_LIMIT_MS) return
        lastLoggedMs[dedupeKey] = now
        info(message)
    }

    fun error(message: String, throwable: Throwable? = null) {
        val line = "[$TAG] ERROR: $message" + (throwable?.let { " (${it.javaClass.simpleName}: ${it.message})" } ?: "")
        runCatching { XposedBridge.log(line) }
        runCatching { Log.e(TAG, message, throwable) }
    }
}
