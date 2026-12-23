package com.example.notkoprusu.ui

import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.notkoprusu.*
import com.example.notkoprusu.R
import com.example.notkoprusu.data.Alinti
import com.example.notkoprusu.data.Baglantilar
import com.example.notkoprusu.data.Dogrulama
import com.example.notkoprusu.data.EpostaKurallari
import com.example.notkoprusu.data.TestHesabi
import com.example.notkoprusu.data.HesapKurallari
import com.example.notkoprusu.data.PdfAktarim
import com.example.notkoprusu.data.NotArama
import com.example.notkoprusu.data.NotDurumu
import com.example.notkoprusu.data.PdfDosya
import com.example.notkoprusu.data.PdfKurallari
import com.example.notkoprusu.data.PdfSonuc
import com.example.notkoprusu.data.SikayetKurallari
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import com.example.notkoprusu.data.Not

private val BOLUMLER = listOf("Bilgisayar Mühendisliği", "Elektrik-Elektronik Mühendisliği", "Makine Mühendisliği")
private val DONEMLER = listOf("1. sınıf Güz", "1. sınıf Bahar", "2. sınıf Güz", "2. sınıf Bahar")

// Figma tasarımındaki ek renkler
private val Mavi = Color(0xFF2F6DB5)
private val KoyuSari = Color(0xFF3D3318)
private val Sekil = RoundedCornerShape(14.dp)

@Composable
private fun alanRenkleri() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = AlanZemin, unfocusedContainerColor = AlanZemin,
    focusedBorderColor = Lacivert, unfocusedBorderColor = Kenar
)

@Composable
private fun Etiket(t: String) = Text(t, color = Gri, fontSize = 14.sp, fontWeight = FontWeight.Medium)

