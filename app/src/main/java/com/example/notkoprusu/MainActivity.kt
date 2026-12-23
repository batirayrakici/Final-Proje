package com.example.notkoprusu

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notkoprusu.ui.*

// Figma tasarımındaki renkler (docs/acilis-ekrani-tasarim.png). Gece modu: sistem karanlık temadayken KoyuPalet.
class Palet(
    val zemin: Color, val lacivert: Color, val gri: Color, val kart: Color, val alanZemin: Color, val kenar: Color,
    val yesil: Color, val yesilZemin: Color, val baglanti: Color,
    val hataZemin: Color, val hataKenar: Color, val hataYazi: Color, val kirmizi: Color
)

val AcikPalet = Palet(
    zemin = Color(0xFFF4F6F8), lacivert = Color(0xFF1E3A4C), gri = Color(0xFF6B7882), kart = Color.White,
    alanZemin = Color.White, kenar = Color(0xFFDDE1E6), yesil = Color(0xFF2E7D32), yesilZemin = Color(0xFFE1F0E1),
    baglanti = Color(0xFF2F6DB5), hataZemin = Color(0xFFFDECEA), hataKenar = Color(0xFFF5C2BE),
    hataYazi = Color(0xFF8C1D18), kirmizi = Color(0xFFB3261E)
)

val KoyuPalet = Palet(
    zemin = Color(0xFF16181B), lacivert = Color(0xFFE8EAED), gri = Color(0xFFA9B0B8), kart = Color(0xFF22262B),
    alanZemin = Color(0xFF1C1F23), kenar = Color(0xFF3A4048), yesil = Color(0xFF8FD694), yesilZemin = Color(0xFF1F3A24),
    baglanti = Color(0xFF8AB4F8), hataZemin = Color(0xFF3B1F1D), hataKenar = Color(0xFF6B3430),
    hataYazi = Color(0xFFFFB4AB), kirmizi = Color(0xFFFF8A80)
)

val LocalPalet = staticCompositionLocalOf { AcikPalet }

val Vurgu = Color(0xFFF2C94C)   // sarı yalnızca vurgu (Paylaş düğmesi, ana buton): iki temada da aynı
val Zemin: Color @Composable get() = LocalPalet.current.zemin
val Lacivert: Color @Composable get() = LocalPalet.current.lacivert
val Gri: Color @Composable get() = LocalPalet.current.gri
val Kart: Color @Composable get() = LocalPalet.current.kart
val AlanZemin: Color @Composable get() = LocalPalet.current.alanZemin
val Kenar: Color @Composable get() = LocalPalet.current.kenar
val Yesil: Color @Composable get() = LocalPalet.current.yesil
val YesilZemin: Color @Composable get() = LocalPalet.current.yesilZemin
val Baglanti: Color @Composable get() = LocalPalet.current.baglanti
val HataZemin: Color @Composable get() = LocalPalet.current.hataZemin
val HataKenar: Color @Composable get() = LocalPalet.current.hataKenar
val HataYazi: Color @Composable get() = LocalPalet.current.hataYazi
val Kirmizi: Color @Composable get() = LocalPalet.current.kirmizi

enum class Ekran { NOTLAR, PAYLAS, BENIM, TRANSKRIPT, HESAP, ONAY }

