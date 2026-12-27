package com.example.kalchakra.model

enum class AppLanguage(val code: String, val labelBn: String, val labelEn: String) {
    BENGALI("bn", "বাংলা", "Bengali"),
    ENGLISH("en", "English", "English")
}

enum class MainTab(val titleBn: String, val titleEn: String) {
    HOME("হোম", "Home"),
    CALENDAR("ক্যালেন্ডার", "Calendar"),
    PANJIKA("পঞ্জিকা", "Panjika"),
    RASHIFAL("রাশিফল", "Rashifal"),
    MORE("আরও", "More")
}

data class LocationOption(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val regionBn: String,
    val regionEn: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

data class BengaliDateInfo(
    val year: Int,
    val monthIndex: Int, // 0 = Boishakh .. 11 = Chaitra
    val day: Int,
    val monthNameBn: String,
    val monthNameEn: String,
    val seasonBn: String,
    val seasonEn: String,
    val weekdayBn: String,
    val weekdayEn: String,
    val isSankranti: Boolean = false
)

data class PanjikaDay(
    val gregYear: Int,
    val gregMonth: Int, // 1..12
    val gregDay: Int,
    val bengaliDate: BengaliDateInfo,
    val tithiNumber: Int, // 1..30 (1..15 Shukla, 16..30 Krishna)
    val tithiNameBn: String,
    val tithiNameEn: String,
    val tithiEndTime: String,
    val pakshaBn: String,
    val pakshaEn: String,
    val nakshatraIndex: Int, // 0..26
    val nakshatraNameBn: String,
    val nakshatraNameEn: String,
    val nakshatraEndTime: String,
    val yogaNameBn: String,
    val yogaNameEn: String,
    val karanaNameBn: String,
    val karanaNameEn: String,
    val sunriseTime: String,
    val sunsetTime: String,
    val moonriseTime: String,
    val moonsetTime: String,
    val isAmavasya: Boolean,
    val isPurnima: Boolean,
    val isEkadashi: Boolean,
    val isSankranti: Boolean,
    val rashiIndex: Int, // Moon sign 0..11
    val moonRashiBn: String,
    val moonRashiEn: String,
    val observanceNoteBn: String,
    val observanceNoteEn: String,
    val calculationSource: String,
    val locationLabel: String
)

enum class FestivalCategory(val labelBn: String, val labelEn: String) {
    MAJOR_PUJA("প্রধান পূজা", "Major Puja"),
    EKADASHI_VRATA("একাদশী ও ব্রত", "Ekadashi & Vrata"),
    CULTURAL("সংস্কৃতি ও নববর্ষ", "Cultural"),
    NATIONAL("জাতীয় দিবস", "National"),
    OTHER("অন্যান্য", "Other")
}

data class FestivalItem(
    val id: String,
    val gregYear: Int,
    val gregMonth: Int, // 1..12
    val gregDay: Int,
    val titleBn: String,
    val titleEn: String,
    val descriptionBn: String,
    val descriptionEn: String,
    val category: FestivalCategory,
    val bengaliDateLabelBn: String,
    val bengaliDateLabelEn: String,
    val isDerivedFromAstronomicalPanjika: Boolean = true
)

enum class ZodiacSign(
    val index: Int,
    val nameBn: String,
    val nameEn: String,
    val symbol: String,
    val dateRangeBn: String,
    val dateRangeEn: String
) {
    MESH(0, "মেষ", "Aries", "♈", "বৈশাখ", "Mid Apr – Mid May"),
    BRISHABH(1, "বৃষ", "Taurus", "♉", "জ্যৈষ্ঠ", "Mid May – Mid Jun"),
    MITHUN(2, "মিথুন", "Gemini", "♊", "আষাঢ়", "Mid Jun – Mid Jul"),
    KARKAT(3, "কর্কট", "Cancer", "♋", "শ্রাবণ", "Mid Jul – Mid Aug"),
    SINGHA(4, "সিংহ", "Leo", "♌", "ভাদ্র", "Mid Aug – Mid Sep"),
    KANYA(5, "কন্যা", "Virgo", "♍", "আশ্বিন", "Mid Sep – Mid Oct"),
    TULA(6, "তুলা", "Libra", "♎", "কার্তিক", "Mid Oct – Mid Nov"),
    BRISCHIK(7, "বৃশ্চিক", "Scorpio", "♏", "অগ্রহায়ণ", "Mid Nov – Mid Dec"),
    DHANU(8, "ধনু", "Sagittarius", "♐", "পৌষ", "Mid Dec – Mid Jan"),
    MAKAR(9, "মকর", "Capricorn", "♑", "মাঘ", "Mid Jan – Mid Feb"),
    KUMBHA(10, "কুম্ভ", "Aquarius", "♒", "ফাল্গুন", "Mid Feb – Mid Mar"),
    MEEN(11, "মীন", "Pisces", "♓", "চৈত্র", "Mid Mar – Mid Apr")
}

data class RashifalReading(
    val sign: ZodiacSign,
    val summaryBn: String,
    val summaryEn: String,
    val luckyColorBn: String,
    val luckyColorEn: String,
    val luckyNumber: Int,
    val luckyDirectionBn: String,
    val luckyDirectionEn: String,
    val score: Int // 3..5 stars
)

enum class MuhuratCategory(val labelBn: String, val labelEn: String) {
    MARRIAGE("বিবাহ শুভক্ষণ", "Marriage Muhurat"),
    ANNAPRASHAN("অন্নপ্রাশন", "Annaprashan"),
    GRIHA_PRAVESH("গৃহপ্রবেশ", "Griha Pravesh")
}

data class MuhuratItem(
    val gregYear: Int,
    val gregMonth: Int,
    val gregDay: Int,
    val bengaliDateBn: String,
    val bengaliDateEn: String,
    val tithiBn: String,
    val tithiEn: String,
    val nakshatraBn: String,
    val nakshatraEn: String,
    val weekdayBn: String,
    val weekdayEn: String,
    val category: MuhuratCategory,
    val windowNoteBn: String,
    val windowNoteEn: String
)

data class QuoteItem(
    val textBn: String,
    val textEn: String,
    val authorBn: String,
    val authorEn: String
)

enum class PersonalEventType(val labelBn: String, val labelEn: String) {
    BIRTHDAY("জন্মদিন", "Birthday"),
    ANNIVERSARY("বিবাহবার্ষিকী", "Anniversary"),
    PUJA("পূজা / ব্রত", "Puja / Vrata"),
    PERSONAL("ব্যক্তিগত কাজ", "Personal Event")
}

data class CalendarDayCell(
    val gregYear: Int,
    val gregMonth: Int,
    val gregDay: Int,
    val inDisplayedMonth: Boolean,
    val isToday: Boolean,
    val bengaliDay: Int,
    val bengaliMonthIdx: Int,
    val isAmavasya: Boolean,
    val isPurnima: Boolean,
    val isEkadashi: Boolean,
    val isSankranti: Boolean,
    val festivalTitles: List<String>,
    val hasPersonalEvent: Boolean,
    val tithiNameBn: String = "",
    val tithiNameEn: String = "",
    val tithiEndTime: String = "",
    val nakshatraNameBn: String = "",
    val nakshatraNameEn: String = "",
    val isMajorHoliday: Boolean = false
)

enum class SpecialTithiType(val labelBn: String, val labelEn: String) {
    EKADASHI("একাদশী", "Ekadashi"),
    PURNIMA("পূর্ণিমা", "Purnima"),
    AMAVASYA("অমাবস্যা", "Amavasya")
}

data class TithiTimingWindow(
    val id: String,
    val type: SpecialTithiType,
    val titleBn: String,
    val titleEn: String,
    val startYear: Int,
    val startMonth: Int,
    val startDay: Int,
    val startTimeBn: String,
    val startTimeEn: String,
    val startWeekdayBn: String,
    val startWeekdayEn: String,
    val startBengaliDateBn: String,
    val startBengaliDateEn: String,
    val startMillis: Long,
    val endYear: Int,
    val endMonth: Int,
    val endDay: Int,
    val endTimeBn: String,
    val endTimeEn: String,
    val endWeekdayBn: String,
    val endWeekdayEn: String,
    val endBengaliDateBn: String,
    val endBengaliDateEn: String,
    val endMillis: Long,
    val durationBn: String,
    val durationEn: String,
    val isOngoingNow: Boolean
)
