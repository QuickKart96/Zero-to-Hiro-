package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.data.GameCatalog
import com.example.game.model.ActiveSheet
import com.example.game.model.GameUiState
import com.example.ui.theme.*
import kotlin.math.hypot

@Composable
fun GameHud(
    uiState: GameUiState,
    onJoystickMove: (Float, Float) -> Unit,
    onPrimaryAction: () -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit,
    onPromote: () -> Unit,
    onToggleSound: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit
) {
    val save = uiState.save
    val levelSpec = GameCatalog.getLevelSpec(save.level)
    val maxEnergy = save.getHomeEnum().maxEnergy.toFloat()
    val energyPct = (save.energy / maxEnergy).coerceIn(0f, 1f)
    val avatarRes = if (save.level >= 10) R.drawable.img_avatar_leader else R.drawable.img_avatar_farmer
    val previewPainter = if (LocalInspectionMode.current) painterResource(avatarRes) else null

    val promoPulse by rememberInfiniteTransition(label = "promoPulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // --- TOP HUD BAR ---
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Player Portrait & Level Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = EmeraldDeep.copy(alpha = 0.86f),
                    border = BorderStroke(1.5.dp, SaffronPrimary.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .clickable { onOpenSheet(ActiveSheet.MISSIONS) }
                        .testTag("hud_profile_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            AsyncImage(
                                model = avatarRes,
                                contentDescription = "Player avatar",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                            )
                            Surface(
                                shape = CircleShape,
                                color = SaffronPrimary,
                                modifier = Modifier.size(18.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${save.level}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EmeraldDeep
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.widthIn(max = 120.dp)) {
                            Text(
                                text = levelSpec.title,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = IvoryLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Day ${save.day}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IvoryMuted
                                )
                                Text(
                                    text = GameCatalog.formatClock(save.timeOfDay),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldCoin
                                )
                            }
                        }
                    }
                }

                // Right Resource Pills + Compact Controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Wealth Pill
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmeraldDeep.copy(alpha = 0.88f),
                        border = BorderStroke(1.2.dp, GoldCoin.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .clickable { onOpenSheet(ActiveSheet.MARKET) }
                            .testTag("hud_wealth_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = GameCatalog.formatCompact(save.cash),
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                                color = GoldCoin
                            )
                            if (uiState.passiveIncomePerCycle > 0) {
                                Text(
                                    text = "+${GameCatalog.formatCompact(uiState.passiveIncomePerCycle)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSuccess
                                )
                            }
                        }
                    }

                    // Audio Toggle (48dp target)
                    Surface(
                        shape = CircleShape,
                        color = EmeraldDeep.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, EmeraldHighlight)
                    ) {
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("hud_sound_button")
                        ) {
                            Icon(
                                imageVector = if (save.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = "Toggle audio",
                                tint = IvoryLight,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Settings / Pause (48dp target)
                    Surface(
                        shape = CircleShape,
                        color = EmeraldDeep.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, EmeraldHighlight)
                    ) {
                        IconButton(
                            onClick = { onOpenSheet(ActiveSheet.SETTINGS) },
                            modifier = Modifier.testTag("hud_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Game settings",
                                tint = IvoryLight,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Secondary Status Row: Energy Bar, Public Support %, Mission Hint Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldDeep.copy(alpha = 0.80f),
                    border = BorderStroke(1.dp, EmeraldHighlight.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = "Energy", tint = SaffronPrimary, modifier = Modifier.size(14.dp))
                        LinearProgressIndicator(
                            progress = { energyPct },
                            color = if (energyPct < 0.25f) CrimsonAlert else EmeraldSuccess,
                            trackColor = EmeraldCard,
                            modifier = Modifier
                                .width(54.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldDeep.copy(alpha = 0.80f),
                    border = BorderStroke(1.dp, PeacockBright.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Groups, contentDescription = "Public Support", tint = PeacockBright, modifier = Modifier.size(14.dp))
                        Text(
                            text = "${save.approval}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = IvoryLight
                        )
                    }
                }

                // Active Mission Guidance Chip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (uiState.canPromote) SaffronPrimary else EmeraldDeep.copy(alpha = 0.80f),
                    border = BorderStroke(1.dp, if (uiState.canPromote) GoldCoin else SaffronPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            if (uiState.canPromote) onPromote() else onOpenSheet(ActiveSheet.MISSIONS)
                        }
                        .testTag("hud_mission_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.canPromote) Icons.Default.Star else Icons.Default.Flag,
                            contentDescription = null,
                            tint = if (uiState.canPromote) EmeraldDeep else GoldCoin,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = uiState.activeMissionHint,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (uiState.canPromote) EmeraldDeep else IvoryLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // --- LIVE TOAST NOTIFICATION ---
        AnimatedVisibility(
            visible = uiState.toastMessage != null,
            enter = fadeIn() + slideInVertically { -20 },
            exit = fadeOut() + slideOutVertically { -20 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 92.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EmeraldCard.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.7f)),
                shadowElevation = 6.dp
            ) {
                Text(
                    text = uiState.toastMessage ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = IvoryLight,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // --- RIGHT FLOATING ZOOM BUTTONS ---
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(shape = CircleShape, color = EmeraldDeep.copy(alpha = 0.75f), border = BorderStroke(1.dp, EmeraldHighlight)) {
                IconButton(onClick = onZoomIn, modifier = Modifier.testTag("zoom_in_button")) {
                    Icon(Icons.Default.Add, contentDescription = "Zoom in", tint = IvoryLight)
                }
            }
            Surface(shape = CircleShape, color = EmeraldDeep.copy(alpha = 0.75f), border = BorderStroke(1.dp, EmeraldHighlight)) {
                IconButton(onClick = onZoomOut, modifier = Modifier.testTag("zoom_out_button")) {
                    Icon(Icons.Default.Remove, contentDescription = "Zoom out", tint = IvoryLight)
                }
            }
        }

        // --- BOTTOM CONTROLS: JOYSTICK (LEFT), QUICK BAR (CENTER), ACTION BUTTON (RIGHT) ---
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Virtual 360° Thumbstick
            VirtualJoystick(
                onMove = onJoystickMove,
                modifier = Modifier.testTag("virtual_joystick")
            )

            // Compact Quick Menu Bar
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = EmeraldDeep.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, EmeraldHighlight),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudMiniTab(Icons.Default.Map, "Map", ActiveSheet.MAP, onOpenSheet, "tab_map")
                    HudMiniTab(Icons.Default.Storefront, "Mandi", ActiveSheet.MARKET, onOpenSheet, "tab_market")
                    HudMiniTab(Icons.Default.Apartment, "Empire", ActiveSheet.EMPIRE, onOpenSheet, "tab_empire")
                    HudMiniTab(Icons.Default.AccountBalance, "Lead", ActiveSheet.POLITICS, onOpenSheet, "tab_politics")
                }
            }

            // Right Stacked: Promote CTA (if ready) + Context Action Button
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (uiState.canPromote && uiState.nextLevelSpec != null) {
                    Button(
                        onClick = onPromote,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldCoin, contentColor = EmeraldDeep),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .scale(promoPulse)
                            .heightIn(min = 48.dp)
                            .testTag("promote_level_button")
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PROMOTE!", style = MaterialTheme.typography.labelLarge)
                    }
                }

                val hasTarget = uiState.nearbyLandmark != null
                Surface(
                    shape = CircleShape,
                    color = if (hasTarget) SaffronPrimary else EmeraldCard.copy(alpha = 0.82f),
                    border = BorderStroke(2.5.dp, if (hasTarget) GoldCoin else EmeraldHighlight),
                    shadowElevation = if (hasTarget) 10.dp else 2.dp,
                    modifier = Modifier
                        .size(76.dp)
                        .clickable { onPrimaryAction() }
                        .testTag("primary_action_button")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(6.dp)
                    ) {
                        Icon(
                            imageVector = if (hasTarget) Icons.Default.TouchApp else Icons.Default.Explore,
                            contentDescription = "Interact",
                            tint = if (hasTarget) EmeraldDeep else IvoryMuted,
                            modifier = Modifier.size(26.dp)
                        )
                        Text(
                            text = uiState.nearbyLandmark?.actionLabel?.split(" ")?.firstOrNull() ?: "ACT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = if (hasTarget) EmeraldDeep else IvoryLight,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HudMiniTab(
    icon: ImageVector,
    label: String,
    sheet: ActiveSheet,
    onOpen: (ActiveSheet) -> Unit,
    tag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onOpen(sheet) }
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag(tag)
    ) {
        Icon(icon, contentDescription = label, tint = SaffronPrimary, modifier = Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = IvoryLight)
    }
}

@Composable
private fun VirtualJoystick(
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var knob by remember { mutableStateOf(Offset.Zero) }
    val maxRadius = 42f

    Box(
        modifier = modifier
            .size(104.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { },
                    onDragEnd = {
                        knob = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knob = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val next = knob + dragAmount
                        val dist = hypot(next.x, next.y)
                        knob = if (dist > maxRadius) {
                            Offset(next.x / dist * maxRadius, next.y / dist * maxRadius)
                        } else next
                        onMove(knob.x / maxRadius, knob.y / maxRadius)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = Color(0xFF0E2C22).copy(alpha = 0.65f),
                radius = size.minDimension * 0.46f,
                center = c
            )
            drawCircle(
                color = Color(0xFFF59E0B).copy(alpha = 0.45f),
                radius = size.minDimension * 0.46f,
                center = c,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
            )
            drawCircle(
                color = Color(0xFFF59E0B).copy(alpha = 0.92f),
                radius = size.minDimension * 0.21f,
                center = c + knob
            )
            drawCircle(
                color = Color(0xFF0E2C22),
                radius = size.minDimension * 0.08f,
                center = c + knob
            )
        }
    }
}
