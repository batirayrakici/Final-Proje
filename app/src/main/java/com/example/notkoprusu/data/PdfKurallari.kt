package com.example.notkoprusu.data

/**
 * Kısıt: notun kendisi PDF olarak yüklenir. Seçilen dosya üç kurala göre denetlenir:
 * tip (yalnız PDF), boyut (en çok 10 MB) ve sayfa sayısı (1–30). Hiçbir hata uygulamayı çökertmez.
 */
object PdfKurallari {
    const val MAX_BAYT = 10L * 1024 * 1024          // Supabase bucket sınırıyla aynı
    const val MAX_SAYFA = Dogrulama.MAX_SAYFA       // 30
    val PDF_IMZASI = "%PDF-".toByteArray(Charsets.US_ASCII)

    /** 1 MB altını KB olarak yazar ("26 KB"), üstünü MB ("15,8 MB") */
    fun mb(bayt: Long): String = if (bayt < 1048576) "${(bayt + 1023) / 1024} KB"
        else String.format(java.util.Locale.forLanguageTag("tr-TR"), "%.1f MB", bayt / 1048576.0)

    /** Android'den bağımsız kontrol: birim testlerle sınanır. Geçerliyse null döner. */
    fun hata(mime: String?, ad: String, boyut: Long, ilkBaytlar: ByteArray?): String? {
        val pdfGibi = mime == "application/pdf" || ad.lowercase().endsWith(".pdf")
        return when {
            !pdfGibi -> "Yalnızca PDF yüklenebilir (seçilen dosya: ${mime ?: "bilinmeyen tür"})"
            boyut == 0L -> "Dosya boş"
            boyut > MAX_BAYT -> "Dosya çok büyük: ${mb(boyut)} (en çok ${mb(MAX_BAYT)})"
            ilkBaytlar == null || ilkBaytlar.size < 5 || !ilkBaytlar.copyOf(5).contentEquals(PDF_IMZASI) ->
                "Dosya gerçek bir PDF değil (içerik PDF ile başlamıyor)"
            else -> null
        }
    }

    fun sayfaHatasi(sayfa: Int): String? =
        if (sayfa in 1..MAX_SAYFA) null else "PDF $sayfa sayfa; en çok $MAX_SAYFA sayfa yüklenebilir"
}
