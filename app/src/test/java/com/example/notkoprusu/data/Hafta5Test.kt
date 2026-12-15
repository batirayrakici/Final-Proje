package com.example.notkoprusu.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Hafta 5: tam metin arama (istemci tarafı), sunucu hata mesajı ve PDF'e aktarma */
class Hafta5Test {
    private val notlar = listOf(
        Not(id = "1", dersAdi = "Isı Transferi", hocaAdi = "Ali Veli", donem = "2025 Güz", harfNotu = "AA", baslik = "Vize özeti"),
        Not(id = "2", dersAdi = "Mobil Uygulama", hocaAdi = "Ayşe Yılmaz", donem = "2026 Bahar", harfNotu = "BA", baslik = "Final")
    )

    @Test fun sunucununBulduguNotKunyedeGecmeseDeListelenir() =
        // "kütle aktarımı" yalnızca 2. notun PDF'inde geçiyor; künyede yok
        assertEquals(listOf("2"), NotArama.uygula(notlar, "kütle aktarımı", null, null, setOf("2")).map { it.id })

    @Test fun sunucuSonucuFiltreleriDelmez() =
        // PDF'te eşleşse de seçili dönem/harf filtresine uymayan not gösterilmez
        assertEquals(emptyList<String>(), NotArama.uygula(notlar, "kütle", "2025 Güz", null, setOf("2")).map { it.id })

    @Test fun sunucuSonucuYokkenKunyeAramasiCalisir() =
        assertEquals(listOf("1"), NotArama.uygula(notlar, "ısı", null, null).map { it.id })

    @Test fun alintiVurgulariAyrilir() =
        assertEquals(
            listOf("Bu " to false, "kütle" to true, " ve " to false, "aktarımı" to true, " katsayısı" to false),
            Alinti.parcala("Bu ⟦kütle⟧ ve ⟦aktarımı⟧ katsayısı")
        )

    @Test fun alintidakiSatirSonlariTekBoslukOlur() =
        assertEquals(listOf("a b c" to false), Alinti.parcala("a\n b\t\tc"))

    @Test fun edgeFunctionHataMesajiOkunur() =
        assertEquals("PDF 35 sayfa; en çok 30 sayfa yüklenebilir",
            HataMesaji.sunucuMesaji("""Bad Request {"hata":"PDF 35 sayfa; en çok 30 sayfa yüklenebilir"}"""))

    @Test fun kacisliTirnakCozulur() =
        assertEquals("Dönemi \"2025 Güz\" biçiminde yaz",
            HataMesaji.sunucuMesaji("""{"hata":"Dönemi \"2025 Güz\" biçiminde yaz"}"""))

    @Test fun hataAlaniYoksaNull() = assertNull(HataMesaji.sunucuMesaji("""{"message":"x"}"""))

    @Test fun aktarimSatirlariDersHocaHarfVeMetniIcerir() {
        val n = Not(dersAdi = "Isı Transferi", hocaAdi = "Ali Veli", donem = "2025 güz", harfNotu = "BA",
            baslik = "Vize", sayfaSayisi = 5, aciklama = "Konular: iletim, taşınım", olusturmaZamani = "2026-12-15T18:04:11+00:00")
        val s = PdfAktarim.satirlar(n).toMap()
        assertEquals("Isı Transferi", s["Ders"])
        assertEquals("Ali Veli", s["Hoca"])
        assertEquals("2025 Güz", s["Dönem"])
        assertTrue(s["Harf notu"]!!.startsWith("BA"))
        assertEquals("Konular: iletim, taşınım", s["Not metni"])
        assertEquals("15.12.2026", s["Paylaşım tarihi"])
    }

    @Test fun aciklamaYoksaBilgiYazilir() =
        assertEquals("Paylaşan açıklama yazmamış.", PdfAktarim.satirlar(Not(aciklama = "  ")).toMap()["Not metni"])

    @Test fun dosyaAdindanSorunluKarakterlerAtilir() =
        assertEquals("Vize özeti 12 - NotKöprüsü.pdf", PdfAktarim.dosyaAdi(Not(baslik = "Vize/özeti: *12*")))

    // Hata 2: başka alt dönemi hedefleyen paylaşım, paylaşana "Notlar'da çıkmaz" diye söylenir
    @Test fun baskaAltDonemeGidenPaylasimdaUyariVar() {
        val m = PaylasimMesaji.olustur(true, "2. sınıf Güz", "2. sınıf Bahar")
        assertTrue(m.contains("2. sınıf Güz"))
        assertTrue(m.contains("Paylaşımlarım"))
    }

    @Test fun kendiAltDonemineGidenPaylasimdaUyariYok() =
        assertEquals("Not paylaşıldı. PDF sunucuda doğrulandı ve aranabilir.",
            PaylasimMesaji.olustur(true, "2. sınıf Bahar", "2. sınıf bahar"))

    @Test fun metinYoksaMesajBunuSoyler() =
        assertTrue(PaylasimMesaji.olustur(false, "2. sınıf Bahar", "2. sınıf Bahar").contains("aranabilir metin bulunamadı"))
}

