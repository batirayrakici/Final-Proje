package com.example.notkoprusu.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Hafta 6: yalnızca üniversite (.edu.tr) e-postasıyla kayıt */
class Hafta6Test {
    @Test fun eduTrEpostasiKabulEdilir() {
        assertTrue(EpostaKurallari.ogrenciMi("ad.soyad@alparslan.edu.tr"))
        assertTrue(EpostaKurallari.ogrenciMi("231903022@ogr.alparslan.edu.tr"))
    }

    @Test fun buyukHarfVeBosluklaGelenEpostaKabulEdilir() =
        assertTrue(EpostaKurallari.ogrenciMi("  Ad.Soyad@Alparslan.EDU.TR "))

    @Test fun eduTrOlmayanEpostaReddedilir() {
        assertFalse(EpostaKurallari.ogrenciMi("ad@gmail.com"))
        assertFalse(EpostaKurallari.ogrenciMi("ad@okul.edu"))
        assertFalse(EpostaKurallari.ogrenciMi("ad@edu.tr.evil.com"))
    }

    @Test fun alanAdiOlmayanVeBozukEpostaReddedilir() {
        assertFalse(EpostaKurallari.ogrenciMi("ad@edu.tr"))
        assertFalse(EpostaKurallari.ogrenciMi("@okul.edu.tr"))
        assertFalse(EpostaKurallari.ogrenciMi("ad soyad@okul.edu.tr"))
        assertFalse(EpostaKurallari.ogrenciMi(""))
    }

    // Transkript PDF'i için istemci denetimi
    private fun pdf(boyut: Int) = ByteArray(boyut).also { "%PDF-1.4".toByteArray().copyInto(it) }

    @Test fun gecerliTranskriptKabulEdilir() = assertNull(TranskriptKurallari.hata(pdf(200_000)))

    @Test fun ikiMbUstuTranskriptReddedilir() =
        assertEquals("Transkript en çok 2 MB olabilir", TranskriptKurallari.hata(pdf(TranskriptKurallari.MAX_BAYT + 1)))

    @Test fun pdfOlmayanDosyaReddedilir() =
        assertEquals("Dosya PDF değil", TranskriptKurallari.hata("PK\u0003\u0004zip dosyasi".toByteArray()))

    @Test fun okunamayanDosyaReddedilir() {
        assertTrue(TranskriptKurallari.hata(null) != null)
        assertEquals("Dosya boş", TranskriptKurallari.hata(ByteArray(0)))
    }

    // Hesabım ekranı kuralları
    @Test fun sifreKurallari() {
        assertEquals("Mevcut şifreni yaz", HesapKurallari.sifreHatasi("", "yeni123", "yeni123"))
        assertEquals("Yeni şifre en az 6 karakter olmalı", HesapKurallari.sifreHatasi("eski123", "abc", "abc"))
        assertEquals("Yeni şifre mevcut şifrenle aynı olamaz", HesapKurallari.sifreHatasi("eski123", "eski123", "eski123"))
        assertEquals("Yeni şifreler aynı değil", HesapKurallari.sifreHatasi("eski123", "yeni123", "yeni124"))
        assertNull(HesapKurallari.sifreHatasi("eski123", "yeni123", "yeni123"))
    }

    @Test fun silmeOnayiSilYazilinca() {
        assertTrue(HesapKurallari.silmeOnayiGecerli("SİL"))
        assertTrue(HesapKurallari.silmeOnayiGecerli("sil"))
        assertTrue(HesapKurallari.silmeOnayiGecerli(" SIL "))
        assertFalse(HesapKurallari.silmeOnayiGecerli(""))
        assertFalse(HesapKurallari.silmeOnayiGecerli("sill"))
        assertFalse(HesapKurallari.silmeOnayiGecerli("evet"))
    }

    @Test fun altDonemKurallari() {
        assertNull(HesapKurallari.altDonemHatasi("2. sınıf Bahar", "1. sınıf Güz"))
        assertEquals("Zaten bu alt dönemdesin", HesapKurallari.altDonemHatasi("1. sınıf Güz", "1. sınıf Güz"))
        assertEquals("Alt dönemi listeden seç", HesapKurallari.altDonemHatasi("9. sınıf", "1. sınıf Güz"))
        assertEquals("Alt dönemi listeden seç", HesapKurallari.altDonemHatasi("", "1. sınıf Güz"))
    }

    @Test fun dogrulamaKodu() {
        assertTrue(HesapKurallari.dogrulamaKoduGecerli("123456"))
        assertTrue(HesapKurallari.dogrulamaKoduGecerli(" 12345678 "))
        assertFalse(HesapKurallari.dogrulamaKoduGecerli("12345"))
        assertFalse(HesapKurallari.dogrulamaKoduGecerli("12a456"))
        assertFalse(HesapKurallari.dogrulamaKoduGecerli("12345678901"))
        assertFalse(HesapKurallari.dogrulamaKoduGecerli(""))
    }
}
