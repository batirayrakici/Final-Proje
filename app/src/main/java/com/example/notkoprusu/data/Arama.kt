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
     * "2026 bahar", "2026  BAHAR" -> "2026 Bahar". Aynı dönemin iki ayrı çip olarak
     * görünmesini ve filtrenin birini kaçırmasını önler (Hafta 4 testinde bulundu).
     */
    fun normalDonem(s: String): String =
        s.trim().split(Regex("\\s+")).joinToString(" ") { k ->
            k.lowercase(TR).replaceFirstChar { it.titlecase(TR) }
        }

    /**
     * @param sorgu ders adı, hoca adı veya başlıkta aranan metin (boşsa filtre yok)
     * @param donem seçili dönem çipi (null = Tümü)
     * @param harf seçili harf notu (null = Tümü)
     */
    fun uygula(liste: List<Not>, sorgu: String, donem: String?, harf: String?): List<Not> {
        val q = normallestir(sorgu)
        return liste.filter { n ->
            (donem == null || normalDonem(n.donem) == normalDonem(donem)) &&
                (harf == null || n.harfNotu == harf) &&
                (q.isEmpty() || listOf(n.dersAdi, n.hocaAdi, n.baslik).any { normallestir(it).contains(q) })
        }
    }
}
