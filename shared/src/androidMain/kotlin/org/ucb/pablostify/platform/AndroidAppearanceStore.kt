package org.ucb.pablostify.platform

import android.content.Context
import org.ucb.pablostify.music.domain.repository.*

class AndroidAppearanceStore(context: Context) : AppearanceStore {
    private val prefs = context.getSharedPreferences("appearance", Context.MODE_PRIVATE)
    override fun read() = Appearance(prefs.getString("theme", "dark") ?: "dark", prefs.getFloat("textScale", 1f).coerceIn(1f, 1.5f))
    override fun save(value: Appearance) { prefs.edit().putString("theme", value.theme).putFloat("textScale", value.textScale).apply() }
}
