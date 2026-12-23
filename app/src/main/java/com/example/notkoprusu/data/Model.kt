package com.example.notkoprusu.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** profiller tablosu — yalnızca kullanıcının kendisi okur/yazar (RLS) */
@Serializable
data class Kullanici(
    val id: String = "",
    @SerialName("bolum_id") val bolumId: String = "",
    @SerialName("alt_donem") val altDonem: String = ""
)

/** notlar tablosundan okunan satır. Paylaşan adı tutulmaz; owner_id yalnızca silme yetkisi içindir. */
@Serializable
data class Not(
    val id: String = "",
    @SerialName("owner_id") val ownerUid: String = "",
    @SerialName("bolum_id") val bolumId: String = "",
    @SerialName("ders_adi") val dersAdi: String = "",
    @SerialName("hoca_adi") val hocaAdi: String = "",
    val donem: String = "",
    @SerialName("harf_notu") val harfNotu: String = "",
    @SerialName("harf_notu_beyan") val harfNotuBeyan: Boolean = true,
    val baslik: String = "",
    @SerialName("sayfa_sayisi") val sayfaSayisi: Int = 0,
    @SerialName("hedef_alt_donem") val hedefAltDonem: String = "",
    val anonim: Boolean = true,
    @SerialName("olusturma_zamani") val olusturmaZamani: String? = null,
    /** Kısıt: notun PDF'i Storage'da "<sahip uid>/<uuid>.pdf"; eski notlarda null */
    @SerialName("dosya_yolu") val dosyaYolu: String? = null,
    /** Hafta 5: paylaşanın yazdığı kısa not metni; "PDF'e aktar" çıktısında yer alır */
    val aciklama: String? = null,
    /** Hafta 5: sunucu PDF'ten aranabilir metin çıkarabildi mi? (taranmış PDF'te false) */
    @SerialName("icerik_var") val icerikVar: Boolean = false,
    /** Sürüm 9: yayın durumu (NotDurumu) ve reddedildiyse nedeni */
    val durum: String = NotDurumu.ONAYLI,
    @SerialName("red_nedeni") val redNedeni: String? = null,
    /** Sürüm 9: yalnızca onay listesinde dolu gelir */
    val sikayetler: List<String> = emptyList()
)

/**
 * Hafta 5: "not-paylas" Edge Function'ına giden istek. Bölüm, sahip ve sayfa sayısı
 * gönderilmez; sunucu bunları oturumdan, profilden ve PDF'in kendisinden alır.
 */
@Serializable
data class PaylasIstegi(
    @SerialName("dosya_yolu") val dosyaYolu: String,
    @SerialName("ders_adi") val dersAdi: String,
    @SerialName("hoca_adi") val hocaAdi: String,
    val donem: String,
    @SerialName("harf_notu") val harfNotu: String,
    val baslik: String,
    @SerialName("hedef_alt_donem") val hedefAltDonem: String,
    val aciklama: String?,
    /** Sürüm 9: doğruluk beyanı ve kullanım koşulları kabul edilmeden sunucu notu almaz */
    @SerialName("kosul_kabul") val kosulKabul: Boolean
)

/** Hafta 6: transkript_durumu() sonucu. zorunlu: sunucu doğrulanmamış kullanıcıya paylaşımı kapattı mı; izinli: muaf hesap */
@Serializable
data class TranskriptDurumu(
    val dogrulandi: Boolean = false,
    val zorunlu: Boolean = false,
    val izinli: Boolean = false
) {
    /** Paylaşım ekranı doğrulama olmadan açılmasın mı? */
    val paylasimEngelli: Boolean get() = zorunlu && !dogrulandi && !izinli
}

/** Hafta 6: transkriptten sunucunun okuduğu ders. Yalnızca bu derslerle not paylaşılabilir. */
@Serializable
data class DogrulanmisDers(
    @SerialName("ders_kodu") val dersKodu: String = "",
    @SerialName("ders_adi") val dersAdi: String = "",
    @SerialName("harf_notu") val harfNotu: String = ""
) {
    /** Seçim listesinde görünen metin */
    val etiket: String get() = "$dersAdi · $harfNotu"
}

/** "transkript-dogrula" isteği: PDF saklanmaz, base64 olarak yalnızca bu istekte gider */
@Serializable
data class TranskriptIstegi(@SerialName("pdf_base64") val pdfBase64: String, val riza: Boolean)

@Serializable
data class HesapSilIstegi(val onay: Boolean)

@Serializable
data class TranskriptYaniti(val universite: String = "", val dersler: List<DogrulanmisDers> = emptyList())

/** Hafta 5: not_ara() sonucu. alinti: eşleşme PDF metnindeyse ⟦ ⟧ işaretli kısa parça */
@Serializable
data class AramaSonucu(val id: String, val alinti: String? = null)

object Dogrulama {
    val HARFLER = listOf("AA", "BA", "BB", "CB", "CC", "DC", "DD", "FF")
    const val MAX_SAYFA = 30
    const val MAX_BASLIK = 80
    const val MAX_ALAN = 60
    const val MAX_ACIKLAMA = 500
    /** "2025 Güz", "2026 bahar" gibi: 4 haneli yıl + Güz/Bahar/Yaz */
    private val DONEM_DESENI = Regex("^(19|20)\\d{2}\\s+(güz|bahar|yaz)$", RegexOption.IGNORE_CASE)

    /** Geçersizse kullanıcıya gösterilecek mesajı, geçerliyse null döner */
    fun notHatasi(dersAdi: String, hocaAdi: String, donem: String, harf: String, baslik: String, sayfa: Int): String? = when {
        dersAdi.isBlank() -> "Ders adı boş olamaz"
        dersAdi.length > MAX_ALAN -> "Ders adı en çok $MAX_ALAN karakter olabilir"
        hocaAdi.isBlank() -> "Hoca adı boş olamaz"
        hocaAdi.length > MAX_ALAN -> "Hoca adı en çok $MAX_ALAN karakter olabilir"
        donem.isBlank() -> "Dönem boş olamaz"
        !DONEM_DESENI.matches(donem.trim()) -> "Dönemi \"2025 Güz\" biçiminde yaz"
        harf !in HARFLER -> "Harf notu listeden seçilmeli"
        baslik.isBlank() -> "Başlık boş olamaz"
        baslik.length > MAX_BASLIK -> "Başlık en çok $MAX_BASLIK karakter olabilir"
        sayfa !in 1..MAX_SAYFA -> "Sayfa sayısı 1 ile $MAX_SAYFA arasında olmalı"
        else -> null
    }
}
