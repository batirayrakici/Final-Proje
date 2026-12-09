package com.example.notkoprusu.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class AramaVeDogrulamaTest {
    private val notlar = listOf(
        Not(id = "1", dersAdi = "Veri Yapıları", hocaAdi = "İnanç Alikılıç", donem = "2025 Güz", harfNotu = "AA", baslik = "Vize özeti"),
        Not(id = "2", dersAdi = "Mobil Uygulama", hocaAdi = "Ayşe Yılmaz", donem = "2026 Bahar", harfNotu = "BA", baslik = "Final"),
        Not(id = "3", dersAdi = "Fizik I", hocaAdi = "Ali Veli", donem = "2025 Güz", harfNotu = "BA", baslik = "Formüller")
    )

    @Test fun bosAramaHepsiniDondurur() = assertEquals(3, NotArama.uygula(notlar, "  ", null, null).size)

    @Test fun hocaAdiTurkceBuyukKucukHarfdenBagimsiz() =
        // "inanç" ile "İnanç" eşleşmeli (Locale.ROOT ile "i̇nanç" olur ve eşleşmez)
        assertEquals(listOf("1"), NotArama.uygula(notlar, "inanç", null, null).map { it.id })

    @Test fun dersAdiVeBaslikteArar() {
        assertEquals(listOf("2"), NotArama.uygula(notlar, "MOBİL", null, null).map { it.id })
        assertEquals(listOf("3"), NotArama.uygula(notlar, "formül", null, null).map { it.id })
    }

    @Test fun donemVeHarfFiltresiBirlikteCalisir() =
        assertEquals(listOf("3"), NotArama.uygula(notlar, "", "2025 Güz", "BA").map { it.id })

    @Test fun gecerliNotHataVermez() =
        assertNull(Dogrulama.notHatasi("Fizik", "Ali Veli", "2025 Güz", "AA", "Özet", 5))

    @Test fun bosDonemReddedilir() =
        assertEquals("Dönem boş olamaz", Dogrulama.notHatasi("Fizik", "Ali", "  ", "AA", "Özet", 5))

    @Test fun yanlisBicimliDonemReddedilir() =
        assertNotNull(Dogrulama.notHatasi("Fizik", "Ali", "geçen yıl", "AA", "Özet", 5))

    @Test fun donemBuyukKucukHarfFarkiTekDonemSayilir() {
        assertEquals("2026 Bahar", NotArama.normalDonem("2026  bahar"))
        assertEquals("2025 Güz", NotArama.normalDonem("2025 GÜZ"))
        val l = notlar + Not(id = "4", dersAdi = "Fizik II", donem = "2026 bahar", harfNotu = "AA", baslik = "x")
        assertEquals(listOf("2", "4"), NotArama.uygula(l, "", "2026 Bahar", null).map { it.id })
    }
}
