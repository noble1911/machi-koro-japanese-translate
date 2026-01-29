package com.machikoro.translator.data

/**
 * Complete database of Machi Koro 1 and 2 cards with Japanese-English mappings.
 *
 * Sources:
 * - Machi Koro Wiki (machi-koro.fandom.com)
 * - BoardGameGeek card translations by Paul Davidson
 * - variablepig.org Machi Koro rules
 * - Japanese Wikipedia (街コロ)
 */
object CardDatabase {

    val allCards: List<MachiKoroCard> by lazy {
        baseGameCards + harborExpansionCards + millionairesRowCards + machiKoro2Cards
    }

    /**
     * Lookup index: Japanese name -> Card
     * Includes both full names and common abbreviations/alternate readings.
     * When multiple cards share the same Japanese name (e.g. MK1 and MK2 both have 麦畑),
     * the MK1 base game version is preferred since it's the most common physical card.
     */
    val japaneseNameIndex: Map<String, MachiKoroCard> by lazy {
        buildMap {
            // Add MK2 cards first, then MK1 expansions, then MK1 base last
            // so that base game cards take priority (last write wins)
            for (card in machiKoro2Cards) {
                put(card.japaneseName, card)
            }
            for (card in millionairesRowCards) {
                put(card.japaneseName, card)
            }
            for (card in harborExpansionCards) {
                put(card.japaneseName, card)
            }
            for (card in baseGameCards) {
                put(card.japaneseName, card)
            }
            // Add alternate names and common variations
            for ((alt, canonical) in alternateJapaneseNames) {
                val card = values.find { it.japaneseName == canonical || it.englishName == canonical }
                if (card != null) put(alt, card)
            }
        }
    }

    /**
     * Lookup index: Japanese name -> all cards with that name across game versions.
     * Useful for finding all versions when a game filter is active.
     */
    val japaneseNameMultiIndex: Map<String, List<MachiKoroCard>> by lazy {
        allCards.groupBy { it.japaneseName }
    }

    /**
     * Lookup index: English name -> Card
     */
    val englishNameIndex: Map<String, MachiKoroCard> by lazy {
        allCards.associateBy { it.englishName.lowercase() }
    }

