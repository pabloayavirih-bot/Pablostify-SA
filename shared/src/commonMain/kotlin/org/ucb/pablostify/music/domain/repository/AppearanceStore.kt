package org.ucb.pablostify.music.domain.repository

data class Appearance(val theme: String = "dark", val textScale: Float = 1f)
interface AppearanceStore {
    fun read(): Appearance
    fun save(value: Appearance)
}
