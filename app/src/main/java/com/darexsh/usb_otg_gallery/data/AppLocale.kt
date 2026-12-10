package com.darexsh.usb_otg_gallery.data

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

fun Context.withAppLanguage(language: AppLanguage): Context {
    val languageTag = language.languageTag ?: return this
    val locale = Locale.forLanguageTag(languageTag)
    val configuration = Configuration(resources.configuration).apply {
        setLocale(locale)
        setLayoutDirection(locale)
    }
    return createConfigurationContext(configuration)
}
