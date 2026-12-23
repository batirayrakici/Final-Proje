package com.example.notkoprusu.data

/** Sürüm 9: notun yayın durumu. Değerler sunucudaki notlar.durum sütunuyla aynıdır. */
object NotDurumu {
    const val BEKLIYOR = "bekliyor"
    const val ONAYLI = "onayli"
    const val REDDEDILDI = "reddedildi"

    /** Paylaşımlarım ekranında kartın altında yazan açıklama */
    fun metin(durum: String, redNedeni: String?): String = when (durum) {
        ONAYLI -> "✓ Onaylandı, yayında"
        REDDEDILDI -> "Reddedildi: ${redNedeni?.ifBlank { null } ?: "neden yazılmamış"}"
        else -> "Onay bekliyor. Hoca bilgisi ve PDF kontrol edilince yayınlanır."
    }
}

/** Sürüm 9: uygulama içi şikâyet nedenleri. Kodlar sunucudaki sikayetler.sebep denetimiyle aynı olmalı. */
object SikayetKurallari {
    const val MAX_ACIKLAMA = 300
    val SEBEPLER = linkedMapOf(
        "hoca_yanlis" to "Hoca adı yanlış",
        "ders_yanlis" to "Ders ya da dönem yanlış",
        "alakasiz" to "PDF bu derse ait değil",
        "telif" to "Başkasının notu ya da telifli içerik",
        "uygunsuz" to "Uygunsuz içerik",
        "kullanici" to "Paylaşan kişi kurallara uymuyor"
    )

    /** Sunucudan "kod" ya da "kod: açıklama" gelir; onaylayana okunur hâli gösterilir */
    fun okunur(satir: String): String {
        val kod = satir.substringBefore(":").trim()
        val ek = satir.substringAfter(":", "").trim()
        val ad = SEBEPLER[kod] ?: kod
        return if (ek.isEmpty()) ad else "$ad: $ek"
    }
}

/** Uygulamadan açılan metinler (depoda herkese açık) */
object Baglantilar {
    private const val DOCS = "https://github.com/batirayrakici/Final-Proje/blob/main/docs"
    const val KOSULLAR = "$DOCS/kullanim-kosullari.md"
    const val GIZLILIK = "$DOCS/gizlilik-politikasi.md"
}
