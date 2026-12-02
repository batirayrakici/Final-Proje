package com.example.notkoprusu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notkoprusu.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UiDurum(
    val girisYapildi: Boolean = false,
    val kullanici: Kullanici? = null,
    val notlar: List<Not> = emptyList(),
    val benimNotlarim: List<Not> = emptyList(),
    val yukleniyor: Boolean = false,
    val mesaj: String? = null          // anlamlı hata/bilgi mesajı (Snackbar)
)

class NotViewModel(private val repo: NotRepository = NotRepository()) : ViewModel() {
    private val _durum = MutableStateFlow(UiDurum())
    val durum: StateFlow<UiDurum> = _durum.asStateFlow()

    init {
        viewModelScope.launch {
            if (repo.oturumuYukle()) { _durum.update { it.copy(girisYapildi = true) }; yenile() }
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
        try { repo.cikis() } catch (_: Exception) { }
        _durum.value = UiDurum()
    }

    fun paylas(not: Not, basarili: () -> Unit) = viewModelScope.launch {
        val profil = _durum.value.kullanici
        if (profil == null) {   // profil yokken bölümsüz not kaydedilmesin
            _durum.update { it.copy(mesaj = "Profil bilgin eksik. Çıkış yapıp aynı e-posta ile Kayıt ol'u yeniden dene.") }
            return@launch
        }
        _durum.update { it.copy(yukleniyor = true) }
        try {
            repo.notPaylas(not.copy(bolumId = profil.bolumId))
            _durum.update { it.copy(yukleniyor = false, mesaj = "Not paylaşıldı") }
            yenile(); basarili()
        } catch (e: IllegalArgumentException) {
            _durum.update { it.copy(yukleniyor = false, mesaj = e.message) }
        } catch (e: Exception) {
            _durum.update { it.copy(yukleniyor = false, mesaj = "Paylaşılamadı, bağlantını kontrol et") }
        }
    }

    fun sil(noteId: String) = islem("Silinemedi") { repo.notSil(noteId); yenile() }

    /** Listeleri sunucudan çeker; ağ hatasında çökmez, mesaj gösterir */
    fun yenile() = viewModelScope.launch {
        try {
            val k = repo.kullaniciGetir()
            _durum.update { it.copy(kullanici = k) }
            if (k != null) {
                val liste = repo.notlar(k.bolumId, k.altDonem)
                val benim = repo.benimNotlarim()
                _durum.update { it.copy(notlar = liste, benimNotlarim = benim) }
            } else {
                _durum.update { it.copy(mesaj = "Profil bilgin eksik. Çıkış yapıp aynı e-posta ile Kayıt ol'u yeniden dene.") }
            }
        } catch (e: Exception) {
            _durum.update { it.copy(mesaj = "Notlar yüklenemedi, bağlantını kontrol et") }
        }
    }

    private fun islem(hataMesaji: String, blok: suspend () -> Unit) = viewModelScope.launch {
        _durum.update { it.copy(yukleniyor = true) }
        try { blok(); _durum.update { it.copy(yukleniyor = false) } }
        catch (e: Exception) { _durum.update { it.copy(yukleniyor = false, mesaj = hataMesaji) } }
    }
}
