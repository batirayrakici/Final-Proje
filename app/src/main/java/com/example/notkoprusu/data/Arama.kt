package com.example.notkoprusu.data

import java.util.Locale

/**
 * Çekirdek özellik 2: Notlar listesinde arama ve filtreleme.
 * Liste zaten bölüm + alt dönemle sınırlı geldiği için (RLS) arama cihazda yapılır;
 * her tuş vuruşunda Supabase'e yeni sorgu gönderilmez.
 */
object NotArama {
    private val TR: Locale = Locale.forLanguageTag("tr-TR")

    /** Türkçe büyük/küçük harf (İ/i, I/ı) farkını ortadan kaldırır */
    fun normallestir(s: String): String = s.trim().lowercase(TR)

    /**
     * @param sorgu ders adı, hoca adı veya başlıkta aranan metin (boşsa filtre yok)
     * @param donem seçili dönem çipi (null = Tümü)
     * @param harf seçili harf notu (null = Tümü)
     */
    fun uygula(liste: List<Not>, sorgu: String, donem: String?, harf: String?): List<Not> {
        val q = normallestir(sorgu)
        return liste.filter { n ->
            (donem == null || n.donem == donem) &&
                (harf == null || n.harfNotu == harf) &&
                (q.isEmpty() || listOf(n.dersAdi, n.hocaAdi, n.baslik).any { normallestir(it).contains(q) })
        }
    }
}
