package com.example.kalchakra.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kalchakra.astro.PanjikaEngine
import com.example.kalchakra.data.KalchakraCatalog
import com.example.kalchakra.model.CalendarDayCell
import com.example.kalchakra.model.FestivalCategory
import com.example.kalchakra.ui.components.GoldenSectionTitle
import com.example.kalchakra.ui.components.InfoAttributionBanner
import com.example.kalchakra.viewmodel.KalchakraUiState
import com.example.kalchakra.viewmodel.KalchakraViewModel
import com.example.ui.theme.*

@Composable
fun CalendarScreen(
    uiState: KalchakraUiState,
    viewModel: KalchakraViewModel
) {
    val isBn = uiState.isBn
    val context = LocalContext.current
    val gregMonthName = if (isBn) {
        KalchakraCatalog.GREG_MONTHS_BN[uiState.displayedGregMonth - 1]
    } else {
        KalchakraCatalog.GREG_MONTHS_EN[uiState.displayedGregMonth - 1]
    }
    val yearStr = if (isBn) PanjikaEngine.toBengaliDigits(uiState.displayedGregYear) else uiState.displayedGregYear.toString()

    // Derive Bengali month span covered by displayed Gregorian month
    val inMonthCells = uiState.calendarCells.filter { it.inDisplayedMonth }
    val bnMonthIndices = inMonthCells.map { it.bengaliMonthIdx }.distinct()
    val bnSpanText = bnMonthIndices.joinToString(" – ") { idx ->
        if (isBn) PanjikaEngine.BENGALI_MONTHS_BN[idx] else PanjikaEngine.BENGALI_MONTHS_EN[idx]
    }

    val monthFestivals = uiState.yearFestivals
        .filter { it.gregYear == uiState.displayedGregYear && it.gregMonth == uiState.displayedGregMonth && it.category != FestivalCategory.EKADASHI_VRATA }

    val weekdaysShort = if (isBn) listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহ", "শুক্র", "শনি")
    else listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    Box(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Month Header with Prev / Today / Next
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaroonPrimary,
                    border = BorderStroke(1.dp, RoyalGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { viewModel.changeMonth(-1) },
                            modifier = Modifier.testTag("calendar_prev_month")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month", tint = GoldBright)
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { viewModel.jumpToToday() }
                        ) {
                            Text("$gregMonthName $yearStr", style = MaterialTheme.typography.headlineMedium, color = CreamCard)
                            Text(bnSpanText, style = MaterialTheme.typography.labelMedium, color = GoldBright)
                        }
                        IconButton(
                            onClick = { viewModel.changeMonth(1) },
                            modifier = Modifier.testTag("calendar_next_month")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month", tint = GoldBright)
                        }
                    }
                }
            }

            // Monthly Calendar Grid
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CreamCard,
                    border = BorderStroke(1.dp, CreamBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        // Weekday row
                        Row(modifier = Modifier.fillMaxWidth()) {
                            weekdaysShort.forEachIndexed { idx, label ->
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (idx == 0) SindoorRed else MaroonPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f).padding(vertical = 6.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = CreamBorder)
                        Spacer(modifier = Modifier.height(6.dp))

                        val rows = uiState.calendarCells.chunked(7)
                        rows.forEachIndexed { rIdx, week ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                week.forEachIndexed { cIdx, cell ->
                                    CalendarCellView(
                                        cell = cell,
                                        isSunday = cIdx == 0,
                                        isBn = isBn,
                                        onClick = { viewModel.selectDateCell(cell) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            if (rIdx < rows.lastIndex) Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }

            // Legend Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    LegendDot(SindoorRed, if (isBn) "উৎসব" else "Festival")
                    LegendDot(AuspiciousGreen, if (isBn) "একাদশী" else "Ekadashi")
                    LegendDot(RoyalGold, if (isBn) "পূর্ণিমা" else "Purnima")
                    LegendDot(MaroonDeep, if (isBn) "অমাবস্যা" else "Amavasya")
                }
            }

            // Festivals in this month
            item {
                GoldenSectionTitle(
                    title = if (isBn) "এই মাসের উৎসব ও ছুটি" else "Festivals This Month",
                    trailing = {
                        TextButton(onClick = { viewModel.openAddEventDialog() }) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaroonPrimary)
                            Text(if (isBn) "ইভেন্ট" else "Add Event", color = MaroonPrimary)
                        }
                    }
                )
            }

            if (monthFestivals.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CreamSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isBn) "এই মাসে কোনো প্রধান উৎসব নেই। তারিখ স্পর্শ করে বিস্তারিত দেখুন।" else "No major festivals this month. Tap any date for full Panjika details.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else {
                items(monthFestivals) { f ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CreamCard,
                        border = BorderStroke(1.dp, CreamBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaroonPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isBn) PanjikaEngine.toBengaliDigits(f.gregDay) else f.gregDay.toString(),
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (isBn) f.titleBn else f.titleEn, style = MaterialTheme.typography.titleMedium, color = InkMaroon)
                                Text(if (isBn) f.bengaliDateLabelBn else f.bengaliDateLabelEn, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                            }
                        }
                    }
                }
            }

            item {
                InfoAttributionBanner(
                    text = if (isBn) "১২টি বাংলা মাসই সূর্য সিদ্ধান্তের জ্যোতির্বিজ্ঞানভিত্তিক সংক্রান্তি অনুসারে গণনা করা হয়েছে।"
                    else "All 12 Bengali months follow astronomical sidereal Sankranti conversion."
                )
            }
        }

        // Date Detail Modal Sheet when user taps any date
        uiState.selectedCalendarDay?.let { cell ->
            val p = uiState.selectedPanjika
            val eventsOnDay = uiState.personalEvents.filter { it.gregMonth == cell.gregMonth && it.gregDay == cell.gregDay }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { viewModel.dismissSelectedDate() },
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                    color = CreamCard,
                    border = BorderStroke(1.5.dp, RoyalGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isBn) {
                                        "${PanjikaEngine.toBengaliDigits(p.bengaliDate.day)} ${p.bengaliDate.monthNameBn} ${PanjikaEngine.toBengaliDigits(p.bengaliDate.year)}"
                                    } else {
                                        "${p.bengaliDate.day} ${p.bengaliDate.monthNameEn} ${p.bengaliDate.year}"
                                    },
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaroonPrimary
                                )
                                Text(
                                    text = "${if (isBn) p.bengaliDate.weekdayBn else p.bengaliDate.weekdayEn} • ${viewModel.formatDayMonthGreg(p.gregYear, p.gregMonth, p.gregDay)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted
                                )
                            }
                            IconButton(onClick = { viewModel.dismissSelectedDate() }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = InkMaroon)
                            }
                        }

                        HorizontalDivider(color = CreamBorder)
                        Text(
                            text = if (isBn) "তিথি: ${p.tithiNameBn} (${p.pakshaBn}, ${p.tithiEndTime})"
                            else "Tithi: ${p.tithiNameEn} (${p.pakshaEn}, till ${p.tithiEndTime})",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkMaroon
                        )
                        Text(
                            text = if (isBn) "নক্ষত্র: ${p.nakshatraNameBn} • যোগ: ${p.yogaNameBn} • করণ: ${p.karanaNameBn}"
                            else "Nakshatra: ${p.nakshatraNameEn} • Yoga: ${p.yogaNameEn} • Karana: ${p.karanaNameEn}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkBody
                        )
                        Text(
                            text = if (isBn) "সূর্যোদয়: ${p.sunriseTime}  •  সূর্যাস্ত: ${p.sunsetTime}"
                            else "Sunrise: ${p.sunriseTime}  •  Sunset: ${p.sunsetTime}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )

                        if (cell.festivalTitles.isNotEmpty()) {
                            Surface(shape = RoundedCornerShape(12.dp), color = GoldSoft.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "🎉 ${cell.festivalTitles.joinToString(", ")}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaroonPrimary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        if (eventsOnDay.isNotEmpty()) {
                            eventsOnDay.forEach { ev ->
                                Text("• ${ev.title}", style = MaterialTheme.typography.bodyMedium, color = AuspiciousGreen)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    viewModel.dismissSelectedDate()
                                    viewModel.openAddEventDialog(Triple(cell.gregYear, cell.gregMonth, cell.gregDay))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaroonPrimary, contentColor = CreamCard),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isBn) "ইভেন্ট যোগ করুন" else "Add Event")
                            }
                            OutlinedButton(
                                onClick = { viewModel.shareTodayCard(context) },
                                border = BorderStroke(1.dp, RoyalGold),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = MaroonPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isBn) "শেয়ার" else "Share", color = MaroonPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarCellView(
    cell: CalendarDayCell,
    isSunday: Boolean,
    isBn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        cell.isToday -> MaroonPrimary
        cell.festivalTitles.isNotEmpty() -> GoldSoft.copy(alpha = 0.45f)
        else -> Color.Transparent
    }
    val textColor = when {
        cell.isToday -> CreamCard
        !cell.inDisplayedMonth -> InkMuted.copy(alpha = 0.4f)
        isSunday || cell.festivalTitles.isNotEmpty() -> SindoorRed
        else -> InkMaroon
    }
    val bnColor = if (cell.isToday) GoldBright else InkMuted.copy(alpha = if (cell.inDisplayedMonth) 0.9f else 0.35f)

    Box(
        modifier = modifier
            .heightIn(min = 50.dp)
            .padding(2.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Text(
                text = if (isBn) PanjikaEngine.toBengaliDigits(cell.gregDay) else cell.gregDay.toString(),
                fontSize = 14.sp,
                fontWeight = if (cell.isToday || cell.festivalTitles.isNotEmpty()) FontWeight.Bold else FontWeight.Medium,
                color = textColor,
                maxLines = 1
            )
            Text(
                text = if (isBn) PanjikaEngine.toBengaliDigits(cell.bengaliDay) else cell.bengaliDay.toString(),
                fontSize = 10.sp,
                color = bnColor,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.height(6.dp)) {
                if (cell.festivalTitles.isNotEmpty()) Box(Modifier.size(4.5.dp).clip(CircleShape).background(SindoorRed))
                if (cell.isEkadashi) Box(Modifier.size(4.5.dp).clip(CircleShape).background(AuspiciousGreen))
                if (cell.isPurnima) Box(Modifier.size(4.5.dp).clip(CircleShape).background(RoyalGold))
                if (cell.isAmavasya) Box(Modifier.size(4.5.dp).clip(CircleShape).background(MaroonDeep))
                if (cell.hasPersonalEvent) Box(Modifier.size(4.5.dp).clip(CircleShape).background(NightTeal))
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = InkBody)
    }
}
