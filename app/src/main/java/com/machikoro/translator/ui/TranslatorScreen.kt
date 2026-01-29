package com.machikoro.translator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.machikoro.translator.data.GameVersion
import com.machikoro.translator.ui.camera.CameraPreview
import com.machikoro.translator.ui.cards.CardBrowserList
import com.machikoro.translator.ui.cards.CardTranslationOverlay
import com.machikoro.translator.viewmodel.TranslatorViewModel

@Composable
fun TranslatorScreen(
    viewModel: TranslatorViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        if (uiState.showCardBrowser) {
            // Card browser mode
            CardBrowserScreen(
                cards = uiState.browseCards,
                selectedFilter = uiState.selectedGameFilter,
                onFilterChanged = { viewModel.setGameFilter(it) },
                onBack = { viewModel.toggleCardBrowser() }
            )
        } else {
            // Camera scanning mode
            CameraScanScreen(
                uiState = uiState,
                onTextRecognized = { viewModel.onTextRecognized(it) },
                onClearMatch = { viewModel.clearMatch() },
                onFilterChanged = { viewModel.setGameFilter(it) },
                onBrowseCards = { viewModel.toggleCardBrowser() }
            )
        }
    }
}

@Composable
private fun CameraScanScreen(
    uiState: com.machikoro.translator.viewmodel.TranslatorUiState,
    onTextRecognized: (List<String>) -> Unit,
    onClearMatch: () -> Unit,
    onFilterChanged: (GameVersion?) -> Unit,
    onBrowseCards: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Camera preview (full screen background)
        CameraPreview(
            modifier = Modifier.fillMaxSize(),
            onTextRecognized = onTextRecognized
        )

        // Top bar with game filter and browse button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(top = 48.dp, bottom = 8.dp, start = 16.dp, end = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🎲 Machi Koro Translator",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                TextButton(onClick = onBrowseCards) {
                    Text("📋 Browse", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Game filter chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GameFilterChip(
                    label = "All",
                    selected = uiState.selectedGameFilter == null,
                    onClick = { onFilterChanged(null) }
                )
                GameFilterChip(
                    label = "MK1",
                    selected = uiState.selectedGameFilter == GameVersion.MACHI_KORO_1_BASE,
                    onClick = { onFilterChanged(GameVersion.MACHI_KORO_1_BASE) }
                )
                GameFilterChip(
                    label = "Harbor",
                    selected = uiState.selectedGameFilter == GameVersion.MACHI_KORO_1_HARBOR,
                    onClick = { onFilterChanged(GameVersion.MACHI_KORO_1_HARBOR) }
                )
                GameFilterChip(
                    label = "M.Row",
                    selected = uiState.selectedGameFilter == GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW,
                    onClick = { onFilterChanged(GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW) }
                )
                GameFilterChip(
                    label = "MK2",
                    selected = uiState.selectedGameFilter == GameVersion.MACHI_KORO_2,
                    onClick = { onFilterChanged(GameVersion.MACHI_KORO_2) }
                )
            }
        }

        // Scanning guide overlay (when no card is matched)
        if (uiState.matchedCard == null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Scanning frame indicator
                Box(
                    modifier = Modifier
                        .width(160.dp)
                        .height(250.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Transparent)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Point camera at a Japanese\nMachi Koro card",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Matched card overlay (bottom of screen)
        if (uiState.matchedCard != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                CardTranslationOverlay(
                    card = uiState.matchedCard!!,
                    confidence = uiState.confidence
                )

                // Tap to dismiss
                TextButton(
                    onClick = onClearMatch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = "Tap to scan another card",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun CardBrowserScreen(
    cards: List<com.machikoro.translator.data.MachiKoroCard>,
    selectedFilter: GameVersion?,
    onFilterChanged: (GameVersion?) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(top = 48.dp, bottom = 12.dp, start = 16.dp, end = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text("← Camera", color = Color.White)
                }

                Text(
                    text = "Card Browser",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "${cards.size} cards",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Game filter chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GameFilterChip(
                    label = "All",
                    selected = selectedFilter == null,
                    onClick = { onFilterChanged(null) }
                )
                GameFilterChip(
                    label = "MK1 Base",
                    selected = selectedFilter == GameVersion.MACHI_KORO_1_BASE,
                    onClick = { onFilterChanged(GameVersion.MACHI_KORO_1_BASE) }
                )
                GameFilterChip(
                    label = "Harbor",
                    selected = selectedFilter == GameVersion.MACHI_KORO_1_HARBOR,
                    onClick = { onFilterChanged(GameVersion.MACHI_KORO_1_HARBOR) }
                )
                GameFilterChip(
                    label = "M.Row",
                    selected = selectedFilter == GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW,
                    onClick = { onFilterChanged(GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW) }
                )
                GameFilterChip(
                    label = "MK2",
                    selected = selectedFilter == GameVersion.MACHI_KORO_2,
                    onClick = { onFilterChanged(GameVersion.MACHI_KORO_2) }
                )
            }
        }

        // Card list
        CardBrowserList(
            cards = cards,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GameFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color.White.copy(alpha = 0.3f),
            selectedLabelColor = Color.White,
            labelColor = Color.White.copy(alpha = 0.7f)
        ),
        border = FilterChipDefaults.filterChipBorder(
            borderColor = Color.White.copy(alpha = 0.3f),
            selectedBorderColor = Color.White.copy(alpha = 0.6f)
        )
    )
}