    // =========================================================================
    // MACHI KORO 1 — BASE GAME (街コロ 基本セット)
    // =========================================================================
    private val baseGameCards = listOf(
        // --- Blue Cards (Primary Industry) ---
        MachiKoroCard(
            japaneseName = "麦畑",
            englishName = "Wheat Field",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.WHEAT,
            activationNumbers = "1",
            cost = 1,
            effect = "Get 1 coin from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "🌾",
            reading = "mugi batake"
        ),
        MachiKoroCard(
            japaneseName = "牧場",
            englishName = "Ranch",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.LIVESTOCK,
            activationNumbers = "2",
            cost = 1,
            effect = "Get 1 coin from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "🐄",
            reading = "bokujō"
        ),
        MachiKoroCard(
            japaneseName = "森林",
            englishName = "Forest",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.GEAR,
            activationNumbers = "5",
            cost = 3,
            effect = "Get 1 coin from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "⚙️",
            reading = "shinrin"
        ),
        MachiKoroCard(
            japaneseName = "鉱山",
            englishName = "Mine",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.GEAR,
            activationNumbers = "9",
            cost = 6,
            effect = "Get 5 coins from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "⚙️",
            reading = "kōzan"
        ),
        MachiKoroCard(
            japaneseName = "りんご園",
            englishName = "Apple Orchard",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.WHEAT,
            activationNumbers = "10",
            cost = 3,
            effect = "Get 3 coins from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "🌾",
            reading = "ringo en"
        ),

        // --- Green Cards (Secondary Industry) ---
        MachiKoroCard(
            japaneseName = "パン屋",
            englishName = "Bakery",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.BREAD,
            activationNumbers = "2-3",
            cost = 1,
            effect = "Get 1 coin from the bank, on your turn only.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "🍞",
            reading = "pan ya"
        ),
        MachiKoroCard(
            japaneseName = "コンビニ",
            englishName = "Convenience Store",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.BREAD,
            activationNumbers = "4",
            cost = 2,
            effect = "Get 3 coins from the bank, on your turn only.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "🍞",
            reading = "konbini"
        ),
        MachiKoroCard(
            japaneseName = "チーズ工場",
            englishName = "Cheese Factory",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.FACTORY,
            activationNumbers = "7",
            cost = 5,
            effect = "Get 3 coins from the bank for each Ranch (🐄) you own, on your turn only.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "🏭",
            reading = "chīzu kōjō"
        ),
        MachiKoroCard(
            japaneseName = "家具工場",
            englishName = "Furniture Factory",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.FACTORY,
            activationNumbers = "8",
            cost = 3,
            effect = "Get 3 coins from the bank for each Forest/Mine (⚙️) you own, on your turn only.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "🏭",
            reading = "kagu kōjō"
        ),
        MachiKoroCard(
            japaneseName = "青果市場",
            englishName = "Fruit and Vegetable Market",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.FRUIT,
            activationNumbers = "11-12",
            cost = 2,
            effect = "Get 2 coins from the bank for each Wheat Field/Apple Orchard (🌾) you own, on your turn only.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "🍎",
            reading = "seika ichiba"
        ),

        // --- Red Cards (Restaurants) ---
        MachiKoroCard(
            japaneseName = "カフェ",
            englishName = "Café",
            cardType = CardType.RESTAURANT,
            cardCategory = CardCategory.CUP,
            activationNumbers = "3",
            cost = 2,
            effect = "Get 1 coin from the player who rolled the dice.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "☕",
            reading = "kafe"
        ),
        MachiKoroCard(
            japaneseName = "ファミレス",
            englishName = "Family Restaurant",
            cardType = CardType.RESTAURANT,
            cardCategory = CardCategory.CUP,
            activationNumbers = "9-10",
            cost = 3,
            effect = "Get 2 coins from the player who rolled the dice.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "☕",
            reading = "famiresu"
        ),

        // --- Purple Cards (Major Establishments) ---
        MachiKoroCard(
            japaneseName = "スタジアム",
            englishName = "Stadium",
            cardType = CardType.MAJOR_ESTABLISHMENT,
            cardCategory = CardCategory.MAJOR,
            activationNumbers = "6",
            cost = 6,
            effect = "Get 2 coins from ALL other players, on your turn only.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "🏢",
            reading = "sutajiamu"
        ),
        MachiKoroCard(
            japaneseName = "テレビ局",
            englishName = "TV Station",
            cardType = CardType.MAJOR_ESTABLISHMENT,
            cardCategory = CardCategory.MAJOR,
            activationNumbers = "6",
            cost = 7,
            effect = "Take 5 coins from any one player, on your turn only.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "🏢",
            reading = "terebi kyoku"
        ),
        MachiKoroCard(
            japaneseName = "ビジネスセンター",
            englishName = "Business Center",
            cardType = CardType.MAJOR_ESTABLISHMENT,
            cardCategory = CardCategory.MAJOR,
            activationNumbers = "6",
            cost = 8,
            effect = "Trade one non-major establishment with another player, on your turn only.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "🏢",
            reading = "bijinesu sentā"
        ),

        // --- Landmarks ---
        MachiKoroCard(
            japaneseName = "駅",
            englishName = "Train Station",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 4,
            effect = "You may roll 1 or 2 dice.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "🏗️",
            reading = "eki"
        ),
        MachiKoroCard(
            japaneseName = "ショッピングモール",
            englishName = "Shopping Mall",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 10,
            effect = "Your ☕ and 🍞 establishments earn +1 coin.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "🏗️",
            reading = "shoppingu mōru"
        ),
        MachiKoroCard(
            japaneseName = "遊園地",
            englishName = "Amusement Park",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 16,
            effect = "If you roll doubles, take another turn after this one.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "🏗️",
            reading = "yūenchi"
        ),
        MachiKoroCard(
            japaneseName = "電波塔",
            englishName = "Radio Tower",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 22,
            effect = "Once per turn, you may re-roll your dice.",
            game = GameVersion.MACHI_KORO_1_BASE,
            iconSymbol = "🏗️",
            reading = "denpa tō"
        )
    )

