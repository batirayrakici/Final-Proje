package com.example.notkoprusu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notkoprusu.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UiDurum(
    val girisYapildi: Boolean = false,
    val kullanici: Kullanici? = null,
    val notlar: List<Not> = emptyList(),
    val benimNotlarim: List<Not> = emptyList(),
    val yukleniyor: Boolean = false,
    val listeYukleniyor: Boolean = false,
    /** Liste çekilemediyse ekranda kalıcı gösterilir (boş liste ile karışmasın diye) */
    val listeHatasi: String? = null,
    /** Liste en az bir kez başarıyla geldi mi? Gelmediyse "henüz not yok" denmez */
    val listeGeldi: Boolean = false,
    val mesaj: String? = null          // kısa bilgi/hata mesajı (Snackbar)
)

class NotViewModel(private val repo: NotRepository = NotRepository()) : ViewModel() {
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

    fun girisYap(eposta: String, sifre: String) = islem("Giriş yapılamadı") {
        repo.girisYap(eposta, sifre); _durum.update { it.copy(girisYapildi = true) }; yenile()
    }

    fun kayitOl(eposta: String, sifre: String, bolum: String, altDonem: String) = islem("Kayıt olunamadı") {
        repo.kayitOl(eposta, sifre, bolum, altDonem); _durum.update { it.copy(girisYapildi = true) }; yenile()
    }

    fun cikis() = viewModelScope.launch {
        try { repo.cikis() } catch (e: CancellationException) { throw e } catch (_: Exception) { }
        _durum.value = UiDurum()
    }

    fun paylas(not: Not, basarili: () -> Unit) = viewModelScope.launch {
        // 1) Biçim hataları ağa gitmeden, anında söylenir (internet yokken de)
        Dogrulama.notHatasi(not.dersAdi, not.hocaAdi, not.donem, not.harfNotu, not.baslik, not.sayfaSayisi)?.let { hata ->
            _durum.update { it.copy(mesaj = hata) }
            return@launch
        }
        _durum.update { it.copy(yukleniyor = true) }
        try {
            // 2) Profil açılışta ağ yüzünden gelmemiş olabilir: şimdi tekrar dene.
            //    Önceden "Profil bilgin eksik, yeniden kayıt ol" deniyordu; asıl sebep internetti.
            val profil = _durum.value.kullanici ?: repo.kullaniciGetir()?.also { k -> _durum.update { it.copy(kullanici = k) } }
            if (profil == null) {   // profil gerçekten yoksa bölümsüz not kaydedilmesin
                _durum.update { it.copy(yukleniyor = false,
                    mesaj = "Profil bilgin eksik. Çıkış yapıp aynı e-posta ile Kayıt ol'u yeniden dene.") }
                return@launch
            }
            repo.notPaylas(not.copy(bolumId = profil.bolumId))
            _durum.update { it.copy(yukleniyor = false, mesaj = "Not paylaşıldı") }
            yenile(); basarili()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _durum.update { it.copy(yukleniyor = false, mesaj = HataMesaji.cevir(e, "Paylaşılamadı")) }
        }
    }

    fun sil(noteId: String) = islem("Silinemedi") { repo.notSil(noteId); yenile() }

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
            _durum.update { it.copy(kullanici = k, notlar = liste, benimNotlarim = benim,
                listeYukleniyor = false, listeHatasi = null, listeGeldi = true) }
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
