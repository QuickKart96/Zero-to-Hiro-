package com.example.kalchakra.astro

import com.example.kalchakra.model.BengaliDateInfo
import com.example.kalchakra.model.LocationOption
import com.example.kalchakra.model.PanjikaDay
import com.example.kalchakra.model.SpecialTithiType
import com.example.kalchakra.model.TithiTimingWindow
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.*

/**
 * Genuine on-device astronomical Panchang & Bengali solar calendar calculator.
 * Uses Jean Meeus solar/lunar longitude series with Lahiri (Chitrapaksha) Ayanamsa.
 * All computations honor the selected location latitude, longitude, and timezone.
 */
object PanjikaEngine {

    const val CALCULATION_SOURCE = "Lahiri Ayanamsa • Meeus Solar/Lunar Ephemeris"

    val LOCATIONS: List<LocationOption> = listOf(
        LocationOption("kolkata", "কলকাতা", "Kolkata", "পশ্চিমবঙ্গ, ভারত", "West Bengal, India", 22.5726, 88.3639, "Asia/Kolkata"),
        LocationOption("howrah", "হাওড়া", "Howrah", "পশ্চিমবঙ্গ, ভারত", "West Bengal, India", 22.5958, 88.2636, "Asia/Kolkata"),
        LocationOption("siliguri", "শিলিগুড়ি", "Siliguri", "পশ্চিমবঙ্গ, ভারত", "West Bengal, India", 26.7271, 88.3953, "Asia/Kolkata"),
        LocationOption("durgapur", "দুর্গাপুর", "Durgapur", "পশ্চিমবঙ্গ, ভারত", "West Bengal, India", 23.5204, 87.3119, "Asia/Kolkata"),
        LocationOption("asansol", "আসানসোল", "Asansol", "পশ্চিমবঙ্গ, ভারত", "West Bengal, India", 23.6739, 86.9524, "Asia/Kolkata"),
        LocationOption("agartala", "আগরতলা", "Agartala", "ত্রিপুরা, ভারত", "Tripura, India", 23.8315, 91.2868, "Asia/Kolkata"),
        LocationOption("dhaka", "ঢাকা", "Dhaka", "বাংলাদেশ", "Bangladesh", 23.8103, 90.4125, "Asia/Dhaka"),
        LocationOption("delhi", "নয়াদিল্লি", "New Delhi", "ভারত", "India", 28.6139, 77.2090, "Asia/Kolkata"),
        LocationOption("mumbai", "মুম্বাই", "Mumbai", "মহারাষ্ট্র, ভারত", "Maharashtra, India", 19.0760, 72.8777, "Asia/Kolkata"),
        LocationOption("bengaluru", "বেঙ্গালুরু", "Bengaluru", "কর্ণাটক, ভারত", "Karnataka, India", 12.9716, 77.5946, "Asia/Kolkata"),
        LocationOption("london", "লন্ডন", "London", "যুক্তরাজ্য", "United Kingdom", 51.5072, -0.1276, "Europe/London"),
        LocationOption("newyork", "নিউ ইয়র্ক", "New York", "যুক্তরাষ্ট্র", "United States", 40.7128, -74.0060, "America/New_York")
    )

    val BENGALI_MONTHS_BN = listOf(
        "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
        "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"
    )
    val BENGALI_MONTHS_EN = listOf(
        "Boishakh", "Jyoishtho", "Asharh", "Shrabon", "Bhadro", "Ashwin",
        "Kartik", "Ogrohayon", "Poush", "Magh", "Falgun", "Chaitro"
    )
    val SEASONS_BN = listOf("গ্রীষ্ম", "গ্রীষ্ম", "বর্ষা", "বর্ষা", "শরৎ", "শরৎ", "হেমন্ত", "হেমন্ত", "শীত", "শীত", "বসন্ত", "বসন্ত")
    val SEASONS_EN = listOf("Summer", "Summer", "Monsoon", "Monsoon", "Autumn", "Autumn", "Late Autumn", "Late Autumn", "Winter", "Winter", "Spring", "Spring")

