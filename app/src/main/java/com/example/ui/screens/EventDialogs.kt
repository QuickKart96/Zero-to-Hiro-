package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.data.GameCatalog
import com.example.game.model.GameSaveData
import com.example.game.model.LevelSpec
import com.example.game.model.NpcVillager
import com.example.ui.theme.*

@Composable
fun LevelUpDialog(spec: LevelSpec, onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = EmeraldSurface,
            border = BorderStroke(2.5.dp, GoldCoin),
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(56.dp))
                Text("LEVEL ${spec.level} UNLOCKED!", style = MaterialTheme.typography.labelLarge, color = SaffronPrimary, letterSpacing = 1.5.sp)
                Text(spec.title, style = MaterialTheme.typography.headlineMedium, color = IvoryLight, textAlign = TextAlign.Center)
                Text(spec.tagline, style = MaterialTheme.typography.bodyMedium, color = IvoryMuted, textAlign = TextAlign.Center)
                if (spec.rewardCash > 0) {
                    Surface(shape = RoundedCornerShape(14.dp), color = EmeraldCard) {
                        Text(
                            text = "Bonus: +${GameCatalog.formatRupees(spec.rewardCash)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldCoin,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = EmeraldDeep),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("level_up_continue_button")
                ) {
                    Text("ONWARD!", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun VictoryPmDialog(save: GameSaveData, onKeepPlaying: () -> Unit, onNewJourney: () -> Unit) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_parliament_banner) else null
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = EmeraldSurface,
            border = BorderStroke(2.5.dp, GoldCoin),
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 8f)) {
                    AsyncImage(
                        model = R.drawable.img_parliament_banner,
                        contentDescription = "Parliament celebration",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, EmeraldSurface))))
                    Icon(
                        Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = GoldCoin,
                        modifier = Modifier.size(56.dp).align(Alignment.BottomCenter).padding(bottom = 8.dp)
                    )
                }
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("ZERO TO HERO COMPLETE!", style = MaterialTheme.typography.labelLarge, color = SaffronPrimary, letterSpacing = 1.5.sp)
                    Text("Prime Minister of India", style = MaterialTheme.typography.displaySmall, color = GoldCoin, textAlign = TextAlign.Center)
                    Text(
                        "From ₹100 in a humble mud hut to leading the nation in ${save.day} days with ${save.approval}% support!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = IvoryLight,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "Total Lifetime Earnings: ${GameCatalog.formatRupees(save.totalEarned)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldSuccess
                    )
                    Button(
                        onClick = onKeepPlaying,
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = EmeraldDeep),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text("KEEP GOVERNING", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onNewJourney,
                        border = BorderStroke(1.dp, IvoryLight.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Start New Journey", color = IvoryLight)
                    }
                }
            }
        }
    }
}

@Composable
fun NpcDialogueCard(npc: NpcVillager, line: String, onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = EmeraldSurface,
            border = BorderStroke(1.5.dp, SaffronPrimary),
            modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${npc.name} • ${npc.role}", style = MaterialTheme.typography.labelLarge, color = GoldCoin)
                    Text(line, style = MaterialTheme.typography.bodyLarge, color = IvoryLight)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = IvoryMuted)
                }
            }
        }
    }
}
