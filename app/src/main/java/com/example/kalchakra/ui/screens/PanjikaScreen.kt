package com.example.kalchakra.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kalchakra.astro.PanjikaEngine
import com.example.kalchakra.ui.components.GoldenSectionTitle
import com.example.kalchakra.ui.components.InfoAttributionBanner
import com.example.kalchakra.viewmodel.KalchakraUiState
import com.example.kalchakra.viewmodel.KalchakraViewModel
import com.example.kalchakra.viewmodel.MoreSubScreen
import com.example.ui.theme.*

@Composable
fun PanjikaScreen(
    uiState: KalchakraUiState,
    viewModel: KalchakraViewModel
) {
    val isBn = uiState.isBn
    val p = uiState.selectedPanjika
    val b = p.bengaliDate

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Plaque
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaroonPrimary,
                border = BorderStroke(1.5.dp, RoyalGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isBn) "পূর্ণাঙ্গ দৈনিক পঞ্জিকা" else "Complete Daily Panjika",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldBright
                    )
                    Text(
                        text = if (isBn) "${PanjikaEngine.toBengaliDigits(b.day)} ${b.monthNameBn} ${PanjikaEngine.toBengaliDigits(b.year)} বঙ্গাব্দ"
                        else "${b.day} ${b.monthNameEn} ${b.year} Bangabda",
                        style = MaterialTheme.typography.displaySmall,
                        color = CreamCard
                    )
                    Text(
                        text = "${if (isBn) b.weekdayBn else b.weekdayEn} • ${viewModel.formatDayMonthGreg(p.gregYear, p.gregMonth, p.gregDay)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldSoft
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isBn) p.observanceNoteBn else p.observanceNoteEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = GoldBright
                    )
                }
            }
        }

        // Prominent CTA to view exact start/end times for Ekadashi, Purnima & Amavasya
        item {
            Button(
                onClick = { viewModel.openMoreSub(MoreSubScreen.TITHI_TIMINGS) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaroonDeep,
                    contentColor = GoldBright
                ),
                border = BorderStroke(1.5.dp, RoyalGold),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("panjika_tithi_timings_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBn) "একাদশী, পূর্ণিমা ও অমাবস্যা লাগা-ছাড়ার সময় দেখুন →"
                    else "View Exact Tithi Start & End Times →",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldBright
                )
            }
        }

        // Core Panchang 5 Limbs
        item {
            GoldenSectionTitle(title = if (isBn) "পঞ্চাঙ্গ বিবরণ" else "Five Limbs of Panchang")
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CreamCard,
                border = BorderStroke(1.dp, CreamBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailRow(if (isBn) "পক্ষ" else "Paksha", if (isBn) p.pakshaBn else p.pakshaEn)
                    DetailRow(if (isBn) "তিথি" else "Tithi", if (isBn) "${p.tithiNameBn} (শেষ: ${p.tithiEndTime})" else "${p.tithiNameEn} (ends ${p.tithiEndTime})")
                    DetailRow(if (isBn) "নক্ষত্র" else "Nakshatra", if (isBn) "${p.nakshatraNameBn} (শেষ: ${p.nakshatraEndTime})" else "${p.nakshatraNameEn} (ends ${p.nakshatraEndTime})")
                    DetailRow(if (isBn) "যোগ" else "Yoga", if (isBn) p.yogaNameBn else p.yogaNameEn)
                    DetailRow(if (isBn) "করণ" else "Karana", if (isBn) p.karanaNameBn else p.karanaNameEn)
                    DetailRow(if (isBn) "চন্দ্ররাশি" else "Moon Sign (Rashi)", if (isBn) p.moonRashiBn else p.moonRashiEn)
                }
            }
        }

        // Astronomical Timings Grid
        item {
            GoldenSectionTitle(title = if (isBn) "সূর্য ও চন্দ্রের সময়" else "Sun & Moon Timings")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TimingCard(Icons.Default.WbSunny, if (isBn) "সূর্যোদয়" else "Sunrise", p.sunriseTime, Color(0xFFD97706), Modifier.weight(1f))
                    TimingCard(Icons.Default.WbTwilight, if (isBn) "সূর্যাস্ত" else "Sunset", p.sunsetTime, SindoorRed, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TimingCard(Icons.Default.Brightness3, if (isBn) "চন্দ্রোদয়" else "Moonrise", p.moonriseTime, NightTeal, Modifier.weight(1f))
                    TimingCard(Icons.Default.BedtimeOff, if (isBn) "চন্দ্রাস্ত" else "Moonset", p.moonsetTime, MaroonSoft, Modifier.weight(1f))
                }
            }
        }

        // Special Dates in Displayed Month (Amavasya, Purnima, Ekadashi, Sankranti)
        item {
            GoldenSectionTitle(
                title = if (isBn) "এই মাসের একাদশী, পূর্ণিমা, অমাবস্যা ও সংক্রান্তি" else "Ekadashi, Purnima, Amavasya & Sankranti"
            )
        }
        items(uiState.monthSpecialDays) { d ->
            val tags = buildList {
                if (d.isEkadashi) add(if (isBn) "${d.pakshaBn} একাদশী" else "${d.pakshaEn} Ekadashi")
                if (d.isPurnima) add(if (isBn) "পূর্ণিমা" else "Purnima")
                if (d.isAmavasya) add(if (isBn) "অমাবস্যা" else "Amavasya")
                if (d.isSankranti) add(if (isBn) "${d.bengaliDate.monthNameBn} সংক্রান্তি" else "${d.bengaliDate.monthNameEn} Sankranti")
            }
            val badgeColor = when {
                d.isPurnima -> GoldDark
                d.isAmavasya -> MaroonDeep
                d.isSankranti -> NightTeal
                else -> AuspiciousGreen
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CreamCard,
                border = BorderStroke(1.dp, CreamBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tags.joinToString(" • "), style = MaterialTheme.typography.titleMedium, color = badgeColor)
                        Text(
                            text = "${viewModel.formatDayMonthGreg(d.gregYear, d.gregMonth, d.gregDay)} • ${if (isBn) d.bengaliDate.weekdayBn else d.bengaliDate.weekdayEn}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = CreamSurface) {
                        Text(
                            text = if (isBn) "${PanjikaEngine.toBengaliDigits(d.bengaliDate.day)} ${d.bengaliDate.monthNameBn}"
                            else "${d.bengaliDate.day} ${d.bengaliDate.monthNameEn}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaroonPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Source & Accuracy Disclaimer
        item {
            InfoAttributionBanner(
                text = if (isBn) {
                    "অবস্থান: ${uiState.location.nameBn}, ${uiState.location.regionBn}\nগণনা সূত্র: ${p.calculationSource}\nবিশেষ ধর্মীয় ক্রিয়াকর্মের পূর্বে স্থানীয় পুরোহিত বা প্রচলিত পঞ্জিকার (বিশুদ্ধ সিদ্ধান্ত / গুপ্তপ্রেস) সঙ্গে মিলিয়ে নিন।"
                } else {
                    "Location: ${p.locationLabel}\nSource: ${p.calculationSource}\nNote: Astronomical calculations on-device (no invented timings). For formal rituals, verify with your local priest or regional Panjika."
                }
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
        Text(value, style = MaterialTheme.typography.titleMedium, color = InkMaroon)
    }
    HorizontalDivider(color = CreamBorder.copy(alpha = 0.6f))
}

@Composable
private fun TimingCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, CreamBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = InkMaroon)
            }
        }
    }
}