    // =========================================================================
    // MACHI KORO 1 — HARBOR EXPANSION (街コロプラス)
    // =========================================================================
    private val harborExpansionCards = listOf(
        // --- Blue Cards ---
        MachiKoroCard(
            japaneseName = "花畑",
            englishName = "Flower Orchard",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.WHEAT,
            activationNumbers = "4",
            cost = 2,
            effect = "Get 1 coin from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_1_HARBOR,
            iconSymbol = "🌾",
            reading = "hana batake"
        ),
        MachiKoroCard(
            japaneseName = "サバ漁船",
            englishName = "Mackerel Boat",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.BOAT,
            activationNumbers = "8",
            cost = 2,
            effect = "If you have a Harbor, get 3 coins from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_1_HARBOR,
            iconSymbol = "🚢",
            reading = "saba gyosen"
        ),
        MachiKoroCard(
            japaneseName = "マグロ漁船",
            englishName = "Tuna Boat",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.BOAT,
            activationNumbers = "12-14",
            cost = 5,
            effect = "On anyone's turn: the active player rolls 2 dice. If you have a Harbor, get the rolled amount from the bank.",
            game = GameVersion.MACHI_KORO_1_HARBOR,
            iconSymbol = "🚢",
            reading = "maguro gyosen"
        ),

        // --- Green Cards ---
        MachiKoroCard(
            japaneseName = "フラワーショップ",
            englishName = "Flower Shop",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.BREAD,
            activationNumbers = "6",
            cost = 1,
            effect = "Get 1 coin from the bank for each Flower Orchard you own, on your turn only.",
            game = GameVersion.MACHI_KORO_1_HARBOR,
            iconSymbol = "🍞",
            reading = "furawā shoppu"
        ),
        MachiKoroCard(
            japaneseName = "食品倉庫",
            englishName = "Food Warehouse",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.FACTORY,
            activationNumbers = "12-13",
            cost = 2,
            effect = "Get 2 coins from the bank for each ☕ establishment you own, on your turn only.",
            game = GameVersion.MACHI_KORO_1_HARBOR,
            iconSymbol = "🏭",
            reading = "shokuhin sōko"
        ),

        // --- Red Cards ---
        MachiKoroCard(
            japaneseName = "寿司屋",
            englishName = "Sushi Bar",
            cardType = CardType.RESTAURANT,
            cardCategory = CardCategory.CUP,
            activationNumbers = "1",
            cost = 4,
            effect = "If you have a Harbor, get 3 coins from the player who rolled.",
            game = GameVersion.MACHI_KORO_1_HARBOR,
            iconSymbol = "☕",
            reading = "sushi ya"
        ),
        MachiKoroCard(
            japaneseName = "ピザ屋",
            englishName = "Pizza Joint",
            cardType = CardType.RESTAURANT,
            cardCategory = CardCategory.CUP,
            activationNumbers = "7",
            cost = 1,
            effect = "Get 1 coin from the player who rolled the dice.",
            game = GameVersion.MACHI_KORO_1_HARBOR,
            iconSymbol = "☕",
            reading = "piza ya"
        ),
        MachiKoroCard(
            japaneseName = "バーガーショップ",
            englishName = "Hamburger Stand",
            cardType = CardType.RESTAURANT,
            cardCategory = CardCategory.CUP,
            activationNumbers = "8",
            cost = 1,
            effect = "Get 1 coin from the player who rolled the dice.",
            game = GameVersion.MACHI_KORO_1_HARBOR,
            iconSymbol = "☕",
            reading = "bāgā shoppu"
        ),

        // --- Purple Cards ---
        MachiKoroCard(
            japaneseName = "出版社",
            englishName = "Publisher",
            cardType = CardType.MAJOR_ESTABLISHMENT,
            cardCategory = CardCategory.MAJOR,
            activationNumbers = "7",
            cost = 5,
            effect = "Get 1 coin from each player for each ☕ and 🍞 establishment they own, on your turn only.",
            game = GameVersion.MACHI_KORO_1_HARBOR,
            iconSymbol = "🏢",
            reading = "shuppansha"
        ),
        MachiKoroCard(
            japaneseName = "税務署",
            englishName = "Tax Office",
            cardType = CardType.MAJOR_ESTABLISHMENT,
            cardCategory = CardCategory.MAJOR,
            activationNumbers = "8-9",
            cost = 4,
            effect = "Take half (rounded down) of each player's coins if they have 10+ coins, on your turn only.",
            game = GameVersion.MACHI_KORO_1_HARBOR,
            iconSymbol = "🏢",
            reading = "zeimusho"
        ),

        // --- Landmarks ---
        MachiKoroCard(
            japaneseName = "港",
            englishName = "Harbor",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 2,
            effect = "If your dice total is 10 or more, you may add 2 to the total.",
            game = GameVersion.MACHI_KORO_1_HARBOR,
            iconSymbol = "🏗️",
            reading = "minato"
        ),
        MachiKoroCard(
            japaneseName = "市役所",
            englishName = "City Hall",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 0,
            effect = "Immediately before buying, if you have 0 coins, get 1 coin from the bank.",
            game = GameVersion.MACHI_KORO_1_HARBOR,
            iconSymbol = "🏗️",
            reading = "shiyakusho"
        ),
        MachiKoroCard(
            japaneseName = "空港",
            englishName = "Airport",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 30,
            effect = "If you build nothing on your turn, get 10 coins from the bank.",
            game = GameVersion.MACHI_KORO_1_HARBOR,
            iconSymbol = "🏗️",
            reading = "kūkō"
        )
    )

