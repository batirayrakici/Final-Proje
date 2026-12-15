package com.example.notkoprusu.data

/**
 * Hafta 5, hata 2: Başka alt dönemi hedefleyen paylaşım, paylaşanın Notlar ekranında çıkmaz
 * (liste yalnız kendi alt dönemini gösterir). Başarı mesajı bunu açıkça söylemeli.
 */
object PaylasimMesaji {
    fun olustur(icerikVar: Boolean, hedefAltDonem: String, kendiAltDonem: String): String {
        val temel = if (icerikVar) "Not paylaşıldı. PDF sunucuda doğrulandı ve aranabilir."
        else "Not paylaşıldı. PDF'te aranabilir metin bulunamadı (taranmış olabilir)."
        val ayni = hedefAltDonem.trim().equals(kendiAltDonem.trim(), ignoreCase = true)
        return if (ayni || hedefAltDonem.isBlank()) temel
        else "$temel Not \"$hedefAltDonem\" öğrencilerine görünür; senin Notlar listende çıkmaz, Paylaşımlarım'dan görebilirsin."
    }
}
