package com.example.notkoprusu.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.notkoprusu.*
import com.example.notkoprusu.data.Dogrulama
import com.example.notkoprusu.data.Not

private val BOLUMLER = listOf("Bilgisayar Mühendisliği", "Elektrik-Elektronik Mühendisliği", "Makine Mühendisliği")
private val DONEMLER = listOf("1. sınıf Güz", "1. sınıf Bahar", "2. sınıf Güz", "2. sınıf Bahar")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Secim(etiket: String, deger: String, secenekler: List<String>, secildi: (String) -> Unit) {
    var acik by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = acik, onExpandedChange = { acik = it }) {
        OutlinedTextField(
            value = deger, onValueChange = {}, readOnly = true, label = { Text(etiket) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(acik) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = acik, onDismissRequest = { acik = false }) {
            secenekler.forEach { s -> DropdownMenuItem(text = { Text(s) }, onClick = { secildi(s); acik = false }) }
        }
    }
}

@Composable
fun GirisEkrani(
    durum: UiDurum,
    giris: (String, String) -> Unit,
    kayit: (String, String, String, String) -> Unit,
    pad: PaddingValues
) {
    var eposta by rememberSaveable { mutableStateOf("") }
    var sifre by rememberSaveable { mutableStateOf("") }
    var bolum by rememberSaveable { mutableStateOf("") }
    var altDonem by rememberSaveable { mutableStateOf("") }
    var yeniHesap by rememberSaveable { mutableStateOf(false) }

    // Girdi doğrulaması: boşken buton kapalı
    val hazir = eposta.contains("@") && sifre.length >= 6 && (!yeniHesap || (bolum.isNotEmpty() && altDonem.isNotEmpty()))

    Column(
        Modifier.fillMaxSize().background(Zemin).padding(pad).padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("NotKöprüsü", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Lacivert)
        Text("Üst sınıfların notları, alt sınıflara köprü.", color = Gri)
        OutlinedTextField(eposta, { eposta = it }, label = { Text("E-posta") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(sifre, { sifre = it }, label = { Text("Şifre (en az 6 karakter)") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        if (yeniHesap) {
            Secim("Bölüm", bolum, BOLUMLER) { bolum = it }
            Secim("Alt dönem", altDonem, DONEMLER) { altDonem = it }
        }
        Button(
            onClick = { if (yeniHesap) kayit(eposta, sifre, bolum, altDonem) else giris(eposta, sifre) },
            enabled = hazir && !durum.yukleniyor, modifier = Modifier.fillMaxWidth()
        ) { Text(if (yeniHesap) "Kayıt ol" else "Giriş yap") }
        TextButton(onClick = { yeniHesap = !yeniHesap }) {
            Text(if (yeniHesap) "Hesabım var" else "Hesap oluştur", color = Lacivert)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotlarEkrani(durum: UiDurum, pad: PaddingValues, paylas: () -> Unit, benim: () -> Unit, cikis: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(pad)) {
        TopAppBar(
            title = { Text("Notlar") },
            actions = { TextButton(onClick = benim) { Text("Paylaşımlarım") }; TextButton(onClick = cikis) { Text("Çıkış") } }
        )
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (durum.notlar.isEmpty()) {
                // Boş durum: çökme yok, anlamlı mesaj
                Text("Henüz senin dönemine paylaşılmış not yok.", Modifier.align(Alignment.Center).padding(24.dp), color = Gri)
            } else LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(durum.notlar, key = { it.id }) { NotKarti(it) }
            }
            ExtendedFloatingActionButton(
                onClick = paylas, containerColor = Vurgu, contentColor = Lacivert,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) { Text("+ Paylaş") }
        }
    }
}

@Composable
private fun NotKarti(n: Not, sil: (() -> Unit)? = null) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(n.baslik, fontWeight = FontWeight.Bold)
            Text("${n.dersAdi} · ${n.hocaAdi} · ${n.donem}", color = Gri, fontSize = 13.sp)
            // Harf notu öğrencinin kendi beyanıdır; kullanıcıya açıkça söylenir
            Text("Harf notu: ${n.harfNotu} (paylaşanın beyanı) · ${n.sayfaSayisi} sayfa", fontSize = 13.sp)
            if (sil != null) TextButton(onClick = sil) { Text("Sil") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaylasEkrani(durum: UiDurum, pad: PaddingValues, gonder: (Not) -> Unit, geri: () -> Unit) {
    var ders by rememberSaveable { mutableStateOf("") }
    var hoca by rememberSaveable { mutableStateOf("") }
    var donem by rememberSaveable { mutableStateOf("") }
    var harf by rememberSaveable { mutableStateOf("") }
    var baslik by rememberSaveable { mutableStateOf("") }
    var sayfa by rememberSaveable { mutableStateOf("") }
    var hedef by rememberSaveable { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(pad).padding(20.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TextButton(onClick = geri) { Text("← Geri") }
        Text("Not paylaş", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(ders, { ders = it }, label = { Text("Ders adı") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(hoca, { hoca = it }, label = { Text("Hoca") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(donem, { donem = it }, label = { Text("Dönem (örn. 2025 Güz)") }, modifier = Modifier.fillMaxWidth())
        Secim("Aldığın harf notu (beyan)", harf, Dogrulama.HARFLER) { harf = it }
        OutlinedTextField(baslik, { baslik = it.take(Dogrulama.MAX_BASLIK) }, label = { Text("Başlık") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(sayfa, { sayfa = it.filter(Char::isDigit).take(2) }, label = { Text("Sayfa sayısı (en çok 30)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        Secim("Hangi alt dönem görsün?", hedef, listOf("1. sınıf Güz", "1. sınıf Bahar", "2. sınıf Güz", "2. sınıf Bahar")) { hedef = it }
        Button(
            onClick = {
                gonder(Not(dersAdi = ders.trim(), hocaAdi = hoca.trim(), donem = donem.trim(), harfNotu = harf,
                    baslik = baslik.trim(), sayfaSayisi = sayfa.toIntOrNull() ?: 0, hedefAltDonem = hedef))
            },
            enabled = !durum.yukleniyor && hedef.isNotEmpty(), modifier = Modifier.fillMaxWidth()
        ) { Text(if (durum.yukleniyor) "Gönderiliyor…" else "Paylaş") }
    }
}

@Composable
fun BenimNotlarimEkrani(durum: UiDurum, pad: PaddingValues, sil: (String) -> Unit, geri: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(pad).padding(16.dp)) {
        TextButton(onClick = geri) { Text("← Geri") }
        Text("Paylaşımlarım", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        if (durum.benimNotlarim.isEmpty()) Text("Henüz not paylaşmadın.", color = Gri, modifier = Modifier.padding(top = 16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 12.dp)) {
            items(durum.benimNotlarim, key = { it.id }) { n -> NotKarti(n) { sil(n.id) } }
        }
    }
}
