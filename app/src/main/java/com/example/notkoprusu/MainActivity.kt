package com.example.notkoprusu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notkoprusu.ui.*

// Figma tasarımındaki renkler (docs/acilis-ekrani-tasarim.png)
val Zemin = Color(0xFFFFF0B3)
val Vurgu = Color(0xFFF2C94C)
val Lacivert = Color(0xFF1E3A4C)
val Gri = Color(0xFF6B7882)

enum class Ekran { NOTLAR, PAYLAS, BENIM }

class MainActivity : ComponentActivity() {
    private val vm: NotViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val durum by vm.durum.collectAsStateWithLifecycle()
                // rememberSaveable: ekran döndürülünce açık ekran kaybolmaz
                var ekran by rememberSaveable { mutableStateOf(Ekran.NOTLAR) }
                val snack = remember { SnackbarHostState() }

                LaunchedEffect(durum.mesaj) {
                    durum.mesaj?.let { snack.showSnackbar(it); vm.mesajiTuket() }
                }

                Scaffold(snackbarHost = { SnackbarHost(snack) }) { pad ->
                    val acikPdf = durum.acikPdf
                    if (!durum.girisYapildi) {
                        GirisEkrani(durum, vm::girisYap, vm::kayitOl, pad)
                    } else if (acikPdf != null) {
                        // Kısıt: PDF görüntüleyici; geri tuşu da kapatır
                        BackHandler { vm.pdfKapat() }
                        PdfEkrani(acikPdf, pad, geri = vm::pdfKapat, kaydet = vm::pdfKaydet)
                    } else when (ekran) {
                        Ekran.NOTLAR -> NotlarEkrani(durum, pad,
                            paylas = { ekran = Ekran.PAYLAS }, benim = { ekran = Ekran.BENIM }, cikis = vm::cikis,
                            yenile = vm::yenile, pdfAc = vm::pdfAc, icerikAra = vm::icerikAra, aktar = vm::pdfeAktar)
                        Ekran.PAYLAS -> PaylasEkrani(durum, pad,
                            gonder = { not, pdf -> vm.paylas(not, pdf) { ekran = Ekran.NOTLAR } }, geri = { ekran = Ekran.NOTLAR })
                        Ekran.BENIM -> BenimNotlarimEkrani(durum, pad, sil = vm::sil, geri = { ekran = Ekran.NOTLAR }, pdfAc = vm::pdfAc,
                            aktar = vm::pdfeAktar)
                    }
                }
            }
        }
    }
}
