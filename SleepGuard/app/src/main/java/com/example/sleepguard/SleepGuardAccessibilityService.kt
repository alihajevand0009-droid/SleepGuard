package com.example.sleepguard

import android.accessibilityservice.AccessibilityService
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import java.util.Calendar

class SleepGuardAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var lastActivityElapsed = 0L
    private var lockedForThisIdlePeriod = false

    private val checker = object : Runnable {
        override fun run() {
            checkForSleep()
            handler.postDelayed(this, CHECK_INTERVAL_MS)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = SystemClock.elapsedRealtime()
        val saved = prefs.getLong(KEY_LAST_ACTIVITY, now)
        // elapsedRealtime resets after reboot; discard a stale value from a previous boot.
        lastActivityElapsed = if (saved in 1..now) saved else now
        handler.removeCallbacks(checker)
        handler.post(checker)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Events provide a fallback activity signal; actual touch callbacks below are preferred.
        if (event != null && event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
            markActivity()
        }
    }

    override fun onTouchInteractionStart() {
        super.onTouchInteractionStart()
        markActivity()
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        handler.removeCallbacks(checker)
        super.onDestroy()
    }

    private fun markActivity() {
        lastActivityElapsed = SystemClock.elapsedRealtime()
        lockedForThisIdlePeriod = false
        getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_ACTIVITY, lastActivityElapsed)
            .apply()
    }

    private fun checkForSleep() {
        if (!isWithinActiveWindow()) return

        val idleFor = SystemClock.elapsedRealtime() - lastActivityElapsed
        if (idleFor < INACTIVITY_LIMIT_MS || lockedForThisIdlePeriod) return

        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = ComponentName(this, SleepGuardAdminReceiver::class.java)
        if (dpm.isAdminActive(admin)) {
            lockedForThisIdlePeriod = true
            dpm.lockNow()
        }
    }

    // Runs from 03:00 until 11:59. Change this window in the app source if desired.
    private fun isWithinActiveWindow(): Boolean {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return hour in 3..11
    }

    companion object {
        private const val PREFS = "sleepguard"
        private const val KEY_LAST_ACTIVITY = "last_activity_elapsed"
        private const val INACTIVITY_LIMIT_MS = 15 * 60 * 1000L
        private const val CHECK_INTERVAL_MS = 30 * 1000L
    }
}
