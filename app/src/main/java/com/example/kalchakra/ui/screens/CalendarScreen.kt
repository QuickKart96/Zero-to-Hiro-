package com.example.kalchakra.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
import com.example.kalchakra.viewmodel.MoreSubScreen
import com.example.ui.theme.*

// Harmonized semantic cell tints for the wall-calendar Panjika grid
private val CellEkadashiTint = Color(0xFFEDF7EE)
private val CellAmavasyaTint = Color(0xFFE9F2F7)
private val CellPurnimaTint = Color(0xFFFDF3E2)
private val CellHolidayTint = Color(0xFFFCEEEE)
private val CellBlankTint = Color(0xFFF8F1E4)
private val FullMoonGold = Color(0xFFF4C430)
private val FullMoonShine = Color(0xFFFFEA8A)
private val NewMoonSlate = Color(0xFF474152)
private val NewMoonRim = Color(0xFF7B738A)
private val EventViolet = Color(0xFF9C27B0)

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
    val bnSpanText = bnMonthIndices.joinToString(" - ") { idx ->
        if (isBn) PanjikaEngine.BENGALI_MONTHS_BN[idx] else PanjikaEngine.BENGALI_MONTHS_EN[idx]
    }

    val monthFestivals = uiState.yearFestivals
        .filter { it.gregYear == uiState.displayedGregYear && it.gregMonth == uiState.displayedGregMonth && it.category != FestivalCategory.EKADASHI_VRATA }

    val weekdaysShort = if (isBn) listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহস্প", "শুক্র", "শনি")
    else listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. FULL-BLEED ROYAL PANJIKA HEADER (Today, Share, Large Circular Month Navigators)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(MaroonDeep, MaroonPrimary)
                            )
                        )
                        .padding(bottom = 10.dp)
                ) {
                    // Compact utility row: Today pill, Tithi Timings shortcut, Share
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = GoldSoft,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isBn) uiState.location.nameBn else uiState.location.nameEn,
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldSoft
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = { viewModel.jumpToToday() },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("calendar_today_button")
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaroonRich,
                                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.7f))
                                ) {
                                    Text(
                                        text = if (isBn) "আজ" else "Today",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = GoldBright,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { viewModel.openMoreSub(MoreSubScreen.TITHI_TIMINGS) },
                                modifier = Modifier.testTag("calendar_tithi_timings_icon")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = if (isBn) "তিথি সময়সূচী" else "Tithi timings",
                                    tint = GoldBright
                                )
                            }
                            IconButton(
                                onClick = { viewModel.shareTodayCard(context) },
                                modifier = Modifier.testTag("calendar_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = if (isBn) "শেয়ার" else "Share",
                                    tint = CreamCard
                                )
                            }
                        }
                    }

                    // Large circular Prev / Next arrows + Month & dual Bengali month span
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { viewModel.changeMonth(-1) },
                            modifier = Modifier.testTag("calendar_prev_month")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(CreamCard)
                                    .border(1.5.dp, RoyalGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous month",
                                    tint = MaroonDeep,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.jumpToToday() }
                                .padding(horizontal = 8.dp)
                        ) {
                            Text(
                                text = "$gregMonthName $yearStr",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp
                                ),
                                color = CreamCard,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = bnSpanText,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = GoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = { viewModel.changeMonth(1) },
                            modifier = Modifier.testTag("calendar_next_month")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(CreamCard)
                                    .border(1.5.dp, RoyalGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next month",
                                    tint = MaroonDeep,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 7-Column Rounded Weekday Pill Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        weekdaysShort.forEachIndexed { idx, label ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (idx == 0) SindoorRed else MaroonSoft,
                                border = if (idx == 0) BorderStroke(1.dp, GoldBright.copy(alpha = 0.65f)) else null,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CreamCard,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. FULL-WIDTH RICH PANJIKA WALL-CALENDAR GRID
            item {
                val rows = uiState.calendarCells.chunked(7)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 3.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            week.forEachIndexed { cIdx, cell ->
                                val isSelected = uiState.selectedCalendarDay?.let {
                                    it.gregYear == cell.gregYear &&
                                        it.gregMonth == cell.gregMonth &&
                                        it.gregDay == cell.gregDay
                                } == true
                                CalendarCellView(
                                    cell = cell,
                                    isSunday = cIdx == 0,
                                    isSelected = isSelected,
                                    isBn = isBn,
                                    onClick = { if (cell.inDisplayedMonth) viewModel.selectDateCell(cell) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 3. LEGEND ROW
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CreamSurface,
                    border = BorderStroke(1.dp, CreamBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(SindoorRed, if (isBn) "উৎসব" else "Festival")
                        LegendDot(AuspiciousGreen, if (isBn) "একাদশী" else "Ekadashi")
                        LegendMoon(isFull = true, label = if (isBn) "পূর্ণিমা" else "Purnima")
                        LegendMoon(isFull = false, label = if (isBn) "অমাবস্যা" else "Amavasya")
                        LegendDot(EventViolet, if (isBn) "ইভেন্ট" else "Event")
                    }
                }
            }

            // 4. QUICK BUTTON TO EXACT EKADASHI / PURNIMA / AMAVASYA START-END TIMINGS
            item {
                OutlinedButton(
                    onClick = { viewModel.openMoreSub(MoreSubScreen.TITHI_TIMINGS) },
                    border = BorderStroke(1.2.dp, RoyalGold),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CreamCard,
                        contentColor = MaroonPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .heightIn(min = 48.dp)
                        .testTag("calendar_tithi_timings_cta")
                ) {
                    Icon(Icons.Default.NightsStay, contentDescription = null, tint = GoldDark, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBn) "একাদশী, পূর্ণিমা ও অমাবস্যা লাগা-ছাড়ার সময় দেখুন →"
                        else "Exact Ekadashi, Purnima & Amavasya Times →",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 5. FESTIVALS LIST IN THIS MONTH
            item {
                Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                    GoldenSectionTitle(
                        title = if (isBn) "এই মাসের উৎসব ও ছুটি" else "Festivals This Month",
                        trailing = {
                            TextButton(
                                onClick = { viewModel.openAddEventDialog() },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaroonPrimary)
                                Text(if (isBn) "ইভেন্ট" else "Add Event", color = MaroonPrimary)
                            }
                        }
                    )
                }
            }

            if (monthFestivals.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CreamSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = if (isBn) "এই মাসে কোনো প্রধান উৎসব নেই। তারিখ স্পর্শ করে বিস্তারিত দেখুন।"
                            else "No major festivals this month. Tap any date for full Panjika details.",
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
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
                Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                    InfoAttributionBanner(
                        text = if (isBn) "১২টি বাংলা মাস, তিথি ও নক্ষত্র সূর্য সিদ্ধান্তের জ্যোতির্বিজ্ঞানভিত্তিক সংক্রান্তি অনুসারে গণনা করা হয়েছে। অবস্থান: ${uiState.location.nameBn}।"
                        else "All 12 Bengali months, Tithis & Nakshatras follow astronomical sidereal calculations for ${uiState.location.nameEn}."
                    )
                }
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
                            text = if (isBn) "তিথি: ${p.tithiNameBn} (${p.pakshaBn}, শেষ: ${p.tithiEndTime})"
                            else "Tithi: ${p.tithiNameEn} (${p.pakshaEn}, till ${p.tithiEndTime})",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkMaroon
                        )
                        Text(
                            text = if (isBn) "নক্ষত্র: ${p.nakshatraNameBn} (${p.nakshatraEndTime}) • যোগ: ${p.yogaNameBn} • করণ: ${p.karanaNameBn}"
                            else "Nakshatra: ${p.nakshatraNameEn} (${p.nakshatraEndTime}) • Yoga: ${p.yogaNameEn} • Karana: ${p.karanaNameEn}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkBody
                        )
                        Text(
                            text = if (isBn) "সূর্যোদয়: ${p.sunriseTime}  •  সূর্যাস্ত: ${p.sunsetTime}"
                            else "Sunrise: ${p.sunriseTime}  •  Sunset: ${p.sunsetTime}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )

                        if (cell.isEkadashi || cell.isPurnima || cell.isAmavasya) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.dismissSelectedDate()
                                    viewModel.openMoreSub(MoreSubScreen.TITHI_TIMINGS)
                                },
                                border = BorderStroke(1.dp, RoyalGold),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = MaroonPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBn) "লাগা-ছাড়ার সঠিক সময়সূচী দেখুন" else "View Exact Start & End Timings",
                                    color = MaroonPrimary
                                )
                            }
                        }

                        if (cell.festivalTitles.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GoldSoft.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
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
    isSelected: Boolean,
    isBn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Clean empty slot for leading/trailing days (matches traditional Panjika wall-calendar clarity)
    if (!cell.inDisplayedMonth) {
        Surface(
            shape = RoundedCornerShape(7.dp),
            color = CellBlankTint.copy(alpha = 0.55f),
            border = BorderStroke(0.5.dp, CreamBorder.copy(alpha = 0.55f)),
            modifier = modifier.height(108.dp)
        ) {}
        return
    }

    val bg = when {
        cell.isToday -> MaroonDeep
        cell.isAmavasya -> CellAmavasyaTint
        cell.isPurnima -> CellPurnimaTint
        cell.isEkadashi -> CellEkadashiTint
        cell.isMajorHoliday || cell.festivalTitles.isNotEmpty() -> CellHolidayTint
        else -> CreamCard
    }

    val borderStroke = when {
        cell.isToday -> BorderStroke(1.5.dp, RoyalGold)
        isSelected -> BorderStroke(2.dp, RoyalGold)
        else -> BorderStroke(0.6.dp, CreamBorder.copy(alpha = 0.9f))
    }

    val gregTextColor = when {
        cell.isToday -> CreamCard
        isSunday || cell.isMajorHoliday -> SindoorRed
        else -> InkMaroon
    }

    val bnBadgeBg = if (cell.isToday) RoyalGold.copy(alpha = 0.2f) else CreamSurface
    val bnBadgeBorder = if (cell.isToday) GoldBright.copy(alpha = 0.7f) else CreamBorder
    val bnBadgeText = if (cell.isToday) GoldBright else NightTeal

    val metaTextColor = if (cell.isToday) GoldSoft else InkBody
    val nakshatraColor = if (cell.isToday) GoldBright else SindoorRed.copy(alpha = 0.85f)

    // Determine single concise event/observance label
    val observanceLabel = when {
        cell.festivalTitles.isNotEmpty() -> cell.festivalTitles.first()
        cell.isEkadashi -> if (isBn) "একাদশী ব্রত" else "Ekadashi"
        cell.isPurnima -> if (isBn) "পূর্ণিমা" else "Purnima"
        cell.isAmavasya -> if (isBn) "অমাবস্যা" else "Amavasya"
        cell.isSankranti -> if (isBn) "${PanjikaEngine.BENGALI_MONTHS_BN[cell.bengaliMonthIdx]} সংক্রান্তি" else "Sankranti"
        else -> ""
    }
    val observanceColor = when {
        cell.isToday -> GoldBright
        cell.festivalTitles.isNotEmpty() -> SindoorRed
        cell.isEkadashi -> AuspiciousGreen
        cell.isSankranti -> NightTeal
        else -> MaroonPrimary
    }

    val bnDayText = if (isBn) PanjikaEngine.toBengaliDigits(cell.bengaliDay) else cell.bengaliDay.toString()
    val nakShort = shortNakshatra(if (isBn) cell.nakshatraNameBn else cell.nakshatraNameEn, isBn)
    val tithiName = if (isBn) cell.tithiNameBn else cell.tithiNameEn.take(7)
    val compactTime = compactTithiTime(cell.tithiEndTime, isBn)

    Surface(
        shape = RoundedCornerShape(7.dp),
        color = bg,
        border = borderStroke,
        modifier = modifier
            .height(108.dp)
            .clip(RoundedCornerShape(7.dp))
            .clickable { onClick() }
            .testTag("calendar_cell_${cell.gregMonth}_${cell.gregDay}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.5.dp, vertical = 3.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Block: Bengali date badge + Nakshatra, Tithi + end time, Festival/Vrata label
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tiny Bengali date pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(bnBadgeBg)
                            .border(0.6.dp, bnBadgeBorder, RoundedCornerShape(3.dp))
                            .padding(horizontal = 2.5.dp, vertical = 0.5.dp)
                    ) {
                        Text(
                            text = bnDayText,
                            fontSize = 7.5.sp,
                            lineHeight = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = bnBadgeText,
                            maxLines = 1
                        )
                    }
                    // Tiny Nakshatra with star symbol
                    Text(
                        text = "☆$nakShort",
                        fontSize = 6.2.sp,
                        lineHeight = 8.sp,
                        color = nakshatraColor,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f).padding(start = 1.dp)
                    )
                }

                // Tithi name + end time
                Text(
                    text = "☾$tithiName $compactTime",
                    fontSize = 6.4.sp,
                    lineHeight = 8.sp,
                    color = metaTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Festival / Ekadashi / Sankranti label
                if (observanceLabel.isNotEmpty()) {
                    Text(
                        text = observanceLabel,
                        fontSize = 6.4.sp,
                        lineHeight = 7.8.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = observanceColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Center Hero: Big bold Gregorian Day Number
            Text(
                text = cell.gregDay.toString(),
                fontSize = 19.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.Bold,
                color = gregTextColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
            )

            // Bottom indicator strip: Event dots + Moon phase disc for Purnima / Amavasya
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(11.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (cell.hasPersonalEvent) {
                    Box(
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(EventViolet)
                    )
                }
                if (cell.isSankranti && cell.festivalTitles.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .size(5.5.dp)
                            .clip(CircleShape)
                            .background(NightTeal)
                    )
                }
                if (cell.isEkadashi && cell.festivalTitles.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .size(5.5.dp)
                            .clip(CircleShape)
                            .background(AuspiciousGreen)
                    )
                }
                if (cell.isPurnima) {
                    MoonDisc(isFull = true, modifier = Modifier.size(10.dp))
                } else if (cell.isAmavasya) {
                    MoonDisc(isFull = false, modifier = Modifier.size(10.dp))
                }
            }
        }
    }
}

