package com.learnspark.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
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
        val HEARTS            = intPreferencesKey("hearts") // deprecated/removed
        val STREAK            = intPreferencesKey("streak")
        val LAST_ACTIVE_DAY   = longPreferencesKey("last_active_day_epoch")
        val LANGUAGE_OVERRIDE = stringPreferencesKey("language_override")
        val TEACHING_LANG     = stringPreferencesKey("teaching_lang")        // "" = auto
        val SOUND_ENABLED     = booleanPreferencesKey("sound_enabled")

        // Coins & Wardrobe
        val COINS             = intPreferencesKey("coins")
        val EQUIPPED_OUTFIT   = stringPreferencesKey("equipped_outfit")
        val EQUIPPED_ACC      = stringPreferencesKey("equipped_acc")
        val OWNED_OUTFITS     = stringSetPreferencesKey("owned_outfits")
        val OWNED_ACCS        = stringSetPreferencesKey("owned_accs")

        // SparkPass
        val SPARKPASS_LEVEL   = intPreferencesKey("sparkpass_level")
        val SPARKPASS_CLAIMED = stringSetPreferencesKey("sparkpass_claimed")
        val SPARKPASS_MONTH   = stringPreferencesKey("sparkpass_month")

        // Daily Quests
        val QUEST_LESSON      = intPreferencesKey("quest_lesson_today")
        val QUEST_PRACTICE    = intPreferencesKey("quest_practice_today")
        val QUEST_QUIZ        = intPreferencesKey("quest_quiz_today")
        val QUESTS_CLAIMED    = stringSetPreferencesKey("quests_claimed")
        val QUESTS_DAY        = longPreferencesKey("quests_day")
    }

    val name:   Flow<String> = context.dataStore.data.map { it[Keys.NAME]   ?: "" }
    val xp:     Flow<Int>    = context.dataStore.data.map { it[Keys.XP]     ?: 0 }
    val hearts: Flow<Int>    = context.dataStore.data.map { 5 }
    val streak: Flow<Int>    = context.dataStore.data.map { it[Keys.STREAK] ?: 0 }
    val languageOverride: Flow<String> =
        context.dataStore.data.map { it[Keys.LANGUAGE_OVERRIDE] ?: "" }

    val teachingLanguage: Flow<String> =
        context.dataStore.data.map { it[Keys.TEACHING_LANG] ?: "" }

    val soundEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.SOUND_ENABLED] ?: true }

    // Coins & Wardrobe
    val coins: Flow<Int> = context.dataStore.data.map { it[Keys.COINS] ?: 50 }
    val equippedOutfit: Flow<String> = context.dataStore.data.map { it[Keys.EQUIPPED_OUTFIT] ?: "outfit_none" }
    val equippedAcc: Flow<String> = context.dataStore.data.map { it[Keys.EQUIPPED_ACC] ?: "acc_none" }
    val ownedOutfits: Flow<Set<String>> = context.dataStore.data.map { it[Keys.OWNED_OUTFITS] ?: setOf("outfit_none") }
    val ownedAccs: Flow<Set<String>> = context.dataStore.data.map { it[Keys.OWNED_ACCS] ?: setOf("acc_none") }

    // SparkPass
    val sparkPassLevel: Flow<Int> = context.dataStore.data.map { it[Keys.SPARKPASS_LEVEL] ?: 1 }
    val sparkPassClaimed: Flow<Set<String>> = context.dataStore.data.map { it[Keys.SPARKPASS_CLAIMED] ?: emptySet() }

    // Daily Quests
    val questLessonToday: Flow<Int> = context.dataStore.data.map { it[Keys.QUEST_LESSON] ?: 0 }
    val questPracticeToday: Flow<Int> = context.dataStore.data.map { it[Keys.QUEST_PRACTICE] ?: 0 }
    val questQuizToday: Flow<Int> = context.dataStore.data.map { it[Keys.QUEST_QUIZ] ?: 0 }
    val questsClaimed: Flow<Set<String>> = context.dataStore.data.map { it[Keys.QUESTS_CLAIMED] ?: emptySet() }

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

    suspend fun spendXp(amount: Int): Boolean {
        var success = false
        context.dataStore.edit {
            val current = it[Keys.XP] ?: 0
            if (current >= amount) {
                it[Keys.XP] = current - amount
                success = true
            }
        }
        return success
    }

    suspend fun addCoins(delta: Int) {
        context.dataStore.edit {
            it[Keys.COINS] = (it[Keys.COINS] ?: 50) + delta
        }
    }

    suspend fun spendCoins(amount: Int): Boolean {
        var success = false
        context.dataStore.edit {
            val current = it[Keys.COINS] ?: 50
            if (current >= amount) {
                it[Keys.COINS] = current - amount
                success = true
            }
        }
        return success
    }

    suspend fun equipOutfit(outfitId: String) {
        context.dataStore.edit { it[Keys.EQUIPPED_OUTFIT] = outfitId }
    }

    suspend fun equipAcc(accId: String) {
        context.dataStore.edit { it[Keys.EQUIPPED_ACC] = accId }
    }

    suspend fun unlockOutfit(outfitId: String) {
        context.dataStore.edit {
            val owned = (it[Keys.OWNED_OUTFITS] ?: setOf("outfit_none")).toMutableSet()
            owned.add(outfitId)
            it[Keys.OWNED_OUTFITS] = owned
        }
    }

    suspend fun unlockAcc(accId: String) {
        context.dataStore.edit {
            val owned = (it[Keys.OWNED_ACCS] ?: setOf("acc_none")).toMutableSet()
            owned.add(accId)
            it[Keys.OWNED_ACCS] = owned
        }
    }

    // SparkPass
    suspend fun checkSparkPassReset() {
        val currentMonth = YearMonth.now(ZoneId.systemDefault()).toString()
        context.dataStore.edit {
            val stored = it[Keys.SPARKPASS_MONTH] ?: ""
            if (stored != currentMonth) {
                it[Keys.SPARKPASS_MONTH] = currentMonth
                it[Keys.SPARKPASS_LEVEL] = 1
                it[Keys.SPARKPASS_CLAIMED] = emptySet()
            }
        }
    }

    suspend fun buySparkPassLevel(cost: Int): Boolean {
        var success = false
        context.dataStore.edit {
            val xp = it[Keys.XP] ?: 0
            val lvl = it[Keys.SPARKPASS_LEVEL] ?: 1
            if (xp >= cost && lvl < 50) {
                it[Keys.XP] = xp - cost
                it[Keys.SPARKPASS_LEVEL] = lvl + 1
                success = true
            }
        }
        return success
    }

    suspend fun markSparkPassClaimed(rewardId: String) {
        context.dataStore.edit {
            val claimed = (it[Keys.SPARKPASS_CLAIMED] ?: emptySet()).toMutableSet()
            claimed.add(rewardId)
            it[Keys.SPARKPASS_CLAIMED] = claimed
        }
    }

    // Daily Quests
    suspend fun checkDailyQuestsReset() {
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        context.dataStore.edit {
            val stored = it[Keys.QUESTS_DAY] ?: -1L
            if (stored != today) {
                it[Keys.QUESTS_DAY] = today
                it[Keys.QUEST_LESSON] = 0
                it[Keys.QUEST_PRACTICE] = 0
                it[Keys.QUEST_QUIZ] = 0
                it[Keys.QUESTS_CLAIMED] = emptySet()
            }
        }
    }

    suspend fun incrementQuestLesson() {
        checkDailyQuestsReset()
        context.dataStore.edit { it[Keys.QUEST_LESSON] = (it[Keys.QUEST_LESSON] ?: 0) + 1 }
    }

    suspend fun incrementQuestPractice() {
        checkDailyQuestsReset()
        context.dataStore.edit { it[Keys.QUEST_PRACTICE] = (it[Keys.QUEST_PRACTICE] ?: 0) + 1 }
    }

    suspend fun incrementQuestQuiz() {
        checkDailyQuestsReset()
        context.dataStore.edit { it[Keys.QUEST_QUIZ] = (it[Keys.QUEST_QUIZ] ?: 0) + 1 }
    }

    suspend fun claimQuest(questId: String, rewardCoins: Int) {
        context.dataStore.edit {
            val claimed = (it[Keys.QUESTS_CLAIMED] ?: emptySet()).toMutableSet()
            if (questId !in claimed) {
                claimed.add(questId)
                it[Keys.QUESTS_CLAIMED] = claimed
                it[Keys.COINS] = (it[Keys.COINS] ?: 50) + rewardCoins
            }
        }
    }

    suspend fun loseHeart() {}
    suspend fun refillHearts(to: Int = 5) {}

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
