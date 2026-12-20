package com.example.notkoprusu.data

/** Hafta 6: transkript PDF'i için istemci denetimi (sunucu aynısını yeniden yapar). */
object TranskriptKurallari {
    const val MAX_BAYT = 2 * 1024 * 1024

    /** Geçersizse kullanıcıya gösterilecek mesajı, geçerliyse null döner */
    fun hata(baytlar: ByteArray?): String? = when {
        baytlar == null -> "Dosya okunamadı ya da çok büyük (en çok 2 MB)"
        baytlar.isEmpty() -> "Dosya boş"
        baytlar.size > MAX_BAYT -> "Transkript en çok 2 MB olabilir"
        baytlar.size < 5 || String(baytlar, 0, 5, Charsets.ISO_8859_1) != "%PDF-" -> "Dosya PDF değil"
        else -> null
    }
}
