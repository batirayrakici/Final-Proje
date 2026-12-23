package com.example.notkoprusu

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.notkoprusu.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UiDurum(
    val girisYapildi: Boolean = false,
    val kullanici: Kullanici? = null,
    /** Hafta 6: e-posta doğrulama kodu bekleyen adres (null: kod ekranı kapalı) */
    val kodBekleyenEposta: String? = null,
    /** Hafta 6 (Hesabım): oturumdaki e-posta */
    val eposta: String = "",
    val notlar: List<Not> = emptyList(),
    val benimNotlarim: List<Not> = emptyList(),
    val yukleniyor: Boolean = false,
    val listeYukleniyor: Boolean = false,
    /** Liste çekilemediyse ekranda kalıcı gösterilir (boş liste ile karışmasın diye) */
    val listeHatasi: String? = null,
    /** Liste en az bir kez başarıyla geldi mi? Gelmediyse "henüz not yok" denmez */
    val listeGeldi: Boolean = false,
    val mesaj: String? = null,         // kısa bilgi/hata mesajı (Snackbar)
    /** Kısıt: görüntülenen PDF (önbellekteki kopya) */
    val acikPdf: AcikPdf? = null,
    val pdfAciliyor: String? = null,   // indirilen notun id'si
    /** Hafta 5: sunucudaki tam metin aramasının sonucu (not id -> PDF içinden alıntı, yoksa null) */
    val icerikSonuclari: Map<String, String?> = emptyMap(),
    /** icerikSonuclari hangi sorgu için geldi? Ekrandaki sorguyla aynı değilse kullanılmaz */
    val icerikSorgusu: String = "",
    val icerikAraniyor: Boolean = false,
    /** Hafta 6: transkript durumu (null: henüz alınamadı) ve transkriptten okunan dersler */
    val transkript: TranskriptDurumu? = null,
    val dogrulanmisDersler: List<DogrulanmisDers> = emptyList(),
    /** Sürüm 9: bu hesap not onaylayabiliyor mu ve onay bekleyen / şikâyet edilen notlar */
    val onayYetkisi: Boolean = false,
    val onayListesi: List<Not> = emptyList()
)

data class AcikPdf(val notId: String, val baslik: String, val dosya: String)

class NotViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = NotRepository()
    private val _durum = MutableStateFlow(UiDurum())
    val durum: StateFlow<UiDurum> = _durum.asStateFlow()

    init {
        viewModelScope.launch {
            // Ağ yokken oturum yüklenemezse uygulama çökmesin, giriş ekranı açılsın
            val oturumVar = try { repo.oturumuYukle() } catch (e: CancellationException) { throw e } catch (_: Exception) { false }
            if (oturumVar) { _durum.update { it.copy(girisYapildi = true) }; yenile() }
        }
    }

    fun mesajiTuket() = _durum.update { it.copy(mesaj = null) }

    fun girisYap(eposta: String, sifre: String) = viewModelScope.launch {
        _durum.update { it.copy(yukleniyor = true) }
        try {
            repo.girisYap(eposta, sifre)
            _durum.update { it.copy(yukleniyor = false, girisYapildi = true) }; yenile()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Kayıt olmuş ama kodu girmemiş: kod ekranı açılır, "Kodu tekrar gönder" ile yeni kod istenir
            if (HataMesaji.onayBekliyor(e)) _durum.update { it.copy(yukleniyor = false, kodBekleyenEposta = eposta.trim()) }
            else _durum.update { it.copy(yukleniyor = false, mesaj = HataMesaji.cevir(e, "Giriş yapılamadı")) }
        }
    }

    fun epostaKodunuDogrula(kod: String) = viewModelScope.launch {
        val eposta = _durum.value.kodBekleyenEposta ?: return@launch
        if (!HesapKurallari.dogrulamaKoduGecerli(kod)) {
            _durum.update { it.copy(mesaj = "E-postandaki kodu yaz (yalnızca rakam)") }; return@launch
        }
        _durum.update { it.copy(yukleniyor = true) }
        try {
            repo.epostaKodunuDogrula(eposta, kod)
            _durum.update { it.copy(yukleniyor = false, kodBekleyenEposta = null, girisYapildi = true) }
            yenile()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _durum.update { it.copy(yukleniyor = false, mesaj = HataMesaji.cevir(e, "Kod doğrulanamadı")) }
        }
    }

    fun kodTekrarGonder() = viewModelScope.launch {
        val eposta = _durum.value.kodBekleyenEposta ?: return@launch
        _durum.update { it.copy(yukleniyor = true) }
        try {
            repo.kodTekrarGonder(eposta)
            _durum.update { it.copy(yukleniyor = false, mesaj = "Yeni kod gönderildi. Gereksiz (spam) klasörüne de bak.") }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _durum.update { it.copy(yukleniyor = false, mesaj = HataMesaji.cevir(e, "Kod gönderilemedi")) }
        }
    }

    fun kodEkraniniKapat() = _durum.update { it.copy(kodBekleyenEposta = null) }

    fun kayitOl(eposta: String, sifre: String, bolum: String, altDonem: String) = islem("Kayıt olunamadı") {
        if (repo.kayitOl(eposta, sifre, bolum, altDonem)) { _durum.update { it.copy(girisYapildi = true) }; yenile() }
        else _durum.update { it.copy(kodBekleyenEposta = eposta.trim(), mesaj = "Doğrulama kodu ${eposta.trim()} adresine gönderildi.") }
    }

    /**
     * Hafta 6: transkript PDF'i sunucuya gider, dersler okunur, dosya saklanmaz.
     * Önce istemcide tür ve boyut denetlenir (internet yokken de anında söylenir).
     */
    fun transkriptDogrula(uri: Uri, basarili: () -> Unit) = viewModelScope.launch {
        _durum.update { it.copy(yukleniyor = true) }
        try {
            val baytlar = PdfDosya.oku(getApplication<Application>(), uri)
            TranskriptKurallari.hata(baytlar)?.let { hata ->
                _durum.update { it.copy(yukleniyor = false, mesaj = hata) }; return@launch
            }
            val yanit = repo.transkriptDogrula(baytlar!!)
            transkriptiYukle()
            _durum.update { it.copy(yukleniyor = false,
                mesaj = "Transkript doğrulandı: ${yanit.dersler.size} ders okundu. Dosyan saklanmadı.") }
            basarili()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _durum.update { it.copy(yukleniyor = false, mesaj = HataMesaji.cevir(e, "Transkript doğrulanamadı")) }
        }
    }

    /** Doğrulama durumu ve dersler; alınamazsa (ağ) eski değer kalır, liste ekranını bozmaz */
    private suspend fun transkriptiYukle() {
        try {
            val t = repo.transkriptDurumu()
            val d = if (t.dogrulandi) repo.dogrulanmisDersler() else emptyList()
            _durum.update { it.copy(transkript = t, dogrulanmisDersler = d) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) { }
    }

    /**
     * Hafta 6 (Hesabım): alt dönem değişince hangi notların görüneceği de değişir; eski liste temizlenir,
     * yeni dönemin notları çekilir. Hata olursa eski dönem geçerli kalır.
     */
    fun altDonemDegistir(yeni: String, basarili: () -> Unit) = viewModelScope.launch {
        val eski = _durum.value.kullanici?.altDonem.orEmpty()
        HesapKurallari.altDonemHatasi(yeni, eski)?.let { hata -> _durum.update { it.copy(mesaj = hata) }; return@launch }
        _durum.update { it.copy(yukleniyor = true) }
        try {
            val k = repo.altDonemGuncelle(yeni)
            _durum.update { it.copy(yukleniyor = false, kullanici = k, notlar = emptyList(), listeGeldi = false,
                icerikSonuclari = emptyMap(), icerikSorgusu = "", mesaj = "Alt dönemin güncellendi: ${k.altDonem}") }
            basarili()
            yenile()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _durum.update { it.copy(yukleniyor = false, mesaj = HataMesaji.cevir(e, "Alt dönem güncellenemedi")) }
        }
    }

    fun sifreDegistir(mevcut: String, yeni: String, tekrar: String, basarili: () -> Unit) = viewModelScope.launch {
        HesapKurallari.sifreHatasi(mevcut, yeni, tekrar)?.let { hata -> _durum.update { it.copy(mesaj = hata) }; return@launch }
        _durum.update { it.copy(yukleniyor = true) }
        try {
            repo.sifreDegistir(mevcut, yeni)
            _durum.update { it.copy(yukleniyor = false, mesaj = "Şifren değiştirildi") }
            basarili()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _durum.update { it.copy(yukleniyor = false, mesaj = HataMesaji.cevir(e, "Şifre değiştirilemedi")) }
        }
    }

    /** Hesap, PDF'ler ve tüm kayıtlar sunucuda silinir; başarılıysa giriş ekranına dönülür */
    fun hesapSil(onay: String, basarili: () -> Unit) = viewModelScope.launch {
        if (!HesapKurallari.silmeOnayiGecerli(onay)) {
            _durum.update { it.copy(mesaj = "Silmek için SİL yaz") }; return@launch
        }
        _durum.update { it.copy(yukleniyor = true) }
        try {
            repo.hesapSil()
            _durum.value = UiDurum(mesaj = "Hesabın ve tüm verilerin silindi")
            basarili()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _durum.update { it.copy(yukleniyor = false, mesaj = HataMesaji.cevir(e, "Hesap silinemedi")) }
        }
    }

    fun cikis() = viewModelScope.launch {
        try { repo.cikis() } catch (e: CancellationException) { throw e } catch (_: Exception) { }
        _durum.value = UiDurum()
    }

    fun paylas(not: Not, pdfUri: Uri?, basarili: () -> Unit) = viewModelScope.launch {
        // 1) Biçim hataları ağa gitmeden, anında söylenir (internet yokken de)
        if (pdfUri == null) { _durum.update { it.copy(mesaj = "Notun PDF dosyasını seç") }; return@launch }
        _durum.update { it.copy(yukleniyor = true) }
        try {
            // 2) Kısıt: PDF yeniden denetlenir (tip, boyut, sayfa); sayfa sayısı PDF'ten alınır
            val ctx = getApplication<Application>()
            val pdf = when (val r = PdfDosya.incele(ctx, pdfUri)) {
                is PdfSonuc.Hatali -> { _durum.update { it.copy(yukleniyor = false, mesaj = r.mesaj) }; return@launch }
                is PdfSonuc.Gecerli -> r
            }
            val gonderilecek = not.copy(sayfaSayisi = pdf.sayfa)
            Dogrulama.notHatasi(gonderilecek.dersAdi, gonderilecek.hocaAdi, gonderilecek.donem, gonderilecek.harfNotu,
                gonderilecek.baslik, gonderilecek.sayfaSayisi)?.let { hata ->
                _durum.update { it.copy(yukleniyor = false, mesaj = hata) }; return@launch
            }
            val baytlar = PdfDosya.oku(ctx, pdfUri)
                ?: run { _durum.update { it.copy(yukleniyor = false, mesaj = "Dosya çok büyük (en çok 10 MB)") }; return@launch }
            // 3) Profil açılışta ağ yüzünden gelmemiş olabilir: şimdi tekrar dene
            val profil = _durum.value.kullanici ?: repo.kullaniciGetir()?.also { k -> _durum.update { it.copy(kullanici = k) } }
            if (profil == null) {   // profil gerçekten yoksa bölümsüz not kaydedilmesin
                _durum.update { it.copy(yukleniyor = false,
                    mesaj = "Profil bilgin eksik. Çıkış yapıp aynı e-posta ile Kayıt ol'u yeniden dene.") }
                return@launch
            }
            // Hafta 5: sunucu PDF'i yeniden doğrular ve metnini çıkarır
            val kayit = repo.notPaylas(gonderilecek.copy(bolumId = profil.bolumId), baytlar)
            val mesaj = PaylasimMesaji.olustur(kayit.icerikVar, gonderilecek.hedefAltDonem)
            _durum.update { it.copy(yukleniyor = false, mesaj = mesaj) }
            yenile(); basarili()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _durum.update { it.copy(yukleniyor = false, mesaj = HataMesaji.cevir(e, "Paylaşılamadı")) }
        }
    }

    /** Kısıt: PDF'i indirip önbelleğe yazar ve uygulama içinde açar */
    fun pdfAc(not: Not) = viewModelScope.launch {
        val yol = not.dosyaYolu
        if (yol == null) { _durum.update { it.copy(mesaj = "Bu not PDF eklenmeden önce paylaşılmış") }; return@launch }
        _durum.update { it.copy(pdfAciliyor = not.id) }
        try {
            val baytlar = repo.pdfIndir(yol)
            val dosya = withContext(Dispatchers.IO) {
                File(getApplication<Application>().cacheDir, "pdf").apply { mkdirs() }
                    .resolve("${not.id}.pdf").apply { writeBytes(baytlar) }
            }
            _durum.update { it.copy(pdfAciliyor = null, acikPdf = AcikPdf(not.id, not.baslik, dosya.absolutePath)) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _durum.update { it.copy(pdfAciliyor = null, mesaj = HataMesaji.cevir(e, "PDF açılamadı")) }
        }
    }

    fun pdfKapat() = _durum.update { it.copy(acikPdf = null) }

    /** Açık PDF'i kullanıcının seçtiği konuma (ör. İndirilenler) kaydeder */
    fun pdfKaydet(hedef: Uri) = viewModelScope.launch {
        val acik = _durum.value.acikPdf ?: return@launch
        try {
            withContext(Dispatchers.IO) {
                getApplication<Application>().contentResolver.openOutputStream(hedef)?.use { out ->
                    File(acik.dosya).inputStream().use { it.copyTo(out) }
                } ?: error("Kaydedilemedi")
            }
            _durum.update { it.copy(mesaj = "PDF cihaza kaydedildi") }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _durum.update { it.copy(mesaj = "PDF kaydedilemedi") }
        }
    }

    private var aramaIsi: Job? = null

    /**
     * Hafta 5: PDF içinde tam metin arama. Her tuş vuruşunda değil, yazma 350 ms durunca sunucuya gider.
     * Hata olursa (ör. internet yok) sessiz kalınır; cihazdaki künye araması çalışmaya devam eder.
     */
    fun icerikAra(sorgu: String) {
        aramaIsi?.cancel()
        val q = sorgu.trim()
        if (q.length < 2) {
            _durum.update { it.copy(icerikSonuclari = emptyMap(), icerikSorgusu = q, icerikAraniyor = false) }
            return
        }
        aramaIsi = viewModelScope.launch {
            delay(350)
            _durum.update { it.copy(icerikAraniyor = true) }
            try {
                val sonuc = repo.icerikAra(q).associate { it.id to it.alinti }
                _durum.update { it.copy(icerikSonuclari = sonuc, icerikSorgusu = q, icerikAraniyor = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _durum.update { it.copy(icerikSonuclari = emptyMap(), icerikSorgusu = q, icerikAraniyor = false) }
            }
        }
    }

    /** Hafta 5 / hoca isteği 3: notu (künye + açıklama) PDF olarak kullanıcının seçtiği yere yazar */
    fun pdfeAktar(not: Not, hedef: Uri) = viewModelScope.launch {
        try {
            withContext(Dispatchers.IO) {
                getApplication<Application>().contentResolver.openOutputStream(hedef)?.use { PdfAktarici.yaz(not, it) }
                    ?: error("Kaydedilemedi")
            }
            _durum.update { it.copy(mesaj = "Not PDF olarak kaydedildi") }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _durum.update { it.copy(mesaj = "PDF oluşturulamadı") }
        }
    }

    /** Yetki ve onay listesi; alınamazsa eski değer kalır, Notlar ekranını bozmaz */
    private suspend fun onayYukle() {
        try {
            val yetki = repo.onayYetkim()
            val liste = if (yetki) repo.onayListesi() else emptyList()
            _durum.update { it.copy(onayYetkisi = yetki, onayListesi = liste) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) { }
    }

    /** Sürüm 9: onaylayanın kararı. Yetkiyi ve "kendi notunu onaylayamaz" kuralını sunucu denetler. */
    fun notKarar(not: Not, onayla: Boolean, neden: String = "") = islem("Karar kaydedilemedi") {
        repo.notKarar(not.id, onayla, neden.trim().ifEmpty { null })
        _durum.update { it.copy(mesaj = if (onayla) "\"${not.baslik}\" yayınlandı" else "\"${not.baslik}\" reddedildi",
            onayListesi = it.onayListesi.filter { n -> n.id != not.id }) }
        yenile()
    }

    fun sikayetEt(not: Not, sebep: String, aciklama: String) = islem("Şikâyet gönderilemedi") {
        repo.sikayetEt(not.id, sebep, aciklama.trim().ifEmpty { null })
        _durum.update { it.copy(mesaj = "Şikâyetin alındı. İncelenecek.") }
        yenile()
    }

    fun sil(not: Not) = islem("Silinemedi") { repo.notSil(not); yenile() }

    /**
     * Listeleri sunucudan çeker. Profil oturum boyunca değişmediği için bir kez çekilir;
     * iki liste aynı anda (paralel) istenir. Ağ hatasında eski liste ekranda kalır,
     * üstte kalıcı hata ve "Tekrar dene" gösterilir.
     */
    fun yenile() = viewModelScope.launch {
        _durum.update { it.copy(listeYukleniyor = true) }
        try {
            val k = _durum.value.kullanici ?: repo.kullaniciGetir()
            if (k == null) {
                _durum.update { it.copy(listeYukleniyor = false,
                    mesaj = "Profil bilgin eksik. Çıkış yapıp aynı e-posta ile Kayıt ol'u yeniden dene.") }
                return@launch
            }
            val (liste, benim) = coroutineScope {
                val a = async { repo.notlar(k.bolumId, k.altDonem) }
                val b = async { repo.benimNotlarim() }
                a.await() to b.await()
            }
            _durum.update { it.copy(kullanici = k, eposta = repo.eposta.orEmpty(), notlar = liste, benimNotlarim = benim,
                listeYukleniyor = false, listeHatasi = null, listeGeldi = true) }
            transkriptiYukle()
            onayYukle()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _durum.update { it.copy(listeYukleniyor = false, listeHatasi = HataMesaji.cevir(e, "Notlar yüklenemedi")) }
        }
    }

    private fun islem(hataMesaji: String, blok: suspend () -> Unit) = viewModelScope.launch {
        _durum.update { it.copy(yukleniyor = true) }
        try { blok(); _durum.update { it.copy(yukleniyor = false) } }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { _durum.update { it.copy(yukleniyor = false, mesaj = HataMesaji.cevir(e, hataMesaji)) } }
    }
}
