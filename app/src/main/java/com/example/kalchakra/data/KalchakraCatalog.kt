package com.example.kalchakra.data

import com.example.kalchakra.astro.PanjikaEngine
import com.example.kalchakra.model.*
import java.util.Calendar
import java.util.TimeZone

/**
 * Generates yearly Bengali festivals, Muhurat candidate days, daily Rashifal,
 * and curated Bengali quotes backed by PanjikaEngine astronomical dates.
 */
object KalchakraCatalog {

    val GREG_MONTHS_BN = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )
    val GREG_MONTHS_EN = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val QUOTES: List<QuoteItem> = listOf(
        QuoteItem(
            "আলোর পথযাত্রী হও, অন্ধকারকে ভয় পেয়ো না।",
            "Walk the path of light; do not fear the darkness.",
            "রবীন্দ্রনাথ ঠাকুর", "Rabindranath Tagore"
        ),
        QuoteItem(
            "ওঠো, জাগো, এবং লক্ষ্য পূরণ না হওয়া পর্যন্ত থেমো না।",
            "Arise, awake, and stop not till the goal is reached.",
            "স্বামী বিবেকানন্দ", "Swami Vivekananda"
        ),
        QuoteItem(
            "সময় বহিয়া যায়, নদীর স্রোতের প্রায়—তাই প্রতিটি মুহূর্তকে সার্থক করো।",
            "Time flows like a river; make every moment meaningful.",
            "বাংলা প্রবাদ", "Bengali Proverb"
        ),
        QuoteItem(
            "বিশ্বজুড়ে আজ শান্তি আসুক, সবার মনে জাগুক শুভ চেতনা।",
            "May peace embrace the world and awaken goodness in every heart.",
            "কাজী নজরুল ইসলাম", "Kazi Nazrul Islam"
        ),
        QuoteItem(
            "যত মত, তত পথ—সকলকেই শ্রদ্ধা করো।",
            "As many faiths, so many paths—respect them all.",
            "শ্রী রামকৃষ্ণ", "Sri Ramakrishna"
        ),
        QuoteItem(
            "বিদ্যা, বিনয় এবং পরিশ্রমই মানুষের শ্রেষ্ঠ অলংকার।",
            "Knowledge, humility, and perseverance are humanity's finest ornaments.",
            "ঈশ্বরচন্দ্র বিদ্যাসাগর", "Ishwar Chandra Vidyasagar"
        ),
        QuoteItem(
            "যেথায় থাকে সবার অধম দীনের হতে দীন, সেইখানে যে চরণ তোমার রাজে।",
            "Where the humblest dwell, there grace resides.",
            "রবীন্দ্রনাথ ঠাকুর", "Rabindranath Tagore"
        )
    )

    fun getQuoteForDay(dayOfYear: Int): QuoteItem = QUOTES[dayOfYear % QUOTES.size]

    /** Cache computed yearly festival lists per (year, locationId) */
    private val festivalCache = mutableMapOf<String, List<FestivalItem>>()

    fun getFestivalsForYear(year: Int, loc: LocationOption): List<FestivalItem> {
        val key = "$year-${loc.id}"
        festivalCache[key]?.let { return it }

        val list = mutableListOf<FestivalItem>()
        val cal = Calendar.getInstance(TimeZone.getTimeZone(loc.timeZoneId))
        val daysInYear = if (cal.getActualMaximum(Calendar.DAY_OF_YEAR) >= 366 || isLeapYear(year)) 366 else 365

        fun addFest(
            id: String,
            panjika: PanjikaDay,
            bn: String, en: String,
            descBn: String, descEn: String,
            cat: FestivalCategory,
            astro: Boolean = true
        ) {
            if (list.any { it.id == id }) return
            val b = panjika.bengaliDate
            list.add(
                FestivalItem(
                    id = id,
                    gregYear = panjika.gregYear,
                    gregMonth = panjika.gregMonth,
                    gregDay = panjika.gregDay,
                    titleBn = bn,
                    titleEn = en,
                    descriptionBn = descBn,
                    descriptionEn = descEn,
                    category = cat,
                    bengaliDateLabelBn = "${PanjikaEngine.toBengaliDigits(b.day)} ${b.monthNameBn}",
                    bengaliDateLabelEn = "${b.day} ${b.monthNameEn}",
                    isDerivedFromAstronomicalPanjika = astro
                )
            )
        }

        // Fixed Gregorian observances
        val fixedMap = mapOf(
            Triple(year, 1, 1) to Triple("ইংরেজি নববর্ষ", "New Year's Day", FestivalCategory.OTHER),
            Triple(year, 1, 12) to Triple("বিবেকানন্দ জয়ন্তী", "Vivekananda Jayanti", FestivalCategory.CULTURAL),
            Triple(year, 1, 23) to Triple("নেতাজি জয়ন্তী", "Netaji Jayanti", FestivalCategory.NATIONAL),
            Triple(year, 1, 26) to Triple("প্রজাতন্ত্র দিবস", "Republic Day", FestivalCategory.NATIONAL),
            Triple(year, 8, 15) to Triple("স্বাধীনতা দিবস", "Independence Day", FestivalCategory.NATIONAL),
            Triple(year, 10, 2) to Triple("গান্ধী জয়ন্তী", "Gandhi Jayanti", FestivalCategory.NATIONAL),
            Triple(year, 12, 25) to Triple("বড়দিন (ক্রিসমাস)", "Christmas Day", FestivalCategory.OTHER)
        )

        val dayCursor = Calendar.getInstance(TimeZone.getTimeZone(loc.timeZoneId)).apply {
            set(year, Calendar.JANUARY, 1, 12, 0, 0)
        }

        repeat(daysInYear) {
            val gy = dayCursor.get(Calendar.YEAR)
            val gm = dayCursor.get(Calendar.MONTH) + 1
            val gd = dayCursor.get(Calendar.DAY_OF_MONTH)
            val p = PanjikaEngine.computePanjika(gy, gm, gd, loc)
            val bm = p.bengaliDate.monthIndex // 0=Boishakh .. 11=Chaitro
            val bd = p.bengaliDate.day
            val t = p.tithiNumber // 1..15 Shukla, 16..30 Krishna

            // Check fixed Gregorian observances
            fixedMap[Triple(gy, gm, gd)]?.let { (bn, en, cat) ->
                addFest("fixed_${gy}_${gm}_$gd", p, bn, en, "$en — ${p.bengaliDate.weekdayEn}", "$en observance", cat, astro = false)
            }

            // Key Bengali Solar dates
            if (bm == 0 && bd == 1) {
                addFest("poila_$gy", p, "পহেলা বৈশাখ (বাংলা নববর্ষ)", "Poila Boishakh (Bengali New Year)",
                    "শুভ নববর্ষ! নতুন বঙ্গাব্দের সূচনা।", "Start of the Bengali New Year (Mesha Sankranti).", FestivalCategory.CULTURAL)
            }
            if (bm == 0 && bd == 25) {
                addFest("rabindra_$gy", p, "রবীন্দ্র জয়ন্তী", "Rabindra Jayanti",
                    "বিশ্বকবি রবীন্দ্রনাথ ঠাকুরের জন্মোৎসব।", "Birth anniversary of Rabindranath Tagore.", FestivalCategory.CULTURAL)
            }
            if (bm == 9 && bd == 1) {
                addFest("makar_$gy", p, "মকর সংক্রান্তি / পৌষ পার্বণ", "Makar Sankranti / Poush Parbon",
                    "পৌষের বিদায় ও উত্তরায়ণ সংক্রান্তি পুণ্যস্নান।", "Solar ingress into Makara; traditional Poush Parbon.", FestivalCategory.CULTURAL)
            }

            // Key Astronomical Tithi-based Festivals (West Bengal lunar-solar mapping)
            if (bm == 2 && t == 2) {
                addFest("ratha_$gy", p, "রথযাত্রা", "Rath Yatra",
                    "আষাঢ় শুক্লা দ্বিতীয়া — জগন্নাথদেবের রথযাত্রা।", "Asharh Shukla Dwitiya — Chariot festival.", FestivalCategory.MAJOR_PUJA)
            }
            if ((bm == 3 || bm == 4) && t == 23 && list.none { it.id == "janma_$gy" }) {
                addFest("janma_$gy", p, "শ্রীকৃষ্ণ জন্মাষ্টমী", "Janmashtami",
                    "কৃষ্ণপক্ষের অষ্টমী তিথিতে ভগবান শ্রীকৃষ্ণের আবির্ভাব।", "Krishna Ashtami celebration.", FestivalCategory.MAJOR_PUJA)
            }
            if ((bm == 4 && t == 30) || (bm == 5 && t == 30 && gm == 9 && list.none { it.id == "mahalaya_$gy" })) {
                if (gm == 9 || (gm == 10 && gd <= 12)) {
                    addFest("mahalaya_$gy", p, "মহালয়া (পিতৃপক্ষ অবসান)", "Mahalaya",
                        "দেবীপক্ষের সূচনা ও চণ্ডীপাঠ।", "End of Pitru Paksha and dawn of Devi Paksha.", FestivalCategory.MAJOR_PUJA)
                }
            }
            if ((bm == 5 || (bm == 6 && gm == 10)) && t == 6) {
                addFest("shashthi_$gy", p, "মহাষষ্ঠী (দুর্গাপূজা)", "Maha Shashthi (Durga Puja)",
                    "দেবী দুর্গার বোধন, আমন্ত্রণ ও অধিবাস।", "Welcoming Goddess Durga.", FestivalCategory.MAJOR_PUJA)
            }
            if ((bm == 5 || (bm == 6 && gm == 10)) && t == 7) {
                addFest("saptami_$gy", p, "মহাসপ্তমী (দুর্গাপূজা)", "Maha Saptami",
                    "নবপত্রিকা স্নান ও মহাসপ্তমী পূজা।", "Nabapatrika bath and Saptami puja.", FestivalCategory.MAJOR_PUJA)
            }
            if ((bm == 5 || (bm == 6 && gm == 10)) && t == 8) {
                addFest("ashtami_$gy", p, "মহাষ্টমী ও সন্ধিপূজা", "Maha Ashtami",
                    "পুষ্পাঞ্জলি, কুমারী পূজা ও সন্ধিপূজা।", "Pushpanjali and sacred Sandhi Puja.", FestivalCategory.MAJOR_PUJA)
            }
            if ((bm == 5 || (bm == 6 && gm == 10)) && t == 9) {
                addFest("navami_$gy", p, "মহানবমী", "Maha Navami",
                    "মহা-আরতি ও নবমী বিহিত পূজা।", "Maha Navami rituals and arati.", FestivalCategory.MAJOR_PUJA)
            }
            if ((bm == 5 || (bm == 6 && gm == 10)) && t == 10) {
                addFest("dashami_$gy", p, "বিজয়া দশমী", "Bijoya Dashami",
                    "সিঁদুর খেলা, প্রতিমা নিরঞ্জন ও বিজয়ার শুভেচ্ছা।", "Sindoor khela and Bijoya greetings.", FestivalCategory.MAJOR_PUJA)
            }
            if ((bm == 5 || (bm == 6 && gm == 10)) && t == 15 && gm >= 10) {
                addFest("lakshmi_$gy", p, "কোজাগরী লক্ষ্মীপূজা", "Kojagari Lakshmi Puja",
                    "আশ্বিন পূর্ণিমায় ধনদেবী মা লক্ষ্মীর আরাধনা।", "Harvest full-moon worship of Goddess Lakshmi.", FestivalCategory.MAJOR_PUJA)
            }
            if (bm == 6 && t == 30) {
                addFest("kali_$gy", p, "কালীপূজা ও দীপাবলি", "Kali Puja & Diwali",
                    "কার্তিক অমাবস্যায় শ্যামা পূজা ও আলোর উৎসব।", "Festival of lights and Shyama Puja.", FestivalCategory.MAJOR_PUJA)
            }
            if (bm == 6 && t == 2) {
                addFest("bhai_$gy", p, "ভাইফোঁটা (ভ্রাতৃদ্বিতীয়া)", "Bhai Phonta",
                    "ভাইয়ের দীর্ঘায়ু কামনায় বোনের শুভ ফোঁটা।", "Celebrating bond of brothers and sisters.", FestivalCategory.CULTURAL)
            }
            if (bm == 6 && t == 9) {
                addFest("jagaddhatri_$gy", p, "জগদ্ধাত্রী পূজা", "Jagaddhatri Puja",
                    "কার্তিক শুক্লা নবমীতে জগদ্ধাত্রী আরাধনা।", "Kartik Shukla Navami puja.", FestivalCategory.MAJOR_PUJA)
            }
            if (bm == 9 && t == 5) {
                addFest("saraswati_$gy", p, "সরস্বতী পূজা (বসন্ত পঞ্চমী)", "Saraswati Puja (Vasant Panchami)",
                    "বিদ্যা ও সঙ্গীতের দেবী মা সরস্বতীর আরাধনা।", "Worship of Goddess of wisdom and arts.", FestivalCategory.MAJOR_PUJA)
            }
            if (bm == 10 && t == 29) {
                addFest("shivaratri_$gy", p, "মহাশিবরাত্রি", "Maha Shivaratri",
                    "মহাদেবের পূজা ও রাত্রিজাগরণ ব্রত।", "Night vigil honoring Lord Shiva.", FestivalCategory.MAJOR_PUJA)
            }
            if (bm == 10 && t == 15) {
                addFest("dol_$gy", p, "দোলযাত্রা ও গৌর পূর্ণিমা", "Dol Yatra (Holi)",
                    "বসন্তের রঙের উৎসব ও দোল পূর্ণিমা।", "Bengali spring festival of colors.", FestivalCategory.MAJOR_PUJA)
            }

            // Ekadashi Vrata entries
            if (p.isEkadashi) {
                addFest(
                    "ekadashi_${gy}_${gm}_$gd", p,
                    "${p.pakshaBn} একাদশী ব্রত", "${p.pakshaEn} Ekadashi",
                    "পবিত্র একাদশী তিথি (${p.tithiEndTime} পর্যন্ত)।",
                    "Sacred Ekadashi fasting day (ends ${p.tithiEndTime}).",
                    FestivalCategory.EKADASHI_VRATA
                )
            }

            dayCursor.add(Calendar.DAY_OF_MONTH, 1)
        }

        val sorted = list.sortedWith(compareBy({ it.gregMonth }, { it.gregDay }))
        festivalCache[key] = sorted
        return sorted
    }

    /** Compute traditional Muhurat candidate days for next 90 days based on classical astronomical filters */
    fun getUpcomingMuhurats(startYear: Int, startMonth: Int, startDay: Int, loc: LocationOption): List<MuhuratItem> {
        val result = mutableListOf<MuhuratItem>()
        val cal = Calendar.getInstance(TimeZone.getTimeZone(loc.timeZoneId)).apply {
            set(startYear, startMonth - 1, startDay, 12, 0, 0)
        }
        val marriageNakshatras = setOf(3, 4, 11, 12, 14, 16, 18, 20, 26) // Rohini, Mrigashira, U.Phalguni, Hasta, Swati, Anuradha, Mula, U.Ashadha, Revati
        val annaNakshatras = setOf(0, 3, 4, 6, 7, 11, 12, 14, 16, 20, 21, 22, 23, 25, 26)
        val grihaNakshatras = setOf(3, 4, 11, 16, 20, 25, 26)
        val auspiciousTithis = setOf(2, 3, 5, 7, 10, 11, 12, 13) // Shukla auspicious tithis

        for (i in 0..89) {
            val gy = cal.get(Calendar.YEAR)
            val gm = cal.get(Calendar.MONTH) + 1
            val gd = cal.get(Calendar.DAY_OF_MONTH)
            val p = PanjikaEngine.computePanjika(gy, gm, gd, loc)
            val dow = cal.get(Calendar.DAY_OF_WEEK) // 1=Sun, 2=Mon, 4=Wed, 5=Thu, 6=Fri
            val goodWeekday = dow in setOf(2, 4, 5, 6)

            if (goodWeekday && p.tithiNumber in auspiciousTithis && !p.isSankranti) {
                if (p.nakshatraIndex in marriageNakshatras && p.bengaliDate.monthIndex !in setOf(5, 8, 11)) {
                    result.add(
                        MuhuratItem(
                            gy, gm, gd,
                            "${PanjikaEngine.toBengaliDigits(p.bengaliDate.day)} ${p.bengaliDate.monthNameBn}",
                            "${p.bengaliDate.day} ${p.bengaliDate.monthNameEn}",
                            p.tithiNameBn, p.tithiNameEn,
                            p.nakshatraNameBn, p.nakshatraNameEn,
                            p.bengaliDate.weekdayBn, p.bengaliDate.weekdayEn,
                            MuhuratCategory.MARRIAGE,
                            "গোধূলি ও সন্ধ্যা (সঠিক লগ্নের জন্য পুরোহিতের পরামর্শ নিন)",
                            "Evening candidate window (confirm Lagna with local priest)"
                        )
                    )
                }
                if (p.nakshatraIndex in annaNakshatras) {
                    result.add(
                        MuhuratItem(
                            gy, gm, gd,
                            "${PanjikaEngine.toBengaliDigits(p.bengaliDate.day)} ${p.bengaliDate.monthNameBn}",
                            "${p.bengaliDate.day} ${p.bengaliDate.monthNameEn}",
                            p.tithiNameBn, p.tithiNameEn,
                            p.nakshatraNameBn, p.nakshatraNameEn,
                            p.bengaliDate.weekdayBn, p.bengaliDate.weekdayEn,
                            MuhuratCategory.ANNAPRASHAN,
                            "সকাল ${PanjikaEngine.toBengaliDigits("8:30 – 11:30")}",
                            "Morning 8:30 AM – 11:30 AM (confirm locally)"
                        )
                    )
                }
                if (p.nakshatraIndex in grihaNakshatras) {
                    result.add(
                        MuhuratItem(
                            gy, gm, gd,
                            "${PanjikaEngine.toBengaliDigits(p.bengaliDate.day)} ${p.bengaliDate.monthNameBn}",
                            "${p.bengaliDate.day} ${p.bengaliDate.monthNameEn}",
                            p.tithiNameBn, p.tithiNameEn,
                            p.nakshatraNameBn, p.nakshatraNameEn,
                            p.bengaliDate.weekdayBn, p.bengaliDate.weekdayEn,
                            MuhuratCategory.GRIHA_PRAVESH,
                            "সকাল ${PanjikaEngine.toBengaliDigits("7:15 – 10:45")}",
                            "Morning 7:15 AM – 10:45 AM (confirm locally)"
                        )
                    )
                }
            }
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return result.take(24)
    }

    /** Generate deterministic daily traditional Rashifal guidance for all 12 zodiac signs */
    fun getDailyRashifal(dayOfYear: Int, moonRashiIndex: Int, overrides: Map<Int, String> = emptyMap()): List<RashifalReading> {
        val summariesBn = listOf(
            "কর্মক্ষেত্রে নতুন সুযোগ আসতে পারে। পরিবারের সঙ্গে আনন্দময় সময় কাটবে।",
            "আর্থিক সিদ্ধান্ত নেওয়ার আগে ভেবে নিন। ধৈর্য ধরলে সাফল্য মিলবে।",
            "শিল্প ও শিক্ষার সঙ্গে যুক্তদের জন্য শুভ দিন। পুরোনো বন্ধুর সঙ্গে যোগাযোগ হতে পারে।",
            "স্বাস্থ্যের প্রতি যত্ন নিন এবং পর্যাপ্ত বিশ্রাম নিন। মানসিক শান্তি বজায় থাকবে।",
            "আত্মবিশ্বাস বাড়বে ও গুরুত্বপূর্ণ কাজে অগ্রগতি হবে। ভ্রমণের যোগ রয়েছে।",
            "পরিশ্রমের যথাযথ ফল মিলবে। সংযমী কথা বলায় সম্পর্ক আরও মজবুত হবে।"
        )
        val summariesEn = listOf(
            "New opportunities may appear at work. Enjoy harmonious time with family.",
            "Think carefully before major financial decisions. Patience brings reward.",
            "A favorable day for learning and creativity. An old friend may reconnect.",
            "Care for your health and take restful pauses. Peace of mind stays strong.",
            "Confidence rises and key tasks advance steadily. Short travel is favored.",
            "Effort brings clear progress. Calm speech strengthens close bonds."
        )
        val colorsBn = listOf("লাল", "সোনালী", "সাদা", "সবুজ", "নীল", "হলুদ", "কমলা")
        val colorsEn = listOf("Crimson", "Gold", "White", "Emerald", "Blue", "Yellow", "Saffron")
        val dirsBn = listOf("পূর্ব", "উত্তর", "পশ্চিম", "দক্ষিণ", "ঈশান", "বায়ু")
        val dirsEn = listOf("East", "North", "West", "South", "North-East", "North-West")

        return ZodiacSign.entries.map { sign ->
            val seed = (dayOfYear * 7 + sign.index * 13 + moonRashiIndex * 3)
            val idx = seed % summariesBn.size
            val cIdx = (seed + 2) % colorsBn.size
            val dIdx = (seed + 4) % dirsBn.size
            val customText = overrides[sign.index]
            RashifalReading(
                sign = sign,
                summaryBn = customText?.takeIf { it.isNotBlank() } ?: summariesBn[idx],
                summaryEn = customText?.takeIf { it.isNotBlank() } ?: summariesEn[idx],
                luckyColorBn = colorsBn[cIdx],
                luckyColorEn = colorsEn[cIdx],
                luckyNumber = (seed % 9) + 1,
                luckyDirectionBn = dirsBn[dIdx],
                luckyDirectionEn = dirsEn[dIdx],
                score = 3 + (seed % 3)
            )
        }
    }

    private fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
}
