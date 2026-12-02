package com.example.notkoprusu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notkoprusu.data.*
import kotlinx.coroutines.Job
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
    private val _durum = MutableStateFlow(UiDurum(girisYapildi = repo.uid != null))
    val durum: StateFlow<UiDurum> = _durum.asStateFlow()
    private var dinleyiciler: List<Job> = emptyList()

    init { if (repo.uid != null) oturumuBaslat() }

    fun mesajiTuket() = _durum.update { it.copy(mesaj = null) }

    fun girisYap(eposta: String, sifre: String) = islem("Giriş yapılamadı") {
        repo.girisYap(eposta, sifre); oturumuBaslat()
    }

    fun kayitOl(eposta: String, sifre: String, bolum: String, altDonem: String) = islem("Kayıt olunamadı") {
        repo.kayitOl(eposta, sifre, bolum, altDonem); oturumuBaslat()
    }

    fun cikis() {
        dinleyiciler.forEach { it.cancel() }
        repo.cikis(); _durum.value = UiDurum()
    }

    fun paylas(not: Not, basarili: () -> Unit) = viewModelScope.launch {
        _durum.update { it.copy(yukleniyor = true) }
        try {
            repo.notPaylas(not.copy(bolumId = _durum.value.kullanici?.bolumId.orEmpty()))
            _durum.update { it.copy(yukleniyor = false, mesaj = "Not paylaşıldı") }
            basarili()
        } catch (e: IllegalArgumentException) {
            _durum.update { it.copy(yukleniyor = false, mesaj = e.message) }
        } catch (e: Exception) {
            _durum.update { it.copy(yukleniyor = false, mesaj = "Paylaşılamadı, bağlantını kontrol et") }
        }
    }

    fun sil(noteId: String) = islem("Silinemedi") { repo.notSil(noteId) }

    private suspend fun oturumuBaslat() {
        val k = repo.kullaniciGetir()
        _durum.update { it.copy(girisYapildi = true, kullanici = k) }
        if (k == null) return
        dinleyiciler.forEach { it.cancel() }
        dinleyiciler = listOf(
            viewModelScope.launch {
                repo.notlar(k.bolumId, k.altDonem).collect { s ->
                    s.onSuccess { l -> _durum.update { it.copy(notlar = l) } }
                        .onFailure { _durum.update { d -> d.copy(mesaj = "Notlar yüklenemedi, bağlantını kontrol et") } }
                }
            },
            viewModelScope.launch {
                repo.benimNotlarim().collect { s ->
                    s.onSuccess { l -> _durum.update { it.copy(benimNotlarim = l) } }
                }
            }
        )
    }

    private fun islem(hataMesaji: String, blok: suspend () -> Unit) = viewModelScope.launch {
        _durum.update { it.copy(yukleniyor = true) }
        try { blok(); _durum.update { it.copy(yukleniyor = false) } }
        catch (e: Exception) { _durum.update { it.copy(yukleniyor = false, mesaj = hataMesaji) } }
    }
}
