package com.darexsh.usb_otg_gallery.data

import android.content.Context

enum class AppTheme { SYSTEM, LIGHT, DARK }
enum class AppLanguage(val languageTag: String?) {
    SYSTEM(null),
    ENGLISH("en"),
    GERMAN("de"),
    RUSSIAN("ru")
}

data class SettingsState(
    val theme: AppTheme = AppTheme.SYSTEM,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val defaultSort: PhotoSort = PhotoSort.NEWEST,
    val columns: Int = 3,
    val defaultDuplicateAction: DuplicateAction = DuplicateAction.SKIP,
    val rememberDestination: Boolean = true
)

class AppPreferences(context: Context) {
    private val preferences = context.getSharedPreferences("photo_transfer_settings", Context.MODE_PRIVATE)

    fun readSettings() = SettingsState(
        theme = enumValue(preferences.getString(KEY_THEME, null), AppTheme.SYSTEM),
        language = enumValue(preferences.getString(KEY_LANGUAGE, null), AppLanguage.SYSTEM),
        defaultSort = enumValue(preferences.getString(KEY_SORT, null), PhotoSort.NEWEST),
        columns = preferences.getInt(KEY_COLUMNS, 3).coerceIn(2, 6),
        defaultDuplicateAction = enumValue(preferences.getString(KEY_DUPLICATE, null), DuplicateAction.SKIP),
        rememberDestination = preferences.getBoolean(KEY_REMEMBER_DESTINATION, true)
    )

    fun saveSettings(settings: SettingsState) {
        preferences.edit()
            .putString(KEY_THEME, settings.theme.name)
            .putString(KEY_LANGUAGE, settings.language.name)
            .putString(KEY_SORT, settings.defaultSort.name)
            .putInt(KEY_COLUMNS, settings.columns.coerceIn(2, 6))
            .putString(KEY_DUPLICATE, settings.defaultDuplicateAction.name)
            .putBoolean(KEY_REMEMBER_DESTINATION, settings.rememberDestination)
            .apply()
    }

    fun destinationUri(): String? = preferences.getString(KEY_DESTINATION, null)

    fun saveDestination(uri: String?) {
        preferences.edit().apply {
            if (uri == null) remove(KEY_DESTINATION) else putString(KEY_DESTINATION, uri)
        }.apply()
    }

    private inline fun <reified T : Enum<T>> enumValue(value: String?, fallback: T): T =
        value?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: fallback

    companion object {
        private const val KEY_THEME = "theme"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_SORT = "sort"
        private const val KEY_COLUMNS = "columns"
        private const val KEY_DUPLICATE = "duplicate"
        private const val KEY_REMEMBER_DESTINATION = "remember_destination"
        private const val KEY_DESTINATION = "destination_uri"
    }
}