@Composable
private fun Alan(
    etiket: String, deger: String, yer: String, degisti: (String) -> Unit,
    klavye: KeyboardType = KeyboardType.Text, sifre: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Etiket(etiket)
        OutlinedTextField(
            deger, degisti, placeholder = { Text(yer, color = Gri) }, singleLine = true, shape = Sekil,
            colors = alanRenkleri(), keyboardOptions = KeyboardOptions(keyboardType = klavye),
            visualTransformation = if (sifre) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Secim(etiket: String, deger: String, yer: String, secenekler: List<String>, secildi: (String) -> Unit) {
    var acik by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Etiket(etiket)
        ExposedDropdownMenuBox(expanded = acik, onExpandedChange = { acik = it }) {
            OutlinedTextField(
                value = deger, onValueChange = {}, readOnly = true, shape = Sekil, colors = alanRenkleri(),
                placeholder = { Text(yer, color = Gri) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(acik) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = acik, onDismissRequest = { acik = false }) {
                secenekler.forEach { s -> DropdownMenuItem(text = { Text(s) }, onClick = { secildi(s); acik = false }) }
            }
        }
    }
}

@Composable
private fun AnaButon(yazi: String, etkin: Boolean, tikla: () -> Unit) {
    Button(
        onClick = tikla, enabled = etkin, shape = Sekil,
        colors = ButtonDefaults.buttonColors(containerColor = Vurgu, contentColor = KoyuSari),
        modifier = Modifier.fillMaxWidth().height(52.dp)
    ) { Text(yazi, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
}

@Composable
private fun KodEkrani(
    adres: String, yukleniyor: Boolean, pad: PaddingValues,
    dogrula: (String) -> Unit, tekrar: () -> Unit, iptal: () -> Unit
) {
    var kod by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Zemin).padding(pad).padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Spacer(Modifier.height(24.dp))
        Text("E-postanı doğrula", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Lacivert)
        Text("$adres adresine bir doğrulama kodu gönderdik. Kodu aşağıya yaz. Birkaç dakika içinde gelmezse gereksiz (spam) klasörüne bak.",
            color = Gri, fontSize = 16.sp)
        Alan("Doğrulama kodu", kod, "E-postandaki kod", { kod = it.filter { c -> c.isDigit() }.take(10) }, KeyboardType.Number)
        AnaButon(if (yukleniyor) "Doğrulanıyor…" else "Doğrula", HesapKurallari.dogrulamaKoduGecerli(kod) && !yukleniyor) { dogrula(kod) }
        TextButton(onClick = tekrar, enabled = !yukleniyor) { Text("Kodu tekrar gönder", color = Lacivert) }
        TextButton(onClick = iptal) { Text("← Geri", color = Lacivert) }
    }
}

@Composable
fun GirisEkrani(
    durum: UiDurum,
    giris: (String, String) -> Unit,
    kayit: (String, String, String, String) -> Unit,
    pad: PaddingValues,
    baslangicKayit: Boolean = false,
    kodDogrula: (String) -> Unit = {},
    kodTekrar: () -> Unit = {},
    kodIptal: () -> Unit = {}
) {
    // Hafta 6: kayıt sonrası e-postaya gelen kod bekleniyorsa yalnızca kod ekranı gösterilir
    durum.kodBekleyenEposta?.let { adres ->
        KodEkrani(adres, durum.yukleniyor, pad, kodDogrula, kodTekrar, kodIptal)
        return
    }
    var eposta by rememberSaveable { mutableStateOf("") }
    var sifre by rememberSaveable { mutableStateOf("") }
    var bolum by rememberSaveable { mutableStateOf("") }
    var altDonem by rememberSaveable { mutableStateOf("") }
    var yeniHesap by rememberSaveable { mutableStateOf(baslangicKayit) }

    // Girdi doğrulaması: boşken buton kapalı
    val epostaGecerli = if (yeniHesap) (EpostaKurallari.ogrenciMi(eposta) || TestHesabi.izinli(eposta)) else eposta.contains("@")
    val hazir = epostaGecerli && sifre.length >= 6 && (!yeniHesap || (bolum.isNotEmpty() && altDonem.isNotEmpty()))

    Column(
        Modifier.fillMaxSize().background(Zemin).padding(pad).padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        // Uygulama logosu (Figma "Logo" sayfası): lacivert zemin + köprülü defter
        Box(Modifier.size(84.dp).background(Color(0xFF1E3A4C), RoundedCornerShape(22.dp)), contentAlignment = Alignment.Center) {
            Image(painterResource(R.drawable.ic_launcher_foreground), contentDescription = "NotKöprüsü logosu",
                modifier = Modifier.size(120.dp))
        }
        Text("NotKöprüsü", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Lacivert)
        Text("Doğru hocanın notuna ulaş.", color = Gri, fontSize = 17.sp)
        Spacer(Modifier.height(8.dp))
        Alan("Okul e-postası", eposta, "ad.soyad@okul.edu.tr", { eposta = it }, KeyboardType.Email)
        if (yeniHesap && eposta.isNotEmpty() && !epostaGecerli) {
            Text(EpostaKurallari.HATA, color = Kirmizi, fontSize = 13.sp)
        }
        Alan("Şifre", sifre, "En az 6 karakter", { sifre = it }, KeyboardType.Password, sifre = true)
        if (yeniHesap) {
            Secim("Bölüm", bolum, "Bölümünü seç", BOLUMLER) { bolum = it }
            Secim("Alt dönem", altDonem, "Dönemini seç", DONEMLER) { altDonem = it }
        }
        Spacer(Modifier.height(6.dp))
        AnaButon(if (yeniHesap) "Kayıt ol" else "Giriş yap", hazir && !durum.yukleniyor) {
            if (yeniHesap) kayit(eposta, sifre, bolum, altDonem) else giris(eposta, sifre)
        }
        Text("Notlar yalnızca aynı bölümün ilgili alt dönemine açılır.", color = Gri, fontSize = 14.sp)
        if (yeniHesap) {
            Text("Kayıt olarak kullanım koşullarını kabul edersin.", color = Gri, fontSize = 14.sp)
            KuralBaglantilari()
        }
        TextButton(onClick = { yeniHesap = !yeniHesap }) {
            Text(if (yeniHesap) "Hesabım var" else "Hesap oluştur", color = Lacivert)
        }
    }
}

@Composable
fun NotlarEkrani(
    durum: UiDurum, pad: PaddingValues, paylas: () -> Unit, benim: () -> Unit, hesap: () -> Unit,
    yenile: () -> Unit = {}, pdfAc: (Not) -> Unit = {},
    icerikAra: (String) -> Unit = {}, aktar: (Not, Uri) -> Unit = { _, _ -> },
    sikayet: (Not, String, String) -> Unit = { _, _, _ -> }
) {
    var sikayetNotu by remember { mutableStateOf<Not?>(null) }
    sikayetNotu?.let { n ->
        SikayetPenceresi(n, kapat = { sikayetNotu = null }) { sebep, aciklama -> sikayetNotu = null; sikayet(n, sebep, aciklama) }
    }
    // Çekirdek özellik 2: arama + dönem + harf notu filtresi (rememberSaveable: döndürünce kaybolmaz)
    var arama by rememberSaveable { mutableStateOf("") }
    var secilenDonem by rememberSaveable { mutableStateOf<String?>(null) }
    var secilenHarf by rememberSaveable { mutableStateOf<String?>(null) }
    val donemler = remember(durum.notlar) { durum.notlar.map { NotArama.normalDonem(it.donem) }.distinct().sorted() }
    val harfler = remember(durum.notlar) { Dogrulama.HARFLER.filter { h -> durum.notlar.any { it.harfNotu == h } } }
    // Hafta 5: PDF içinde tam metin arama (sunucu). Sonuç ekrandaki sorguya aitse kullanılır.
    LaunchedEffect(arama) { icerikAra(arama) }
    val sunucuEslesen = if (durum.icerikSorgusu == arama.trim()) durum.icerikSonuclari else emptyMap()
    val liste = remember(durum.notlar, arama, secilenDonem, secilenHarf, sunucuEslesen) {
        NotArama.uygula(durum.notlar, arama, secilenDonem, secilenHarf, sunucuEslesen.keys)
    }
    val filtreVar = arama.isNotBlank() || secilenDonem != null || secilenHarf != null

    Column(Modifier.fillMaxSize().background(Zemin).padding(pad)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Notlar", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Lacivert)
            Row {
                TextButton(onClick = benim) { Text("Paylaşımlarım", color = Lacivert) }
                // Hafta 6: koyu/açık mod ve çıkış artık Hesabım ekranında
                TextButton(onClick = hesap) { Text("Hesabım", color = Lacivert) }
            }
        }

        // Hata yönetimi: liste çekilemediyse kalıcı bant + Tekrar dene (eski liste altta kalır)
        durum.listeHatasi?.let { hata ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                    .background(HataZemin, Sekil).border(1.dp, HataKenar, Sekil)
                    .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(hata, Modifier.weight(1f), color = HataYazi, fontSize = 14.sp)
                TextButton(onClick = yenile, enabled = !durum.listeYukleniyor) {
                    Text(if (durum.listeYukleniyor) "Deneniyor…" else "Tekrar dene", color = Lacivert, fontWeight = FontWeight.Bold)
                }
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            // Arama ve filtreler listenin ilk öğeleri: yatay ekranda da liste için yer kalır (Hafta 4 testi)
            LazyColumn(contentPadding = PaddingValues(bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item(key = "arama") {
                    OutlinedTextField(
                        value = arama, onValueChange = { arama = it.take(40) }, singleLine = true, shape = Sekil,
                        colors = alanRenkleri(),
                        placeholder = { Text("Ders, hoca, başlık veya PDF içinde ara", color = Gri) },
                        trailingIcon = { if (arama.isNotEmpty()) TextButton(onClick = { arama = "" }) { Text("Temizle", color = Lacivert) } },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
                if (donemler.isNotEmpty()) item(key = "donem") {
                    Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Cip("Tüm dönemler", secilenDonem == null) { secilenDonem = null }
                        donemler.forEach { d -> Cip(d, secilenDonem == d) { secilenDonem = if (secilenDonem == d) null else d } }
                    }
                }
                if (harfler.size > 1) item(key = "harf") {
                    Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Cip("Tüm notlar", secilenHarf == null) { secilenHarf = null }
                        harfler.forEach { h -> Cip(h, secilenHarf == h) { secilenHarf = if (secilenHarf == h) null else h } }
                    }
                }
                if (filtreVar && durum.notlar.isNotEmpty()) item(key = "sayac") {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${liste.size} / ${durum.notlar.size} not" + if (durum.icerikAraniyor) " · PDF'lerde aranıyor…" else "",
                            color = Gri, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = { arama = ""; secilenDonem = null; secilenHarf = null }) {
                            Text("Filtreleri temizle", color = Lacivert, fontSize = 13.sp)
                        }
                    }
                }
                val bosMesaj = when {
                    durum.listeYukleniyor && !durum.listeGeldi -> null
                    // Liste hiç gelmediyse "not yok" denmez: sorun bağlantıdadır, bant zaten üstte
                    !durum.listeGeldi && durum.listeHatasi != null -> "Notlar şu an gösterilemiyor."
                    durum.notlar.isEmpty() -> "Henüz senin dönemine paylaşılmış not yok."
                    liste.isEmpty() -> "Aramana uyan not bulunamadı."
                    else -> null
                }
                if (durum.listeYukleniyor && !durum.listeGeldi) item(key = "yukleniyor") {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Lacivert)
                    }
                } else if (bosMesaj != null) item(key = "bos") {
                    Text(bosMesaj, Modifier.fillMaxWidth().padding(32.dp), color = Gri, textAlign = TextAlign.Center)
                } else items(liste, key = { it.id }) { n ->
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        NotKarti(n, aciliyor = durum.pdfAciliyor == n.id, pdfAc = pdfAc,
                            alinti = sunucuEslesen[n.id], aktar = aktar,
                            sikayet = if (durum.benimNotlarim.any { it.id == n.id }) null else ({ sikayetNotu = n }))
                    }
                }
            }
            ExtendedFloatingActionButton(
                onClick = paylas, containerColor = Vurgu, contentColor = KoyuSari,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) { Text("+ Paylaş", fontWeight = FontWeight.Bold) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Cip(yazi: String, secili: Boolean, tikla: () -> Unit) {
    FilterChip(
        selected = secili, onClick = tikla, label = { Text(yazi) }, shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Kart, labelColor = Lacivert,
            selectedContainerColor = Mavi, selectedLabelColor = Color.White
        ),
        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = secili, borderColor = Kenar, selectedBorderColor = Mavi)
    )
}

