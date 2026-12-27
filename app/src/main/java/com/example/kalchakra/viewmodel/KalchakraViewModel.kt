package com.example.kalchakra.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kalchakra.astro.PanjikaEngine
import com.example.kalchakra.data.*
import com.example.kalchakra.model.*
import com.example.kalchakra.notifications.NotificationHelper
import com.example.kalchakra.share.ShareCardGenerator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

enum class MoreSubScreen {
    MENU,
    TITHI_TIMINGS,
    FESTIVALS,
    MUHURAT,
    EVENTS,
    NOTIFICATIONS,
    LOCATION,
    ADMIN_STUDIO,
    ABOUT_SETUP
}

data class KalchakraUiState(
    val activeTab: MainTab = MainTab.HOME,
    val moreSubScreen: MoreSubScreen = MoreSubScreen.MENU,
    val language: AppLanguage = AppLanguage.BENGALI,
    val location: LocationOption = PanjikaEngine.LOCATIONS.first(),
    val currentClockText: String = "",
    val todayPanjika: PanjikaDay = PanjikaEngine.computePanjika(2026, 12, 26, PanjikaEngine.LOCATIONS.first()),
    val selectedPanjika: PanjikaDay = PanjikaEngine.computePanjika(2026, 12, 26, PanjikaEngine.LOCATIONS.first()),
    val displayedGregYear: Int = 2026,
    val displayedGregMonth: Int = 12,
    val calendarCells: List<CalendarDayCell> = emptyList(),
    val selectedCalendarDay: CalendarDayCell? = null,
    val yearFestivals: List<FestivalItem> = emptyList(),
    val upcomingFestivals: List<FestivalItem> = emptyList(),
    val monthSpecialDays: List<PanjikaDay> = emptyList(),
    val specialTithiWindows: List<TithiTimingWindow> = emptyList(),
    val selectedTithiFilter: SpecialTithiType? = null,
    val muhuratList: List<MuhuratItem> = emptyList(),
    val rashifalList: List<RashifalReading> = emptyList(),
    val dailyQuote: QuoteItem = KalchakraCatalog.QUOTES.first(),
    val personalEvents: List<PersonalEventEntity> = emptyList(),
    val announcements: List<CustomAnnouncementEntity> = emptyList(),
    val prefs: AppPreferencesEntity = AppPreferencesEntity(),
    val searchQuery: String = "",
    val selectedFestivalCategory: FestivalCategory? = null,
    val selectedMuhuratCategory: MuhuratCategory = MuhuratCategory.MARRIAGE,
    val showAddEventDialog: Boolean = false,
    val addEventPresetDate: Triple<Int, Int, Int>? = null,
    val snackbarMessage: String? = null
) {
    val isBn: Boolean get() = language == AppLanguage.BENGALI
}

class KalchakraViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = KalchakraRepository(KalchakraDatabase.getInstance(application).dao())
    private val _uiState = MutableStateFlow(KalchakraUiState())
    val uiState: StateFlow<KalchakraUiState> = _uiState.asStateFlow()

    init {
        NotificationHelper.ensureChannel(application)
        recomputeAll(PanjikaEngine.LOCATIONS.first(), AppLanguage.BENGALI, 2026, 12, emptyList())

        // Observe Room preferences, events, and local announcements
        viewModelScope.launch {
            repository.preferences.collect { prefs ->
                if (prefs != null) {
                    val lang = if (prefs.languageCode == "en") AppLanguage.ENGLISH else AppLanguage.BENGALI
                    val loc = PanjikaEngine.LOCATIONS.find { it.id == prefs.locationId } ?: PanjikaEngine.LOCATIONS.first()
                    _uiState.update { it.copy(prefs = prefs) }
                    val cur = _uiState.value
                    recomputeAll(loc, lang, cur.displayedGregYear, cur.displayedGregMonth, cur.personalEvents)
                }
            }
        }
        viewModelScope.launch {
            repository.events.collect { events ->
                val cur = _uiState.value
                _uiState.update { it.copy(personalEvents = events) }
                recomputeCalendarGrid(cur.displayedGregYear, cur.displayedGregMonth, cur.location, cur.yearFestivals, events)
            }
        }
        viewModelScope.launch {
            repository.announcements.collect { list ->
                _uiState.update { it.copy(announcements = list) }
            }
        }

        // Live 1-second clock ticker honoring selected city timezone
        viewModelScope.launch {
            while (true) {
                val st = _uiState.value
                val cal = Calendar.getInstance(TimeZone.getTimeZone(st.location.timeZoneId))
                val h24 = cal.get(Calendar.HOUR_OF_DAY)
                val m = cal.get(Calendar.MINUTE)
                val s = cal.get(Calendar.SECOND)
                val h12 = when { h24 == 0 -> 12; h24 > 12 -> h24 - 12; else -> h24 }
                val raw = String.format(Locale.US, "%d:%02d:%02d", h12, m, s)
                val formatted = if (st.isBn) {
                    val period = when {
                        h24 < 5 -> "রাত"
                        h24 < 12 -> "সকাল"
                        h24 < 16 -> "দুপুর"
                        h24 < 19 -> "বিকাল"
                        else -> "রাত"
                    }
                    "$period ${PanjikaEngine.toBengaliDigits(raw)}"
                } else {
                    "$raw ${if (h24 >= 12) "PM" else "AM"}"
                }
                _uiState.update { it.copy(currentClockText = formatted) }
                delay(1000)
            }
        }
    }

    private fun recomputeAll(
        loc: LocationOption,
        lang: AppLanguage,
        displayYear: Int,
        displayMonth: Int,
        events: List<PersonalEventEntity>
    ) {
        val (ty, tm, td) = PanjikaEngine.getTodayTuple(loc)
        val todayCal = Calendar.getInstance(TimeZone.getTimeZone(loc.timeZoneId))
        val dayOfYear = todayCal.get(Calendar.DAY_OF_YEAR)
        val todayPanjika = PanjikaEngine.computePanjika(ty, tm, td, loc)
        val festivalsThisYear = KalchakraCatalog.getFestivalsForYear(ty, loc)
        val festivalsNextYear = KalchakraCatalog.getFestivalsForYear(ty + 1, loc)
        val combinedUpcoming = (festivalsThisYear + festivalsNextYear)
            .filter {
                it.gregYear > ty ||
                    (it.gregYear == ty && (it.gregMonth > tm || (it.gregMonth == tm && it.gregDay >= td)))
            }
            .filter { it.category != FestivalCategory.EKADASHI_VRATA }
            .take(6)

        val monthFestivals = if (displayYear == ty) festivalsThisYear else KalchakraCatalog.getFestivalsForYear(displayYear, loc)
        val specialDays = computeMonthSpecialDays(displayYear, displayMonth, loc)
        val muhurats = KalchakraCatalog.getUpcomingMuhurats(ty, tm, td, loc)
        val rashifal = KalchakraCatalog.getDailyRashifal(dayOfYear, todayPanjika.rashiIndex)
        val quote = KalchakraCatalog.getQuoteForDay(dayOfYear)

        _uiState.update {
            it.copy(
                language = lang,
                location = loc,
                todayPanjika = todayPanjika,
                selectedPanjika = todayPanjika,
                displayedGregYear = displayYear,
                displayedGregMonth = displayMonth,
                yearFestivals = monthFestivals,
                upcomingFestivals = combinedUpcoming,
                monthSpecialDays = specialDays,
                muhuratList = muhurats,
                rashifalList = rashifal,
                dailyQuote = quote
            )
        }
        recomputeCalendarGrid(displayYear, displayMonth, loc, monthFestivals, events)
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            val windows = PanjikaEngine.computeSpecialTithiWindows(loc, daysAhead = 370)
            _uiState.update { it.copy(specialTithiWindows = windows) }
        }
    }

    private fun computeMonthSpecialDays(year: Int, month: Int, loc: LocationOption): List<PanjikaDay> {
        val days = PanjikaEngine.getDaysInGregorianMonth(year, month)
        return (1..days)
            .map { d -> PanjikaEngine.computePanjika(year, month, d, loc) }
            .filter { it.isAmavasya || it.isPurnima || it.isEkadashi || it.isSankranti }
    }

    private fun recomputeCalendarGrid(
        year: Int,
        month: Int,
        loc: LocationOption,
        festivals: List<FestivalItem>,
        events: List<PersonalEventEntity>
    ) {
        val (ty, tm, td) = PanjikaEngine.getTodayTuple(loc)
        val firstDow = PanjikaEngine.getFirstWeekdayOfGregorianMonth(year, month) // 0=Sun
        val daysInMonth = PanjikaEngine.getDaysInGregorianMonth(year, month)
        val prevYear = if (month == 1) year - 1 else year
        val prevMonth = if (month == 1) 12 else month - 1
        val daysInPrevMonth = PanjikaEngine.getDaysInGregorianMonth(prevYear, prevMonth)
        val nextYear = if (month == 12) year + 1 else year
        val nextMonth = if (month == 12) 1 else month + 1

        val cells = mutableListOf<CalendarDayCell>()
        val isBn = _uiState.value.isBn

        fun buildCell(gy: Int, gm: Int, gd: Int, inMonth: Boolean): CalendarDayCell {
            val p = PanjikaEngine.computePanjika(gy, gm, gd, loc)
            val matchingFests = festivals
                .filter { it.gregYear == gy && it.gregMonth == gm && it.gregDay == gd && it.category != FestivalCategory.EKADASHI_VRATA }
            val fTitles = matchingFests.map { if (isBn) it.titleBn else it.titleEn }
            val isMajorHoliday = matchingFests.any {
                it.category == FestivalCategory.MAJOR_PUJA ||
                    it.category == FestivalCategory.CULTURAL ||
                    it.category == FestivalCategory.NATIONAL ||
                    it.id.contains("christmas", ignoreCase = true) ||
                    it.titleEn.contains("Christmas", ignoreCase = true)
            }
            val hasEvent = events.any { it.gregMonth == gm && it.gregDay == gd }
            return CalendarDayCell(
                gregYear = gy, gregMonth = gm, gregDay = gd,
                inDisplayedMonth = inMonth,
                isToday = (gy == ty && gm == tm && gd == td),
                bengaliDay = p.bengaliDate.day,
                bengaliMonthIdx = p.bengaliDate.monthIndex,
                isAmavasya = p.isAmavasya,
                isPurnima = p.isPurnima,
                isEkadashi = p.isEkadashi,
                isSankranti = p.isSankranti,
                festivalTitles = fTitles,
                hasPersonalEvent = hasEvent,
                tithiNameBn = p.tithiNameBn,
                tithiNameEn = p.tithiNameEn,
                tithiEndTime = p.tithiEndTime,
                nakshatraNameBn = p.nakshatraNameBn,
                nakshatraNameEn = p.nakshatraNameEn,
                isMajorHoliday = isMajorHoliday
            )
        }

        // Leading days from previous month
        for (i in firstDow - 1 downTo 0) {
            cells.add(buildCell(prevYear, prevMonth, daysInPrevMonth - i, false))
        }
        // Current month days
        for (d in 1..daysInMonth) {
            cells.add(buildCell(year, month, d, true))
        }
        // Trailing days to complete 6 rows cleanly
        var nd = 1
        while (cells.size % 7 != 0) {
            cells.add(buildCell(nextYear, nextMonth, nd++, false))
        }
        _uiState.update { it.copy(calendarCells = cells) }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                moreSubScreen = if (tab == MainTab.MORE) MoreSubScreen.MENU else it.moreSubScreen
            )
        }
    }

    fun openMoreSub(sub: MoreSubScreen) {
        _uiState.update { it.copy(activeTab = MainTab.MORE, moreSubScreen = sub) }
    }

    fun backFromMoreSub(): Boolean {
        return if (_uiState.value.activeTab == MainTab.MORE && _uiState.value.moreSubScreen != MoreSubScreen.MENU) {
            _uiState.update { it.copy(moreSubScreen = MoreSubScreen.MENU) }
            true
        } else false
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.BENGALI) AppLanguage.ENGLISH else AppLanguage.BENGALI
        val updatedPrefs = _uiState.value.prefs.copy(languageCode = next.code)
        viewModelScope.launch { repository.savePreferences(updatedPrefs) }
        val st = _uiState.value
        _uiState.update { it.copy(language = next, prefs = updatedPrefs) }
        recomputeCalendarGrid(st.displayedGregYear, st.displayedGregMonth, st.location, st.yearFestivals, st.personalEvents)
    }

    fun selectLocation(loc: LocationOption) {
        val updatedPrefs = _uiState.value.prefs.copy(locationId = loc.id)
        viewModelScope.launch { repository.savePreferences(updatedPrefs) }
        val st = _uiState.value
        val (ty, tm, _) = PanjikaEngine.getTodayTuple(loc)
        recomputeAll(loc, st.language, ty, tm, st.personalEvents)
        showMessage(if (st.isBn) "অবস্থান পরিবর্তিত: ${loc.nameBn}" else "Location set: ${loc.nameEn}")
    }

    fun changeMonth(delta: Int) {
        val st = _uiState.value
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, st.displayedGregYear)
            set(Calendar.MONTH, st.displayedGregMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, delta)
        }
        val ny = cal.get(Calendar.YEAR)
        val nm = cal.get(Calendar.MONTH) + 1
        val fests = KalchakraCatalog.getFestivalsForYear(ny, st.location)
        val specials = computeMonthSpecialDays(ny, nm, st.location)
        _uiState.update {
            it.copy(
                displayedGregYear = ny,
                displayedGregMonth = nm,
                yearFestivals = fests,
                monthSpecialDays = specials,
                selectedCalendarDay = null
            )
        }
        recomputeCalendarGrid(ny, nm, st.location, fests, st.personalEvents)
    }

    fun jumpToToday() {
        val st = _uiState.value
        val (ty, tm, _) = PanjikaEngine.getTodayTuple(st.location)
        recomputeAll(st.location, st.language, ty, tm, st.personalEvents)
        _uiState.update { it.copy(selectedCalendarDay = null) }
    }

    fun selectDateCell(cell: CalendarDayCell) {
        val panjika = PanjikaEngine.computePanjika(cell.gregYear, cell.gregMonth, cell.gregDay, _uiState.value.location)
        _uiState.update { it.copy(selectedCalendarDay = cell, selectedPanjika = panjika) }
    }

    fun dismissSelectedDate() {
        _uiState.update { it.copy(selectedCalendarDay = null) }
    }

    fun updateSearchQuery(q: String) {
        _uiState.update { it.copy(searchQuery = q) }
    }

    fun selectFestivalCategory(cat: FestivalCategory?) {
        _uiState.update { it.copy(selectedFestivalCategory = cat) }
    }

    fun selectMuhuratCategory(cat: MuhuratCategory) {
        _uiState.update { it.copy(selectedMuhuratCategory = cat) }
    }

    fun selectTithiFilter(type: SpecialTithiType?) {
        _uiState.update { it.copy(selectedTithiFilter = type) }
    }

    fun addTithiReminder(window: TithiTimingWindow) {
        val isBn = _uiState.value.isBn
        val title = if (isBn) window.titleBn else window.titleEn
        val note = if (isBn) {
            "শুরু: ${window.startTimeBn} • শেষ: ${window.endBengaliDateBn}, ${window.endTimeBn}"
        } else {
            "Starts: ${window.startTimeEn} • Ends: ${window.endBengaliDateEn}, ${window.endTimeEn}"
        }
        viewModelScope.launch {
            repository.addEvent(
                PersonalEventEntity(
                    title = title,
                    note = note,
                    eventType = PersonalEventType.PUJA.name,
                    gregYear = window.startYear,
                    gregMonth = window.startMonth,
                    gregDay = window.startDay,
                    reminderEnabled = true
                )
            )
            showMessage(if (isBn) "$title — রিমাইন্ডার সংরক্ষিত!" else "$title reminder saved!")
        }
    }

    fun shareTithiTiming(context: android.content.Context, window: TithiTimingWindow) {
        val isBn = _uiState.value.isBn
        val startDate = formatDayMonthGreg(window.startYear, window.startMonth, window.startDay)
        val endDate = formatDayMonthGreg(window.endYear, window.endMonth, window.endDay)
        val text = if (isBn) {
            "কালচক্র — ${window.titleBn}\n" +
                "শুরু (লাগছে): ${window.startBengaliDateBn} ($startDate, ${window.startWeekdayBn}) ${window.startTimeBn}\n" +
                "শেষ (ছাড়ছে): ${window.endBengaliDateBn} ($endDate, ${window.endWeekdayBn}) ${window.endTimeBn}\n" +
                "মোট স্থিতিকাল: ${window.durationBn}\n" +
                "অবস্থান: ${_uiState.value.location.nameBn} • ${PanjikaEngine.CALCULATION_SOURCE}"
        } else {
            "Kalchakra — ${window.titleEn}\n" +
                "Starts: ${window.startBengaliDateEn} ($startDate, ${window.startWeekdayEn}) ${window.startTimeEn}\n" +
                "Ends: ${window.endBengaliDateEn} ($endDate, ${window.endWeekdayEn}) ${window.endTimeEn}\n" +
                "Duration: ${window.durationEn}\n" +
                "Location: ${_uiState.value.location.nameEn} • ${PanjikaEngine.CALCULATION_SOURCE}"
        }
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(android.content.Intent.EXTRA_TEXT, text)
        }
        context.startActivity(android.content.Intent.createChooser(intent, if (isBn) "তিথি সময় শেয়ার করুন" else "Share Tithi Timing"))
    }

    fun openAddEventDialog(preset: Triple<Int, Int, Int>? = null) {
        _uiState.update { it.copy(showAddEventDialog = true, addEventPresetDate = preset) }
    }

    fun closeAddEventDialog() {
        _uiState.update { it.copy(showAddEventDialog = false, addEventPresetDate = null) }
    }

    fun savePersonalEvent(title: String, note: String, type: PersonalEventType, year: Int, month: Int, day: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addEvent(
                PersonalEventEntity(
                    title = title.trim(),
                    note = note.trim(),
                    eventType = type.name,
                    gregYear = year,
                    gregMonth = month,
                    gregDay = day
                )
            )
            closeAddEventDialog()
            showMessage(if (_uiState.value.isBn) "স্মরণিকা সংরক্ষিত হয়েছে!" else "Event saved locally!")
        }
    }

    fun deletePersonalEvent(event: PersonalEventEntity) {
        viewModelScope.launch {
            repository.removeEvent(event)
            showMessage(if (_uiState.value.isBn) "মুছে ফেলা হয়েছে" else "Event removed")
        }
    }

    fun addLocalAnnouncement(title: String, body: String, category: String) {
        if (title.isBlank() || body.isBlank()) return
        viewModelScope.launch {
            repository.addAnnouncement(CustomAnnouncementEntity(title = title.trim(), body = body.trim(), category = category))
            showMessage(if (_uiState.value.isBn) "স্থানীয় খসড়া সংরক্ষিত!" else "Local draft saved!")
        }
    }

    fun deleteAnnouncement(item: CustomAnnouncementEntity) {
        viewModelScope.launch { repository.removeAnnouncement(item) }
    }

    fun updateNotificationPrefs(updated: AppPreferencesEntity) {
        viewModelScope.launch {
            repository.savePreferences(updated)
            val st = _uiState.value
            val p = st.todayPanjika
            NotificationHelper.scheduleDailyReminder(
                context = getApplication(),
                hour = updated.notifHour,
                minute = updated.notifMinute,
                enabled = updated.dailyPanchangNotif,
                title = "কালচক্র — ${PanjikaEngine.toBengaliDigits(p.bengaliDate.day)} ${p.bengaliDate.monthNameBn}",
                summary = "তিথি: ${p.tithiNameBn} • নক্ষত্র: ${p.nakshatraNameBn} • সূর্যোদয়: ${p.sunriseTime}"
            )
            showMessage(if (st.isBn) "নোটিফিকেশন সেটিংস সংরক্ষিত" else "Notification settings saved")
        }
    }

    fun sendTestNotification() {
        val st = _uiState.value
        val p = st.todayPanjika
        NotificationHelper.showNotification(
            context = getApplication(),
            title = if (st.isBn) "কালচক্র — আজকের পঞ্জিকা" else "Kalchakra — Today's Panjika",
            message = if (st.isBn) {
                "${PanjikaEngine.toBengaliDigits(p.bengaliDate.day)} ${p.bengaliDate.monthNameBn} • তিথি: ${p.tithiNameBn} • নক্ষত্র: ${p.nakshatraNameBn}"
            } else {
                "${p.bengaliDate.day} ${p.bengaliDate.monthNameEn} • Tithi: ${p.tithiNameEn} • Nakshatra: ${p.nakshatraNameEn}"
            }
        )
        showMessage(if (st.isBn) "টেস্ট নোটিফিকেশন পাঠানো হয়েছে" else "Test notification sent")
    }

    fun shareTodayCard(activityContext: android.content.Context) {
        val st = _uiState.value
        val p = st.selectedPanjika
        val gregMonth = if (st.isBn) KalchakraCatalog.GREG_MONTHS_BN[p.gregMonth - 1] else KalchakraCatalog.GREG_MONTHS_EN[p.gregMonth - 1]
        val gregStr = if (st.isBn) "${PanjikaEngine.toBengaliDigits(p.gregDay)} $gregMonth ${PanjikaEngine.toBengaliDigits(p.gregYear)}"
        else "${p.gregDay} $gregMonth ${p.gregYear}"
        ShareCardGenerator.shareTodayCard(activityContext, p, gregStr, st.dailyQuote, st.isBn)
    }

    fun clearMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun formatDayMonthGreg(year: Int, month: Int, day: Int): String {
        val isBn = _uiState.value.isBn
        val m = if (isBn) KalchakraCatalog.GREG_MONTHS_BN[month - 1] else KalchakraCatalog.GREG_MONTHS_EN[month - 1]
        return if (isBn) "${PanjikaEngine.toBengaliDigits(day)} $m ${PanjikaEngine.toBengaliDigits(year)}" else "$day $m $year"
    }
}
