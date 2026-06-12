package com.learnspark.app.domain.model

enum class ShopCategory {
    OUTFIT, ACCESSORY
}

data class CustomItem(
    val id: String,
    val category: ShopCategory,
    val titleResName: String, // String resource name or direct title
    val defaultTitle: String,
    val costCoins: Int,
    val emojiOrIcon: String,
    val isSparkPassExclusive: Boolean = false,
)

object ShopData {
    val outfits = listOf(
        CustomItem("outfit_none",      ShopCategory.OUTFIT, "outfit_none",      "None (Default)",     0,   "🦊"),
        CustomItem("outfit_hoodie",    ShopCategory.OUTFIT, "outfit_hoodie",    "Sparky Hoodie",      150, "🧥"),
        CustomItem("outfit_detective", ShopCategory.OUTFIT, "outfit_detective", "Detective Coat",     300, "🕵️"),
        CustomItem("outfit_headphones",ShopCategory.OUTFIT, "outfit_headphones","DJ Track Jacket",    400, "🎧"),
        CustomItem("outfit_hussar",    ShopCategory.OUTFIT, "outfit_hussar",    "Winged Hussar Armor",500, "🛡️"),
        CustomItem("outfit_super",     ShopCategory.OUTFIT, "outfit_super",     "Superhero Suit",     800, "⚡"),
        CustomItem("outfit_wizard",    ShopCategory.OUTFIT, "outfit_wizard",    "Royal Wizard Robe",  0,   "🧙", true),
    )

    val accessories = listOf(
        CustomItem("acc_none",      ShopCategory.ACCESSORY, "acc_none",      "None (Default)", 0,   "🦊"),
        CustomItem("acc_glasses",   ShopCategory.ACCESSORY, "acc_glasses",   "Cool Shades",    100, "🕶️"),
        CustomItem("acc_party",     ShopCategory.ACCESSORY, "acc_party",     "Party Hat",      200, "🎉"),
        CustomItem("acc_headset",   ShopCategory.ACCESSORY, "acc_headset",   "Gamer Headset",  350, "🎧"),
        CustomItem("acc_crown",     ShopCategory.ACCESSORY, "acc_crown",     "Royal Crown",    600, "👑"),
    )

    fun getItem(id: String): CustomItem? = (outfits + accessories).firstOrNull { it.id == id }
}

enum class RewardType {
    COINS, OUTFIT, ACCESSORY
}

data class SparkPassReward(
    val level: Int,
    val rewardId: String,
    val title: String,
    val type: RewardType,
    val amountOrItemId: String,
    val iconEmoji: String,
)

object SparkPassData {
    val levels: List<SparkPassReward> = (1..50).map { lvl ->
        when (lvl) {
            5  -> SparkPassReward(lvl, "sp_lvl_$lvl", "Cool Shades",         RewardType.ACCESSORY, "acc_glasses",   "🕶️")
            10 -> SparkPassReward(lvl, "sp_lvl_$lvl", "Sparky Hoodie",       RewardType.OUTFIT,    "outfit_hoodie", "🧥")
            15 -> SparkPassReward(lvl, "sp_lvl_$lvl", "+250 Coins",          RewardType.COINS,     "250",           "🪙")
            20 -> SparkPassReward(lvl, "sp_lvl_$lvl", "Party Hat",           RewardType.ACCESSORY, "acc_party",     "🎉")
            25 -> SparkPassReward(lvl, "sp_lvl_$lvl", "+500 Coins",          RewardType.COINS,     "500",           "🪙")
            30 -> SparkPassReward(lvl, "sp_lvl_$lvl", "Detective Coat",      RewardType.OUTFIT,    "outfit_detective","🕵️")
            35 -> SparkPassReward(lvl, "sp_lvl_$lvl", "Gamer Headset",       RewardType.ACCESSORY, "acc_headset",   "🎧")
            40 -> SparkPassReward(lvl, "sp_lvl_$lvl", "+1000 Coins",         RewardType.COINS,     "1000",          "🪙")
            45 -> SparkPassReward(lvl, "sp_lvl_$lvl", "Winged Hussar Armor", RewardType.OUTFIT,    "outfit_hussar", "🛡️")
            50 -> SparkPassReward(lvl, "sp_lvl_$lvl", "Royal Wizard Robe",   RewardType.OUTFIT,    "outfit_wizard", "🧙")
            else -> {
                val coinsAmt = (lvl * 15)
                SparkPassReward(lvl, "sp_lvl_$lvl", "+$coinsAmt Coins", RewardType.COINS, coinsAmt.toString(), "🪙")
            }
        }
    }
}