    // =========================================================================
    // MACHI KORO 1 — MILLIONAIRE'S ROW (街コロシャープ)
    // =========================================================================
    private val millionairesRowCards = listOf(
        // --- Blue Cards ---
        MachiKoroCard(
            japaneseName = "コーン畑",
            englishName = "Corn Field",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.WHEAT,
            activationNumbers = "3-4",
            cost = 2,
            effect = "If you have less than 2 constructed landmarks, get 1 coin from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW,
            iconSymbol = "🌾",
            reading = "kōn batake"
        ),
        MachiKoroCard(
            japaneseName = "ブドウ園",
            englishName = "Vineyard",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.WHEAT,
            activationNumbers = "7",
            cost = 3,
            effect = "Get 3 coins from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW,
            iconSymbol = "🌾",
            reading = "budō en"
        ),

        // --- Green Cards ---
        MachiKoroCard(
            japaneseName = "雑貨屋",
            englishName = "General Store",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.BREAD,
            activationNumbers = "2",
            cost = 0,
            effect = "If you have less than 2 constructed landmarks, get 2 coins from the bank, on your turn only.",
            game = GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW,
            iconSymbol = "🍞",
            reading = "zakka ya"
        ),
        MachiKoroCard(
            japaneseName = "解体業者",
            englishName = "Demolition Company",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.SUITCASE,
            activationNumbers = "4",
            cost = 2,
            effect = "Demolish one of your landmarks. Get 8 coins from the bank.",
            game = GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW,
            iconSymbol = "💼",
            reading = "kaitai gyōsha"
        ),
        MachiKoroCard(
            japaneseName = "サイコロ金融",
            englishName = "Loan Office",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.SUITCASE,
            activationNumbers = "5-6",
            cost = 0,
            effect = "Get 5 coins when built. Pay 2 coins to bank when activated.",
            game = GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW,
            iconSymbol = "💼",
            reading = "saikoro kin'yū"
        ),
        MachiKoroCard(
            japaneseName = "ワイナリー",
            englishName = "Winery",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.FACTORY,
            activationNumbers = "9",
            cost = 3,
            effect = "Get 6 coins for each Vineyard you own. Then close for renovation. On your turn only.",
            game = GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW,
            iconSymbol = "🏭",
            reading = "wainarī"
        ),
        MachiKoroCard(
            japaneseName = "引越センター",
            englishName = "Moving Company",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.SUITCASE,
            activationNumbers = "9-10",
            cost = 2,
            effect = "Give a non-major establishment to another player. Get 4 coins from the bank.",
            game = GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW,
            iconSymbol = "💼",
            reading = "hikkoshi sentā"
        ),
        MachiKoroCard(
            japaneseName = "清涼飲料水工場",
            englishName = "Soda Bottling Plant",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.FACTORY,
            activationNumbers = "11",
            cost = 5,
            effect = "Get 1 coin from bank for every ☕ establishment owned by ALL players, on your turn only.",
            game = GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW,
            iconSymbol = "🏭",
            reading = "seiryō inryōsui kōjō"
        ),

        // --- Red Cards ---
        MachiKoroCard(
            japaneseName = "フレンチレストラン",
            englishName = "French Restaurant",
            cardType = CardType.RESTAURANT,
            cardCategory = CardCategory.CUP,
            activationNumbers = "5",
            cost = 3,
            effect = "If the rolling player has 2+ constructed landmarks, get 5 coins from them.",
            game = GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW,
            iconSymbol = "☕",
            reading = "furenchi resutoran"
        ),
        MachiKoroCard(
            japaneseName = "会員制バー",
            englishName = "Member's Only Club",
            cardType = CardType.RESTAURANT,
            cardCategory = CardCategory.CUP,
            activationNumbers = "12-14",
            cost = 4,
            effect = "If the rolling player has 3+ constructed landmarks, take all their coins.",
            game = GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW,
            iconSymbol = "☕",
            reading = "kaiin sei bā"
        ),

        // --- Purple Cards ---
        MachiKoroCard(
            japaneseName = "改装工事",
            englishName = "Renovation Company",
            cardType = CardType.MAJOR_ESTABLISHMENT,
            cardCategory = CardCategory.MAJOR,
            activationNumbers = "8",
            cost = 4,
            effect = "Choose one establishment type. All of that type close for renovation. Get 1 coin per closed establishment.",
            game = GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW,
            iconSymbol = "🏢",
            reading = "kaisō kōji"
        ),
        MachiKoroCard(
            japaneseName = "公園",
            englishName = "Park",
            cardType = CardType.MAJOR_ESTABLISHMENT,
            cardCategory = CardCategory.MAJOR,
            activationNumbers = "11-13",
            cost = 3,
            effect = "Redistribute all players' coins evenly (remainder to active player).",
            game = GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW,
            iconSymbol = "🏢",
            reading = "kōen"
        ),
        MachiKoroCard(
            japaneseName = "ITベンチャー",
            englishName = "Tech Startup",
            cardType = CardType.MAJOR_ESTABLISHMENT,
            cardCategory = CardCategory.MAJOR,
            activationNumbers = "10",
            cost = 1,
            effect = "At end of turn, you may put 1 coin on this card. When activated, collect coins equal to amount on card from each player.",
            game = GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW,
            iconSymbol = "🏢",
            reading = "ai tī benchā"
        )
    )

