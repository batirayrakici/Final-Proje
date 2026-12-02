package com.example.notkoprusu.data

import com.google.firebase.Timestamp

/** users/{uid} — yalnızca kullanıcının kendisi okur/yazar */
data class Kullanici(
    val bolumId: String = "",
    val altDonem: String = ""
)

/** notes/{noteId} — paylaşan adı tutulmaz; ownerUid yalnızca silme yetkisi içindir */
data class Not(
    val id: String = "",
    val ownerUid: String = "",
    val bolumId: String = "",
    val dersAdi: String = "",
    val hocaAdi: String = "",
    val donem: String = "",
    val harfNotu: String = "",
    val harfNotuBeyan: Boolean = true,   // not, öğrencinin kendi beyanıdır
    val baslik: String = "",
    val sayfaSayisi: Int = 0,            // en çok 30
    val hedefAltDonem: String = "",
    val anonim: Boolean = true,
    val olusturmaZamani: Timestamp? = null
)

object Dogrulama {
    val HARFLER = listOf("AA", "BA", "BB", "CB", "CC", "DC", "DD", "FF")
    const val MAX_SAYFA = 30
    const val MAX_BASLIK = 80

    /** Geçersizse kullanıcıya gösterilecek mesajı, geçerliyse null döner */
    fun notHatasi(dersAdi: String, hocaAdi: String, harf: String, baslik: String, sayfa: Int): String? = when {
        dersAdi.isBlank() -> "Ders adı boş olamaz"
        hocaAdi.isBlank() -> "Hoca adı boş olamaz"
        harf !in HARFLER -> "Harf notu listeden seçilmeli"
        baslik.isBlank() -> "Başlık boş olamaz"
        baslik.length > MAX_BASLIK -> "Başlık en çok $MAX_BASLIK karakter olabilir"
        sayfa !in 1..MAX_SAYFA -> "Sayfa sayısı 1 ile $MAX_SAYFA arasında olmalı"
        else -> null
    }
}