@Composable
private fun Rozet(yazi: String) {
    Box(
        Modifier.background(YesilZemin, RoundedCornerShape(50)).border(1.dp, Yesil.copy(alpha = 0.5f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) { Text(yazi, color = Yesil, fontSize = 13.sp, fontWeight = FontWeight.Medium) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotKarti(
    n: Not, aciliyor: Boolean = false, pdfAc: ((Not) -> Unit)? = null,
    alinti: String? = null, aktar: ((Not, Uri) -> Unit)? = null,
    durumGoster: Boolean = false, sikayet: (() -> Unit)? = null, sil: (() -> Unit)? = null
) {
    // Hafta 5 / hoca isteği 3: notu PDF olarak dışa aktarma; kullanıcı kaydedeceği yeri seçer
    val aktarici = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) aktar?.invoke(n, uri)
    }
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Kart), border = BorderStroke(1.dp, Kenar)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(n.baslik, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Lacivert)
                Text("${n.dersAdi} · ${n.hocaAdi} · ${NotArama.normalDonem(n.donem)}", color = Gri, fontSize = 13.sp)
                Text("${n.sayfaSayisi} sayfa" + if (n.dosyaYolu != null) " · PDF" else "", color = Gri, fontSize = 13.sp)
                // Hafta 5: eşleşme PDF'in içindeyse aranan kelime kalın gösterilir
                if (alinti != null) Text(
                    buildAnnotatedString {
                        append("PDF içinde: …")
                        Alinti.parcala(alinti).forEach { (parca, vurgu) ->
                            if (vurgu) withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Lacivert)) { append(parca) }
                            else append(parca)
                        }
                        append("…")
                    },
                    color = Gri, fontSize = 13.sp,
                    modifier = Modifier.background(AlanZemin, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)
                )
                // Taranmış (resim) PDF'te metin çıkmaz; içerik aramasında bulunamayacağı açıkça söylenir
                if (n.dosyaYolu != null && !n.icerikVar)
                    Text("PDF içinde aranabilir metin yok", color = Gri, fontSize = 12.sp)
                if (!n.aciklama.isNullOrBlank())
                    Text(n.aciklama, color = Lacivert, fontSize = 13.sp, maxLines = 3)
                // Sürüm 9: paylaşan kendi notunun onay durumunu ve varsa ret nedenini görür
                if (durumGoster) Text(
                    NotDurumu.metin(n.durum, n.redNedeni), fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    color = when (n.durum) { NotDurumu.ONAYLI -> Yesil; NotDurumu.REDDEDILDI -> Kirmizi; else -> Lacivert }
                )
                FlowRow {
                    // Kısıt: PDF'i olan notta indirip görüntüleme
                    if (n.dosyaYolu != null && pdfAc != null) TextButton(onClick = { pdfAc(n) }, enabled = !aciliyor) {
                        Text(if (aciliyor) "PDF indiriliyor…" else "PDF'i aç", color = Baglanti, fontWeight = FontWeight.Bold)
                    }
                    if (aktar != null) TextButton(onClick = { aktarici.launch(PdfAktarim.dosyaAdi(n)) }) {
                        Text("PDF'e aktar", color = Baglanti, fontWeight = FontWeight.Bold)
                    }
                    if (sikayet != null) TextButton(onClick = sikayet) { Text("Şikâyet et", color = Gri) }
                    if (sil != null) TextButton(onClick = sil) { Text("Sil", color = Kirmizi) }
                }
            }
            Spacer(Modifier.width(8.dp))
            // Transkriptle doğrulanmışsa "✓ transkript"; değilse öğrencinin kendi beyanıdır ve açıkça söylenir
            Rozet(if (n.harfNotuBeyan) "${n.harfNotu} (beyan)" else "${n.harfNotu} ✓ transkript")
        }
    }
}

