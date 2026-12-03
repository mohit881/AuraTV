package com.auratv.launcher

import android.content.Context

class PrefsManager(context: Context) {
    private val prefs = context.getSharedPreferences("auratv_prefs", Context.MODE_PRIVATE)

    var theme: AuraTheme
        get() = AuraTheme.fromId(prefs.getString("theme", AuraTheme.OLED_BLACK.id))
        set(value) = prefs.edit().putString("theme", value.id).apply()

    var cardStyle: CardStyle
        get() = CardStyle.fromId(prefs.getString("card_style", CardStyle.WIDE_16_9.id))
        set(value) = prefs.edit().putString("card_style", value.id).apply()

    var use24HourClock: Boolean
        get() = prefs.getBoolean("use_24h", false)
        set(value) = prefs.edit().putBoolean("use_24h", value).apply()

    var showSystemRow: Boolean
        get() = prefs.getBoolean("show_system_row", true)
        set(value) = prefs.edit().putBoolean("show_system_row", value).apply()

    var hiddenPackages: Set<String>
        get() = prefs.getStringSet("hidden_pkgs", emptySet())?.toSet() ?: emptySet()
        set(value) = prefs.edit().putStringSet("hidden_pkgs", value).apply()

    var pinnedPackages: Set<String>
        get() = prefs.getStringSet("pinned_pkgs", emptySet())?.toSet() ?: emptySet()
        set(value) = prefs.edit().putStringSet("pinned_pkgs", value).apply()
}
