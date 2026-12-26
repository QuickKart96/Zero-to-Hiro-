package com.example.kalchakra.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kalchakra.astro.PanjikaEngine
import com.example.kalchakra.data.KalchakraCatalog
import com.example.kalchakra.model.FestivalCategory
import com.example.kalchakra.model.MuhuratCategory
import com.example.kalchakra.model.PersonalEventType
import com.example.kalchakra.ui.components.InfoAttributionBanner
import com.example.kalchakra.viewmodel.KalchakraUiState
import com.example.kalchakra.viewmodel.KalchakraViewModel
import com.example.kalchakra.viewmodel.MoreSubScreen
import com.example.ui.theme.*

@Composable
fun MoreHubScreen(
    uiState: KalchakraUiState,
    viewModel: KalchakraViewModel
) {
    BackHandler(enabled = uiState.moreSubScreen != MoreSubScreen.MENU) {
        viewModel.backFromMoreSub()
    }

    when (uiState.moreSubScreen) {
        MoreSubScreen.MENU -> MoreMenuBody(uiState, viewModel)
        MoreSubScreen.FESTIVALS -> FestivalsSubScreen(uiState, viewModel)
        MoreSubScreen.TITHI_TIMINGS -> TithiTimingsSubScreen(uiState, viewModel)
        MoreSubScreen.MUHURAT -> MuhuratSubScreen(uiState, viewModel)
        MoreSubScreen.EVENTS -> PersonalEventsSubScreen(uiState, viewModel)
        MoreSubScreen.NOTIFICATIONS -> NotificationsSubScreen(uiState, viewModel)
        MoreSubScreen.LOCATION -> LocationSubScreen(uiState, viewModel)
        MoreSubScreen.ADMIN_STUDIO -> AdminStudioSubScreen(uiState, viewModel)
        MoreSubScreen.ABOUT_SETUP -> AboutSetupSubScreen(uiState, viewModel)
    }
}

@Composable
private fun SubScreenTopBar(title: String, onBack: () -> Unit, trailing: @Composable (() -> Unit)? = null) {
    Surface(color = CreamSurface, border = BorderStroke(1.dp, CreamBorder), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("more_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaroonPrimary)
                }
                Text(title, style = MaterialTheme.typography.titleLarge, color = MaroonPrimary)
            }
            trailing?.invoke()
        }
    }
}

