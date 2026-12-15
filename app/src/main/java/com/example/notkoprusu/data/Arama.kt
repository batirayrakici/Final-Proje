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
     * @param sunucuEslesen Hafta 5: sunucudaki tam metin aramasının (PDF içeriği dahil) bulduğu not id'leri.
     *        Künyede geçmese de bu notlar sonuçta yer alır.
     */
    fun uygula(
        liste: List<Not>, sorgu: String, donem: String?, harf: String?,
        sunucuEslesen: Set<String> = emptySet()
    ): List<Not> {
        val q = normallestir(sorgu)
        return liste.filter { n ->
            (donem == null || normalDonem(n.donem) == normalDonem(donem)) &&
                (harf == null || n.harfNotu == harf) &&
                (q.isEmpty() || n.id in sunucuEslesen ||
                    listOf(n.dersAdi, n.hocaAdi, n.baslik).any { normallestir(it).contains(q) })
        }
    }
}

/**
 * Hafta 5: sunucunun döndürdüğü alıntıyı ("…⟦kütle⟧ ⟦aktarımı⟧ katsayısı…") parçalara ayırır.
 * İkinci değer true ise parça aranan kelimedir ve kalın gösterilir.
 */
object Alinti {
    const val BAS = '⟦'
    const val SON = '⟧'

    fun parcala(s: String): List<Pair<String, Boolean>> {
        val sonuc = mutableListOf<Pair<String, Boolean>>()
        val tampon = StringBuilder()
        var vurgu = false
        fun bosalt() { if (tampon.isNotEmpty()) { sonuc += tampon.toString() to vurgu; tampon.clear() } }
        for (c in s.replace(Regex("\\s+"), " ").trim()) when (c) {
            BAS -> { bosalt(); vurgu = true }
            SON -> { bosalt(); vurgu = false }
            else -> tampon.append(c)
        }
        bosalt()
        return sonuc
    }
}
