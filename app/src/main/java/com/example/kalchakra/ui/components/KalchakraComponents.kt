package com.example.kalchakra.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.kalchakra.model.AppLanguage
import com.example.kalchakra.model.LocationOption
import com.example.ui.theme.*

@Composable
fun KalchakraTopBar(
    isBn: Boolean,
    location: LocationOption,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onLocationClick: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.ic_kalchakra_fg) else null

    Surface(
        color = MaroonDeep,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Circular clock + sun-moon Kalchakra logo & brand title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.ic_kalchakra_fg,
                        contentDescription = "Kalchakra emblem",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isBn) "কালচক্র" else "KALCHAKRA",
                                style = if (isBn) MaterialTheme.typography.headlineMedium
                                else MaterialTheme.typography.titleLarge.copy(fontFamily = CinzelDisplay, letterSpacing = 1.4.sp),
                                color = GoldBright
                            )
                        }
                        Text(
                            text = if (isBn) "সময়ের সঙ্গে ঐতিহ্যের বন্ধন" else "Heritage Woven With Time",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldSoft.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Right Controls: Location & Language toggle (48dp touch targets)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaroonRich,
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onLocationClick() }
                            .testTag("topbar_location_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = "Location", tint = GoldBright, modifier = Modifier.size(14.dp))
                            Text(
                                text = if (isBn) location.nameBn else location.nameEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = CreamCard,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RoyalGold,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onToggleLanguage() }
                            .testTag("topbar_language_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Default.Translate, contentDescription = "Switch language", tint = MaroonDeep, modifier = Modifier.size(14.dp))
                            Text(
                                text = if (language == AppLanguage.BENGALI) "EN" else "বাং",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaroonDeep
                            )
                        }
                    }
                }
            }
            // Thin royal gold hairline separator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Brush.horizontalGradient(listOf(MaroonDeep, RoyalGold, GoldBright, RoyalGold, MaroonDeep)))
            )
        }
    }
}

@Composable
fun GoldenSectionTitle(title: String, subtitle: String? = null, trailing: @Composable (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Brush.verticalGradient(listOf(MaroonPrimary, RoyalGold)))
            )
            Column {
                Text(title, style = MaterialTheme.typography.titleLarge, color = MaroonPrimary)
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                }
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun QuickActionTile(
    icon: ImageVector,
    label: String,
    tint: Color = MaroonPrimary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, CreamBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .heightIn(min = 78.dp)
            .clickable { onClick() }
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(CreamSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = InkMaroon,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun InfoAttributionBanner(text: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CreamSurface,
        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = InkBody,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
