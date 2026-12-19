package com.cvby.chat.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

const val THEME_MODE_SYSTEM = 0
const val THEME_MODE_LIGHT = 1
const val THEME_MODE_DARK = 2

data class AppearanceSettings(
    val themeMode: Int = THEME_MODE_SYSTEM,
    val dynamicColor: Boolean = true,
    val fontScale: Float = 1.0f,
    val showStats: Boolean = true,
    val showAvatar: Boolean = true,
    val codeWrap: Boolean = false,
)

/**
 * Process-wide, Compose-observable copy of [AppearanceSettings]. Written by
 * [SharedPrefStore.loadAppearance]/[SharedPrefStore.saveAppearanceSettings] and read by
 * the theme and message composables, so changing an option re-composes the whole UI.
 */
object Appearance {
    var settings by mutableStateOf(AppearanceSettings())
        private set

    fun update(value: AppearanceSettings) {
        settings = value
    }
}
