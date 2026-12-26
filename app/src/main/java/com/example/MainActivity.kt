package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.engine.WorldRenderer
import com.example.game.model.ActiveSheet
import com.example.game.viewmodel.GameViewModel
import com.example.ui.screens.*
import com.example.ui.theme.ZeroToHeroTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZeroToHeroTheme {
                ZeroToHeroGameApp()
            }
        }
    }
}

@Composable
fun ZeroToHeroGameApp(
    viewModel: GameViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val npcs by viewModel.npcs.collectAsStateWithLifecycle()
    val tapTarget by viewModel.tapTarget.collectAsStateWithLifecycle()

    // 60 FPS Simulation Frame Loop
    LaunchedEffect(Unit) {
        var lastFrame = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastFrame) / 1_000_000_000.0).toFloat()
            lastFrame = now
            viewModel.tickFrame(dt)
        }
    }

    // Smooth Back Navigation handling
    BackHandler(
        enabled = uiState.activeSheet != ActiveSheet.NONE ||
            uiState.fishingState.active ||
            uiState.electionState.active ||
            uiState.activeNpc != null
    ) {
        when {
            uiState.fishingState.active -> viewModel.closeFishing()
            uiState.electionState.active && uiState.electionState.finished -> viewModel.closeElectionOverlay()
            uiState.activeNpc != null -> viewModel.dismissNpc()
            uiState.activeSheet != ActiveSheet.NONE -> viewModel.closeSheet()
        }
    }

    val latestUiState by rememberUpdatedState(uiState)

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed Live 3D Isometric Open World Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(uiState.showTitleScreen, uiState.activeSheet) {
                    if (!uiState.showTitleScreen && uiState.activeSheet == ActiveSheet.NONE) {
                        detectTapGestures { offset ->
                            val cur = latestUiState
                            val worldPt = WorldRenderer.screenToWorld(
                                sx = offset.x,
                                sy = offset.y,
                                camX = cur.cameraX,
                                camY = cur.cameraY,
                                zoom = cur.zoom,
                                centerX = size.width * 0.5f,
                                centerY = size.height * 0.5f
                            )
                            viewModel.setTapWorldTarget(worldPt)
                        }
                    }
                }
        ) {
            WorldRenderer.render(
                scope = this,
                uiState = uiState,
                npcs = npcs,
                tapTarget = tapTarget
            )
        }

        // UI Overlays
        if (uiState.showTitleScreen) {
            TitleOverlay(
                uiState = uiState,
                onContinue = { viewModel.continueGame() },
                onNewGame = { viewModel.startNewGame() }
            )
        } else {
            GameHud(
                uiState = uiState,
                onJoystickMove = { x, y -> viewModel.setJoystick(x, y) },
                onPrimaryAction = { viewModel.triggerNearbyAction() },
                onOpenSheet = { sheet -> viewModel.openSheet(sheet) },
                onPromote = { viewModel.promoteLevel() },
                onToggleSound = { viewModel.toggleSound() },
                onZoomIn = { viewModel.adjustZoom(0.14f) },
                onZoomOut = { viewModel.adjustZoom(-0.14f) }
            )

            // Active Bottom Sheets
            ActiveSheetHost(uiState = uiState, viewModel = viewModel)

            // Fishing Minigame
            FishingOverlay(
                state = uiState.fishingState,
                onTap = { viewModel.tapFishingAction() },
                onClose = { viewModel.closeFishing() }
            )

            // Election Rally Minigame
            ElectionOverlay(
                state = uiState.electionState,
                onRallyTap = { viewModel.tapRallyVote() },
                onClose = { viewModel.closeElectionOverlay() }
            )

            // NPC Dialogue
            uiState.activeNpc?.let { npc ->
                NpcDialogueCard(
                    npc = npc,
                    line = uiState.npcLine,
                    onDismiss = { viewModel.dismissNpc() }
                )
            }

            // Level-Up Celebration
            uiState.levelUpPopup?.let { spec ->
                LevelUpDialog(spec = spec, onDismiss = { viewModel.dismissLevelUp() })
            }

            // Prime Minister Victory Finale
            if (uiState.showVictoryModal) {
                VictoryPmDialog(
                    save = uiState.save,
                    onKeepPlaying = { viewModel.dismissVictory() },
                    onNewJourney = { viewModel.startNewGame() }
                )
            }
        }
    }
}
