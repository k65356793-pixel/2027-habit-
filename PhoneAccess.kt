package com.mission2027.app.feature.check

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import com.mission2027.app.R
import com.mission2027.app.domain.AppEvent
import com.mission2027.app.domain.lastOtherApp

fun hasUsageAccess(context: Context): Boolean {
    val ops = context.getSystemService(AppOpsManager::class.java)
    val mode = if (Build.VERSION.SDK_INT >= 29) {
        ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
    } else {
        @Suppress("DEPRECATION")
        ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
    }
    return mode == AppOpsManager.MODE_ALLOWED
}

fun readLastOtherApp(context: Context): String? = runCatching {
    val manager = context.getSystemService(UsageStatsManager::class.java)
    val now = System.currentTimeMillis()
    val source = manager.queryEvents(now - 10 * 60 * 1000, now)
    val event = UsageEvents.Event()
    val found = mutableListOf<AppEvent>()
    while (source.getNextEvent(event)) {
        @Suppress("DEPRECATION")
        if (event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
            found += AppEvent(event.packageName, event.timeStamp)
        }
    }
    lastOtherApp(found, context.packageName)
}.getOrNull()

/** Shows a full-screen test overlay after 5 seconds. It always removes itself after 10 more. */
fun showTestOverlay(context: Context) {
    val app = context.applicationContext
    val handler = Handler(Looper.getMainLooper())
    Toast.makeText(app, R.string.overlay_wait, Toast.LENGTH_SHORT).show()
    handler.postDelayed({
        runCatching {
            val windows = app.getSystemService(WindowManager::class.java)
            val view = TextView(app).apply {
                // Use the activity context for text so that the chosen language applies
                text = context.getString(R.string.overlay_message)
                textSize = 22f
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.rgb(9, 13, 24))
            }
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.OPAQUE,
            )
            fun close(v: View) { if (v.isAttachedToWindow) windows.removeView(v) }
            view.setOnClickListener { close(it) }
            windows.addView(view, params)
            handler.postDelayed({ close(view) }, 10_000)
        }.onFailure {
            Toast.makeText(app, R.string.overlay_failed, Toast.LENGTH_LONG).show()
        }
    }, 5_000)
}

private fun open(context: Context, intent: Intent) {
    runCatching { context.startActivity(intent) }
        .onFailure { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
}

private fun packageUri(context: Context): Uri = Uri.fromParts("package", context.packageName, null)

fun openUsageSettings(context: Context) = open(context, Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
fun openOverlaySettings(context: Context) =
    open(context, Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, packageUri(context)))
fun openAppInfo(context: Context) =
    open(context, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri(context)))
fun openAccessibilitySettings(context: Context) =
    open(context, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))

fun isLabBuild(context: Context) = context.packageName.endsWith(".lab")

fun isAccessibilityOn(context: Context): Boolean =
    Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        .orEmpty()
        .split(':')
        .any { it.startsWith(context.packageName + "/") }