@Composable
private fun MoreMenuBody(uiState: KalchakraUiState, vm: KalchakraViewModel) {
    val isBn = uiState.isBn
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            MenuRowCard(
                Icons.Default.NightsStay, GoldDark,
                if (isBn) "একাদশী, পূর্ণিমা ও অমাবস্যা সময়সূচী" else "Ekadashi, Purnima & Amavasya Timings",
                if (isBn) "কবে কোন সময়ে তিথি লাগছে ও কখন ছাড়ছে — সঠিক সময়" else "Exact start & end dates and times for upcoming Tithis",
                { vm.openMoreSub(MoreSubScreen.TITHI_TIMINGS) }, "menu_tithi_timings"
            )
        }
        item {
            MenuRowCard(
                Icons.Default.Celebration, SindoorRed,
                if (isBn) "বার্ষিক উৎসব ও ছুটি" else "Festivals & Holidays",
                if (isBn) "দুর্গাপূজা, কালীপূজা, সরস্বতী পূজা, দোল, পহেলা বৈশাখ ও সার্চ" else "Yearly Durga Puja, Diwali, Saraswati Puja, Poila Boishakh & search",
                { vm.openMoreSub(MoreSubScreen.FESTIVALS) }, "menu_festivals"
            )
        }
        item {
            MenuRowCard(
                Icons.Default.Favorite, MaroonPrimary,
                if (isBn) "শুভ মুহূর্ত ও লগ্ন" else "Auspicious Muhurat",
                if (isBn) "বিবাহ, অন্নপ্রাশন ও গৃহপ্রবেশের সম্ভাব্য শুভ দিন" else "Marriage, Annaprashan & Griha Pravesh candidate dates",
                { vm.openMoreSub(MoreSubScreen.MUHURAT) }, "menu_muhurat"
            )
        }
        item {
            MenuRowCard(
                Icons.Default.Cake, AuspiciousGreen,
                if (isBn) "ব্যক্তিগত ইভেন্ট ও জন্মদিন (${PanjikaEngine.toBengaliDigits(uiState.personalEvents.size)})" else "Events & Birthdays (${uiState.personalEvents.size})",
                if (isBn) "জন্মদিন, বিবাহবার্ষিকী ও পূজার রিমাইন্ডার সংরক্ষণ" else "Offline local reminders for birthdays, anniversaries & pujas",
                { vm.openMoreSub(MoreSubScreen.EVENTS) }, "menu_events"
            )
        }
        item {
            MenuRowCard(
                Icons.Default.Share, GoldDark,
                if (isBn) "ক্যালেন্ডার কার্ড শেয়ার করুন" else "Share Calendar Image Card",
                if (isBn) "WhatsApp ও Facebook-এ আজকের বাংলা তারিখ পাঠান" else "Export maroon & gold PNG card to WhatsApp / Facebook",
                { vm.shareTodayCard(context) }, "menu_share"
            )
        }
        item {
            MenuRowCard(
                Icons.Default.NotificationsActive, NightTeal,
                if (isBn) "নোটিফিকেশন ও রিমাইন্ডার" else "Notifications & Reminders",
                if (isBn) "দৈনিক পঞ্জিকা, একাদশী, উৎসব ও জন্মদিনের অ্যালার্ট" else "Daily Panchang, festival, Ekadashi & birthday alerts",
                { vm.openMoreSub(MoreSubScreen.NOTIFICATIONS) }, "menu_notifications"
            )
        }
        item {
            MenuRowCard(
                Icons.Default.LocationOn, MaroonRich,
                if (isBn) "অবস্থান পরিবর্তন (${uiState.location.nameBn})" else "Change Location (${uiState.location.nameEn})",
                if (isBn) "পশ্চিমবঙ্গ ডিফল্ট — সূর্যোদয়/তিথি স্থান অনুসারে গণনা" else "Default West Bengal — Sunrise & Tithi adjust live",
                { vm.openMoreSub(MoreSubScreen.LOCATION) }, "menu_location"
            )
        }
        item {
            MenuRowCard(
                Icons.Default.AdminPanelSettings, InkMaroon,
                if (isBn) "অ্যাডমিন স্টুডিও (স্থানীয়)" else "Admin Studio (Local Drafts)",
                if (isBn) "বিজ্ঞপ্তি ও কাস্টম নোট পরিচালনা করুন (কোনো পাসওয়ার্ড নেই)" else "Manage local notices & drafts without hardcoded login",
                { vm.openMoreSub(MoreSubScreen.ADMIN_STUDIO) }, "menu_admin"
            )
        }
        item {
            MenuRowCard(
                Icons.Default.Info, InkMuted,
                if (isBn) "অ্যাপ তথ্য, AdMob ও বিল্ড গাইড" else "Setup, AdMob & Build Guide",
                if (isBn) "অফলাইন পঞ্জিকা সূত্র, গোপনীয়তা ও APK তথ্য" else "Offline Panjika source, privacy & monetization readiness",
                { vm.openMoreSub(MoreSubScreen.ABOUT_SETUP) }, "menu_about"
            )
        }
    }
}

@Composable
private fun MenuRowCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CreamCard,
        border = BorderStroke(1.dp, CreamBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(CreamSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = InkMaroon)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = RoyalGold)
        }
    }
}

