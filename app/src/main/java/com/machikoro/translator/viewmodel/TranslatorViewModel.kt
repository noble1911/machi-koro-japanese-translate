package com.machikoro.translator.viewmodel

import androidx.lifecycle.ViewModel
import com.machikoro.translator.data.CardDatabase
import com.machikoro.translator.data.CardMatcher
import com.machikoro.translator.data.GameVersion
import com.machikoro.translator.data.MachiKoroCard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ActiveScreen { CAMERA, HAND, BROWSER }

data class HandEntry(
    val card: MachiKoroCard,
    val count: Int = 1,
    val imagePath: String? = null
)

data class TranslatorUiState(
    val recognizedText: String = "",
    val matchedCard: MachiKoroCard? = null,
    val confidence: Float = 0f,
    val matchType: CardMatcher.MatchType? = null,
    val alternativeMatches: List<CardMatcher.MatchResult> = emptyList(),
    val isScanning: Boolean = true,
    val selectedGameFilter: GameVersion? = null, // null = all games
    val activeScreen: ActiveScreen = ActiveScreen.CAMERA,
    val browseCards: List<MachiKoroCard> = emptyList(),
    val handEntries: List<HandEntry> = emptyList(),
    val handSelectedCard: HandEntry? = null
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

    fun navigateTo(screen: ActiveScreen) {
        val cards = if (screen == ActiveScreen.BROWSER) {
            val filter = _uiState.value.selectedGameFilter
            if (filter != null) {
                CardDatabase.allCards.filter { it.game == filter }
            } else {
                CardDatabase.allCards
            }
        } else {
            _uiState.value.browseCards
        }
        _uiState.value = _uiState.value.copy(
            activeScreen = screen,
            browseCards = cards,
            handSelectedCard = null
        )
    }

    fun addCardToHand(card: MachiKoroCard, imagePath: String? = null) {
        val entries = _uiState.value.handEntries.toMutableList()
        val existingIndex = entries.indexOfFirst {
            it.card.japaneseName == card.japaneseName && it.card.game == card.game
        }
        if (existingIndex >= 0) {
            val existing = entries[existingIndex]
            entries[existingIndex] = existing.copy(
                count = existing.count + 1,
                imagePath = imagePath ?: existing.imagePath
            )
        } else {
            entries.add(HandEntry(card = card, count = 1, imagePath = imagePath))
        }
        _uiState.value = _uiState.value.copy(handEntries = entries)
    }

    fun removeCardFromHand(card: MachiKoroCard) {
        val entries = _uiState.value.handEntries.toMutableList()
        val existingIndex = entries.indexOfFirst {
            it.card.japaneseName == card.japaneseName && it.card.game == card.game
        }
        if (existingIndex >= 0) {
            val existing = entries[existingIndex]
            if (existing.count > 1) {
                entries[existingIndex] = existing.copy(count = existing.count - 1)
            } else {
                entries.removeAt(existingIndex)
            }
        }
        _uiState.value = _uiState.value.copy(
            handEntries = entries,
            handSelectedCard = if (_uiState.value.handSelectedCard?.card?.japaneseName == card.japaneseName &&
                _uiState.value.handSelectedCard?.card?.game == card.game
            ) null else _uiState.value.handSelectedCard
        )
    }

    fun selectHandCard(entry: HandEntry?) {
        _uiState.value = _uiState.value.copy(handSelectedCard = entry)
    }
}
