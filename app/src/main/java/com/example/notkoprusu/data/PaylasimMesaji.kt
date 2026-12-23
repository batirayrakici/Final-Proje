package com.example.notkoprusu.data

/**
 * Paylaşım sonrası mesaj. Sürüm 9: not hemen yayınlanmaz, onay bekler; mesaj bunu ve
 * kimin göreceğini açıkça söyler (Hafta 5, hata 2: kullanıcı notu kaybolmuş sanmasın).
 */
object PaylasimMesaji {
    fun olustur(icerikVar: Boolean, hedefAltDonem: String): String {
        val metinNotu = if (icerikVar) "" else " PDF'te aranabilir metin bulunamadı (taranmış olabilir)."
        return "Notun onaya gönderildi.$metinNotu Kontrol edilince \"$hedefAltDonem\" öğrencilerine görünür. " +
            "Durumunu Paylaşımlarım'dan izleyebilirsin."
    }
}
