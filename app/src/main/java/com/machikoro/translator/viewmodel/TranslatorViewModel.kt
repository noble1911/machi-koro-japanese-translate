package com.machikoro.translator.viewmodel

import androidx.lifecycle.ViewModel
import com.machikoro.translator.data.CardDatabase
import com.machikoro.translator.data.CardMatcher
import com.machikoro.translator.data.GameVersion
import com.machikoro.translator.data.MachiKoroCard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TranslatorUiState(
    val recognizedText: String = "",
    val matchedCard: MachiKoroCard? = null,
    val confidence: Float = 0f,
    val matchType: CardMatcher.MatchType? = null,
    val alternativeMatches: List<CardMatcher.MatchResult> = emptyList(),
    val isScanning: Boolean = true,
    val selectedGameFilter: GameVersion? = null, // null = all games
    val showCardBrowser: Boolean = false,
    val browseCards: List<MachiKoroCard> = emptyList()
)

class TranslatorViewModel : ViewModel() {

    private val cardMatcher = CardMatcher()

    private val _uiState = MutableStateFlow(TranslatorUiState())
    val uiState: StateFlow<TranslatorUiState> = _uiState.asStateFlow()

    // Debounce: only update if a better match is found within a time window
    private var lastMatchTime = 0L
    private var lastMatchConfidence = 0f

    /**
     * Called by the TextAnalyzer when OCR text is recognized from the camera.
     */
    fun onTextRecognized(textBlocks: List<String>) {
        val now = System.currentTimeMillis()

        // Process each text block and find the best match across all blocks
        var bestResult: CardMatcher.MatchResult? = null
        var bestText = ""

        val gameFilter = _uiState.value.selectedGameFilter

        for (block in textBlocks) {
            // Try matching the full block (with game filter for duplicate name resolution)
            val result = cardMatcher.findBestMatch(block, minConfidence = 0.5f, gameFilter = gameFilter)
            if (result != null && (bestResult == null || result.confidence > bestResult.confidence)) {
                bestResult = result
                bestText = block
            }

            // Also try individual lines within the block
            for (line in block.split("\n")) {
                val lineResult = cardMatcher.findBestMatch(line.trim(), minConfidence = 0.5f, gameFilter = gameFilter)
                if (lineResult != null && (bestResult == null || lineResult.confidence > bestResult.confidence)) {
                    bestResult = lineResult
                    bestText = line.trim()
                }
            }
        }

        // Debounce: keep the current match if it was recent and better
        if (bestResult != null) {
            val timeSinceLastMatch = now - lastMatchTime
            if (timeSinceLastMatch < 500 && lastMatchConfidence > bestResult.confidence) {
                return // Keep the existing better match
            }

            lastMatchTime = now
            lastMatchConfidence = bestResult.confidence

            // Find alternative matches
            val alternatives = textBlocks.flatMap { block ->
                cardMatcher.findAllMatches(block, minConfidence = 0.4f)
            }.distinctBy { it.card.englishName }
                .sortedByDescending { it.confidence }
                .take(5)

            _uiState.value = _uiState.value.copy(
                recognizedText = bestText,
                matchedCard = bestResult.card,
                confidence = bestResult.confidence,
                matchType = bestResult.matchType,
                alternativeMatches = alternatives
            )
        }
    }

    fun clearMatch() {
        _uiState.value = _uiState.value.copy(
            recognizedText = "",
            matchedCard = null,
            confidence = 0f,
            matchType = null,
            alternativeMatches = emptyList()
        )
        lastMatchConfidence = 0f
    }

    fun setGameFilter(game: GameVersion?) {
        _uiState.value = _uiState.value.copy(selectedGameFilter = game)
    }

    fun toggleCardBrowser() {
        val showing = !_uiState.value.showCardBrowser
        val cards = if (showing) {
            val filter = _uiState.value.selectedGameFilter
            if (filter != null) {
                CardDatabase.allCards.filter { it.game == filter }
            } else {
                CardDatabase.allCards
            }
        } else {
            emptyList()
        }
        _uiState.value = _uiState.value.copy(
            showCardBrowser = showing,
            browseCards = cards
        )
    }
}
