package com.machikoro.translator.data

/**
 * Represents a Machi Koro card with both Japanese and English information.
 */
data class MachiKoroCard(
    val japaneseName: String,
    val englishName: String,
    val cardType: CardType,
    val cardCategory: CardCategory,
    val activationNumbers: String,
    val cost: Int,
    val effect: String,
    val game: GameVersion,
    val iconSymbol: String = "",
    val reading: String = ""
)

enum class CardType {
    PRIMARY_INDUSTRY,    // Blue cards
    SECONDARY_INDUSTRY,  // Green cards
    RESTAURANT,          // Red cards
    MAJOR_ESTABLISHMENT, // Purple cards
    LANDMARK             // Yellow/Gold cards
}

enum class CardCategory {
    WHEAT,      // 🌾
    LIVESTOCK,  // 🐄
    GEAR,       // ⚙️
    BREAD,      // 🍞
    FACTORY,    // 🏭
    CUP,        // ☕
    FRUIT,      // 🍎
    BOAT,       // 🚢
    SUITCASE,   // 💼
    FLOWER,     // 🌸
    MAJOR,      // 🏢
    LANDMARK,   // 🏗️
    NONE
}

enum class GameVersion {
    MACHI_KORO_1_BASE,
    MACHI_KORO_1_HARBOR,
    MACHI_KORO_1_MILLIONAIRES_ROW,
    MACHI_KORO_2
}
