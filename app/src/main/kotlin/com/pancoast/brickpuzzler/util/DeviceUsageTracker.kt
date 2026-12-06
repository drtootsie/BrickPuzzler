package com.pancoast.brickpuzzler.util

import android.content.Context
import java.io.File
import java.time.Instant

/**
 * Lightweight, zero-dependency local usage & crash telemetry for AI-DLC observability.
 * Writes sanitized counts to files/usage_telemetry.json for `aidlc_runner.py usage-report --pull-adb`.
 */
object DeviceUsageTracker {
    private const val FILE_NAME = "usage_telemetry.json"
    private const val APP_NAME = "BrickPuzzler"
    private val lock = Any()
    @Volatile
    private var crashHookInstalled = false

    fun initSession(context: Context) {
        val appCtx = context.applicationContext
        installCrashHook(appCtx)
        record(appCtx, incrementSession = true, type = "screen_view", screen = "MainActivity")
    }

    fun logScreen(context: Context, screen: String) {
        record(context.applicationContext, incrementSession = false, type = "screen_view", screen = screen)
    }

    fun logFeature(context: Context, feature: String, detail: String = "") {
        record(context.applicationContext, incrementSession = false, type = "feature_used", screen = feature, message = detail)
    }

    fun logError(context: Context, screen: String, message: String) {
        record(context.applicationContext, incrementSession = false, type = "error", screen = screen, message = message)
    }

    private fun installCrashHook(appCtx: Context) {
        if (crashHookInstalled) return
        synchronized(lock) {
            if (crashHookInstalled) return
            val prev = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                runCatching {
                    val msg = "${throwable.javaClass.simpleName}: ${(throwable.message ?: "").take(120)}"
                    record(appCtx, incrementSession = false, type = "crash", screen = "UncaughtException", message = msg)
                }
                prev?.uncaughtException(thread, throwable)
            }
            crashHookInstalled = true
        }
    }

    private fun record(
        appCtx: Context,
        incrementSession: Boolean,
        type: String,
        screen: String,
        message: String = ""
    ) {
        synchronized(lock) {
            runCatching {
                val file = File(appCtx.filesDir, FILE_NAME)
                val existing = if (file.exists()) file.readText() else null
                val updated = mergeEventIntoJson(existing, APP_NAME, incrementSession, type, screen, message)
                file.writeText(updated)
            }
        }
    }

    internal data class EventKey(val type: String, val screen: String, val message: String)

    internal fun mergeEventIntoJson(
        existingJson: String?,
        appName: String,
        incrementSession: Boolean,
        type: String?,
        screen: String?,
        message: String = ""
    ): String {
        var sessions = 0
        val counts = linkedMapOf<EventKey, Int>()
        if (!existingJson.isNullOrBlank()) {
            Regex("\"sessions\"\\s*:\\s*(\\d+)").find(existingJson)?.let {
                sessions = it.groupValues[1].toIntOrNull() ?: 0
            }
            val eventRegex = Regex(
                "\\{\\s*\"type\"\\s*:\\s*\"([^\"]*)\"\\s*,\\s*\"screen\"\\s*:\\s*\"([^\"]*)\"\\s*,\\s*\"count\"\\s*:\\s*(\\d+)\\s*,\\s*\"message\"\\s*:\\s*\"([^\"]*)\"\\s*\\}"
            )
            for (m in eventRegex.findAll(existingJson)) {
                val key = EventKey(unescape(m.groupValues[1]), unescape(m.groupValues[2]), unescape(m.groupValues[4]))
                counts[key] = (counts[key] ?: 0) + (m.groupValues[3].toIntOrNull() ?: 1)
            }
        }
        if (incrementSession) sessions += 1
        if (!type.isNullOrBlank() && !screen.isNullOrBlank()) {
            val key = EventKey(type, screen, message.take(120))
            counts[key] = (counts[key] ?: 0) + 1
        }
        val eventsJson = counts.entries.joinToString(",\n    ") { (k, count) ->
            """{"type":"${escape(k.type)}","screen":"${escape(k.screen)}","count":$count,"message":"${escape(k.message)}"}"""
        }
        return """
            |{
            |  "app": "${escape(appName)}",
            |  "sessions": $sessions,
            |  "updated_at": "${Instant.now()}",
            |  "events": [
            |    $eventsJson
            |  ]
            |}
            |""".trimMargin()
    }

    private fun escape(s: String): String =
        s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ")

    private fun unescape(s: String): String =
        s.replace("\\\"", "\"").replace("\\\\", "\\")
}
