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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.kalchakra.astro.PanjikaEngine
import com.example.kalchakra.data.KalchakraCatalog
import com.example.kalchakra.model.MainTab
import com.example.kalchakra.ui.components.GoldenSectionTitle
import com.example.kalchakra.ui.components.InfoAttributionBanner
import com.example.kalchakra.ui.components.QuickActionTile
import com.example.kalchakra.viewmodel.KalchakraUiState
import com.example.kalchakra.viewmodel.KalchakraViewModel
import com.example.kalchakra.viewmodel.MoreSubScreen
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    uiState: KalchakraUiState,
    viewModel: KalchakraViewModel
) {
    val context = LocalContext.current
    val isBn = uiState.isBn
    val p = uiState.todayPanjika
    val b = p.bengaliDate
    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_kalchakra_hero) else null
    val previewFest = if (LocalInspectionMode.current) painterResource(R.drawable.img_festival_banner) else null

    val bnDayStr = if (isBn) PanjikaEngine.toBengaliDigits(b.day) else b.day.toString()
    val bnYearStr = if (isBn) PanjikaEngine.toBengaliDigits(b.year) else b.year.toString()
    val gregLabel = viewModel.formatDayMonthGreg(p.gregYear, p.gregMonth, p.gregDay)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. LARGE DECORATIVE TODAY'S DATE HERO CARD
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, RoyalGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_today_card")
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(238.dp)) {
                    AsyncImage(
                        model = R.drawable.img_kalchakra_hero,
                        contentDescription = "Traditional Bengali sunrise hero art",
                        placeholder = previewHero,
                        error = previewHero,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MaroonDeep.copy(alpha = 0.68f),
                                        MaroonPrimary.copy(alpha = 0.50f),
                                        MaroonDeep.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top Live Clock & Season pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaroonDeep.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = if (isBn) "${b.seasonBn} ঋতু" else "${b.seasonEn} Season",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldSoft,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaroonDeep.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = GoldBright, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = uiState.currentClockText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldBright
                                    )
                                }
                            }
                        }

                        // Central Big Bengali Date
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isBn) "${b.monthNameBn} $bnYearStr বঙ্গাব্দ" else "${b.monthNameEn} $bnYearStr Bangabda",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldBright
                            )
                            Text(
                                text = bnDayStr,
                                fontFamily = NotoSerifBengali,
                                fontWeight = FontWeight.Bold,
                                fontSize = 64.sp,
                                lineHeight = 68.sp,
                                color = CreamCard
                            )
                            Text(
                                text = if (isBn) "${b.weekdayBn}  •  $gregLabel" else "${b.weekdayEn}  •  $gregLabel",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldSoft
                            )
                        }

                        // Bottom Tithi + Nakshatra Quick Strip
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaroonDeep.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Text(
                                    text = if (isBn) "তিথি: ${p.tithiNameBn}" else "Tithi: ${p.tithiNameEn}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldBright,
                                    maxLines = 1
                                )
                                Text("•", color = RoyalGold)
                                Text(
                                    text = if (isBn) "নক্ষত্র: ${p.nakshatraNameBn}" else "Nakshatra: ${p.nakshatraNameEn}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldSoft,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. SUNRISE / SUNSET / MOONRISE / MOONSET STRIP
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SunMoonMiniCard(
                    icon = Icons.Default.WbSunny,
                    label = if (isBn) "সূর্যোদয়" else "Sunrise",
                    value = p.sunriseTime,
                    tint = Color(0xFFD97706),
                    modifier = Modifier.weight(1f)
                )
                SunMoonMiniCard(
                    icon = Icons.Default.WbTwilight,
                    label = if (isBn) "সূর্যাস্ত" else "Sunset",
                    value = p.sunsetTime,
                    tint = SindoorRed,
                    modifier = Modifier.weight(1f)
                )
                SunMoonMiniCard(
                    icon = Icons.Default.NightsStay,
                    label = if (isBn) "চন্দ্রোদয়" else "Moonrise",
                    value = p.moonriseTime,
                    tint = NightTeal,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. QUICK NAVIGATION BUTTONS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Default.Celebration,
                    label = if (isBn) "উৎসব" else "Festivals",
                    tint = SindoorRed,
                    onClick = { viewModel.openMoreSub(MoreSubScreen.FESTIVALS) },
                    modifier = Modifier.weight(1f),
                    tag = "quick_festivals"
                )
                QuickActionTile(
                    icon = Icons.Default.Favorite,
                    label = if (isBn) "শুভক্ষণ" else "Muhurat",
                    tint = MaroonPrimary,
                    onClick = { viewModel.openMoreSub(MoreSubScreen.MUHURAT) },
                    modifier = Modifier.weight(1f),
                    tag = "quick_muhurat"
                )
                QuickActionTile(
                    icon = Icons.Default.Cake,
                    label = if (isBn) "স্মরণিকা" else "Reminders",
                    tint = AuspiciousGreen,
                    onClick = { viewModel.openMoreSub(MoreSubScreen.EVENTS) },
                    modifier = Modifier.weight(1f),
                    tag = "quick_events"
                )
                QuickActionTile(
                    icon = Icons.Default.Share,
                    label = if (isBn) "শেয়ার" else "Share",
                    tint = GoldDark,
                    onClick = { viewModel.shareTodayCard(context) },
                    modifier = Modifier.weight(1f),
                    tag = "quick_share"
                )
            }
        }

        // 3B. EKADASHI, PURNIMA & AMAVASYA EXACT TIMINGS SHORTCUT CARD
        item {
            val nextWin = uiState.specialTithiWindows.firstOrNull()
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaroonPrimary,
                border = BorderStroke(1.5.dp, RoyalGold),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.openMoreSub(MoreSubScreen.TITHI_TIMINGS) }
                    .testTag("home_tithi_timings_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaroonDeep),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NightsStay,
                            contentDescription = if (isBn) "তিথি সময়সূচী" else "Tithi timings",
                            tint = GoldBright,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isBn) "একাদশী, পূর্ণিমা ও অমাবস্যা সময়সূচী" else "Ekadashi, Purnima & Amavasya",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subText = if (nextWin != null) {
                            if (isBn) {
                                val prefix = if (nextWin.isOngoingNow) "চলমান: " else "পরবর্তী: "
                                "$prefix${nextWin.titleBn} • শুরু ${nextWin.startBengaliDateBn}, ${nextWin.startTimeBn}"
                            } else {
                                val prefix = if (nextWin.isOngoingNow) "Now: " else "Next: "
                                "$prefix${nextWin.titleEn} • Starts ${nextWin.startBengaliDateEn}, ${nextWin.startTimeEn}"
                            }
                        } else {
                            if (isBn) "কখন লাগছে ও কখন ছাড়ছে — সঠিক সময় দেখুন"
                            else "View exact start & end dates and times"
                        }
                        Text(
                            text = subText,
                            style = MaterialTheme.typography.bodySmall,
                            color = CreamCard,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = GoldBright
                    )
                }
            }
        }

        // 4. DAILY PANCHANG SUMMARY CARD
        item {
            GoldenSectionTitle(
                title = if (isBn) "আজকের পঞ্জিকা সারাংশ" else "Daily Panchang Summary",
                trailing = {
                    TextButton(
                        onClick = { viewModel.selectTab(MainTab.PANJIKA) },
                        modifier = Modifier.testTag("home_view_full_panjika")
                    ) {
                        Text(if (isBn) "সম্পূর্ণ দেখুন" else "View All", color = MaroonPrimary)
                    }
                }
            )
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CreamCard,
                border = BorderStroke(1.dp, CreamBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PanjikaSummaryRow(
                        if (isBn) "পক্ষ" else "Paksha",
                        if (isBn) p.pakshaBn else p.pakshaEn
                    )
                    PanjikaSummaryRow(
                        if (isBn) "তিথি" else "Tithi",
                        if (isBn) "${p.tithiNameBn} (${p.tithiEndTime} পর্যন্ত)" else "${p.tithiNameEn} (till ${p.tithiEndTime})"
                    )
                    PanjikaSummaryRow(
                        if (isBn) "নক্ষত্র" else "Nakshatra",
                        if (isBn) "${p.nakshatraNameBn} (${p.nakshatraEndTime} পর্যন্ত)" else "${p.nakshatraNameEn} (till ${p.nakshatraEndTime})"
                    )
                    PanjikaSummaryRow(
                        if (isBn) "যোগ ও করণ" else "Yoga & Karana",
                        if (isBn) "${p.yogaNameBn} • ${p.karanaNameBn}" else "${p.yogaNameEn} • ${p.karanaNameEn}"
                    )
                    PanjikaSummaryRow(
                        if (isBn) "চন্দ্ররাশি" else "Moon Sign",
                        if (isBn) p.moonRashiBn else p.moonRashiEn
                    )
                }
            }
        }

        // 5. LOCAL ADMIN ANNOUNCEMENTS (IF ANY)
        if (uiState.announcements.isNotEmpty()) {
            item {
                GoldenSectionTitle(title = if (isBn) "বিশেষ ঘোষণা" else "Announcements")
            }
            items(uiState.announcements.take(2)) { note ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldSoft.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, RoyalGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(note.title, style = MaterialTheme.typography.titleMedium, color = MaroonPrimary)
                        Text(note.body, style = MaterialTheme.typography.bodyMedium, color = InkBody)
                    }
                }
            }
        }

        // 6. UPCOMING FESTIVALS
        item {
            GoldenSectionTitle(
                title = if (isBn) "আসন্ন উৎসব ও পার্বণ" else "Upcoming Festivals",
                trailing = {
                    TextButton(onClick = { viewModel.openMoreSub(MoreSubScreen.FESTIVALS) }) {
                        Text(if (isBn) "সব উৎসব" else "See All", color = MaroonPrimary)
                    }
                }
            )
            Card(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CreamBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                    AsyncImage(
                        model = R.drawable.img_festival_banner,
                        contentDescription = "Festive diya and shiuli flowers",
                        placeholder = previewFest,
                        error = previewFest,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(MaroonDeep.copy(alpha = 0.9f), Color.Transparent)))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = if (isBn) "বাংলার বারো মাসে তেরো পার্বণ" else "Year-Round Bengali Heritage",
                            style = MaterialTheme.typography.titleLarge,
                            color = GoldBright
                        )
                        Text(
                            text = if (isBn) "জ্যোতির্বিজ্ঞান ভিত্তিক তিথি অনুসারে" else "Astronomically derived dates",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CreamCard
                        )
                    }
                }
            }
        }

        items(uiState.upcomingFestivals.take(4)) { fest ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CreamCard,
                border = BorderStroke(1.dp, CreamBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.openMoreSub(MoreSubScreen.FESTIVALS) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaroonPrimary,
                        modifier = Modifier.size(50.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (isBn) PanjikaEngine.toBengaliDigits(fest.gregDay) else fest.gregDay.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldBright
                            )
                            Text(
                                text = (if (isBn) KalchakraCatalog.GREG_MONTHS_BN[fest.gregMonth - 1] else KalchakraCatalog.GREG_MONTHS_EN[fest.gregMonth - 1]).take(3),
                                style = MaterialTheme.typography.labelSmall,
                                color = CreamCard
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBn) fest.titleBn else fest.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkMaroon,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isBn) fest.bengaliDateLabelBn else fest.bengaliDateLabelEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaroonRich
                        )
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = RoyalGold)
                }
            }
        }

        // 7. DAILY BENGALI INSPIRATIONAL QUOTE
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaroonPrimary,
                border = BorderStroke(1.5.dp, RoyalGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.FormatQuote, contentDescription = null, tint = GoldBright, modifier = Modifier.size(28.dp))
                    Text(
                        text = if (isBn) "“${uiState.dailyQuote.textBn}”" else "“${uiState.dailyQuote.textEn}”",
                        style = MaterialTheme.typography.titleLarge,
                        color = CreamCard,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "— ${if (isBn) uiState.dailyQuote.authorBn else uiState.dailyQuote.authorEn}",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldBright
                    )
                }
            }
        }

        // 8. CALCULATION SOURCE & LOCATION ATTRIBUTION
        item {
            InfoAttributionBanner(
                text = if (isBn) {
                    "অবস্থান: ${uiState.location.nameBn}, ${uiState.location.regionBn} • হিসাব পদ্ধতি: ${p.calculationSource}"
                } else {
                    "Location: ${p.locationLabel} • Source: ${p.calculationSource}"
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun SunMoonMiniCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, CreamBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = InkMuted, maxLines = 1)
            Text(value, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = InkMaroon, maxLines = 1)
        }
    }
}

@Composable
private fun PanjikaSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            color = InkMaroon,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
    HorizontalDivider(color = CreamBorder.copy(alpha = 0.65f))
}
