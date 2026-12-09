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
    @SerialName("dosya_yolu") val dosyaYolu: String? = null
)

/** Eklerken id ve zaman sunucuda üretilir; bu yüzden ayrı sınıf */
@Serializable
data class YeniNot(
    @SerialName("owner_id") val ownerUid: String,
    @SerialName("bolum_id") val bolumId: String,
    @SerialName("ders_adi") val dersAdi: String,
    @SerialName("hoca_adi") val hocaAdi: String,
    val donem: String,
    @SerialName("harf_notu") val harfNotu: String,
    @SerialName("harf_notu_beyan") val harfNotuBeyan: Boolean = true,
    val baslik: String,
    @SerialName("sayfa_sayisi") val sayfaSayisi: Int,
    @SerialName("hedef_alt_donem") val hedefAltDonem: String,
    val anonim: Boolean = true,
    @SerialName("dosya_yolu") val dosyaYolu: String? = null
)

object Dogrulama {
    val HARFLER = listOf("AA", "BA", "BB", "CB", "CC", "DC", "DD", "FF")
    const val MAX_SAYFA = 30
    const val MAX_BASLIK = 80
    const val MAX_ALAN = 60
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
