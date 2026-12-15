package com.example.notkoprusu.data

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.io.OutputStream

/**
 * Hafta 5 / hoca isteği 3: notu A4 PDF olarak üretir. Sunucu gerekmez; Android'in PdfDocument API'si
 * kullanılır. Uzun metin sayfaya sığmazsa yeni sayfaya geçilir.
 */
object PdfAktarici {
    private const val GENISLIK = 595   // A4, 1/72 inç
    private const val YUKSEKLIK = 842
    private const val KENAR = 56f
    private val LACIVERT = Color.rgb(0x1E, 0x3A, 0x4C)
    private val GRI = Color.rgb(0x6B, 0x78, 0x82)

    fun yaz(n: Not, cikis: OutputStream) {
        val belge = PdfDocument()
        val metinGenisligi = (GENISLIK - 2 * KENAR).toInt()
        val baslikBoya = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = LACIVERT; textSize = 20f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val etiketBoya = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GRI; textSize = 10f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val degerBoya = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 12.5f }
        val kucukBoya = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = GRI; textSize = 9f }
        val cizgi = Paint().apply { color = Color.rgb(0xDD, 0xE1, 0xE6); strokeWidth = 1f }

        fun yerlesim(metin: String, boya: TextPaint) =
            StaticLayout.Builder.obtain(metin, 0, metin.length, boya, metinGenisligi)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(2f, 1f).build()

        var sayfaNo = 0
        var sayfa = belge.startPage(PdfDocument.PageInfo.Builder(GENISLIK, YUKSEKLIK, ++sayfaNo).create())
        var y = KENAR

        fun ciz(l: StaticLayout) {
            sayfa.canvas.save(); sayfa.canvas.translate(KENAR, y); l.draw(sayfa.canvas); sayfa.canvas.restore()
            y += l.height
        }
        fun altBilgi() {
            sayfa.canvas.drawText("NotKöprüsü ile oluşturuldu · sayfa $sayfaNo", KENAR, YUKSEKLIK - KENAR / 2, kucukBoya)
        }
        fun yeniSayfaGerekirse(yukseklik: Int) {
            if (y + yukseklik <= YUKSEKLIK - KENAR) return
            altBilgi(); belge.finishPage(sayfa)
            sayfa = belge.startPage(PdfDocument.PageInfo.Builder(GENISLIK, YUKSEKLIK, ++sayfaNo).create())
            y = KENAR
        }

        ciz(yerlesim("NOTKÖPRÜSÜ · NOT KÜNYESİ", etiketBoya)); y += 6
        ciz(yerlesim(n.baslik, baslikBoya)); y += 10
        sayfa.canvas.drawLine(KENAR, y, GENISLIK - KENAR, y, cizgi); y += 14

        for ((etiket, deger) in PdfAktarim.satirlar(n)) {
            val e = yerlesim(etiket.uppercase(java.util.Locale.forLanguageTag("tr-TR")), etiketBoya)
            val d = yerlesim(deger, degerBoya)
            yeniSayfaGerekirse(e.height + 4 + minOf(d.height, 200))
            ciz(e); y += 4
            if (y + d.height > YUKSEKLIK - KENAR) {
                // Çok uzun değer (açıklama): satır satır böl, sığmayanı sonraki sayfaya taşı
                for (i in 0 until d.lineCount) {
                    val satir = deger.substring(d.getLineStart(i), d.getLineEnd(i))
                    val s = yerlesim(satir.trimEnd(), degerBoya)
                    yeniSayfaGerekirse(s.height); ciz(s)
                }
            } else ciz(d)
            y += 14
        }

        altBilgi()
        belge.finishPage(sayfa)
        try { belge.writeTo(cikis) } finally { belge.close() }
    }
}
