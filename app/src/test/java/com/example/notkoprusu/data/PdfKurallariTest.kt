package com.example.notkoprusu.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Kısıt: PDF tip / boyut / sayfa kuralları */
class PdfKurallariTest {
    private val pdf = "%PDF-1.7".toByteArray()

    @Test fun gecerliPdfKabulEdilir() = assertNull(PdfKurallari.hata("application/pdf", "not.pdf", 2_000_000, pdf))

    @Test fun pngReddedilir() =
        assertTrue(PdfKurallari.hata("image/png", "foto.png", 50_000, byteArrayOf(-119, 80, 78, 71, 13))!!.startsWith("Yalnızca PDF"))

    @Test fun uzantisiPdfAmaIcerigiDegilseReddedilir() =
        assertTrue(PdfKurallari.hata("application/pdf", "sahte.pdf", 100, "merhaba".toByteArray())!!.contains("gerçek bir PDF değil"))

    @Test fun onMegabaytiAsanReddedilir() =
        assertTrue(PdfKurallari.hata("application/pdf", "buyuk.pdf", PdfKurallari.MAX_BAYT + 1, pdf)!!.startsWith("Dosya çok büyük"))

    @Test fun tamOnMegabaytKabulEdilir() = assertNull(PdfKurallari.hata("application/pdf", "x.pdf", PdfKurallari.MAX_BAYT, pdf))

    @Test fun bosDosyaReddedilir() = assertEquals("Dosya boş", PdfKurallari.hata("application/pdf", "x.pdf", 0, pdf))

    @Test fun otuzSayfaSiniri() {
        assertNull(PdfKurallari.sayfaHatasi(30))
        assertTrue(PdfKurallari.sayfaHatasi(31)!!.contains("en çok 30"))
        assertTrue(PdfKurallari.sayfaHatasi(0) != null)
    }

    @Test fun boyutYazisi() {
        assertEquals("27 KB", PdfKurallari.mb(26_709))
        assertEquals("15,8 MB", PdfKurallari.mb(16_566_519))
    }
}
