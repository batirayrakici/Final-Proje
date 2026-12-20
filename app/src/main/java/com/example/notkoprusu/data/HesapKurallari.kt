package com.example.notkoprusu.data

import java.util.Locale

/**
 * Hafta 6: "Hesabım" ekranındaki girdi kuralları. Saf Kotlin: ağ ve Android gerektirmez, birim testle denenir.
 * Hatalar ağa gitmeden, anında söylenir.
 */
object HesapKurallari {
    const val MIN_SIFRE = 6
    val ALT_DONEMLER = listOf("1. sınıf Güz", "1. sınıf Bahar", "2. sınıf Güz", "2. sınıf Bahar")

    /** @return null: geçerli; aksi halde kullanıcıya gösterilecek mesaj */
    fun sifreHatasi(mevcut: String, yeni: String, tekrar: String): String? = when {
        mevcut.isEmpty() -> "Mevcut şifreni yaz"
        yeni.length < MIN_SIFRE -> "Yeni şifre en az $MIN_SIFRE karakter olmalı"
        yeni == mevcut -> "Yeni şifre mevcut şifrenle aynı olamaz"
        yeni != tekrar -> "Yeni şifreler aynı değil"
        else -> null
    }

    /** Silme onayı: kullanıcı SİL yazmalı (büyük/küçük harf ve noktalı/noktasız i fark etmez) */
    fun silmeOnayiGecerli(yazi: String): Boolean =
        yazi.trim().uppercase(Locale.ROOT).replace('İ', 'I').replace('Ì', 'I') == "SIL"

    /** E-postadaki doğrulama kodu: yalnızca rakam, 6-10 hane (Supabase kod uzunluğu ayarı) */
    fun dogrulamaKoduGecerli(kod: String): Boolean = Regex("^\\d{6,10}$").matches(kod.trim())

    fun altDonemHatasi(yeni: String, mevcut: String): String? = when {
        yeni !in ALT_DONEMLER -> "Alt dönemi listeden seç"
        yeni == mevcut -> "Zaten bu alt dönemdesin"
        else -> null
    }
}
