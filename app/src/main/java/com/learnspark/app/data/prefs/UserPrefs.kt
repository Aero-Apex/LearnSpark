package com.learnspark.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "learnspark_prefs")

@Singleton
class UserPrefs @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val NAME              = stringPreferencesKey("user_name")
        val XP                = intPreferencesKey("xp")
        val HEARTS            = intPreferencesKey("hearts")
        val STREAK            = intPreferencesKey("streak")
        val LAST_ACTIVE_DAY   = longPreferencesKey("last_active_day_epoch")
        val LANGUAGE_OVERRIDE = stringPreferencesKey("language_override")
        val TEACHING_LANG     = stringPreferencesKey("teaching_lang")        // "" = auto
        val SOUND_ENABLED     = booleanPreferencesKey("sound_enabled")
    }

    val name:   Flow<String> = context.dataStore.data.map { it[Keys.NAME]   ?: "" }
    val xp:     Flow<Int>    = context.dataStore.data.map { it[Keys.XP]     ?: 0 }
    val hearts: Flow<Int>    = context.dataStore.data.map { it[Keys.HEARTS] ?: 5 }
    val streak: Flow<Int>    = context.dataStore.data.map { it[Keys.STREAK] ?: 0 }
    val languageOverride: Flow<String> =
        context.dataStore.data.map { it[Keys.LANGUAGE_OVERRIDE] ?: "" }

    /** ISO-639-1 code, or empty string = auto-detect. */
    val teachingLanguage: Flow<String> =
        context.dataStore.data.map { it[Keys.TEACHING_LANG] ?: "" }

    val soundEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.SOUND_ENABLED] ?: true }

    suspend fun setName(value: String) { context.dataStore.edit { it[Keys.NAME] = value } }

    suspend fun setLanguageOverride(value: String) {
        context.dataStore.edit { it[Keys.LANGUAGE_OVERRIDE] = value }
    }

    suspend fun setTeachingLanguage(code: String) {
        context.dataStore.edit { it[Keys.TEACHING_LANG] = code.trim() }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun addXp(delta: Int) {
        context.dataStore.edit {
            it[Keys.XP] = (it[Keys.XP] ?: 0) + delta
        }
    }

    suspend fun loseHeart() {
        context.dataStore.edit {
            it[Keys.HEARTS] = ((it[Keys.HEARTS] ?: 5) - 1).coerceAtLeast(0)
        }
    }

    suspend fun refillHearts(to: Int = 5) {
        context.dataStore.edit { it[Keys.HEARTS] = to }
    }

    /** Call after each lesson; increments the streak if the day changed. */
    suspend fun touchStreak() {
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        context.dataStore.edit { prefs ->
            val last = prefs[Keys.LAST_ACTIVE_DAY] ?: -1L
            val current = prefs[Keys.STREAK] ?: 0
            prefs[Keys.STREAK] = when {
                last == today          -> current.coerceAtLeast(1)
                last == today - 1L     -> current + 1
                else                   -> 1
            }
            prefs[Keys.LAST_ACTIVE_DAY] = today
        }
    }
}
