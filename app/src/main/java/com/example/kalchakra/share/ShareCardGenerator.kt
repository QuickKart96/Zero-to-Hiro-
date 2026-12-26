package com.example.kalchakra.share

import android.content.Context
import android.content.Intent
import android.graphics.*
import androidx.core.content.FileProvider
import com.example.kalchakra.astro.PanjikaEngine
import com.example.kalchakra.model.PanjikaDay
import com.example.kalchakra.model.QuoteItem
import java.io.File
import java.io.FileOutputStream

/**
 * Generates a high-craft maroon & royal gold Bengali Panjika PNG card
 * and launches the native Android share sheet (WhatsApp, Facebook, etc.).
 */
object ShareCardGenerator {

    fun shareTodayCard(
        context: Context,
        panjika: PanjikaDay,
        gregLabel: String,
        quote: QuoteItem,
        isBengali: Boolean
    ) {
        val w = 1080
        val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        // Deep maroon royal gradient background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(Color.parseColor("#370914"), Color.parseColor("#520F1F"), Color.parseColor("#2A0710")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Gold ornamental double border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#D4AF37")
            strokeWidth = 6f
        }
        c.drawRoundRect(RectF(42f, 42f, w - 42f, h - 42f), 32f, 32f, borderPaint)
        borderPaint.strokeWidth = 2f
        c.drawRoundRect(RectF(58f, 58f, w - 58f, h - 58f), 24f, 24f, borderPaint)

        val centerText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            color = Color.parseColor("#F2C94C")
        }

        // Header brand
        centerText.textSize = 68f
        centerText.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        c.drawText("কালচক্র", w / 2f, 155f, centerText)

        centerText.textSize = 30f
        centerText.color = Color.parseColor("#F7E4A6")
        centerText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        c.drawText("সময়ের সঙ্গে ঐতিহ্যের বন্ধন", w / 2f, 210f, centerText)

        // Cream central plaque
        val plaquePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFF8EC") }
        c.drawRoundRect(RectF(96f, 270f, w - 96f, 940f), 36f, 36f, plaquePaint)

        val b = panjika.bengaliDate
        val dayStr = if (isBengali) PanjikaEngine.toBengaliDigits(b.day) else b.day.toString()
        val yearStr = if (isBengali) PanjikaEngine.toBengaliDigits(b.year) else b.year.toString()

        centerText.color = Color.parseColor("#520F1F")
        centerText.textSize = 44f
        centerText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        c.drawText(if (isBengali) "${b.monthNameBn} $yearStr বঙ্গাব্দ" else "${b.monthNameEn} $yearStr Bangabda", w / 2f, 365f, centerText)

        centerText.textSize = 180f
        centerText.color = Color.parseColor("#6B1529")
        c.drawText(dayStr, w / 2f, 555f, centerText)

        centerText.textSize = 38f
        centerText.color = Color.parseColor("#4A2E34")
        c.drawText(if (isBengali) "${b.weekdayBn} • $gregLabel" else "${b.weekdayEn} • $gregLabel", w / 2f, 625f, centerText)

        val divider = Paint().apply { color = Color.parseColor("#D4AF37"); strokeWidth = 3f }
        c.drawLine(160f, 675f, w - 160f, 675f, divider)

        centerText.textSize = 36f
        centerText.color = Color.parseColor("#2B0A12")
        val tithiLine = if (isBengali) "তিথি: ${panjika.tithiNameBn} (${panjika.pakshaBn})" else "Tithi: ${panjika.tithiNameEn} (${panjika.pakshaEn})"
        val nakLine = if (isBengali) "নক্ষত্র: ${panjika.nakshatraNameBn}" else "Nakshatra: ${panjika.nakshatraNameEn}"
        val sunLine = if (isBengali) "সূর্যোদয়: ${panjika.sunriseTime}  •  সূর্যাস্ত: ${panjika.sunsetTime}" else "Sunrise: ${panjika.sunriseTime}  •  Sunset: ${panjika.sunsetTime}"
        c.drawText(tithiLine, w / 2f, 745f, centerText)
        c.drawText(nakLine, w / 2f, 805f, centerText)
        centerText.textSize = 30f
        centerText.color = Color.parseColor("#7B5E63")
        c.drawText(sunLine, w / 2f, 875f, centerText)

        // Quote section
        centerText.textSize = 34f
        centerText.color = Color.parseColor("#F7E4A6")
        val qText = if (isBengali) "“${quote.textBn}”" else "“${quote.textEn}”"
        val words = qText.split(" ")
        var line = ""
        var y = 1045f
        for (word in words) {
            val test = if (line.isEmpty()) word else "$line $word"
            if (centerText.measureText(test) > w - 180f) {
                c.drawText(line, w / 2f, y, centerText)
                y += 48f
                line = word
            } else line = test
        }
        if (line.isNotEmpty()) c.drawText(line, w / 2f, y, centerText)

        centerText.textSize = 28f
        centerText.color = Color.parseColor("#D4AF37")
        c.drawText("— ${if (isBengali) quote.authorBn else quote.authorEn}", w / 2f, y + 60f, centerText)

        // Source footer
        centerText.textSize = 24f
        centerText.color = Color.parseColor("#C9B290")
        c.drawText("${panjika.locationLabel} • ${panjika.calculationSource}", w / 2f, 1270f, centerText)

        // Save PNG to cache and share via FileProvider
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, "kalchakra_${panjika.gregYear}_${panjika.gregMonth}_${panjika.gregDay}.png")
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 96, out)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, if (isBengali) "কালচক্র — আজকের বাংলা তারিখ ও পঞ্জিকা" else "Kalchakra — Today's Bengali Date & Panjika")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, if (isBengali) "শেয়ার করুন" else "Share Calendar Card"))
    }
}
