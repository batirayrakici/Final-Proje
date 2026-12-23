package com.example.notkoprusu.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Sürüm 9: yayın öncesi onay ve şikâyet metinleri */
class Surum9Test {
    @Test fun bekleyenNotYayindaGibiGosterilmez() {
        val m = NotDurumu.metin(NotDurumu.BEKLIYOR, null)
        assertTrue(m.startsWith("Onay bekliyor"))
        assertTrue(!m.contains("yayında"))
    }

    @Test fun taninmayanDurumYayindaSayilmaz() = assertTrue(NotDurumu.metin("baska", null).startsWith("Onay bekliyor"))

    @Test fun retNedeniGosterilir() =
        assertEquals("Reddedildi: Hoca bu dersi vermemiş", NotDurumu.metin(NotDurumu.REDDEDILDI, "Hoca bu dersi vermemiş"))

    @Test fun retNedeniYoksaBelirtilir() =
        assertEquals("Reddedildi: neden yazılmamış", NotDurumu.metin(NotDurumu.REDDEDILDI, " "))

    @Test fun sikayetKoduOkunurHaleGelir() {
        assertEquals("Hoca adı yanlış", SikayetKurallari.okunur("hoca_yanlis"))
        assertEquals("Hoca adı yanlış: Dersi A: B verdi", SikayetKurallari.okunur("hoca_yanlis: Dersi A: B verdi"))
        assertEquals("yeni_kod", SikayetKurallari.okunur("yeni_kod"))
    }

    @Test fun kullaniciSikayetiSecenegiVar() = assertTrue("kullanici" in SikayetKurallari.SEBEPLER)

    @Test fun veritabaniMesajiCikarilir() {
        assertEquals("Kendi notunu onaylayamazsın", HataMesaji.veritabaniMesaji("NK: Kendi notunu onaylayamazsın\nURL: https://ornek"))
        assertNull(HataMesaji.veritabaniMesaji("permission denied for table notlar"))
    }
}