    // =========================================================================
    // MACHI KORO 2 (街コロ通 / 街コロツー)
    // =========================================================================
    private val machiKoro2Cards = listOf(
        // --- Blue Cards ---
        MachiKoroCard(
            japaneseName = "麦畑",
            englishName = "Wheat Field (MK2)",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.WHEAT,
            activationNumbers = "1-2",
            cost = 1,
            effect = "Get 1 coin from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🌾",
            reading = "mugi batake"
        ),
        MachiKoroCard(
            japaneseName = "牧場",
            englishName = "Ranch (MK2)",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.LIVESTOCK,
            activationNumbers = "2",
            cost = 1,
            effect = "Get 1 coin from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🐄",
            reading = "bokujō"
        ),
        MachiKoroCard(
            japaneseName = "花畑",
            englishName = "Flower Garden (MK2)",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.WHEAT,
            activationNumbers = "4",
            cost = 2,
            effect = "Get 1 coin from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🌾",
            reading = "hana batake"
        ),
        MachiKoroCard(
            japaneseName = "森林",
            englishName = "Forest (MK2)",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.GEAR,
            activationNumbers = "5",
            cost = 3,
            effect = "Get 1 coin from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "⚙️",
            reading = "shinrin"
        ),
        MachiKoroCard(
            japaneseName = "ブドウ園",
            englishName = "Vineyard (MK2)",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.WHEAT,
            activationNumbers = "7",
            cost = 3,
            effect = "Get 3 coins from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🌾",
            reading = "budō en"
        ),
        MachiKoroCard(
            japaneseName = "コーン畑",
            englishName = "Corn Field (MK2)",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.WHEAT,
            activationNumbers = "3-4",
            cost = 2,
            effect = "If you have less than 2 constructed landmarks, get 1 coin from the bank.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🌾",
            reading = "kōn batake"
        ),
        MachiKoroCard(
            japaneseName = "鉱山",
            englishName = "Mine (MK2)",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.GEAR,
            activationNumbers = "9",
            cost = 6,
            effect = "Get 5 coins from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "⚙️",
            reading = "kōzan"
        ),
        MachiKoroCard(
            japaneseName = "りんご園",
            englishName = "Apple Orchard (MK2)",
            cardType = CardType.PRIMARY_INDUSTRY,
            cardCategory = CardCategory.WHEAT,
            activationNumbers = "10",
            cost = 3,
            effect = "Get 3 coins from the bank, on anyone's turn.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🌾",
            reading = "ringo en"
        ),

        // --- Green Cards ---
        MachiKoroCard(
            japaneseName = "パン屋",
            englishName = "Bakery (MK2)",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.BREAD,
            activationNumbers = "2-3",
            cost = 1,
            effect = "Get 2 coins from the bank, on your turn only.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🍞",
            reading = "pan ya"
        ),
        MachiKoroCard(
            japaneseName = "コンビニ",
            englishName = "Convenience Store (MK2)",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.BREAD,
            activationNumbers = "4",
            cost = 2,
            effect = "Get 3 coins from the bank, on your turn only.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🍞",
            reading = "konbini"
        ),
        MachiKoroCard(
            japaneseName = "フラワーショップ",
            englishName = "Flower Shop (MK2)",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.BREAD,
            activationNumbers = "6",
            cost = 1,
            effect = "Get 1 coin for each Flower Garden you own, on your turn only.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🍞",
            reading = "furawā shoppu"
        ),
        MachiKoroCard(
            japaneseName = "チーズ工場",
            englishName = "Cheese Factory (MK2)",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.FACTORY,
            activationNumbers = "7",
            cost = 5,
            effect = "Get 3 coins for each Ranch (🐄) you own, on your turn only.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏭",
            reading = "chīzu kōjō"
        ),
        MachiKoroCard(
            japaneseName = "家具工場",
            englishName = "Furniture Factory (MK2)",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.FACTORY,
            activationNumbers = "8",
            cost = 3,
            effect = "Get 3 coins for each Forest/Mine (⚙️) you own, on your turn only.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏭",
            reading = "kagu kōjō"
        ),
        MachiKoroCard(
            japaneseName = "青果市場",
            englishName = "Fruit and Vegetable Market (MK2)",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.FRUIT,
            activationNumbers = "11-12",
            cost = 2,
            effect = "Get 2 coins for each 🌾 establishment you own, on your turn only.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🍎",
            reading = "seika ichiba"
        ),
        MachiKoroCard(
            japaneseName = "食品倉庫",
            englishName = "Food Warehouse (MK2)",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.FACTORY,
            activationNumbers = "12-13",
            cost = 2,
            effect = "Get 2 coins for each ☕ establishment you own, on your turn only.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏭",
            reading = "shokuhin sōko"
        ),
        MachiKoroCard(
            japaneseName = "ブランドモール",
            englishName = "Shopping District",
            cardType = CardType.SECONDARY_INDUSTRY,
            cardCategory = CardCategory.BREAD,
            activationNumbers = "11",
            cost = 3,
            effect = "Get 2 coins from the bank for each landmark you have built, on your turn only.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🍞",
            reading = "burando mōru"
        ),

        // --- Red Cards ---
        MachiKoroCard(
            japaneseName = "寿司屋",
            englishName = "Sushi Bar (MK2)",
            cardType = CardType.RESTAURANT,
            cardCategory = CardCategory.CUP,
            activationNumbers = "1",
            cost = 4,
            effect = "If you have a Harbor, get 3 coins from the player who rolled.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "☕",
            reading = "sushi ya"
        ),
        MachiKoroCard(
            japaneseName = "カフェ",
            englishName = "Café (MK2)",
            cardType = CardType.RESTAURANT,
            cardCategory = CardCategory.CUP,
            activationNumbers = "3",
            cost = 2,
            effect = "Get 1 coin from the player who rolled the dice.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "☕",
            reading = "kafe"
        ),
        MachiKoroCard(
            japaneseName = "ピザ屋",
            englishName = "Pizza Joint (MK2)",
            cardType = CardType.RESTAURANT,
            cardCategory = CardCategory.CUP,
            activationNumbers = "7",
            cost = 1,
            effect = "Get 1 coin from the player who rolled the dice.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "☕",
            reading = "piza ya"
        ),
        MachiKoroCard(
            japaneseName = "バーガーショップ",
            englishName = "Hamburger Stand (MK2)",
            cardType = CardType.RESTAURANT,
            cardCategory = CardCategory.CUP,
            activationNumbers = "8",
            cost = 1,
            effect = "Get 1 coin from the player who rolled the dice.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "☕",
            reading = "bāgā shoppu"
        ),
        MachiKoroCard(
            japaneseName = "ファミレス",
            englishName = "Family Restaurant (MK2)",
            cardType = CardType.RESTAURANT,
            cardCategory = CardCategory.CUP,
            activationNumbers = "9-10",
            cost = 3,
            effect = "Get 2 coins from the player who rolled the dice.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "☕",
            reading = "famiresu"
        ),

        // --- Purple Cards ---
        MachiKoroCard(
            japaneseName = "スタジアム",
            englishName = "Stadium (MK2)",
            cardType = CardType.MAJOR_ESTABLISHMENT,
            cardCategory = CardCategory.MAJOR,
            activationNumbers = "6",
            cost = 6,
            effect = "Get 2 coins from ALL other players.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏢",
            reading = "sutajiamu"
        ),
        MachiKoroCard(
            japaneseName = "テレビ局",
            englishName = "TV Station (MK2)",
            cardType = CardType.MAJOR_ESTABLISHMENT,
            cardCategory = CardCategory.MAJOR,
            activationNumbers = "6",
            cost = 7,
            effect = "Take 5 coins from any one player.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏢",
            reading = "terebi kyoku"
        ),
        MachiKoroCard(
            japaneseName = "トレードセンター",
            englishName = "Trade Center",
            cardType = CardType.MAJOR_ESTABLISHMENT,
            cardCategory = CardCategory.MAJOR,
            activationNumbers = "6",
            cost = 8,
            effect = "Trade one non-major establishment with another player.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏢",
            reading = "torēdo sentā"
        ),
        MachiKoroCard(
            japaneseName = "出版社",
            englishName = "Publisher (MK2)",
            cardType = CardType.MAJOR_ESTABLISHMENT,
            cardCategory = CardCategory.MAJOR,
            activationNumbers = "7",
            cost = 5,
            effect = "Get 1 coin from each player for each ☕ and 🍞 establishment they own.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏢",
            reading = "shuppansha"
        ),
        MachiKoroCard(
            japaneseName = "税務署",
            englishName = "Tax Office (MK2)",
            cardType = CardType.MAJOR_ESTABLISHMENT,
            cardCategory = CardCategory.MAJOR,
            activationNumbers = "8-9",
            cost = 4,
            effect = "Take half (rounded down) of each player's coins if they have 10+.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏢",
            reading = "zeimusho"
        ),

        // --- Landmarks (MK2 has a pool of landmarks; players choose 3 to win) ---
        MachiKoroCard(
            japaneseName = "駅",
            englishName = "Train Station (MK2)",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 4,
            effect = "You may roll 1 or 2 dice.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "eki"
        ),
        MachiKoroCard(
            japaneseName = "ショッピングモール",
            englishName = "Shopping Mall (MK2)",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 10,
            effect = "Your ☕ and 🍞 establishments earn +1 coin.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "shoppingu mōru"
        ),
        MachiKoroCard(
            japaneseName = "遊園地",
            englishName = "Amusement Park (MK2)",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 16,
            effect = "If you roll doubles, take another turn.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "yūenchi"
        ),
        MachiKoroCard(
            japaneseName = "電波塔",
            englishName = "Radio Tower (MK2)",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 22,
            effect = "Once per turn, you may re-roll your dice.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "denpa tō"
        ),
        MachiKoroCard(
            japaneseName = "港",
            englishName = "Harbor (MK2)",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 2,
            effect = "If your dice total is 10+, you may add 2 to the total.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "minato"
        ),
        MachiKoroCard(
            japaneseName = "空港",
            englishName = "Airport (MK2)",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 30,
            effect = "If you build nothing on your turn, get 10 coins.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "kūkō"
        ),
        MachiKoroCard(
            japaneseName = "市役所",
            englishName = "City Hall (MK2)",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 0,
            effect = "If you have 0 coins before buying, get 1 coin.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "shiyakusho"
        ),
        MachiKoroCard(
            japaneseName = "ロケット基地",
            englishName = "Launch Pad",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 45,
            effect = "If you buy this landmark, you win the game!",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "roketto kichi"
        ),
        MachiKoroCard(
            japaneseName = "博物館",
            englishName = "Museum",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 10,
            effect = "When any player rolls a 10 or higher, get 5 coins from the bank.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "hakubutsukan"
        ),
        MachiKoroCard(
            japaneseName = "天文台",
            englishName = "Observatory",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 12,
            effect = "If you roll a 10 or higher, you may re-roll. You must keep the new result.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "tenmondai"
        ),
        MachiKoroCard(
            japaneseName = "鍛冶場",
            englishName = "Forge",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 12,
            effect = "All players' ⚙️ establishments earn +1 coin.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "kajiba"
        ),
        MachiKoroCard(
            japaneseName = "寺院",
            englishName = "Temple",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 14,
            effect = "At the start of your turn, if you are the poorest player, get 4 coins from the bank.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "jiin"
        ),
        MachiKoroCard(
            japaneseName = "修道院",
            englishName = "Charterhouse",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 10,
            effect = "If you roll 2 dice and receive no coins, get 3 coins from the bank.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "shūdōin"
        ),
        MachiKoroCard(
            japaneseName = "展示場",
            englishName = "Exhibit Hall",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 14,
            effect = "Once per turn, you may activate one of your establishments a second time.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "tenjijō"
        ),
        MachiKoroCard(
            japaneseName = "議事堂",
            englishName = "Parliament",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 16,
            effect = "All players' purple establishments may be activated on any player's turn.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "gijidō"
        ),
        MachiKoroCard(
            japaneseName = "時計塔",
            englishName = "Clock Tower",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 18,
            effect = "If you did not build on your turn, you may take another turn.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "tokeitō"
        ),
        MachiKoroCard(
            japaneseName = "公園",
            englishName = "Park (MK2)",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 12,
            effect = "Redistribute all players' coins evenly (remainder to active player).",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "kōen"
        ),
        MachiKoroCard(
            japaneseName = "フレンチレストラン",
            englishName = "French Restaurant (MK2)",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 14,
            effect = "When you build a landmark, get 5 coins from each player with more landmarks than you.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "furenchi resutoran"
        ),
        MachiKoroCard(
            japaneseName = "テレビ局",
            englishName = "TV Station (MK2)",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 16,
            effect = "At the start of your turn, if you have the fewest coins, get 5 coins from any one player.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "terebi kyoku"
        ),
        MachiKoroCard(
            japaneseName = "青果市場",
            englishName = "Farmers Market (MK2)",
            cardType = CardType.LANDMARK,
            cardCategory = CardCategory.LANDMARK,
            activationNumbers = "-",
            cost = 10,
            effect = "All players' 🌾 establishments earn +1 coin.",
            game = GameVersion.MACHI_KORO_2,
            iconSymbol = "🏗️",
            reading = "seika ichiba"
        )
    )

