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
    /** E-posta doğrulama açıkken, bağlantıya basılmadan girişte dönen hata */
    fun onayBekliyor(e: Throwable): Boolean =
        (e.message.orEmpty() + " " + ((e as? RestException)?.error ?: "")).contains("not confirmed", ignoreCase = true) ||
            e.message.orEmpty().contains("email_not_confirmed", ignoreCase = true)

    fun cevir(e: Throwable, varsayilan: String): String = when {
        onayBekliyor(e) -> "E-postanı doğrulaman gerekiyor. E-postana gelen kodu gir."
        // Kod doğrulama (bu kontroller genel "invalid" eşlemesinden önce gelmeli)
        e.message.orEmpty().contains("expired or is invalid", ignoreCase = true) ||
            e.message.orEmpty().contains("otp_expired", ignoreCase = true) ->
            "Kod yanlış ya da süresi dolmuş. \"Kodu tekrar gönder\"e basıp yeni kodu dene."
        e.message.orEmpty().contains("only request this after", ignoreCase = true) ||
            e.message.orEmpty().contains("rate limit", ignoreCase = true) ->
            "Çok sık denedin. Bir dakika bekleyip tekrar dene."
        // Sunucu tetikleyicisi .edu.tr olmayan kaydı reddedince Supabase bu genel mesajı döner
        e.message.orEmpty().contains("Database error saving new user", ignoreCase = true) ->
            "Bu e-posta ile kayıt olunamadı. Üniversite e-postanı (.edu.tr) kullandığından emin ol."
        e is IllegalArgumentException && !e.message.isNullOrBlank() -> e.message!!
        e is IllegalStateException && !e.message.isNullOrBlank() && e.message!!.startsWith("Alt dönem") -> e.message!!
        // Şifre değiştirme: Supabase'in İngilizce mesajları
        e.message.orEmpty().contains("should be different", ignoreCase = true) -> "Yeni şifre mevcut şifrenle aynı olamaz"
        e.message.orEmpty().contains("weak", ignoreCase = true) && e.message.orEmpty().contains("password", ignoreCase = true) ->
            "Bu şifre çok kolay tahmin ediliyor. Daha uzun ve farklı bir şifre seç."
        agHatasi(e) -> "İnternet bağlantısı yok. Bağlantı gelince tekrar dene."
        // Hafta 5: "not-paylas" Edge Function'ı reddederse {"hata": "..."} döner; o mesaj aynen gösterilir
        e is RestException && sunucuMesaji(e.message.orEmpty() + " " + e.error) != null ->
            sunucuMesaji(e.message.orEmpty() + " " + e.error)!!
        // Sürüm 9: veritabanı kuralları kullanıcıya gösterilecek mesajı "NK: " ile başlatır
        veritabaniMesaji(e.message.orEmpty()) != null -> veritabaniMesaji(e.message.orEmpty())!!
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

    private val NK_MESAJI = Regex("NK: ([^\\n\"]+)")

    /** Veritabanı fonksiyonunun "NK: ..." mesajını çıkarır; yoksa null */
    fun veritabaniMesaji(metin: String): String? =
        NK_MESAJI.find(metin)?.groupValues?.get(1)?.trim()?.takeIf { it.isNotEmpty() }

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