@Composable
private fun MoonDisc(isFull: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        if (isFull) {
            drawCircle(color = FullMoonGold, radius = r, center = center)
            drawCircle(
                color = FullMoonShine,
                radius = r * 0.55f,
                center = Offset(center.x - r * 0.18f, center.y - r * 0.18f)
            )
        } else {
            drawCircle(color = NewMoonSlate, radius = r, center = center)
            drawCircle(
                color = NewMoonRim.copy(alpha = 0.45f),
                radius = r * 0.48f,
                center = Offset(center.x - r * 0.15f, center.y - r * 0.15f)
            )
        }
    }
}

private fun shortNakshatra(name: String, isBn: Boolean): String {
    if (!isBn) {
        return name
            .replace("Purva ", "P.")
            .replace("Uttara ", "U.")
            .take(6)
    }
    return when (name) {
        "পূর্বফল্গুনী" -> "পূর্বফল্গু"
        "উত্তরফল্গুনী" -> "উত্তরফল্গু"
        "পূর্বাষাঢ়া" -> "পূর্বাষাঢ়া"
        "উত্তরাষাঢ়া" -> "উত্তরাষাঢ়া"
        "পূর্বভাদ্রপদ" -> "পূর্বভাদ্র"
        "উত্তরভাদ্রপদ" -> "উত্তরভাদ্র"
        "পুনর্বসু" -> "পুনর্বসু"
        else -> name
    }
}

private fun compactTithiTime(raw: String, isBn: Boolean): String {
    if (raw.equals("Full Day", ignoreCase = true)) return if (isBn) "পূর্ণ" else "Full"
    return raw
        .replace(" (+1)", "*")
        .replace(" AM", "a")
        .replace(" PM", "p")
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, fontSize = 10.sp, color = InkBody, maxLines = 1)
    }
}

@Composable
private fun LegendMoon(isFull: Boolean, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        MoonDisc(isFull = isFull, modifier = Modifier.size(9.dp))
        Text(label, fontSize = 10.sp, color = InkBody, maxLines = 1)
    }
}
