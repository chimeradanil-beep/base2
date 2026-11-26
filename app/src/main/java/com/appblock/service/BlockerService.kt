package com.appblock.service

import android.accessibilityservice.AccessibilityService
import android.content.SharedPreferences
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import com.appblock.data.BlockStore

/**
 * Следит только за сменой окна. Если на экран вышло приложение из списка блокировки,
 * возвращает пользователя на главный экран. Содержимое экрана не читается.
 * Работает по событиям: никаких таймеров, опросов и фоновых потоков.
 */
class BlockerService : AccessibilityService(), SharedPreferences.OnSharedPreferenceChangeListener {

    @Volatile private var active = false
    @Volatile private var blocked: Set<String> = emptySet()
    private var lastHome = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        reload()
        BlockStore.prefs(this).registerOnSharedPreferenceChangeListener(this)
    }

    override fun onSharedPreferenceChanged(prefs: SharedPreferences?, key: String?) = reload()

    private fun reload() {
        active = BlockStore.isEnabled(this)
        blocked = BlockStore.blocked(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!active || event == null) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg !in blocked) return

        val now = SystemClock.elapsedRealtime()
        if (now - lastHome < 120) return
        lastHome = now
        performGlobalAction(GLOBAL_ACTION_HOME)
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        BlockStore.prefs(this).unregisterOnSharedPreferenceChangeListener(this)
        super.onDestroy()
    }
}
