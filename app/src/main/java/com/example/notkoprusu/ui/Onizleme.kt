package com.example.notkoprusu.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.notkoprusu.UiDurum
import com.example.notkoprusu.data.Kullanici
import com.example.notkoprusu.data.Not

// Yalnızca Android Studio "Compose Preview" içindir; uygulamayı etkilemez.
// Buradaki notlar ÖRNEK VERİDİR (gerçek kullanıcı verisi değil).
private val ornekKullanici = Kullanici(id = "u1", bolumId = "Bilgisayar Mühendisliği", altDonem = "2")

private val ornekNotlar = listOf(
    Not(id = "1", ownerUid = "u1", bolumId = "Bilgisayar Mühendisliği", dersAdi = "Veri Yapıları",
        hocaAdi = "Örnek Hoca", donem = "2024 Güz", harfNotu = "AA", baslik = "Vize özeti",
        sayfaSayisi = 12, hedefAltDonem = "2"),
    Not(id = "2", ownerUid = "u2", bolumId = "Bilgisayar Mühendisliği", dersAdi = "Nesne Yönelimli Programlama",
        hocaAdi = "Örnek Hoca 2", donem = "2024 Bahar", harfNotu = "BA", baslik = "Final soruları ve çözümler",
        sayfaSayisi = 20, hedefAltDonem = "2")
)

@Composable
private fun Cerceve(icerik: @Composable () -> Unit) = MaterialTheme { icerik() }

@Preview(name = "1 Giris", showBackground = true, widthDp = 360, heightDp = 740)
@Composable
fun OnizlemeGiris() = Cerceve {
    GirisEkrani(UiDurum(), { _, _ -> }, { _, _, _, _ -> }, PaddingValues(0.dp))
}

@Preview(name = "1b Kayit", showBackground = true, widthDp = 360, heightDp = 820)
@Composable
fun OnizlemeKayit() = Cerceve {
    GirisEkrani(UiDurum(), { _, _ -> }, { _, _, _, _ -> }, PaddingValues(0.dp), baslangicKayit = true)
}

@Preview(name = "2 Not listesi", showBackground = true, widthDp = 360, heightDp = 740)
@Composable
fun OnizlemeListe() = Cerceve {
    NotlarEkrani(UiDurum(girisYapildi = true, kullanici = ornekKullanici, notlar = ornekNotlar),
        PaddingValues(0.dp), {}, {}, {})
}

@Preview(name = "3 Bos liste", showBackground = true, widthDp = 360, heightDp = 740)
@Composable
fun OnizlemeBos() = Cerceve {
    NotlarEkrani(UiDurum(girisYapildi = true, kullanici = ornekKullanici), PaddingValues(0.dp), {}, {}, {})
}

@Preview(name = "4 Not paylas", showBackground = true, widthDp = 360, heightDp = 880)
@Composable
fun OnizlemePaylas() = Cerceve {
    PaylasEkrani(UiDurum(girisYapildi = true, kullanici = ornekKullanici), PaddingValues(0.dp), { _, _ -> }, {}, {})
}

@Preview(name = "5 Notlarim", showBackground = true, widthDp = 360, heightDp = 740)
@Composable
fun OnizlemeBenim() = Cerceve {
    BenimNotlarimEkrani(UiDurum(girisYapildi = true, kullanici = ornekKullanici, benimNotlarim = ornekNotlar.take(1)),
        PaddingValues(0.dp), {}, {})
}

@Preview(name = "6 Arama", showBackground = true, widthDp = 360, heightDp = 740)
@Composable
fun OnizlemeArama() = Cerceve {
    NotlarEkrani(UiDurum(girisYapildi = true, kullanici = ornekKullanici, notlar = ornekNotlar, listeGeldi = true),
        PaddingValues(0.dp), {}, {}, {})
}

@Preview(name = "7 Baglanti yok", showBackground = true, widthDp = 360, heightDp = 740)
@Composable
fun OnizlemeBaglantiYok() = Cerceve {
    NotlarEkrani(UiDurum(girisYapildi = true, kullanici = ornekKullanici,
        listeHatasi = "İnternet bağlantısı yok. Bağlantı gelince tekrar dene."), PaddingValues(0.dp), {}, {}, {})
}

@Preview(name = "8 Hesabim", showBackground = true, widthDp = 360, heightDp = 1200)
@Composable
fun OnizlemeHesap() = Cerceve {
    HesapEkrani(UiDurum(girisYapildi = true, kullanici = ornekKullanici, eposta = "ornek@ogr.okul.edu.tr"), PaddingValues(0.dp),
        {}, { _, _, _, _ -> }, {}, {}, {}, {})
}

@Preview(name = "9 Not onayi", showBackground = true, widthDp = 360, heightDp = 1000)
@Composable
fun OnizlemeOnay() = Cerceve {
    OnayEkrani(UiDurum(girisYapildi = true, kullanici = ornekKullanici, onayYetkisi = true,
        onayListesi = ornekNotlar.map { it.copy(durum = "bekliyor", sikayetler = if (it.id == "2") listOf("hoca_yanlis: Örnek şikâyet") else emptyList()) }),
        PaddingValues(0.dp), {}, { _, _, _ -> }, {}, {})
}
