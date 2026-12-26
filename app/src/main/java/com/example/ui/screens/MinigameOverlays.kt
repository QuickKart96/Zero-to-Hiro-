package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.model.FishingPhase
import com.example.game.model.MinigameElectionState
import com.example.game.model.MinigameFishingState
import com.example.ui.theme.*

@Composable
fun FishingOverlay(
    state: MinigameFishingState,
    onTap: () -> Unit,
    onClose: () -> Unit
) {
    if (!state.active) return
    val isBite = state.phase == FishingPhase.BITE
    val pulse by rememberInfiniteTransition(label = "fishPulse").animateFloat(
        initialValue = 1f,
        targetValue = if (isBite) 1.12f else 1.02f,
        animationSpec = infiniteRepeatable(tween(if (isBite) 220 else 800), RepeatMode.Reverse),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = EmeraldSurface,
            border = BorderStroke(2.dp, if (isBite) GoldCoin else PeacockBright),
            modifier = Modifier
                .widthIn(max = 340.dp)
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sacred River Fishing", style = MaterialTheme.typography.titleLarge, color = IvoryLight)
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_fishing_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = IvoryMuted)
                    }
                }

                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .scale(pulse)
                        .clip(CircleShape)
                        .background(if (isBite) SaffronPrimary else PeacockTeal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Phishing,
                        contentDescription = null,
                        tint = if (isBite) EmeraldDeep else IvoryLight,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Text(
                    text = state.message,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isBite) GoldCoin else IvoryLight,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = onTap,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isBite) GoldCoin else PeacockBright,
                        contentColor = EmeraldDeep
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("fishing_tap_button")
                ) {
                    Text(
                        text = when (state.phase) {
                            FishingPhase.BITE -> "CATCH NOW!"
                            FishingPhase.CAUGHT, FishingPhase.MISSED -> "DONE"
                            else -> "WAIT FOR BITE..."
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp)
                    )
                }
            }
        }
    }
}

@Composable
fun ElectionOverlay(
    state: MinigameElectionState,
    onRallyTap: () -> Unit,
    onClose: () -> Unit
) {
    if (!state.active) return
    val total = (state.playerVotes + state.rivalVotes).coerceAtLeast(1)
    val playerShare = (state.playerVotes.toFloat() / total).coerceIn(0f, 1f)
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_parliament_banner) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = EmeraldSurface,
            border = BorderStroke(2.dp, SaffronPrimary),
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.5f)
                ) {
                    AsyncImage(
                        model = R.drawable.img_parliament_banner,
                        contentDescription = "Election rally plaza",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, EmeraldSurface)))
                    )
                    Text(
                        text = "${state.tier.title} Election",
                        style = MaterialTheme.typography.headlineMedium,
                        color = GoldCoin,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!state.finished) {
                        Text(
                            text = "Rally to win ${state.tier.seatsLabel}! • ${state.secondsLeft.toInt()}s left",
                            style = MaterialTheme.typography.labelLarge,
                            color = IvoryLight
                        )
                        // Live Vote Tug-of-War Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("YOU: ${state.playerVotes}", style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
                            Text("${state.tier.rivalName}: ${state.rivalVotes}", style = MaterialTheme.typography.labelLarge, color = TerracottaWarm)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(TerracottaWarm)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(playerShare)
                                    .background(EmeraldSuccess)
                            )
                        }
                        Button(
                            onClick = onRallyTap,
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = EmeraldDeep),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(62.dp)
                                .testTag("election_rally_button")
                        ) {
                            Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(26.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("TAP TO RALLY & WIN VOTES!", style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp))
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = if (state.won) GoldCoin else CrimsonAlert,
                            modifier = Modifier.size(54.dp)
                        )
                        Text(
                            text = if (state.won) "VICTORY! YOU WON!" else "Narrow Defeat — Rally Again!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (state.won) GoldCoin else IvoryLight,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Final Tally: You ${state.playerVotes} — ${state.tier.rivalName} ${state.rivalVotes}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = IvoryMuted
                        )
                        Button(
                            onClick = onClose,
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = EmeraldDeep),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("election_close_button")
                        ) {
                            Text("CONTINUE", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
