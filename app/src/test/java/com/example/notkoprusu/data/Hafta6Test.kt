package com.example.notkoprusu.data

import org.junit.Assert.assertFalse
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
}