    val WEEKDAYS_BN = listOf("রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার")
    val WEEKDAYS_EN = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

    private val TITHI_NAMES_BN = listOf(
        "প্রতিপদ", "দ্বিতীয়া", "তৃতীয়া", "চতুর্থী", "পঞ্চমী", "ষষ্ঠী", "সপ্তমী", "অষ্টমী",
        "নবমী", "দশমী", "একাদশী", "দ্বাদশী", "ত্রয়োদশী", "চতুর্দশী", "পূর্ণিমা",
        "প্রতিপদ", "দ্বিতীয়া", "তৃতীয়া", "চতুর্থী", "পঞ্চমী", "ষষ্ঠী", "সপ্তমী", "অষ্টমী",
        "নবমী", "দশমী", "একাদশী", "দ্বাদশী", "ত্রয়োদশী", "চতুর্দশী", "অমাবস্যা"
    )
    private val TITHI_NAMES_EN = listOf(
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami", "Shashthi", "Saptami", "Ashtami",
        "Navami", "Dashami", "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Purnima",
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami", "Shashthi", "Saptami", "Ashtami",
        "Navami", "Dashami", "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Amavasya"
    )

    private val NAKSHATRA_BN = listOf(
        "অশ্বিনী", "ভরণী", "কৃত্তিকা", "রোহিণী", "মৃগশিরা", "আর্দ্রা", "পুনর্বসু", "পুষ্যা", "অশ্লেষা",
        "মঘা", "পূর্বফল্গুনী", "উত্তরফল্গুনী", "হস্তা", "চিত্রা", "স্বাতী", "বিশাখা", "অনুরাধা", "জ্যেষ্ঠা",
        "মূলা", "পূর্বাষাঢ়া", "উত্তরাষাঢ়া", "শ্রবণা", "ধনিষ্ঠা", "শতভিষা", "পূর্বভাদ্রপদ", "উত্তরভাদ্রপদ", "রেবতী"
    )
    private val NAKSHATRA_EN = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra", "Punarvasu", "Pushya", "Ashlesha",
        "Magha", "Purva Phalguni", "Uttara Phalguni", "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha",
        "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishta", "Shatabhisha", "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"
    )

    private val YOGA_BN = listOf(
        "বিষ্কম্ভ", "প্রীতি", "আয়ুষ্মান", "সৌভাগ্য", "শোভন", "অতিগণ্ড", "সুকর্মা", "ধৃতি", "শূল",
        "গণ্ড", "বৃদ্ধি", "ধ্রুব", "ব্যাঘাত", "হর্ষণ", "বজ্র", "সিদ্ধি", "ব্যতীপাত", "বরীয়ান",
        "পরিঘ", "শিব", "সিদ্ধ", "সাধ্য", "শুভ", "শুক্ল", "ব্রহ্ম", "ঐন্দ্র", "বৈধৃতি"
    )
    private val YOGA_EN = listOf(
        "Vishkambha", "Priti", "Ayushman", "Saubhagya", "Shobhana", "Atiganda", "Sukarma", "Dhriti", "Shula",
        "Ganda", "Vriddhi", "Dhruva", "Vyaghata", "Harshana", "Vajra", "Siddhi", "Vyatipata", "Variyan",
        "Parigha", "Shiva", "Siddha", "Sadhya", "Shubha", "Shukla", "Brahma", "Indra", "Vaidhriti"
    )

    private val KARANA_BN = listOf("বব", "বালব", "কৌলব", "তৈতিল", "গর", "বণিজ", "বিষ্টি", "শকুনি", "চতুষ্পাদ", "নাগ", "কিন্তুঘ্ন")
    private val KARANA_EN = listOf("Bava", "Balava", "Kaulava", "Taitila", "Gara", "Vanija", "Vishti", "Shakuni", "Chatushpada", "Naga", "Kimstughna")

    private val RASHI_BN = listOf("মেষ", "বৃষ", "মিথুন", "কর্কট", "সিংহ", "কন্যা", "তুলা", "বৃশ্চিক", "ধনু", "মকর", "কুম্ভ", "মীন")
    private val RASHI_EN = listOf("Mesh (Aries)", "Brishabh (Taurus)", "Mithun (Gemini)", "Karkat (Cancer)", "Singha (Leo)", "Kanya (Virgo)", "Tula (Libra)", "Brischik (Scorpio)", "Dhanu (Sagittarius)", "Makar (Capricorn)", "Kumbha (Aquarius)", "Meen (Pisces)")

    fun toBengaliDigits(input: String): String {
        val bn = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        return buildString(input.length) {
            for (ch in input) {
                if (ch in '0'..'9') append(bn[ch - '0']) else append(ch)
            }
        }
    }

    fun toBengaliDigits(number: Int): String = toBengaliDigits(number.toString())

    fun normalizeDeg(deg: Double): Double {
        var r = deg % 360.0
        if (r < 0.0) r += 360.0
        return r
    }

    fun julianDay(year: Int, month: Int, day: Int, hourUtc: Double): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + a / 4
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + hourUtc / 24.0 + b - 1524.5
    }

    /** Lahiri (Chitrapaksha) Ayanamsa in degrees */
    fun lahiriAyanamsa(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        return 23.853055 + 1.396042 * t + 0.000308 * t * t
    }

    /** Tropical ecliptic longitude of the Sun (degrees) */
    fun sunLongitudeTropical(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val l0 = normalizeDeg(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
        val m = normalizeDeg(357.52911 + 35999.05029 * t - 0.0001537 * t * t)
        val mr = Math.toRadians(m)
        val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(mr) +
            (0.019993 - 0.000101 * t) * sin(2 * mr) +
            0.000289 * sin(3 * mr)
        val omega = Math.toRadians(125.04 - 1934.136 * t)
        return normalizeDeg(l0 + c - 0.00569 - 0.00478 * sin(omega))
    }

    fun sunLongitudeSidereal(jd: Double): Double = normalizeDeg(sunLongitudeTropical(jd) - lahiriAyanamsa(jd))

    /** Tropical ecliptic longitude of the Moon (Meeus Ch.47 main terms) */
    fun moonLongitudeTropical(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val lp = normalizeDeg(218.3164477 + 481267.88123421 * t - 0.0015786 * t * t)
        val d = Math.toRadians(normalizeDeg(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t))
        val m = Math.toRadians(normalizeDeg(357.5291092 + 35999.0502909 * t - 0.0001536 * t * t))
        val mp = Math.toRadians(normalizeDeg(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t))
        val f = Math.toRadians(normalizeDeg(93.2720950 + 483202.0175233 * t - 0.0036539 * t * t))
        val e = 1.0 - 0.002516 * t

        val sumL =
            6.288774 * sin(mp) +
                1.274027 * sin(2 * d - mp) +
                0.658314 * sin(2 * d) +
                0.213618 * sin(2 * mp) -
                0.185116 * e * sin(m) -
                0.114332 * sin(2 * f) +
                0.058793 * sin(2 * d - 2 * mp) +
                0.057066 * e * sin(2 * d - m - mp) +
                0.053322 * sin(2 * d + mp) +
                0.045758 * e * sin(2 * d - m) -
                0.040923 * e * sin(m - mp) -
                0.034720 * sin(d) -
                0.030383 * e * sin(m + mp) +
                0.015327 * sin(2 * d - 2 * f)

        return normalizeDeg(lp + sumL)
    }

    fun moonLongitudeSidereal(jd: Double): Double = normalizeDeg(moonLongitudeTropical(jd) - lahiriAyanamsa(jd))

    /** Compute local sunrise & sunset hours (0..24 local time) via NOAA formula */
    fun computeSunriseSunset(year: Int, month: Int, day: Int, loc: LocationOption): Pair<Double, Double> {
        val tz = TimeZone.getTimeZone(loc.timeZoneId)
        val cal = Calendar.getInstance(tz).apply { set(year, month - 1, day, 12, 0, 0) }
        val tzOffsetHours = tz.getOffset(cal.timeInMillis) / 3600000.0
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)

        val gamma = 2.0 * PI / 365.0 * (dayOfYear - 1)
        val eqTime = 229.18 * (0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma) -
            0.014615 * cos(2 * gamma) - 0.040849 * sin(2 * gamma))
        val decl = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma) -
            0.006758 * cos(2 * gamma) + 0.000907 * sin(2 * gamma) -
            0.002697 * cos(3 * gamma) + 0.00148 * sin(3 * gamma)

        val latRad = Math.toRadians(loc.latitude)
        val cosHa = (cos(Math.toRadians(90.833)) / (cos(latRad) * cos(decl))) - tan(latRad) * tan(decl)
        val clamped = cosHa.coerceIn(-1.0, 1.0)
        val haDeg = Math.toDegrees(acos(clamped))

        val solarNoonMin = 720.0 - 4.0 * loc.longitude - eqTime + tzOffsetHours * 60.0
        val sunriseHours = (solarNoonMin - 4.0 * haDeg) / 60.0
        val sunsetHours = (solarNoonMin + 4.0 * haDeg) / 60.0
        return sunriseHours to sunsetHours
    }

    /** Compute approximate Moonrise & Moonset local hours (0..24) from lunar phase & elongation */
    private fun computeMoonriseMoonset(sunriseHr: Double, sunsetHr: Double, elongationDeg: Double): Pair<Double, Double> {
        val phaseFrac = normalizeDeg(elongationDeg) / 360.0
        val riseHr = (sunriseHr + phaseFrac * 24.0) % 24.0
        val setHr = (sunsetHr + phaseFrac * 24.0) % 24.0
        return riseHr to setHr
    }

    fun formatLocalHour(hourDec: Double, useBengaliDigits: Boolean): String {
        val totalMin = ((hourDec % 24.0 + 24.0) % 24.0 * 60.0).roundToInt()
        val h24 = (totalMin / 60) % 24
        val m = totalMin % 60
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        val period = if (useBengaliDigits) {
            when {
                h24 < 5 -> "রাত"
                h24 < 12 -> "সকাল"
                h24 < 16 -> "দুপুর"
                h24 < 19 -> "বিকাল"
                else -> "রাত"
            }
        } else {
            if (h24 >= 12) "PM" else "AM"
        }
        val timeRaw = String.format(Locale.US, "%d:%02d", h12, m)
        return if (useBengaliDigits) "$period ${toBengaliDigits(timeRaw)}" else "$timeRaw $period"
    }

    /** Convert Gregorian date to astronomical Bengali Solar Date (West Bengal Surya Siddhanta / Sidereal rule) */
    fun computeBengaliDate(year: Int, month: Int, day: Int, loc: LocationOption): BengaliDateInfo {
        val tz = TimeZone.getTimeZone(loc.timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            set(year, month - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzOffset = tz.getOffset(cal.timeInMillis) / 3600000.0
        val (sunriseHr, _) = computeSunriseSunset(year, month, day, loc)
        val jdToday = julianDay(year, month, day, sunriseHr - tzOffset)
        val sunLon = sunLongitudeSidereal(jdToday)
        val rashiIdx = (sunLon / 30.0).toInt().coerceIn(0, 11)

        // Check if today is a Sankranti (rashi changed since previous sunrise)
        val sunLonPrev = sunLongitudeSidereal(jdToday - 1.0)
        val rashiPrev = (sunLonPrev / 30.0).toInt().coerceIn(0, 11)
        val isSankranti = rashiIdx != rashiPrev

        // Walk backward up to 34 days to find exact day 1 of this solar month
        var bnDay = 1
        var checkJd = jdToday - 1.0
        while (bnDay < 34) {
            val prevLon = sunLongitudeSidereal(checkJd)
            val pIdx = (prevLon / 30.0).toInt().coerceIn(0, 11)
            if (pIdx != rashiIdx) break
            bnDay += 1
            checkJd -= 1.0
        }

        // Bangabda year: switches at Mesha Sankranti (~April 14)
        val bnYear = if (month > 4 || (month == 4 && rashiIdx == 0 && day >= 10) || (month == 4 && rashiIdx < 11)) {
            year - 593
        } else {
            year - 594
        }

        val dayOfWeekIdx = (cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
        return BengaliDateInfo(
            year = bnYear,
            monthIndex = rashiIdx,
            day = bnDay,
            monthNameBn = BENGALI_MONTHS_BN[rashiIdx],
            monthNameEn = BENGALI_MONTHS_EN[rashiIdx],
            seasonBn = SEASONS_BN[rashiIdx],
            seasonEn = SEASONS_EN[rashiIdx],
            weekdayBn = WEEKDAYS_BN[dayOfWeekIdx],
            weekdayEn = WEEKDAYS_EN[dayOfWeekIdx],
            isSankranti = isSankranti
        )
    }

    /** Compute full Panjika details for a given Gregorian date and location */
    fun computePanjika(year: Int, month: Int, day: Int, loc: LocationOption): PanjikaDay {
        val tz = TimeZone.getTimeZone(loc.timeZoneId)
        val cal = Calendar.getInstance(tz).apply { set(year, month - 1, day, 12, 0, 0) }
        val tzOffset = tz.getOffset(cal.timeInMillis) / 3600000.0
        val (sunriseHr, sunsetHr) = computeSunriseSunset(year, month, day, loc)
        val jdSunrise = julianDay(year, month, day, sunriseHr - tzOffset)

        val sunSid = sunLongitudeSidereal(jdSunrise)
        val moonSid = moonLongitudeSidereal(jdSunrise)
        val elong = normalizeDeg(moonSid - sunSid)

        val tithiIdx = (elong / 12.0).toInt().coerceIn(0, 29)
        val nakshatraIdx = (moonSid / (360.0 / 27.0)).toInt().coerceIn(0, 26)
        val yogaIdx = (normalizeDeg(sunSid + moonSid) / (360.0 / 27.0)).toInt().coerceIn(0, 26)
        val halfTithiIdx = (elong / 6.0).toInt().coerceIn(0, 59)
        val karanaIdx = when {
            halfTithiIdx == 0 -> 10 // Kimstughna
            halfTithiIdx >= 57 -> halfTithiIdx - 50 // Shakuni(7), Chatushpada(8), Naga(9)
            else -> (halfTithiIdx - 1) % 7
        }

        val tithiEndHr = findTransitionHour(jdSunrise, tzOffset, sunriseHr) { jd ->
            (normalizeDeg(moonLongitudeSidereal(jd) - sunLongitudeSidereal(jd)) / 12.0).toInt() != tithiIdx
        }
        val nakEndHr = findTransitionHour(jdSunrise, tzOffset, sunriseHr) { jd ->
            (moonLongitudeSidereal(jd) / (360.0 / 27.0)).toInt() != nakshatraIdx
        }

        val (moonriseHr, moonsetHr) = computeMoonriseMoonset(sunriseHr, sunsetHr, elong)
        val bnDate = computeBengaliDate(year, month, day, loc)
        val isShukla = tithiIdx < 15
        val isAmavasya = tithiIdx == 29
        val isPurnima = tithiIdx == 14
        val isEkadashi = tithiIdx == 10 || tithiIdx == 25
        val rashiIdx = (moonSid / 30.0).toInt().coerceIn(0, 11)

        val obsBn = buildString {
            if (isAmavasya) append("অমাবস্যা তিথি • ")
            if (isPurnima) append("পূর্ণিমা তিথি • ")
            if (isEkadashi) append("একাদশী ব্রত • ")
            if (bnDate.isSankranti) append("${bnDate.monthNameBn} সংক্রান্তি • ")
            append(if (isShukla) "শুক্লপক্ষের শুভ কাল" else "কৃষ্ণপক্ষের পবিত্র তিথি")
        }
        val obsEn = buildString {
            if (isAmavasya) append("Amavasya • ")
            if (isPurnima) append("Purnima • ")
            if (isEkadashi) append("Ekadashi Vrata • ")
            if (bnDate.isSankranti) append("${bnDate.monthNameEn} Sankranti • ")
            append(if (isShukla) "Shukla Paksha" else "Krishna Paksha")
        }

        return PanjikaDay(
            gregYear = year,
            gregMonth = month,
            gregDay = day,
            bengaliDate = bnDate,
            tithiNumber = tithiIdx + 1,
            tithiNameBn = TITHI_NAMES_BN[tithiIdx],
            tithiNameEn = TITHI_NAMES_EN[tithiIdx],
            tithiEndTime = tithiEndHr,
            pakshaBn = if (isShukla) "শুক্লপক্ষ" else "কৃষ্ণপক্ষ",
            pakshaEn = if (isShukla) "Shukla Paksha" else "Krishna Paksha",
            nakshatraIndex = nakshatraIdx,
            nakshatraNameBn = NAKSHATRA_BN[nakshatraIdx],
            nakshatraNameEn = NAKSHATRA_EN[nakshatraIdx],
            nakshatraEndTime = nakEndHr,
            yogaNameBn = YOGA_BN[yogaIdx],
            yogaNameEn = YOGA_EN[yogaIdx],
            karanaNameBn = KARANA_BN[karanaIdx.coerceIn(0, 10)],
            karanaNameEn = KARANA_EN[karanaIdx.coerceIn(0, 10)],
            sunriseTime = formatLocalHour(sunriseHr, false),
            sunsetTime = formatLocalHour(sunsetHr, false),
            moonriseTime = formatLocalHour(moonriseHr, false),
            moonsetTime = formatLocalHour(moonsetHr, false),
            isAmavasya = isAmavasya,
            isPurnima = isPurnima,
            isEkadashi = isEkadashi,
            isSankranti = bnDate.isSankranti,
            rashiIndex = rashiIdx,
            moonRashiBn = RASHI_BN[rashiIdx],
            moonRashiEn = RASHI_EN[rashiIdx],
            observanceNoteBn = obsBn,
            observanceNoteEn = obsEn,
            calculationSource = CALCULATION_SOURCE,
            locationLabel = "${loc.nameEn}, ${loc.regionEn}"
        )
    }

    /** Find approximate ending clock time within next 30 hours using hourly scan + bisection */
    private fun findTransitionHour(
        jdStart: Double,
        tzOffsetHr: Double,
        startLocalHr: Double,
        changed: (Double) -> Boolean
    ): String {
        var prevJd = jdStart
        var h = 1.0
        while (h <= 30.0) {
            val curJd = jdStart + h / 24.0
            if (changed(curJd)) {
                var lo = prevJd
                var hi = curJd
                repeat(8) {
                    val mid = (lo + hi) * 0.5
                    if (changed(mid)) hi = mid else lo = mid
                }
                val deltaHr = ((lo + hi) * 0.5 - jdStart) * 24.0
                val localHr = (startLocalHr + deltaHr) % 24.0
                return if (deltaHr >= 24.0) {
                    "${formatLocalHour(localHr, false)} (+1)"
                } else {
                    formatLocalHour(localHr, false)
                }
            }
            prevJd = curJd
            h += 1.0
        }
        return "Full Day"
    }

    fun getTodayTuple(loc: LocationOption): Triple<Int, Int, Int> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(loc.timeZoneId))
        return Triple(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
    }

    fun getDaysInGregorianMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun getFirstWeekdayOfGregorianMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Sunday
    }

    /** Convert Julian Day (UTC) to epoch milliseconds */
    private fun jdToEpochMillis(jd: Double): Long = ((jd - 2440587.5) * 86_400_000.0).roundToLong()

    /** Convert epoch milliseconds to Julian Day (UTC) */
    private fun epochMillisToJd(millis: Long): Double = millis / 86_400_000.0 + 2440587.5

    /** True geocentric Moon-Sun elongation in degrees [0, 360) */
    private fun elongationAtJd(jd: Double): Double =
        normalizeDeg(moonLongitudeTropical(jd) - sunLongitudeTropical(jd))

    /** Check whether targetDeg (0..360) was crossed going forward from prevDeg to curDeg */
    private fun crossedForward(prevDeg: Double, curDeg: Double, targetDeg: Double): Boolean {
        val diffTotal = normalizeDeg(curDeg - prevDeg)
        if (diffTotal > 180.0) return false
        val diffToTarget = normalizeDeg(targetDeg - prevDeg)
        return diffToTarget > 0.0 && diffToTarget <= diffTotal
    }

    /** Bisect exact Julian Day when Moon-Sun elongation equals targetDeg inside [jdLo, jdHi] */
    private fun bisectElongationCrossing(jdLoInit: Double, jdHiInit: Double, targetDeg: Double): Double {
        var lo = jdLoInit
        var hi = jdHiInit
        repeat(18) {
            val mid = (lo + hi) * 0.5
            val eMid = elongationAtJd(mid)
            val delta = normalizeDeg(eMid - targetDeg)
            // If delta < 180, mid is at or past targetDeg
            if (delta < 180.0) hi = mid else lo = mid
        }
        return (lo + hi) * 0.5
    }

    /**
     * Computes exact start (লাগছে) and end (ছাড়ছে) timestamps for every Ekadashi, Purnima,
     * and Amavasya over the next [daysAhead] days for the chosen location and timezone.
     */
    fun computeSpecialTithiWindows(
        loc: LocationOption,
        daysAhead: Int = 370
    ): List<TithiTimingWindow> {
        val tz = TimeZone.getTimeZone(loc.timeZoneId)
        val nowMillis = System.currentTimeMillis()
        // Start scanning 2 days back so any currently ongoing tithi is accurately captured
        val startJd = epochMillisToJd(nowMillis) - 2.0
        val endJd = startJd + daysAhead + 2.0
        val stepDays = 2.0 / 24.0 // 2-hour scan step guarantees zero missed crossings

        data class CrossingEvent(val jd: Double, val angle: Int)

        val targets = listOf(
            120, 132, // Shukla Ekadashi start -> end
            168, 180, // Purnima start -> end
            300, 312, // Krishna Ekadashi start -> end
            348, 0    // Amavasya start -> end
        )

        val crossings = mutableListOf<CrossingEvent>()
        var prevJd = startJd
        var prevElong = elongationAtJd(prevJd)
        var curJd = prevJd + stepDays

        while (curJd <= endJd) {
            val curElong = elongationAtJd(curJd)
            for (angle in targets) {
                if (crossedForward(prevElong, curElong, angle.toDouble())) {
                    val exactJd = bisectElongationCrossing(prevJd, curJd, angle.toDouble())
                    crossings.add(CrossingEvent(exactJd, angle))
                }
            }
            prevJd = curJd
            prevElong = curElong
            curJd += stepDays
        }

        val results = mutableListOf<TithiTimingWindow>()
        var i = 0
        while (i < crossings.size) {
            val start = crossings[i]
            val expectedEndAngle = when (start.angle) {
                120 -> 132
                168 -> 180
                300 -> 312
                348 -> 0
                else -> -1
            }
            if (expectedEndAngle == -1) {
                i++
                continue
            }
            val end = crossings.drop(i + 1).firstOrNull { it.angle == expectedEndAngle && it.jd - start.jd < 2.2 }
            if (end != null) {
                val startMs = jdToEpochMillis(start.jd)
                val endMs = jdToEpochMillis(end.jd)
                // Keep ongoing or upcoming windows only
                if (endMs >= nowMillis) {
                    val (type, titleBn, titleEn) = when (start.angle) {
                        120 -> Triple(SpecialTithiType.EKADASHI, "শুক্লপক্ষ একাদশী", "Shukla Paksha Ekadashi")
                        300 -> Triple(SpecialTithiType.EKADASHI, "কৃষ্ণপক্ষ একাদশী", "Krishna Paksha Ekadashi")
                        168 -> Triple(SpecialTithiType.PURNIMA, "পূর্ণিমা তিথি", "Purnima (Full Moon)")
                        else -> Triple(SpecialTithiType.AMAVASYA, "অমাবস্যা তিথি", "Amavasya (New Moon)")
                    }

                    val sCal = Calendar.getInstance(tz).apply { timeInMillis = startMs }
                    val eCal = Calendar.getInstance(tz).apply { timeInMillis = endMs }

                    val sy = sCal.get(Calendar.YEAR)
                    val sm = sCal.get(Calendar.MONTH) + 1
                    val sd = sCal.get(Calendar.DAY_OF_MONTH)
                    val sHr = sCal.get(Calendar.HOUR_OF_DAY) + sCal.get(Calendar.MINUTE) / 60.0
                    val sBnInfo = computeBengaliDate(sy, sm, sd, loc)

                    val ey = eCal.get(Calendar.YEAR)
                    val em = eCal.get(Calendar.MONTH) + 1
                    val ed = eCal.get(Calendar.DAY_OF_MONTH)
                    val eHr = eCal.get(Calendar.HOUR_OF_DAY) + eCal.get(Calendar.MINUTE) / 60.0
                    val eBnInfo = computeBengaliDate(ey, em, ed, loc)

                    val totalMins = ((endMs - startMs) / 60_000L).toInt().coerceAtLeast(1)
                    val durHr = totalMins / 60
                    val durMin = totalMins % 60
                    val durationBn = "${toBengaliDigits(durHr)} ঘণ্টা ${toBengaliDigits(durMin)} মিনিট"
                    val durationEn = "${durHr}h ${durMin}m"

                    val monthTagBn = if (start.angle == 168 || start.angle == 348) {
                        "${sBnInfo.monthNameBn} $titleBn"
                    } else {
                        "${sBnInfo.monthNameBn} $titleBn"
                    }
                    val monthTagEn = "${sBnInfo.monthNameEn} $titleEn"

                    results.add(
                        TithiTimingWindow(
                            id = "${type.name}_${start.angle}_$startMs",
                            type = type,
                            titleBn = monthTagBn,
                            titleEn = monthTagEn,
                            startYear = sy,
                            startMonth = sm,
                            startDay = sd,
                            startTimeBn = formatLocalHour(sHr, true),
                            startTimeEn = formatLocalHour(sHr, false),
                            startWeekdayBn = sBnInfo.weekdayBn,
                            startWeekdayEn = sBnInfo.weekdayEn,
                            startBengaliDateBn = "${toBengaliDigits(sBnInfo.day)} ${sBnInfo.monthNameBn}",
                            startBengaliDateEn = "${sBnInfo.day} ${sBnInfo.monthNameEn}",
                            startMillis = startMs,
                            endYear = ey,
                            endMonth = em,
                            endDay = ed,
                            endTimeBn = formatLocalHour(eHr, true),
                            endTimeEn = formatLocalHour(eHr, false),
                            endWeekdayBn = eBnInfo.weekdayBn,
                            endWeekdayEn = eBnInfo.weekdayEn,
                            endBengaliDateBn = "${toBengaliDigits(eBnInfo.day)} ${eBnInfo.monthNameBn}",
                            endBengaliDateEn = "${eBnInfo.day} ${eBnInfo.monthNameEn}",
                            endMillis = endMs,
                            durationBn = durationBn,
                            durationEn = durationEn,
                            isOngoingNow = nowMillis in startMs..endMs
                        )
                    )
                }
            }
            i++
        }
        return results
    }
}
