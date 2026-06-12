package com.learnspark.app.ui.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspark.app.audio.SoundManager
import com.learnspark.app.data.prefs.UserPrefs
import com.learnspark.app.domain.model.CustomItem
import com.learnspark.app.domain.model.RewardType
import com.learnspark.app.domain.model.ShopCategory
import com.learnspark.app.domain.model.ShopData
import com.learnspark.app.domain.model.SparkPassData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShopViewModel @Inject constructor(
    val prefs: UserPrefs,
) : ViewModel() {

    val coins = prefs.coins.stateIn(viewModelScope, SharingStarted.Eagerly, 50)
    val xp = prefs.xp.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val equippedOutfit = prefs.equippedOutfit.stateIn(viewModelScope, SharingStarted.Eagerly, "outfit_none")
    val equippedAcc = prefs.equippedAcc.stateIn(viewModelScope, SharingStarted.Eagerly, "acc_none")
    val ownedOutfits = prefs.ownedOutfits.stateIn(viewModelScope, SharingStarted.Eagerly, setOf("outfit_none"))
    val ownedAccs = prefs.ownedAccs.stateIn(viewModelScope, SharingStarted.Eagerly, setOf("acc_none"))
    val sparkPassLevel = prefs.sparkPassLevel.stateIn(viewModelScope, SharingStarted.Eagerly, 1)
    val sparkPassClaimed = prefs.sparkPassClaimed.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    init {
        viewModelScope.launch {
            prefs.checkSparkPassReset()
        }
    }

    fun equip(item: CustomItem) {
        viewModelScope.launch {
            when (item.category) {
                ShopCategory.OUTFIT -> prefs.equipOutfit(item.id)
                ShopCategory.ACCESSORY -> prefs.equipAcc(item.id)
            }
            SoundManager.play(SoundManager.Sfx.TAP)
        }
    }

    fun buyItem(item: CustomItem) {
        viewModelScope.launch {
            if (prefs.spendCoins(item.costCoins)) {
                when (item.category) {
                    ShopCategory.OUTFIT -> prefs.unlockOutfit(item.id)
                    ShopCategory.ACCESSORY -> prefs.unlockAcc(item.id)
                }
                equip(item)
                SoundManager.play(SoundManager.Sfx.LEVEL_COMPLETE)
            } else {
                SoundManager.play(SoundManager.Sfx.WRONG)
            }
        }
    }

    fun buySparkPassLevel() {
        viewModelScope.launch {
            if (prefs.buySparkPassLevel(50)) { // Cost is 50 XP per level
                SoundManager.play(SoundManager.Sfx.XP)
            } else {
                SoundManager.play(SoundManager.Sfx.WRONG)
            }
        }
    }

    fun claimSparkPassReward(level: Int) {
        viewModelScope.launch {
            val reward = SparkPassData.levels.firstOrNull { it.level == level } ?: return@launch
            if (reward.rewardId in sparkPassClaimed.value) return@launch
            if (sparkPassLevel.value < level) return@launch

            prefs.markSparkPassClaimed(reward.rewardId)

            when (reward.type) {
                RewardType.COINS -> {
                    val amt = reward.amountOrItemId.toIntOrNull() ?: 50
                    prefs.addCoins(amt)
                }
                RewardType.OUTFIT -> {
                    prefs.unlockOutfit(reward.amountOrItemId)
                    prefs.equipOutfit(reward.amountOrItemId)
                }
                RewardType.ACCESSORY -> {
                    prefs.unlockAcc(reward.amountOrItemId)
                    prefs.equipAcc(reward.amountOrItemId)
                }
            }
            SoundManager.play(SoundManager.Sfx.STREAK)
        }
    }
}
