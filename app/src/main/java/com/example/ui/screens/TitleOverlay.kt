package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.game.data.GameCatalog
import com.example.game.model.GameUiState
import com.example.ui.theme.*

@Composable
fun TitleOverlay(
    uiState: GameUiState,
    onContinue: () -> Unit,
    onNewGame: () -> Unit
) {
    val pulse by rememberInfiniteTransition(label = "titlePulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scale"
    )
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_world) else null

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed hero artwork softly veiled over the live canvas
        AsyncImage(
            model = R.drawable.img_hero_world,
            contentDescription = "Zero to Hero Indian village to capital skyline",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            EmeraldDeep.copy(alpha = 0.55f),
                            EmeraldDeep.copy(alpha = 0.30f),
                            EmeraldDeep.copy(alpha = 0.88f),
                            EmeraldDeep.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top subtle era ribbon
            Surface(
                shape = RoundedCornerShape(50),
                color = EmeraldDeep.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, SaffronPrimary.copy(alpha = 0.55f))
            ) {
                Text(
                    text = "15 CONNECTED LEVELS • OPEN WORLD",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldCoin,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }

            // Center title lockup
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 560.dp)
            ) {
                Text(
                    text = "ZERO TO HERO",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 46.sp,
                        letterSpacing = 1.5.sp
                    ),
                    color = IvoryLight,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "INDIAN LIFE SIMULATOR",
                    style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 3.sp),
                    color = SaffronPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "From Poor Farmer to Prime Minister",
                    style = MaterialTheme.typography.bodyLarge,
                    color = IvoryLight.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }

            // Bottom action stack
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
            ) {
                if (uiState.hasExistingSave && (uiState.save.level > 1 || uiState.save.cash != 100L || uiState.save.day > 1)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmeraldCard.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, EmeraldHighlight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Lvl ${uiState.save.level} • ${GameCatalog.getLevelSpec(uiState.save.level).title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IvoryLight
                                )
                                Text(
                                    text = "Day ${uiState.save.day} • Support ${uiState.save.approval}%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IvoryMuted
                                )
                            }
                            Text(
                                text = GameCatalog.formatCompact(uiState.save.cash),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = GoldCoin
                            )
                        }
                    }

                    Button(
                        onClick = onContinue,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronPrimary,
                            contentColor = EmeraldDeep
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .scale(pulse)
                            .testTag("continue_game_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("CONTINUE JOURNEY", style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp))
                    }

                    OutlinedButton(
                        onClick = onNewGame,
                        border = BorderStroke(1.dp, IvoryLight.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = IvoryLight),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("new_game_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start Fresh (₹100)", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Button(
                        onClick = onNewGame,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronPrimary,
                            contentColor = EmeraldDeep
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .scale(pulse)
                            .testTag("start_game_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("START JOURNEY (₹100)", style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp))
                    }
                }

                Text(
                    text = "Mud Hut • Farms • Market • Factories • Elections • Parliament",
                    style = MaterialTheme.typography.labelSmall,
                    color = IvoryMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