class MainActivity : ComponentActivity() {
    private val vm: NotViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Tema tercihi: "sistem" (varsayılan), "koyu" veya "acik". Notlar ekranındaki düğme koyu/açık arasında geçirir ve saklar.
            val ayarlar = remember { getSharedPreferences("ayarlar", MODE_PRIVATE) }
            var tema by rememberSaveable { mutableStateOf(ayarlar.getString("tema", "sistem") ?: "sistem") }
            val sistemKoyu = isSystemInDarkTheme()
            val koyu = when (tema) { "koyu" -> true; "acik" -> false; else -> sistemKoyu }
            // Gerçek cihaz hatası (Android 15+, kenardan kenara): durum çubuğu simgeleri zemin rengine göre seçilir
            val gorunum = LocalView.current
            SideEffect {
                val kontrol = WindowCompat.getInsetsController((gorunum.context as Activity).window, gorunum)
                kontrol.isAppearanceLightStatusBars = !koyu
                kontrol.isAppearanceLightNavigationBars = !koyu
            }
            CompositionLocalProvider(LocalPalet provides (if (koyu) KoyuPalet else AcikPalet)) {
            MaterialTheme(colorScheme = if (koyu) darkColorScheme() else lightColorScheme()) {
                val durum by vm.durum.collectAsStateWithLifecycle()
                // rememberSaveable: ekran döndürülünce açık ekran kaybolmaz
                var ekran by rememberSaveable { mutableStateOf(Ekran.NOTLAR) }
                // Transkript ekranına Paylaş'tan ya da Hesabım'dan gelinir; geri dönüş geldiği yere olur
                var transkriptDonus by rememberSaveable { mutableStateOf(Ekran.PAYLAS) }
                val snack = remember { SnackbarHostState() }

                LaunchedEffect(durum.mesaj) {
                    durum.mesaj?.let { snack.showSnackbar(it); vm.mesajiTuket() }
                }

                Scaffold(snackbarHost = { SnackbarHost(snack) }) { pad ->
                    val acikPdf = durum.acikPdf
                    if (!durum.girisYapildi) {
                        GirisEkrani(durum, vm::girisYap, vm::kayitOl, pad,
                            kodDogrula = vm::epostaKodunuDogrula, kodTekrar = vm::kodTekrarGonder, kodIptal = vm::kodEkraniniKapat)
                    } else if (acikPdf != null) {
                        // Kısıt: PDF görüntüleyici; geri tuşu da kapatır
                        BackHandler { vm.pdfKapat() }
                        PdfEkrani(acikPdf, pad, geri = vm::pdfKapat, kaydet = vm::pdfKaydet)
                    } else when (ekran) {
                        Ekran.NOTLAR -> NotlarEkrani(durum, pad,
                            paylas = { ekran = Ekran.PAYLAS }, benim = { ekran = Ekran.BENIM }, hesap = { ekran = Ekran.HESAP },
                            yenile = vm::yenile, pdfAc = vm::pdfAc, icerikAra = vm::icerikAra, aktar = vm::pdfeAktar,
                            sikayet = { n, sebep, aciklama -> vm.sikayetEt(n, sebep, aciklama) })
                        Ekran.PAYLAS -> PaylasEkrani(durum, pad,
                            gonder = { not, pdf -> vm.paylas(not, pdf) { ekran = Ekran.NOTLAR } }, geri = { ekran = Ekran.NOTLAR },
                            transkriptAc = { transkriptDonus = Ekran.PAYLAS; ekran = Ekran.TRANSKRIPT })
                        Ekran.TRANSKRIPT -> TranskriptEkrani(durum, pad,
                            dogrula = { uri -> vm.transkriptDogrula(uri) { ekran = transkriptDonus } }, geri = { ekran = transkriptDonus })
                        Ekran.HESAP -> HesapEkrani(durum, pad,
                            altDonemDegistir = { d -> vm.altDonemDegistir(d) { ekran = Ekran.NOTLAR } },
                            sifreDegistir = { m, y, t, tamam -> vm.sifreDegistir(m, y, t, tamam) },
                            hesapSil = { onay -> vm.hesapSil(onay) { ekran = Ekran.NOTLAR } },
                            transkriptAc = { transkriptDonus = Ekran.HESAP; ekran = Ekran.TRANSKRIPT },
                            cikis = { ekran = Ekran.NOTLAR; vm.cikis() }, geri = { ekran = Ekran.NOTLAR },
                            koyuMu = koyu,
                            temaDegistir = {
                                tema = if (koyu) "acik" else "koyu"
                                ayarlar.edit().putString("tema", tema).apply()
                            },
                            onayAc = { ekran = Ekran.ONAY })
                        Ekran.ONAY -> OnayEkrani(durum, pad, pdfAc = vm::pdfAc,
                            karar = { n, onayla, neden -> vm.notKarar(n, onayla, neden) },
                            yenile = { vm.yenile() }, geri = { ekran = Ekran.HESAP })
                        Ekran.BENIM -> BenimNotlarimEkrani(durum, pad, sil = vm::sil, geri = { ekran = Ekran.NOTLAR }, pdfAc = vm::pdfAc,
                            aktar = vm::pdfeAktar)
                    }
                }
            }
            }
        }
    }
}
