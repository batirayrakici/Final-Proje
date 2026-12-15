package com.example.notkoprusu.data

import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import java.io.IOException

/**
 * Hata yönetimi: teknik istisnayı kullanıcının anlayacağı mesaja çevirir.
 * Önceki sürümde her hata "bağlantını kontrol et" diyordu; yanlış şifre de,
 * sunucu hatası da internet sorunu gibi görünüyordu.
 */
object HataMesaji {
    fun cevir(e: Throwable, varsayilan: String): String = when {
        e is IllegalArgumentException && !e.message.isNullOrBlank() -> e.message!!
        agHatasi(e) -> "İnternet bağlantısı yok. Bağlantı gelince tekrar dene."
        // Hafta 5: "not-paylas" Edge Function'ı reddederse {"hata": "..."} döner; o mesaj aynen gösterilir
        e is RestException && sunucuMesaji(e.message.orEmpty() + " " + e.error) != null ->
            sunucuMesaji(e.message.orEmpty() + " " + e.error)!!
        // Storage (kısıt): sunucu tarafı tür/boyut/erişim reddi
        e is RestException && e.message.orEmpty().contains("mime", ignoreCase = true) -> "Yalnızca PDF yüklenebilir"
        e is RestException && (e.message.orEmpty().contains("maximum allowed size", ignoreCase = true) ||
            e.message.orEmpty().contains("too large", ignoreCase = true)) -> "Dosya sunucunun boyut sınırını aşıyor (en çok 10 MB)"
        e is RestException && (e.message.orEmpty().contains("not found", ignoreCase = true) ||
            e.message.orEmpty().contains("row-level security", ignoreCase = true) ||
            e.message.orEmpty().contains("unauthorized", ignoreCase = true)) -> "Bu dosyaya erişim iznin yok ya da dosya bulunamadı"
        e is RestException && e.message.orEmpty().contains("invalid", ignoreCase = true) ->
            "E-posta veya şifre hatalı"
        e is RestException && e.message.orEmpty().contains("already", ignoreCase = true) ->
            "Bu e-posta ile zaten hesap var, Giriş yap'ı kullan"
        e is RestException -> "$varsayilan (sunucu hatası). Biraz sonra tekrar dene."
        else -> varsayilan
    }

    private val HATA_ALANI = Regex("\"hata\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"")

    /** Sunucu yanıt gövdesindeki {"hata": "..."} mesajını çıkarır; yoksa null */
    fun sunucuMesaji(metin: String): String? =
        HATA_ALANI.find(metin)?.groupValues?.get(1)
            ?.replace("\\\"", "\"")?.replace("\\n", " ")?.replace("\\\\", "\\")
            ?.takeIf { it.isNotBlank() }

    /** Ağ kesikken Ktor/Supabase bu türleri fırlatır; neden zincirinde de aranır */
    fun agHatasi(e: Throwable): Boolean {
        var c: Throwable? = e
        while (c != null) {
            if (c is HttpRequestException || c is IOException) return true
            c = c.cause
        }
        return false
    }
}
