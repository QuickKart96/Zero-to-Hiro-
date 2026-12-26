package com.example.kalchakra.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.kalchakra.model.SpecialTithiType
import com.example.kalchakra.model.TithiTimingWindow
import com.example.kalchakra.ui.components.GoldenSectionTitle
import com.example.kalchakra.ui.components.InfoAttributionBanner
import com.example.kalchakra.viewmodel.KalchakraUiState
import com.example.kalchakra.viewmodel.KalchakraViewModel
import com.example.ui.theme.*

@Composable
fun TithiTimingsSubScreen(
    uiState: KalchakraUiState,
    vm: KalchakraViewModel
) {
    val isBn = uiState.isBn
    val context = LocalContext.current
    val allWindows = uiState.specialTithiWindows

    val nextEkadashi = remember(allWindows) { allWindows.firstOrNull { it.type == SpecialTithiType.EKADASHI } }
    val nextPurnima = remember(allWindows) { allWindows.firstOrNull { it.type == SpecialTithiType.PURNIMA } }
    val nextAmavasya = remember(allWindows) { allWindows.firstOrNull { it.type == SpecialTithiType.AMAVASYA } }

    val filtered = remember(allWindows, uiState.selectedTithiFilter) {
        if (uiState.selectedTithiFilter == null) allWindows
        else allWindows.filter { it.type == uiState.selectedTithiFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        // Header bar
        Surface(
            color = CreamSurface,
            border = BorderStroke(1.dp, CreamBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { vm.backFromMoreSub() },
                    modifier = Modifier.testTag("tithi_timings_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaroonPrimary)
                }
                Column {
                    Text(
                        text = if (isBn) "একাদশী, পূর্ণিমা ও অমাবস্যা সময়সূচী" else "Ekadashi, Purnima & Amavasya Timings",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaroonPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isBn) "কখন লাগছে ও কখন ছাড়ছে (${uiState.location.nameBn})"
                        else "Exact start & end times (${uiState.location.nameEn})",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Next Highlight Strip (3 quick spotlight cards)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NextTithiSpotlight(
                        label = if (isBn) "পরবর্তী একাদশী" else "Next Ekadashi",
                        window = nextEkadashi,
                        accent = AuspiciousGreen,
                        isBn = isBn,
                        selected = uiState.selectedTithiFilter == SpecialTithiType.EKADASHI,
                        onClick = {
                            vm.selectTithiFilter(
                                if (uiState.selectedTithiFilter == SpecialTithiType.EKADASHI) null
                                else SpecialTithiType.EKADASHI
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                    NextTithiSpotlight(
                        label = if (isBn) "পরবর্তী পূর্ণিমা" else "Next Purnima",
                        window = nextPurnima,
                        accent = GoldDark,
                        isBn = isBn,
                        selected = uiState.selectedTithiFilter == SpecialTithiType.PURNIMA,
                        onClick = {
                            vm.selectTithiFilter(
                                if (uiState.selectedTithiFilter == SpecialTithiType.PURNIMA) null
                                else SpecialTithiType.PURNIMA
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                    NextTithiSpotlight(
                        label = if (isBn) "পরবর্তী অমাবস্যা" else "Next Amavasya",
                        window = nextAmavasya,
                        accent = MaroonPrimary,
                        isBn = isBn,
                        selected = uiState.selectedTithiFilter == SpecialTithiType.AMAVASYA,
                        onClick = {
                            vm.selectTithiFilter(
                                if (uiState.selectedTithiFilter == SpecialTithiType.AMAVASYA) null
                                else SpecialTithiType.AMAVASYA
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedTithiFilter == null,
                            onClick = { vm.selectTithiFilter(null) },
                            label = { Text(if (isBn) "সবগুলো" else "All") },
                            modifier = Modifier.testTag("tithi_filter_all")
                        )
                    }
                    items(SpecialTithiType.entries) { type ->
                        FilterChip(
                            selected = uiState.selectedTithiFilter == type,
                            onClick = { vm.selectTithiFilter(type) },
                            label = { Text(if (isBn) type.labelBn else type.labelEn) },
                            modifier = Modifier.testTag("tithi_filter_${type.name.lowercase()}")
                        )
                    }
                }
            }

            item {
                GoldenSectionTitle(
                    title = if (isBn) "আগামী ১ বছরের পূর্ণাঙ্গ সময়সূচী" else "Next 12 Months Exact Schedule",
                    subtitle = if (isBn) "সূর্য-চন্দ্রের কৌণিক অবস্থান অনুযায়ী হিসাবকৃত" else "Computed from exact Moon-Sun elongation crossings"
                )
            }

            if (filtered.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaroonPrimary)
                    }
                }
            } else {
                items(filtered, key = { it.id }) { win ->
                    TithiTimingCard(
                        window = win,
                        isBn = isBn,
                        vm = vm,
                        onRemind = { vm.addTithiReminder(win) },
                        onShare = { vm.shareTithiTiming(context, win) }
                    )
                }
            }

            item {
                InfoAttributionBanner(
                    text = if (isBn) {
                        "অবস্থান: ${uiState.location.nameBn}, ${uiState.location.regionBn} • সময় অঞ্চল: ${uiState.location.timeZoneId}\n" +
                            "গণনা সূত্র: জ্যোতির্বিজ্ঞানভিত্তিক চন্দ্র-সূর্য কৌণিক ব্যবধান (Lahiri Ayanamsa • Meeus Ephemeris)। ধর্মীয় উপবাস/ব্রত পালনের পূর্বে প্রয়োজনে স্থানীয় পুরোহিত বা প্রচলিত পঞ্জিকার সঙ্গে মিলিয়ে নিন।"
                    } else {
                        "Location: ${uiState.location.nameEn}, ${uiState.location.regionEn} • Timezone: ${uiState.location.timeZoneId}\n" +
                            "Source: Exact astronomical Moon-Sun elongation crossing times. Verify fasting rules (Vrata / Parana) with your regional Panjika if needed."
                    }
                )
            }
        }
    }
}

@Composable
private fun NextTithiSpotlight(
    label: String,
    window: TithiTimingWindow?,
    accent: Color,
    isBn: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent else CreamCard,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) RoyalGold else accent.copy(alpha = 0.45f)),
        shadowElevation = if (selected) 4.dp else 1.dp,
        modifier = modifier
            .heightIn(min = 82.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (selected) GoldBright else accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = window?.let { if (isBn) it.startBengaliDateBn else it.startBengaliDateEn } ?: "—",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) CreamCard else InkMaroon,
                maxLines = 1
            )
            Text(
                text = window?.let { if (isBn) it.startTimeBn else it.startTimeEn } ?: "...",
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) GoldSoft else InkMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TithiTimingCard(
    window: TithiTimingWindow,
    isBn: Boolean,
    vm: KalchakraViewModel,
    onRemind: () -> Unit,
    onShare: () -> Unit
) {
    val accent = when (window.type) {
        SpecialTithiType.EKADASHI -> AuspiciousGreen
        SpecialTithiType.PURNIMA -> GoldDark
        SpecialTithiType.AMAVASYA -> MaroonPrimary
    }
    val typeEmoji = when (window.type) {
        SpecialTithiType.EKADASHI -> "🪔"
        SpecialTithiType.PURNIMA -> "🌕"
        SpecialTithiType.AMAVASYA -> "🌑"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CreamCard,
        border = BorderStroke(
            width = if (window.isOngoingNow) 2.dp else 1.dp,
            color = if (window.isOngoingNow) RoyalGold else CreamBorder
        ),
        shadowElevation = if (window.isOngoingNow) 5.dp else 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(CreamSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(typeEmoji)
                    }
                    Column {
                        Text(
                            text = if (isBn) window.titleBn else window.titleEn,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isBn) "স্থিতিকাল: ${window.durationBn}" else "Duration: ${window.durationEn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                    }
                }
                if (window.isOngoingNow) {
                    Surface(shape = RoundedCornerShape(50), color = SindoorRed) {
                        Text(
                            text = if (isBn) "চলমান" else "LIVE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CreamCard,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Two-column Start (লাগছে) & End (ছাড়ছে) Time Blocks
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimeWindowBox(
                    heading = if (isBn) "শুরু (লাগছে)" else "STARTS AT",
                    bengaliDate = if (isBn) window.startBengaliDateBn else window.startBengaliDateEn,
                    gregDate = vm.formatDayMonthGreg(window.startYear, window.startMonth, window.startDay),
                    weekday = if (isBn) window.startWeekdayBn else window.startWeekdayEn,
                    exactTime = if (isBn) window.startTimeBn else window.startTimeEn,
                    tint = AuspiciousGreen,
                    modifier = Modifier.weight(1f)
                )
                TimeWindowBox(
                    heading = if (isBn) "শেষ (ছাড়ছে)" else "ENDS AT",
                    bengaliDate = if (isBn) window.endBengaliDateBn else window.endBengaliDateEn,
                    gregDate = vm.formatDayMonthGreg(window.endYear, window.endMonth, window.endDay),
                    weekday = if (isBn) window.endWeekdayBn else window.endWeekdayEn,
                    exactTime = if (isBn) window.endTimeBn else window.endTimeEn,
                    tint = SindoorRed,
                    modifier = Modifier.weight(1f)
                )
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onRemind,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isBn) "রিমাইন্ডার" else "Remind", color = accent, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onShare,
                    border = BorderStroke(1.dp, RoyalGold),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = MaroonPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isBn) "শেয়ার" else "Share", color = MaroonPrimary, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun TimeWindowBox(
    heading: String,
    bengaliDate: String,
    gregDate: String,
    weekday: String,
    exactTime: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CreamSurface,
        border = BorderStroke(1.dp, CreamBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = heading,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = tint
            )
            Text(
                text = exactTime,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = InkMaroon
            )
            Text(
                text = "$bengaliDate • $weekday",
                style = MaterialTheme.typography.labelSmall,
                color = MaroonPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = gregDate,
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