    // =========================================================================
    // ALTERNATE JAPANESE NAMES / ABBREVIATIONS
    // Maps alternate reading -> canonical Japanese name used in the database
    // =========================================================================
    private val alternateJapaneseNames = mapOf(
        // Katakana/alternate spellings for base game
        "ムギバタケ" to "麦畑",
        "むぎばたけ" to "麦畑",
        "麦畠" to "麦畑",        // OCR misread: 畠 looks like 畑
        "麦細" to "麦畑",        // OCR misread: 細 confused with 畑
        "麦姐" to "麦畑",        // OCR misread
        "麦田" to "麦畑",        // OCR misread: 田 looks like 畑
        "麦佃" to "麦畑",        // OCR misread
        "ボクジョウ" to "牧場",
        "ぼくじょう" to "牧場",
        "シンリン" to "森林",
        "しんりん" to "森林",
        "コウザン" to "鉱山",
        "こうざん" to "鉱山",
        "リンゴエン" to "りんご園",
        "リンゴ園" to "りんご園",
        "林檎園" to "りんご園",
        "リンゴ圓" to "りんご園",    // OCR misread of 園
        "花姐" to "花畑",           // OCR misread of 畑 in flower orchard
        "花畠" to "花畑",           // OCR misread
        "花田" to "花畑",           // OCR misread
        "コーン姐" to "コーン畑",   // OCR misread of 畑 in corn field
        "コーン畠" to "コーン畑",   // OCR misread
        "コーン田" to "コーン畑",   // OCR misread
        "パンヤ" to "パン屋",
        "ぱんや" to "パン屋",
        "セイカイチバ" to "青果市場",
        "せいかいちば" to "青果市場",
        "ファミリーレストラン" to "ファミレス",
        "カフェ" to "カフェ",
        "えき" to "駅",
        "みなと" to "港",
        "くうこう" to "空港",
        "しやくしょ" to "市役所",
        "テレビキョク" to "テレビ局",
        "ビジネスセンタ" to "ビジネスセンター",
        "トレードセンタ" to "トレードセンター",
        "フラワーショツプ" to "フラワーショップ",
        "バーガーショツプ" to "バーガーショップ",
        "ハンバーガーショップ" to "バーガーショップ",
        "チーズコウジョウ" to "チーズ工場",
        "カグコウジョウ" to "家具工場",
        "ショッピングモール" to "ショッピングモール",
        "ユウエンチ" to "遊園地",
        "ゆうえんち" to "遊園地",
        "デンパトウ" to "電波塔",
        "でんぱとう" to "電波塔",

        // Harbor expansion alternates
        "はなばたけ" to "花畑",
        "サバりょうせん" to "サバ漁船",
        "マグロりょうせん" to "マグロ漁船",
        "すしや" to "寿司屋",
        "しゅっぱんしゃ" to "出版社",
        "ぜいむしょ" to "税務署",

        // Millionaire's Row alternates
        "ぶどうえん" to "ブドウ園",
        "葡萄園" to "ブドウ園",
        "ざっかや" to "雑貨屋",
        "かいたいぎょうしゃ" to "解体業者",
        "ひっこしセンター" to "引越センター",
        "こうえん" to "公園",

        // MK2 landmark alternates
        "発射場" to "ロケット基地",
        "ハッシャジョウ" to "ロケット基地",
        "はくぶつかん" to "博物館",
        "てんもんだい" to "天文台",
        "かじば" to "鍛冶場",
        "じいん" to "寺院",
        "しゅうどういん" to "修道院",
        "てんじじょう" to "展示場",
        "ぎじどう" to "議事堂",
        "とけいとう" to "時計塔"
    )
}
