package com.machikoro.translator.ui.cards

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.machikoro.translator.data.CardType
import com.machikoro.translator.data.GameVersion
import com.machikoro.translator.data.MachiKoroCard
import com.machikoro.translator.ui.theme.BlueCard
import com.machikoro.translator.ui.theme.GreenCard
import com.machikoro.translator.ui.theme.LandmarkGold
import com.machikoro.translator.ui.theme.PurpleCard
import com.machikoro.translator.ui.theme.RedCard

/**
 * Displays a translated Machi Koro card with its English name, type, cost,
 * activation numbers, and effect text.
 */
@Composable
fun CardTranslationOverlay(
    card: MachiKoroCard,
    confidence: Float,
    modifier: Modifier = Modifier,
    showConfidence: Boolean = true
) {
    val cardColor = card.cardType.toColor()

    AnimatedVisibility(
        visible = true,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn()
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.95f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Card color indicator bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(cardColor)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // English name (main title)
                Text(
                    text = card.englishName.replace(Regex("\\s*\\(MK2\\)"), ""),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                // Romaji reading
                if (card.reading.isNotBlank()) {
                    Text(
                        text = card.reading,
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = Color.LightGray
                    )
                }

                // Japanese name
                Text(
                    text = card.japaneseName,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Card metadata row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Card type badge
                    TypeBadge(cardType = card.cardType, color = cardColor)

                    // Activation numbers
                    if (card.activationNumbers != "-") {
                        DiceChip(numbers = card.activationNumbers)
                    }

                    // Cost
                    CostChip(cost = card.cost)

                    Spacer(modifier = Modifier.weight(1f))

                    // Game version
                    Text(
                        text = card.game.toDisplayName(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Effect text
                Text(
                    text = card.effect,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray,
                    lineHeight = 20.sp
                )

                // Confidence indicator
                if (showConfidence) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Match: ${(confidence * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (confidence >= 0.8f) Color(0xFF4CAF50)
                        else if (confidence >= 0.6f) Color(0xFFFF9800)
                        else Color(0xFFF44336)
                    )
                }
            }
        }
    }
}

@Composable
fun TypeBadge(cardType: CardType, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = cardType.toDisplayName(),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun DiceChip(numbers: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFFF5F5F5))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = "🎲 $numbers",
            style = MaterialTheme.typography.labelMedium,
            color = Color.DarkGray
        )
    }
}

@Composable
fun CostChip(cost: Int) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(Color(0xFFFFD700)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$cost",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Full card browser list for viewing all cards.
 */
@Composable
fun CardBrowserList(
    cards: List<MachiKoroCard>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(cards) { card ->
            CompactCardItem(card = card)
        }
    }
}

@Composable
fun CompactCardItem(card: MachiKoroCard) {
    val cardColor = card.cardType.toColor()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.95f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Color indicator
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(cardColor)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = card.englishName.replace(Regex("\\s*\\(MK2\\)"), ""),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                if (card.reading.isNotBlank()) {
                    Text(
                        text = card.reading,
                        style = MaterialTheme.typography.labelSmall,
                        fontStyle = FontStyle.Italic,
                        color = Color.LightGray
                    )
                }
                Text(
                    text = card.japaneseName,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            if (card.activationNumbers != "-") {
                Text(
                    text = "🎲${card.activationNumbers}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.DarkGray
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            CostChip(cost = card.cost)
        }
    }
}

// Extension functions for display
fun CardType.toColor(): Color = when (this) {
    CardType.PRIMARY_INDUSTRY -> BlueCard
    CardType.SECONDARY_INDUSTRY -> GreenCard
    CardType.RESTAURANT -> RedCard
    CardType.MAJOR_ESTABLISHMENT -> PurpleCard
    CardType.LANDMARK -> LandmarkGold
}

fun CardType.toDisplayName(): String = when (this) {
    CardType.PRIMARY_INDUSTRY -> "Primary"
    CardType.SECONDARY_INDUSTRY -> "Secondary"
    CardType.RESTAURANT -> "Restaurant"
    CardType.MAJOR_ESTABLISHMENT -> "Major"
    CardType.LANDMARK -> "Landmark"
}

fun GameVersion.toDisplayName(): String = when (this) {
    GameVersion.MACHI_KORO_1_BASE -> "MK1"
    GameVersion.MACHI_KORO_1_HARBOR -> "MK1: Harbor"
    GameVersion.MACHI_KORO_1_MILLIONAIRES_ROW -> "MK1: M.Row"
    GameVersion.MACHI_KORO_2 -> "MK2"
}
