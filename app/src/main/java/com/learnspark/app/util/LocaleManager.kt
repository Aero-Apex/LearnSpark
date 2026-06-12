package com.learnspark.app.util

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import java.util.Locale

/**
 * Tiny synchronous helper that wraps the persisted UI language code.
 *
 * Synchronous (runBlocking) only because [android.app.Activity.attachBaseContext]
 * runs before any coroutine scope exists. The single read is cheap and only
 * happens once per Activity creation.
 */
private val Context.localePrefs by preferencesDataStore(name = "learnspark_locale")
private val UI_LOCALE_KEY = stringPreferencesKey("ui_locale")

object LocaleManager {

    /** Supported UI languages — must match the values-XX folders we ship. */
    val supportedLocales: List<UiLocale> = listOf(
        UiLocale("en",    "English (US)",   "🇺🇸"),
        UiLocale("en-GB", "English (UK)",   "🇬🇧"),
        UiLocale("uk",    "Українська",     "🇺🇦"),
        UiLocale("cs",    "Čeština",        "🇨🇿"),
        UiLocale("zh",    "中文",            "🇨🇳"),
        UiLocale("es",    "Español",        "🇪🇸"),
    )

    suspend fun getStoredTag(context: Context): String =
        context.localePrefs.data.map { it[UI_LOCALE_KEY] ?: "" }.first()

    suspend fun setStoredTag(context: Context, tag: String) {
        context.localePrefs.edit { it[UI_LOCALE_KEY] = tag }
    }

    /** Returns a context with the persisted locale applied. */
    fun wrap(base: Context): Context {
        val tag = runCatching { runBlocking { getStoredTag(base) } }.getOrDefault("")
        if (tag.isBlank()) return base
        return applyLocale(base, Locale.forLanguageTag(tag))
    }

    private fun applyLocale(base: Context, locale: Locale): Context {
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val list = LocaleList(locale)
            LocaleList.setDefault(list)
            config.setLocales(list)
        } else {
            @Suppress("DEPRECATION")
            config.locale = locale
        }
        return base.createConfigurationContext(config)
    }
}

data class UiLocale(val tag: String, val displayName: String, val flag: String)
