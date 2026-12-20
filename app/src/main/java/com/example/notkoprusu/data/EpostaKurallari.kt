package com.example.notkoprusu.data

/**
 * Hafta 6: uygulama yalnızca üniversite öğrencileri içindir. Kayıtta e-posta `.edu.tr` ile bitmelidir.
 * Aynı kural sunucuda da var (auth.users tetikleyicisi, bkz. supabase/migrations/20261220_*.sql);
 * burası kullanıcıya baştan, anlaşılır bir uyarı vermek içindir.
 */
object EpostaKurallari {
    const val HATA = "Yalnızca üniversite e-postası (.edu.tr) ile kayıt olunabilir"
    private val OGRENCI = Regex("^[^@\\s]+@([a-z0-9-]+\\.)+edu\\.tr$")

    fun ogrenciMi(eposta: String): Boolean = OGRENCI.matches(eposta.trim().lowercase())
}