@Composable
fun PaylasEkrani(
    durum: UiDurum, pad: PaddingValues, gonder: (Not, Uri?) -> Unit, geri: () -> Unit, transkriptAc: () -> Unit
) {
    var ders by rememberSaveable { mutableStateOf("") }
    // Hafta 6: transkriptini doğrulayan, dersi ve harf notunu transkriptinden gelen listeden seçer
    var secilenDers by rememberSaveable { mutableStateOf("") }
    val dogrulandi = durum.transkript?.dogrulandi == true
    val dersSecenekleri = durum.dogrulanmisDersler.filter { it.harfNotu in Dogrulama.HARFLER }
    val secili = dersSecenekleri.firstOrNull { it.etiket == secilenDers }
    var hoca by rememberSaveable { mutableStateOf("") }
    var donem by rememberSaveable { mutableStateOf("") }
    var harf by rememberSaveable { mutableStateOf("") }
    var baslik by rememberSaveable { mutableStateOf("") }
    var hedef by rememberSaveable { mutableStateOf("") }
    var beyan by rememberSaveable { mutableStateOf(false) }   // Sürüm 9: doğruluk beyanı ve kullanım koşulları
    var aciklama by rememberSaveable { mutableStateOf("") }   // Hafta 5: isteğe bağlı not metni
    // Kısıt: seçilen PDF (döndürmede kaybolmasın diye Uri metin olarak saklanır)
    var pdfUri by rememberSaveable { mutableStateOf<String?>(null) }
    var pdfDurum by remember { mutableStateOf<PdfSonuc?>(null) }
    var inceleniyor by remember { mutableStateOf(false) }
    val context = LocalContext.current
    // Tür denetimini uygulama yapsın diye seçici tüm dosyaları gösterir; PDF olmayan reddedilir
    val secici = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) pdfUri = uri.toString()
    }
    LaunchedEffect(pdfUri) {
        val u = pdfUri ?: return@LaunchedEffect
        inceleniyor = true
        pdfDurum = PdfDosya.incele(context, Uri.parse(u))
        inceleniyor = false
    }
    val gecerli = pdfDurum as? PdfSonuc.Gecerli

    // Hafta 6: sunucu doğrulamayı zorunlu kıldıysa ve kullanıcı doğrulamadıysa form yerine yönlendirme gösterilir
    if (durum.transkript?.paylasimEngelli == true) {
        Column(Modifier.fillMaxSize().background(Zemin).padding(pad).padding(20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = geri) { Text("← Geri", color = Lacivert) }
            Text("Önce transkriptini doğrula", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Lacivert)
            Text("Paylaşılan notların gerçek öğrencilerden geldiğinden emin olmak için, not paylaşmadan önce okulundan aldığın " +
                "transkripti bir kez doğrulaman gerekiyor. Dosyan saklanmaz.", color = Gri, fontSize = 15.sp)
            AnaButon("Transkriptimi doğrula", true, transkriptAc)
        }
        return
    }

    Column(Modifier.fillMaxSize().background(Zemin).padding(pad).padding(20.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = geri) { Text("← Geri", color = Lacivert) }
        Text("Notu paylaş", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Lacivert)
        if (durum.transkript != null && !dogrulandi && !durum.transkript.izinli) {
            // Zorunlu değilken (geçiş dönemi) yumuşak hatırlatma
            Text("Transkriptini doğrularsan notların \"✓ transkript\" rozeti taşır.", color = Gri, fontSize = 14.sp)
            OutlinedButton(onClick = transkriptAc, shape = Sekil, modifier = Modifier.fillMaxWidth().height(46.dp),
                border = BorderStroke(1.dp, Lacivert)) {
                Text("Transkriptimi doğrula", color = Lacivert, fontWeight = FontWeight.Bold)
            }
        }
        if (dogrulandi) {
            Secim("Ders (transkriptinden) *", secilenDers, "Seç", dersSecenekleri.map { it.etiket }) { secilenDers = it }
        } else {
            Alan("Ders *", ders, "Ders adı", { ders = it })
        }
        Alan("Hoca *", hoca, "Hoca adı", { hoca = it })
        Alan("Dönem *", donem, "Örn. 2025 Güz", { donem = it })
        if (!dogrulandi) Secim("Aldığın harf notu (beyan) *", harf, "Seç", Dogrulama.HARFLER) { harf = it }
        else Text("Harf notu transkriptinden alınır: ${secili?.harfNotu ?: "-"}", color = Gri, fontSize = 14.sp)
        Alan("Başlık *", baslik, "Kısa başlık", { baslik = it.take(Dogrulama.MAX_BASLIK) })

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Etiket("Notun PDF dosyası * (en çok 10 MB, 30 sayfa)")
            OutlinedButton(onClick = { secici.launch(arrayOf("*/*")) }, shape = Sekil, enabled = !durum.yukleniyor,
                modifier = Modifier.fillMaxWidth().height(50.dp), border = BorderStroke(1.dp, Lacivert)) {
                Text(if (pdfUri == null) "PDF seç" else "Başka PDF seç", color = Lacivert, fontWeight = FontWeight.Bold)
            }
            when {
                inceleniyor -> Text("Dosya denetleniyor…", color = Gri, fontSize = 13.sp)
                pdfDurum is PdfSonuc.Gecerli -> (pdfDurum as PdfSonuc.Gecerli).let { p ->
                    Text("✓ ${p.ad} · ${PdfKurallari.mb(p.boyut)} · ${p.sayfa} sayfa", color = Yesil, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                pdfDurum is PdfSonuc.Hatali ->
                    Text("✗ ${(pdfDurum as PdfSonuc.Hatali).mesaj}", color = Kirmizi, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }

        Secim("Hangi alt dönem görsün? *", hedef, "Seç", DONEMLER) { hedef = it }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Etiket("Açıklama (isteğe bağlı)")
            OutlinedTextField(
                aciklama, { aciklama = it.take(Dogrulama.MAX_ACIKLAMA) }, shape = Sekil, colors = alanRenkleri(),
                placeholder = { Text("Örn. Vize konuları, çözümlü sorular var", color = Gri) },
                minLines = 2, maxLines = 5, modifier = Modifier.fillMaxWidth(),
                supportingText = { Text("${aciklama.length} / ${Dogrulama.MAX_ACIKLAMA}", color = Gri) }
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(beyan, { beyan = it })
            Text("Bu notu ben hazırladım; ders, hoca ve dönem bilgisi doğru. Kullanım koşullarını kabul ediyorum.",
                color = Lacivert, fontSize = 14.sp, modifier = Modifier.weight(1f))
        }
        KuralBaglantilari()
        AnaButon(if (durum.yukleniyor) "Yükleniyor…" else "Onaya gönder",
            beyan && !durum.yukleniyor && !inceleniyor && hedef.isNotEmpty() && gecerli != null && (!dogrulandi || secili != null)) {
            gonder(Not(dersAdi = (secili?.dersAdi ?: ders).trim(), hocaAdi = hoca.trim(), donem = donem.trim(),
                harfNotu = secili?.harfNotu ?: harf,
                baslik = baslik.trim(), sayfaSayisi = gecerli?.sayfa ?: 0, hedefAltDonem = hedef,
                aciklama = aciklama.trim().ifEmpty { null }), pdfUri?.let(Uri::parse))
        }
        Text("Notun hemen yayınlanmaz: hoca bilgisi ve PDF kontrol edildikten sonra görünür. * işaretli alanlar zorunludur. Sayfa sayısı PDF'ten okunur ve sunucuda yeniden denetlenir. PDF yalnızca aynı bölümün seçtiğin alt dönemine açılır.",
            color = Gri, fontSize = 13.sp)
    }
}

/**
 * Hafta 6: transkript doğrulama ekranı. Açık rıza alınır, PDF seçilir, sunucu dersleri okur ve dosyayı atar.
 * Kullanıcıya neyin saklanıp neyin saklanmadığı açıkça yazılır.
 */
@Composable
fun TranskriptEkrani(durum: UiDurum, pad: PaddingValues, dogrula: (Uri) -> Unit, geri: () -> Unit) {
    var riza by rememberSaveable { mutableStateOf(false) }
    val secici = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) dogrula(uri)
    }
    Column(Modifier.fillMaxSize().background(Zemin).padding(pad).padding(20.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = geri) { Text("← Geri", color = Lacivert) }
        Text("Transkriptini doğrula", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Lacivert)
        if (durum.transkript?.dogrulandi == true) {
            Text("✓ Transkriptin doğrulandı (${durum.dogrulanmisDersler.size} ders). Güncel bir transkript yüklersen dersler yenilenir.",
                color = Yesil, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
        Text("Okulundan (OBS ya da e-Devlet) aldığın \"Öğrenci Not Durum Belgesi\" PDF'ini seç. Metin içeren PDF olmalı; " +
            "fotoğraf ya da tarama okunamaz.", color = Gri, fontSize = 15.sp)
        Column(Modifier.fillMaxWidth().background(AlanZemin, Sekil).border(1.dp, Kenar, Sekil).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Dosyana ne olur?", color = Lacivert, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("• Dosya sunucuya yalnızca okunmak için gider ve hemen atılır; hiçbir yerde saklanmaz.", color = Gri, fontSize = 14.sp)
            Text("• Yalnızca derslerin ve harf notların kaydedilir. Adın, T.C. kimlik numaran ve okul numaran saklanmaz.",
                color = Gri, fontSize = 14.sp)
            Text("• Aynı transkript başka hesapta kullanılamasın diye tek yönlü, geri çözülemeyen bir özet tutulur.",
                color = Gri, fontSize = 14.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(riza, { riza = it })
            Text("Yukarıdakileri okudum, transkriptimin bu amaçla işlenmesini kabul ediyorum.", color = Lacivert, fontSize = 14.sp,
                modifier = Modifier.weight(1f))
        }
        AnaButon(if (durum.yukleniyor) "Doğrulanıyor…" else "PDF seç ve doğrula", riza && !durum.yukleniyor) {
            secici.launch(arrayOf("application/pdf"))
        }
        Text("Bu kontrol belgenin içindeki ders ve notlara ve okul e-postana bakar. Sahte düzenlenmiş bir belgeyi kesin olarak yakalayamaz.",
            color = Gri, fontSize = 13.sp)
    }
}

@Composable
private fun Kutu(baslik: String, icerik: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(AlanZemin, Sekil).border(1.dp, Kenar, Sekil).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(baslik, color = Lacivert, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        icerik()
    }
}

@Composable
private fun BilgiSatiri(etiket: String, deger: String) {
    Column {
        Text(etiket, color = Gri, fontSize = 13.sp)
        Text(deger.ifBlank { "—" }, color = Lacivert, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

/**
 * Hafta 6: Hesabım. Bilgiler, alt dönem değiştirme, transkript durumu, görünüm, şifre, çıkış ve hesabı silme.
 * Şifre alanları rememberSaveable değil remember: şifre ekran döndürülünce kayıtlı duruma yazılmasın.
 */
@Composable
fun HesapEkrani(
    durum: UiDurum, pad: PaddingValues,
    altDonemDegistir: (String) -> Unit, sifreDegistir: (String, String, String, () -> Unit) -> Unit,
    hesapSil: (String) -> Unit, transkriptAc: () -> Unit, cikis: () -> Unit, geri: () -> Unit,
    koyuMu: Boolean = false, temaDegistir: () -> Unit = {}, onayAc: () -> Unit = {}
) {
    val k = durum.kullanici
    var yeniDonem by rememberSaveable { mutableStateOf("") }
    var mevcutSifre by remember { mutableStateOf("") }
    var yeniSifre by remember { mutableStateOf("") }
    var tekrarSifre by remember { mutableStateOf("") }
    var silDialog by rememberSaveable { mutableStateOf(false) }
    var silYazi by remember { mutableStateOf("") }
    val donemHatasi = HesapKurallari.altDonemHatasi(yeniDonem, k?.altDonem.orEmpty())

    Column(Modifier.fillMaxSize().background(Zemin).padding(pad).padding(20.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TextButton(onClick = geri) { Text("← Geri", color = Lacivert) }
        Text("Hesabım", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Lacivert)

        // Sürüm 9: yalnızca onaylayanlara görünür
        if (durum.onayYetkisi) Kutu("Not onayı") {
            Text(if (durum.onayListesi.isEmpty()) "Bekleyen not yok." else "${durum.onayListesi.size} not kontrolünü bekliyor.",
                color = Gri, fontSize = 15.sp)
            AnaButon("Notları incele", true, onayAc)
        }

        Kutu("Bilgilerim") {
            BilgiSatiri("E-posta", durum.eposta)
            BilgiSatiri("Bölüm", k?.bolumId.orEmpty())
            BilgiSatiri("Alt dönem", k?.altDonem.orEmpty())
            Text("Bölümün değiştirilemez. Başka bölüm için yeni hesap açman gerekir.", color = Gri, fontSize = 13.sp)
        }

        Kutu("Alt dönemini değiştir") {
            Text("Sınıf atladığında güncelle: yalnızca seçtiğin alt dönem için paylaşılan notları görürsün.", color = Gri, fontSize = 14.sp)
            Secim("Yeni alt dönem", yeniDonem, "Seç", HesapKurallari.ALT_DONEMLER) { yeniDonem = it }
            if (yeniDonem.isNotEmpty() && donemHatasi != null) Text(donemHatasi, color = Kirmizi, fontSize = 13.sp)
            AnaButon("Alt dönemi güncelle", yeniDonem.isNotEmpty() && donemHatasi == null && !durum.yukleniyor) {
                altDonemDegistir(yeniDonem); yeniDonem = ""
            }
        }

        Kutu("Transkript") {
            val t = durum.transkript
            Text(
                when {
                    t == null -> "Durum alınamadı. Bağlantını kontrol edip tekrar aç."
                    t.izinli -> "Hesabın transkript doğrulamasından muaf."
                    t.dogrulandi -> "✓ Doğrulandı (${durum.dogrulanmisDersler.size} ders)"
                    else -> "Henüz doğrulanmadı. Not paylaşmak için transkriptini doğrulaman gerekebilir."
                },
                color = if (t?.dogrulandi == true || t?.izinli == true) Yesil else Gri, fontSize = 15.sp, fontWeight = FontWeight.Medium
            )
            if (t != null && !t.izinli) AnaButon(if (t.dogrulandi) "Transkriptimi yenile" else "Transkriptimi doğrula", !durum.yukleniyor, transkriptAc)
        }

        Kutu("Görünüm") {
            AnaButon(if (koyuMu) "Açık moda geç" else "Koyu moda geç", true, temaDegistir)
        }

        Kutu("Şifreni değiştir") {
            Alan("Mevcut şifre", mevcutSifre, "Mevcut şifren", { mevcutSifre = it }, sifre = true)
            Alan("Yeni şifre", yeniSifre, "En az ${HesapKurallari.MIN_SIFRE} karakter", { yeniSifre = it }, sifre = true)
            Alan("Yeni şifre (tekrar)", tekrarSifre, "Yeni şifreyi tekrar yaz", { tekrarSifre = it }, sifre = true)
            AnaButon("Şifreyi değiştir", mevcutSifre.isNotEmpty() && yeniSifre.isNotEmpty() && !durum.yukleniyor) {
                sifreDegistir(mevcutSifre, yeniSifre, tekrarSifre) { mevcutSifre = ""; yeniSifre = ""; tekrarSifre = "" }
            }
        }

        Kutu("Kurallar ve gizlilik") { KuralBaglantilari() }

        OutlinedButton(onClick = cikis, shape = Sekil, border = BorderStroke(1.dp, Lacivert),
            modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Çıkış yap", color = Lacivert, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }

        Kutu("Hesabı sil") {
            Text("Hesabın, yüklediğin tüm PDF'ler, paylaştığın notlar ve transkriptten okunan dersler kalıcı olarak silinir. Bu geri alınamaz.",
                color = Gri, fontSize = 14.sp)
            Button(onClick = { silYazi = ""; silDialog = true }, enabled = !durum.yukleniyor, shape = Sekil,
                colors = ButtonDefaults.buttonColors(containerColor = Kirmizi, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Hesabımı sil", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        }
    }

    if (silDialog) {
        AlertDialog(
            onDismissRequest = { silDialog = false },
            title = { Text("Hesabını silmek istediğine emin misin?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tüm notların ve PDF'lerin silinir, geri alınamaz. Onaylamak için SİL yaz.")
                    OutlinedTextField(silYazi, { silYazi = it.take(10) }, singleLine = true, shape = Sekil, colors = alanRenkleri(),
                        placeholder = { Text("SİL", color = Gri) }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = { silDialog = false; hesapSil(silYazi) }, enabled = HesapKurallari.silmeOnayiGecerli(silYazi)) {
                    Text("Hesabı sil", color = if (HesapKurallari.silmeOnayiGecerli(silYazi)) Kirmizi else Gri, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { silDialog = false }) { Text("Vazgeç", color = Lacivert) } }
        )
    }
}

@Composable
fun BenimNotlarimEkrani(
    durum: UiDurum, pad: PaddingValues, sil: (Not) -> Unit, geri: () -> Unit, pdfAc: (Not) -> Unit = {},
    aktar: (Not, Uri) -> Unit = { _, _ -> }
) {
    Column(Modifier.fillMaxSize().background(Zemin).padding(pad).padding(16.dp)) {
        TextButton(onClick = geri) { Text("← Geri", color = Lacivert) }
        Text("Paylaşımlarım", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Lacivert)
        if (durum.benimNotlarim.isEmpty()) Text("Henüz not paylaşmadın.", color = Gri, modifier = Modifier.padding(top = 16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 12.dp)) {
            items(durum.benimNotlarim, key = { it.id }) { n ->
                NotKarti(n, aciliyor = durum.pdfAciliyor == n.id, pdfAc = pdfAc, aktar = aktar, durumGoster = true) { sil(n) }
            }
        }
    }
}

/** Sürüm 9: kullanım koşulları ve gizlilik politikası tarayıcıda açılır */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KuralBaglantilari() {
    val tarayici = LocalUriHandler.current
    // Tarayıcısı olmayan cihazda openUri istisna fırlatır; uygulama çökmesin
    fun ac(adres: String) { try { tarayici.openUri(adres) } catch (_: Exception) { } }
    FlowRow {
        TextButton(onClick = { ac(Baglantilar.KOSULLAR) }) { Text("Kullanım koşulları", color = Baglanti) }
        TextButton(onClick = { ac(Baglantilar.GIZLILIK) }) { Text("Gizlilik politikası", color = Baglanti) }
    }
}

/** Sürüm 9: içerik ya da paylaşan şikâyeti. 3 farklı kişi şikâyet ederse not kendiliğinden yayından kalkar. */
@Composable
private fun SikayetPenceresi(n: Not, kapat: () -> Unit, gonder: (String, String) -> Unit) {
    var sebep by remember { mutableStateOf("") }
    var aciklama by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = kapat,
        title = { Text("Neyi şikâyet ediyorsun?") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(n.baslik, fontWeight = FontWeight.Bold)
                SikayetKurallari.SEBEPLER.forEach { (kod, ad) ->
                    Row(Modifier.fillMaxWidth().clickable { sebep = kod }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = sebep == kod, onClick = { sebep = kod })
                        Text(ad, fontSize = 15.sp)
                    }
                }
                OutlinedTextField(aciklama, { aciklama = it.take(SikayetKurallari.MAX_ACIKLAMA) }, shape = Sekil, colors = alanRenkleri(),
                    placeholder = { Text("Açıklama (isteğe bağlı)", color = Gri) }, maxLines = 4, modifier = Modifier.fillMaxWidth())
                Text("Kim olduğun paylaşana gösterilmez.", color = Gri, fontSize = 13.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = { gonder(sebep, aciklama) }, enabled = sebep.isNotEmpty()) {
                Text("Gönder", color = if (sebep.isNotEmpty()) Lacivert else Gri, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = kapat) { Text("Vazgeç", color = Lacivert) } }
    )
}

/**
 * Sürüm 9: onaylama ekranı. Yalnızca "onaylayanlar" tablosundaki hesaplar görür; yetkiyi sunucu denetler.
 * Onaylamadan önce iki kontrol işaretlenir, reddederken neden yazılır.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnayEkrani(
    durum: UiDurum, pad: PaddingValues, pdfAc: (Not) -> Unit, karar: (Not, Boolean, String) -> Unit,
    yenile: () -> Unit, geri: () -> Unit
) {
    var onaylanan by remember { mutableStateOf<Not?>(null) }
    var reddedilen by remember { mutableStateOf<Not?>(null) }
    Column(Modifier.fillMaxSize().background(Zemin).padding(pad).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = geri) { Text("← Geri", color = Lacivert) }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = yenile, enabled = !durum.listeYukleniyor) { Text("Yenile", color = Lacivert) }
        }
        Text("Not onayı", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Lacivert)
        Text("Emin olmadığın notu onaylama. Kendi notların burada görünmez.", color = Gri, fontSize = 14.sp)
        if (durum.onayListesi.isEmpty()) Text("Bekleyen not yok.", color = Gri, modifier = Modifier.padding(top = 16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 12.dp)) {
            items(durum.onayListesi, key = { it.id }) { n ->
                Kutu(n.baslik) {
                    if (n.sikayetler.isNotEmpty()) Text(
                        "Şikâyet (${n.sikayetler.size}):\n" + n.sikayetler.joinToString("\n") { "• " + SikayetKurallari.okunur(it) },
                        color = Kirmizi, fontSize = 14.sp)
                    BilgiSatiri("Ders", n.dersAdi)
                    BilgiSatiri("Hoca (paylaşan yazdı)", n.hocaAdi)
                    BilgiSatiri("Dönem (paylaşan yazdı)", NotArama.normalDonem(n.donem))
                    BilgiSatiri("Harf notu", n.harfNotu + if (n.harfNotuBeyan) " (beyan, kanıtsız)" else " (transkriptten)")
                    BilgiSatiri("Kime görünecek", "${n.bolumId}, ${n.hedefAltDonem}")
                    if (!n.aciklama.isNullOrBlank()) BilgiSatiri("Açıklama", n.aciklama)
                    FlowRow {
                        if (n.dosyaYolu != null) TextButton(onClick = { pdfAc(n) }, enabled = durum.pdfAciliyor != n.id) {
                            Text(if (durum.pdfAciliyor == n.id) "PDF indiriliyor…" else "PDF'i aç", color = Baglanti, fontWeight = FontWeight.Bold)
                        } else Text("PDF yok", color = Kirmizi, fontSize = 14.sp, modifier = Modifier.padding(12.dp))
                        TextButton(onClick = { onaylanan = n }, enabled = !durum.yukleniyor) {
                            Text("Onayla", color = Yesil, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { reddedilen = n }, enabled = !durum.yukleniyor) {
                            Text("Reddet", color = Kirmizi, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    onaylanan?.let { n ->
        var hocaTamam by remember(n.id) { mutableStateOf(false) }
        var pdfTamam by remember(n.id) { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { onaylanan = null },
            title = { Text("Yayınlansın mı?") },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(hocaTamam, { hocaTamam = it })
                        Text("Ders programına baktım: ${n.dersAdi} dersini ${NotArama.normalDonem(n.donem)} döneminde ${n.hocaAdi} vermiş.",
                            fontSize = 14.sp, modifier = Modifier.weight(1f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(pdfTamam, { pdfTamam = it })
                        Text("PDF'i açtım: bu derse ait bir öğrenci notu.", fontSize = 14.sp, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { onaylanan = null; karar(n, true, "") }, enabled = hocaTamam && pdfTamam) {
                    Text("Yayınla", color = if (hocaTamam && pdfTamam) Yesil else Gri, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { onaylanan = null }) { Text("Vazgeç", color = Lacivert) } }
        )
    }

    reddedilen?.let { n ->
        var neden by remember(n.id) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reddedilen = null },
            title = { Text("Neden reddediyorsun?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Paylaşan bu nedeni görür.", color = Gri, fontSize = 14.sp)
                    OutlinedTextField(neden, { neden = it.take(300) }, shape = Sekil, colors = alanRenkleri(), maxLines = 4,
                        placeholder = { Text("Örn. Bu dersi o dönem başka hoca vermiş", color = Gri) }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = { reddedilen = null; karar(n, false, neden) }, enabled = neden.isNotBlank()) {
                    Text("Reddet", color = if (neden.isNotBlank()) Kirmizi else Gri, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { reddedilen = null }) { Text("Vazgeç", color = Lacivert) } }
        )
    }
}

/** Kısıt: indirilen PDF uygulama içinde sayfa sayfa gösterilir; "Cihaza kaydet" ile İndirilenler'e alınır */
@Composable
fun PdfEkrani(pdf: AcikPdf, pad: PaddingValues, geri: () -> Unit, kaydet: (Uri) -> Unit) {
    val kaydedici = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) kaydet(uri)
    }
    val sayfaSayisi = remember(pdf.dosya) {
        try {
            ParcelFileDescriptor.open(File(pdf.dosya), ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                val r = PdfRenderer(fd); try { r.pageCount } finally { r.close() }
            }
        } catch (e: Exception) { -1 }
    }
    Column(Modifier.fillMaxSize().background(Zemin).padding(pad)) {
        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = geri) { Text("← Geri", color = Lacivert) }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { kaydedici.launch(pdf.baslik.replace(Regex("[^\\p{L}\\p{N} ._-]"), "") + ".pdf") }) {
                Text("Cihaza kaydet", color = Baglanti, fontWeight = FontWeight.Bold)
            }
        }
        Text(pdf.baslik, Modifier.padding(horizontal = 20.dp), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Lacivert)
        if (sayfaSayisi < 0) {
            Text("PDF açılamadı.", Modifier.padding(20.dp), color = Gri)
        } else {
            Text("$sayfaSayisi sayfa", Modifier.padding(horizontal = 20.dp), color = Gri, fontSize = 13.sp)
            LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(sayfaSayisi) { i -> PdfSayfasi(pdf.dosya, i) }
            }
        }
    }
}

@Composable
private fun PdfSayfasi(dosya: String, index: Int) {
    // Her sayfa ihtiyaç olunca (görününce) arka planda çizilir; bellek için genişlik sınırlı
    val bitmap by produceState<android.graphics.Bitmap?>(null, dosya, index) {
        value = withContext(Dispatchers.IO) {
            try {
                ParcelFileDescriptor.open(File(dosya), ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                    val r = PdfRenderer(fd)
                    try {
                        r.openPage(index).use { p ->
                            val w = 1080; val h = (w.toFloat() * p.height / p.width).toInt()
                            android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888).also { b ->
                                b.eraseColor(android.graphics.Color.WHITE)
                                p.render(b, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            }
                        }
                    } finally { r.close() }
                }
            } catch (e: Exception) { null }
        }
    }
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Kenar),
        colors = CardDefaults.cardColors(containerColor = Kart)) {
        val b = bitmap
        if (b == null) Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Lacivert)
        } else Image(b.asImageBitmap(), contentDescription = "Sayfa ${index + 1}", modifier = Modifier.fillMaxWidth())
    }
}