@Composable
private fun FestivalsSubScreen(uiState: KalchakraUiState, vm: KalchakraViewModel) {
    val isBn = uiState.isBn
    val filtered = remember(uiState.yearFestivals, uiState.searchQuery, uiState.selectedFestivalCategory) {
        uiState.yearFestivals.filter { f ->
            val catOk = uiState.selectedFestivalCategory == null || f.category == uiState.selectedFestivalCategory
            val q = uiState.searchQuery.trim()
            val qOk = q.isEmpty() ||
                f.titleBn.contains(q, true) ||
                f.titleEn.contains(q, true) ||
                f.bengaliDateLabelBn.contains(q, true) ||
                f.bengaliDateLabelEn.contains(q, true)
            catOk && qOk
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        SubScreenTopBar(title = if (isBn) "বার্ষিক উৎসব ও ছুটি" else "Yearly Festivals", onBack = { vm.backFromMoreSub() })
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { vm.updateSearchQuery(it) },
                placeholder = { Text(if (isBn) "উৎসব খুঁজুন (যেমন: দুর্গা, একাদশী)" else "Search festivals (e.g., Durga, Dol)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaroonPrimary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("festival_search_input")
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = uiState.selectedFestivalCategory == null,
                        onClick = { vm.selectFestivalCategory(null) },
                        label = { Text(if (isBn) "সব" else "All") }
                    )
                }
                items(FestivalCategory.entries) { cat ->
                    FilterChip(
                        selected = uiState.selectedFestivalCategory == cat,
                        onClick = { vm.selectFestivalCategory(cat) },
                        label = { Text(if (isBn) cat.labelBn else cat.labelEn) }
                    )
                }
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filtered, key = { it.id }) { fest ->
                Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamBorder)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(10.dp), color = MaroonPrimary, modifier = Modifier.size(48.dp)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text(
                                    if (isBn) PanjikaEngine.toBengaliDigits(fest.gregDay) else fest.gregDay.toString(),
                                    color = GoldBright, fontWeight = FontWeight.Bold
                                )
                                Text(
                                    (if (isBn) KalchakraCatalog.GREG_MONTHS_BN[fest.gregMonth - 1] else KalchakraCatalog.GREG_MONTHS_EN[fest.gregMonth - 1]).take(3),
                                    style = MaterialTheme.typography.labelSmall, color = CreamCard
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isBn) fest.titleBn else fest.titleEn, style = MaterialTheme.typography.titleMedium, color = InkMaroon)
                            Text(if (isBn) fest.descriptionBn else fest.descriptionEn, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                            Text(
                                text = "${if (isBn) fest.bengaliDateLabelBn else fest.bengaliDateLabelEn} • ${if (isBn) fest.category.labelBn else fest.category.labelEn}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaroonRich
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MuhuratSubScreen(uiState: KalchakraUiState, vm: KalchakraViewModel) {
    val isBn = uiState.isBn
    val items = uiState.muhuratList.filter { it.category == uiState.selectedMuhuratCategory }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        SubScreenTopBar(title = if (isBn) "শুভ মুহূর্ত" else "Auspicious Muhurat", onBack = { vm.backFromMoreSub() })
        TabRow(
            selectedTabIndex = MuhuratCategory.entries.indexOf(uiState.selectedMuhuratCategory),
            containerColor = MaroonPrimary,
            contentColor = GoldBright
        ) {
            MuhuratCategory.entries.forEach { cat ->
                Tab(
                    selected = uiState.selectedMuhuratCategory == cat,
                    onClick = { vm.selectMuhuratCategory(cat) },
                    text = { Text(if (isBn) cat.labelBn else cat.labelEn, maxLines = 1) }
                )
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            item {
                InfoAttributionBanner(
                    text = if (isBn) "অবস্থান: ${uiState.location.nameBn} • শাস্ত্রীয় তিথি, নক্ষত্র ও বারের ভিত্তিতে সম্ভাব্য শুভ দিন। চূড়ান্ত লগ্নের জন্য অবশ্যই পুরোহিত বা যাচাইকৃত পঞ্জিকার পরামর্শ নিন।"
                    else "Location: ${uiState.location.nameEn} • Astronomically filtered candidate days based on Paksha, Tithi, Nakshatra & weekday. Confirm final Lagna with a verified Panjika or priest."
                )
            }
            if (items.isEmpty()) {
                item {
                    Text(
                        if (isBn) "আগামী ৯০ দিনে এই বিভাগের কোনো সম্ভাব্য দিন পাওয়া যায়নি।" else "No candidate days in the next 90 days for this category.",
                        color = InkMuted, modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                items(items) { m ->
                    Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamBorder)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(vm.formatDayMonthGreg(m.gregYear, m.gregMonth, m.gregDay), style = MaterialTheme.typography.titleMedium, color = MaroonPrimary)
                                Text(if (isBn) m.bengaliDateBn else m.bengaliDateEn, style = MaterialTheme.typography.labelMedium, color = GoldDark)
                            }
                            Text(
                                if (isBn) "${m.weekdayBn} • তিথি: ${m.tithiBn} • নক্ষত্র: ${m.nakshatraBn}"
                                else "${m.weekdayEn} • Tithi: ${m.tithiEn} • Nakshatra: ${m.nakshatraEn}",
                                style = MaterialTheme.typography.bodyMedium, color = InkBody
                            )
                            Text(if (isBn) m.windowNoteBn else m.windowNoteEn, style = MaterialTheme.typography.labelSmall, color = AuspiciousGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalEventsSubScreen(uiState: KalchakraUiState, vm: KalchakraViewModel) {
    val isBn = uiState.isBn
    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        SubScreenTopBar(
            title = if (isBn) "ব্যক্তিগত স্মরণিকা" else "Personal Events",
            onBack = { vm.backFromMoreSub() },
            trailing = {
                IconButton(onClick = { vm.openAddEventDialog() }, modifier = Modifier.testTag("add_event_button")) {
                    Icon(Icons.Default.AddCircle, contentDescription = "Add event", tint = MaroonPrimary)
                }
            }
        )
        if (uiState.personalEvents.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.Cake, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(56.dp))
                    Text(
                        if (isBn) "কোনো জন্মদিন, বিবাহবার্ষিকী বা ইভেন্ট যুক্ত করা হয়নি।" else "No birthdays, anniversaries, or personal events yet.",
                        style = MaterialTheme.typography.titleMedium, color = InkMuted
                    )
                    Button(
                        onClick = { vm.openAddEventDialog() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaroonPrimary, contentColor = CreamCard)
                    ) {
                        Text(if (isBn) "প্রথম ইভেন্ট যোগ করুন" else "Add First Event")
                    }
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(uiState.personalEvents, key = { it.id }) { ev ->
                    val typeEnum = runCatching { PersonalEventType.valueOf(ev.eventType) }.getOrDefault(PersonalEventType.PERSONAL)
                    Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamBorder)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ev.title, style = MaterialTheme.typography.titleMedium, color = MaroonPrimary)
                                Text(
                                    "${if (isBn) typeEnum.labelBn else typeEnum.labelEn} • ${vm.formatDayMonthGreg(ev.gregYear, ev.gregMonth, ev.gregDay)}",
                                    style = MaterialTheme.typography.labelMedium, color = GoldDark
                                )
                                if (ev.note.isNotBlank()) Text(ev.note, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                            }
                            IconButton(onClick = { vm.deletePersonalEvent(ev) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = SindoorRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationsSubScreen(uiState: KalchakraUiState, vm: KalchakraViewModel) {
    val isBn = uiState.isBn
    val prefs = uiState.prefs
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) vm.sendTestNotification()
    }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        SubScreenTopBar(title = if (isBn) "নোটিফিকেশন সেটিংস" else "Notification Settings", onBack = { vm.backFromMoreSub() })
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                ToggleRow(
                    if (isBn) "দৈনিক পঞ্জিকা বার্তা" else "Daily Panchang Alert",
                    if (isBn) "সকাল ${PanjikaEngine.toBengaliDigits(prefs.notifHour)}:00 ঘটিকায় তিথি ও নক্ষত্র" else "Daily at ${prefs.notifHour}:00 AM",
                    prefs.dailyPanchangNotif
                ) { vm.updateNotificationPrefs(prefs.copy(dailyPanchangNotif = it)) }
            }
            item {
                ToggleRow(
                    if (isBn) "উৎসব রিমাইন্ডার" else "Festival Reminders",
                    if (isBn) "দুর্গাপূজা, কালীপূজা ও প্রধান উৎসবের পূর্বে সতর্কতা" else "Alerts ahead of major Bengali festivals",
                    prefs.festivalNotif
                ) { vm.updateNotificationPrefs(prefs.copy(festivalNotif = it)) }
            }
            item {
                ToggleRow(
                    if (isBn) "একাদশী ব্রত রিমাইন্ডার" else "Ekadashi Reminders",
                    if (isBn) "প্রতিটি শুক্ল ও কৃষ্ণ একাদশীতে স্মরণ" else "Reminders on every Ekadashi day",
                    prefs.ekadashiNotif
                ) { vm.updateNotificationPrefs(prefs.copy(ekadashiNotif = it)) }
            }
            item {
                ToggleRow(
                    if (isBn) "জন্মদিন ও বার্ষিকী" else "Birthdays & Anniversaries",
                    if (isBn) "সংরক্ষিত ব্যক্তিগত ইভেন্টের দিনে রিমাইন্ডার" else "Local alerts for saved personal events",
                    prefs.birthdayNotif
                ) { vm.updateNotificationPrefs(prefs.copy(birthdayNotif = it)) }
            }
            item {
                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            vm.sendTestNotification()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaroonPrimary, contentColor = CreamCard),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("send_test_notif_button")
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isBn) "টেস্ট নোটিফিকেশন পাঠান" else "Send Test Notification")
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamBorder)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = InkMaroon)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}

@Composable
private fun LocationSubScreen(uiState: KalchakraUiState, vm: KalchakraViewModel) {
    val isBn = uiState.isBn
    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        SubScreenTopBar(title = if (isBn) "অবস্থান নির্বাচন" else "Select Location", onBack = { vm.backFromMoreSub() })
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PanjikaEngine.LOCATIONS) { loc ->
                val selected = loc.id == uiState.location.id
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaroonPrimary else CreamCard,
                    border = BorderStroke(1.dp, if (selected) RoyalGold else CreamBorder),
                    modifier = Modifier.fillMaxWidth().clickable {
                        vm.selectLocation(loc)
                        vm.backFromMoreSub()
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(if (isBn) loc.nameBn else loc.nameEn, style = MaterialTheme.typography.titleMedium, color = if (selected) GoldBright else InkMaroon)
                            Text(if (isBn) loc.regionBn else loc.regionEn, style = MaterialTheme.typography.bodyMedium, color = if (selected) CreamCard else InkMuted)
                        }
                        if (selected) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GoldBright)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStudioSubScreen(uiState: KalchakraUiState, vm: KalchakraViewModel) {
    val isBn = uiState.isBn
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        SubScreenTopBar(title = if (isBn) "অ্যাডমিন স্টুডিও (স্থানীয়)" else "Admin Studio (Local Drafts)", onBack = { vm.backFromMoreSub() })
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                InfoAttributionBanner(
                    text = if (isBn) "নিরাপত্তা নোট: এই অফলাইন সংস্করণে কোনো পাসওয়ার্ড বা Google Sign-In নেই। আপনার তৈরি বিজ্ঞপ্তি কেবল এই ডিভাইসে সংরক্ষিত হবে এবং হোম স্ক্রিনে দেখানো হবে। ক্লাউড মাল্টি-ইউজার অ্যাডমিন প্যানেলের জন্য সার্ভার-সাইড প্রমাণীকরণ যুক্ত করা প্রয়োজন।"
                    else "Security Note: No credentials or Google Sign-In are embedded in this offline build. Notices saved here appear locally on your Home screen. Multi-user cloud publishing requires server-side authentication."
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AnalyticsChip(if (isBn) "উৎসব" else "Festivals", uiState.yearFestivals.size.toString(), Modifier.weight(1f))
                    AnalyticsChip(if (isBn) "ইভেন্ট" else "My Events", uiState.personalEvents.size.toString(), Modifier.weight(1f))
                    AnalyticsChip(if (isBn) "বিজ্ঞপ্তি" else "Notices", uiState.announcements.size.toString(), Modifier.weight(1f))
                }
            }
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamBorder)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (isBn) "নতুন ঘোষণা প্রকাশ করুন (স্থানীয়)" else "Publish Local Announcement", style = MaterialTheme.typography.titleMedium, color = MaroonPrimary)
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(if (isBn) "শিরোনাম" else "Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text(if (isBn) "বার্তা" else "Message") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                vm.addLocalAnnouncement(title, body, "NOTICE")
                                title = ""; body = ""
                            },
                            enabled = title.isNotBlank() && body.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaroonPrimary, contentColor = CreamCard),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(if (isBn) "সংরক্ষণ করুন" else "Save Announcement")
                        }
                    }
                }
            }
            items(uiState.announcements, key = { it.id }) { item ->
                Surface(shape = RoundedCornerShape(14.dp), color = CreamCard, border = BorderStroke(1.dp, CreamBorder)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium, color = MaroonPrimary)
                            Text(item.body, style = MaterialTheme.typography.bodyMedium, color = InkBody)
                        }
                        IconButton(onClick = { vm.deleteAnnouncement(item) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = SindoorRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(14.dp), color = MaroonPrimary, modifier = modifier) {
        Column(modifier = Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = GoldBright)
            Text(label, style = MaterialTheme.typography.labelSmall, color = CreamCard)
        }
    }
}

