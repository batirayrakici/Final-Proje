package com.example.notkoprusu.data

/**
 * Hafta 5 / hoca isteği 3: kayıtlı bir notu (ders + hoca + harf + metin) PDF olarak dışa aktarma.
 * Bu dosya Android'e bağlı değildir (birim testi yazılabilsin diye); çizimi PdfAktarici yapar.
 */
object PdfAktarim {
    /** PDF'te sırayla yazılacak "etiket → değer" satırları */
    fun satirlar(n: Not): List<Pair<String, String>> = buildList {
        add("Ders" to n.dersAdi)
        add("Hoca" to n.hocaAdi)
        add("Dönem" to NotArama.normalDonem(n.donem))
        add("Harf notu" to "${n.harfNotu} (paylaşanın kendi beyanı)")
        if (n.sayfaSayisi > 0) add("Sayfa sayısı" to "${n.sayfaSayisi}")
        if (n.hedefAltDonem.isNotBlank()) add("Hedef alt dönem" to n.hedefAltDonem)
        tarih(n.olusturmaZamani)?.let { add("Paylaşım tarihi" to it) }
        add("Not metni" to (n.aciklama?.trim()?.ifEmpty { null } ?: "Paylaşan açıklama yazmamış."))
        if (n.dosyaYolu != null) add("PDF dosyası" to "Notun PDF'i NotKöprüsü'nde \"PDF'i aç\" ile görüntülenebilir.")
    }

    /** "2026-12-15T18:04:11.52+00:00" -> "15.12.2026"; çözülemezse null */
    fun tarih(iso: String?): String? {
        val m = Regex("^(\\d{4})-(\\d{2})-(\\d{2})").find(iso ?: return null) ?: return null
        val (y, a, g) = m.destructured
        return "$g.$a.$y"
    }

    /** Cihaza kaydedilecek dosya adı: başlıktan, dosya sisteminde sorun çıkaracak karakterler atılır */
    fun dosyaAdi(n: Not): String {
        val temiz = n.baslik.replace(Regex("[^\\p{L}\\p{N} ._-]"), " ").replace(Regex("\\s+"), " ")
            .trim().take(60).trim().ifEmpty { "not" }
        return "$temiz - NotKöprüsü.pdf"
    }
}
