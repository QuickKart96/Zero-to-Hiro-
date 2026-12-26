package com.example.kalchakra.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kalchakra.astro.PanjikaEngine
import com.example.kalchakra.ui.components.InfoAttributionBanner
import com.example.kalchakra.viewmodel.KalchakraUiState
import com.example.ui.theme.*

@Composable
fun RashifalScreen(uiState: KalchakraUiState) {
    val isBn = uiState.isBn
    val moonRashiIdx = uiState.todayPanjika.rashiIndex

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaroonPrimary,
                border = BorderStroke(1.5.dp, RoyalGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isBn) "দৈনিক রাশিফল (১২ রাশি)" else "Daily Rashifal (12 Signs)",
                        style = MaterialTheme.typography.headlineMedium,
                        color = GoldBright
                    )
                    Text(
                        text = if (isBn) "আজকের চন্দ্ররাশি: ${uiState.todayPanjika.moonRashiBn} • ${uiState.todayPanjika.nakshatraNameBn} নক্ষত্র"
                        else "Today's Moon Sign: ${uiState.todayPanjika.moonRashiEn} • ${uiState.todayPanjika.nakshatraNameEn}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CreamCard
                    )
                }
            }
        }

        items(uiState.rashifalList) { item ->
            val isMoonSign = item.sign.index == moonRashiIdx
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CreamCard,
                border = BorderStroke(if (isMoonSign) 2.dp else 1.dp, if (isMoonSign) RoyalGold else CreamBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (isMoonSign) MaroonPrimary else CreamSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(item.sign.symbol, fontSize = 22.sp, color = if (isMoonSign) GoldBright else MaroonPrimary)
                            }
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (isBn) "${item.sign.nameBn} রাশি" else item.sign.nameEn,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaroonPrimary
                                    )
                                    if (isMoonSign) {
                                        Surface(shape = RoundedCornerShape(8.dp), color = GoldSoft) {
                                            Text(
                                                text = if (isBn) "আজকের চন্দ্র" else "Moon Sign",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaroonDeep,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (isBn) item.sign.dateRangeBn else item.sign.dateRangeEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted
                                )
                            }
                        }

                        Row {
                            repeat(item.score) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Text(
                        text = if (isBn) item.summaryBn else item.summaryEn,
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkBody
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LuckyPill(if (isBn) "শুভ রং" else "Color", if (isBn) item.luckyColorBn else item.luckyColorEn, Modifier.weight(1f))
                        LuckyPill(
                            if (isBn) "সংখ্যা" else "Number",
                            if (isBn) PanjikaEngine.toBengaliDigits(item.luckyNumber) else item.luckyNumber.toString(),
                            Modifier.weight(1f)
                        )
                        LuckyPill(if (isBn) "দিক" else "Direction", if (isBn) item.luckyDirectionBn else item.luckyDirectionEn, Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            InfoAttributionBanner(
                text = if (isBn) "রাশিফল ঐতিহ্যবাহী জ্যোতিষীয় সাধারণ নির্দেশনা মাত্র; গুরুত্বপূর্ণ সিদ্ধান্তে নিজ বিবেক ও বাস্তবতা বিবেচনা করুন।"
                else "Rashifal represents traditional cultural astrological guidance only."
            )
        }
    }
}

@Composable
private fun LuckyPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CreamSurface,
        border = BorderStroke(1.dp, CreamBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = InkMuted)
            Text(value, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaroonPrimary)
        }
    }
}
