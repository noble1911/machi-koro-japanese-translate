package com.machikoro.translator.data

/**
 * Matches OCR-recognized Japanese text to Machi Koro cards.
 *
 * Uses a multi-strategy approach:
 * 1. Exact match against known Japanese card names
 * 2. Substring containment (card name found within OCR text)
 * 3. Fuzzy matching using edit distance for OCR errors
 */
class CardMatcher(private val database: CardDatabase = CardDatabase) {

    data class MatchResult(
        val card: MachiKoroCard,
        val confidence: Float, // 0.0 to 1.0
        val matchType: MatchType
    )

    enum class MatchType {
        EXACT,
        SUBSTRING,
        FUZZY
    }

    /**
     * Find the best matching card for the given OCR text.
     * Returns null if no match meets the minimum confidence threshold.
     *
     * @param gameFilter If set, prefer cards from this game version when multiple
     *                   cards share the same Japanese name (e.g. 麦畑 exists in both MK1 and MK2).
     */
    fun findBestMatch(
        ocrText: String,
        minConfidence: Float = 0.5f,
        gameFilter: GameVersion? = null
    ): MatchResult? {
        val cleaned = cleanOcrText(ocrText)
        if (cleaned.isBlank()) return null

        val candidates = mutableListOf<MatchResult>()

        // Strategy 1: Exact match
        database.japaneseNameIndex[cleaned]?.let { card ->
            candidates.add(MatchResult(card, 1.0f, MatchType.EXACT))
        }
        // Also check multi-index for game-filtered exact match
        if (gameFilter != null) {
            database.japaneseNameMultiIndex[cleaned]
                ?.find { it.game == gameFilter }
                ?.let { card ->
                    candidates.add(MatchResult(card, 1.0f, MatchType.EXACT))
                }
        }

        // Strategy 2: Substring containment — check if any card name appears in the OCR text
        for ((name, card) in database.japaneseNameIndex) {
            if (name.length >= 2 && cleaned.contains(name)) {
                val lengthRatio = name.length.toFloat() / cleaned.length
                val conf = 0.7f + (0.2f * lengthRatio)
                candidates.add(MatchResult(card, conf.coerceAtMost(0.95f), MatchType.SUBSTRING))
            }
        }

        // Strategy 3: Fuzzy matching for OCR errors
        for ((name, card) in database.japaneseNameIndex) {
            val distance = levenshteinDistance(cleaned, name)
            val maxLen = maxOf(cleaned.length, name.length)
            if (maxLen > 0) {
                val similarity = 1.0f - (distance.toFloat() / maxLen)
                // For short names (2-3 chars), allow edit distance of 1 even if similarity is low.
                // E.g., 麦畑 (2 chars): 1 OCR error -> similarity 0.5 * 0.9 = 0.45 which misses the 0.5 threshold.
                val adjustedConfidence = if (name.length <= 3 && distance <= 1) {
                    maxOf(similarity * 0.9f, 0.6f) // Boost short-name single-error matches
                } else {
                    similarity * 0.9f
                }
                if (adjustedConfidence >= minConfidence) {
                    candidates.add(MatchResult(card, adjustedConfidence, MatchType.FUZZY))
                }
            }
        }

        // If game filter is active, prefer cards from that version
        val filtered = candidates.filter { it.confidence >= minConfidence }
        if (gameFilter != null) {
            val filteredByGame = filtered.filter { it.card.game == gameFilter }
            if (filteredByGame.isNotEmpty()) {
                return filteredByGame.maxByOrNull { it.confidence }
            }
        }

        return filtered.maxByOrNull { it.confidence }
    }

    /**
     * Find all possible matches above the confidence threshold, sorted by confidence.
     */
    fun findAllMatches(ocrText: String, minConfidence: Float = 0.4f): List<MatchResult> {
        val cleaned = cleanOcrText(ocrText)
        if (cleaned.isBlank()) return emptyList()

        val results = mutableMapOf<String, MatchResult>()

        // Exact
        database.japaneseNameIndex[cleaned]?.let { card ->
            results[card.englishName] = MatchResult(card, 1.0f, MatchType.EXACT)
        }

        // Substring
        for ((name, card) in database.japaneseNameIndex) {
            if (name.length >= 2 && cleaned.contains(name)) {
                val lengthRatio = name.length.toFloat() / cleaned.length
                val conf = 0.7f + (0.2f * lengthRatio)
                val result = MatchResult(card, conf.coerceAtMost(0.95f), MatchType.SUBSTRING)
                val existing = results[card.englishName]
                if (existing == null || existing.confidence < result.confidence) {
                    results[card.englishName] = result
                }
            }
        }

        // Fuzzy
        for ((name, card) in database.japaneseNameIndex) {
            val distance = levenshteinDistance(cleaned, name)
            val maxLen = maxOf(cleaned.length, name.length)
            if (maxLen > 0) {
                val similarity = 1.0f - (distance.toFloat() / maxLen)
                if (similarity >= minConfidence) {
                    val result = MatchResult(card, similarity * 0.9f, MatchType.FUZZY)
                    val existing = results[card.englishName]
                    if (existing == null || existing.confidence < result.confidence) {
                        results[card.englishName] = result
                    }
                }
            }
        }

        return results.values
            .filter { it.confidence >= minConfidence }
            .sortedByDescending { it.confidence }
    }

    /**
     * Clean OCR text by removing common noise characters.
     */
    private fun cleanOcrText(text: String): String {
        return text
            .trim()
            .replace(Regex("[\\s\\n\\r]+"), "")
            .replace(Regex("[.,;:!?()\\[\\]{}\"'`~@#\$%^&*+=/<>|\\\\]"), "")
            .replace(Regex("[0-9０-９]+"), "") // Remove numbers (activation numbers on cards)
            .replace(Regex("[■□▪▫●○◆◇★☆▲△▼▽]+"), "") // Remove OCR block artifacts
    }

    companion object {
        /**
         * Levenshtein edit distance between two strings.
         */
        fun levenshteinDistance(a: String, b: String): Int {
            val m = a.length
            val n = b.length
            val dp = Array(m + 1) { IntArray(n + 1) }

            for (i in 0..m) dp[i][0] = i
            for (j in 0..n) dp[0][j] = j

            for (i in 1..m) {
                for (j in 1..n) {
                    val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                    dp[i][j] = minOf(
                        dp[i - 1][j] + 1,      // deletion
                        dp[i][j - 1] + 1,       // insertion
                        dp[i - 1][j - 1] + cost // substitution
                    )
                }
            }
            return dp[m][n]
        }
    }
}