@Composable
private fun AboutSetupSubScreen(uiState: KalchakraUiState, vm: KalchakraViewModel) {
    val isBn = uiState.isBn
    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        SubScreenTopBar(title = if (isBn) "অ্যাপ তথ্য ও সেটআপ গাইড" else "App Info & Setup Guide", onBack = { vm.backFromMoreSub() })
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                SetupInfoCard(
                    if (isBn) "কালচক্র — পঞ্জিকা গণনা সূত্র" else "Astronomical Engine",
                    "Calculates Tithi, Nakshatra, Yoga, Karana, Paksha, Sunrise, Sunset, Moonrise, Moonset, Sankranti, Ekadashi, and Bengali Solar dates offline on-device using Jean Meeus solar/lunar series with Lahiri Ayanamsa. Default: Kolkata, West Bengal (Asia/Kolkata)."
                )
            }
            item {
                SetupInfoCard(
                    if (isBn) "Google Sign-In / Firebase" else "Cloud & Sign-In Status",
                    "Offline-first mode active: No Google Sign-In, no forced login, and all personal events & settings persist locally with Room database. No fake credentials or placeholder keys are included."
                )
            }
            item {
                SetupInfoCard(
                    if (isBn) "Google AdMob ও প্রিমিয়াম সাবস্ক্রিপশন" else "Monetization Readiness",
                    "AdMob Banner / Native / Rewarded ads and Play Billing ad-free subscriptions are not simulated with fake ad units. When publishing to Google Play, add your real Google Mobile Ads App ID in AndroidManifest.xml and verified Play Billing product IDs — never placing ads over sacred Panjika timings."
                )
            }
            item {
                SetupInfoCard(
                    if (isBn) "Android APK বিল্ড" else "APK Build Ready",
                    "Application ID: com.aistudio.kalchakra.panjika. Compatible with your existing GitHub Actions debug APK workflow (.github/workflows/build-apk.yml)."
                )
            }
        }
    }
}

@Composable
private fun SetupInfoCard(title: String, body: String) {
    Surface(shape = RoundedCornerShape(16.dp), color = CreamCard, border = BorderStroke(1.dp, CreamBorder), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaroonPrimary)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = InkBody)
        }
    }
}
