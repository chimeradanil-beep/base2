package com.appblock.data

import android.content.Context
import android.content.SharedPreferences

/** Локальное хранилище настроек. Без сети, без баз данных. */
object BlockStore {
    private const val FILE = "appblock"
    const val KEY_ENABLED = "enabled"
    const val KEY_BLOCKED = "blocked"

    fun prefs(ctx: Context): SharedPreferences =
        ctx.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun isEnabled(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_ENABLED, true)

    fun setEnabled(ctx: Context, value: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_ENABLED, value).apply()
    }

    fun blocked(ctx: Context): Set<String> =
        prefs(ctx).getStringSet(KEY_BLOCKED, emptySet())?.toSet() ?: emptySet()

    fun setBlocked(ctx: Context, pkg: String, blocked: Boolean) {
        val set = blocked(ctx).toMutableSet()
        if (blocked) set.add(pkg) else set.remove(pkg)
        prefs(ctx).edit().putStringSet(KEY_BLOCKED, set).apply()
    }
}
