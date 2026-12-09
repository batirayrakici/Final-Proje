package com.example.notkoprusu.data

import com.example.notkoprusu.BuildConfig
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

/** Hafta 2 mimarisindeki Repository katmanı: ViewModel Supabase'i doğrudan bilmez. */
class NotRepository {
    private val client = createSupabaseClient(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY) {
        install(Auth)
        install(Postgrest)
    }

    val uid: String? get() = client.auth.currentUserOrNull()?.id

    suspend fun oturumuYukle(): Boolean {
        client.auth.awaitInitialization()
        return client.auth.currentUserOrNull() != null
    }

    suspend fun girisYap(eposta: String, sifre: String) {
        client.auth.signInWith(Email) { email = eposta.trim(); password = sifre }
    }

    suspend fun kayitOl(eposta: String, sifre: String, bolumId: String, altDonem: String) {
        // Hesap daha önce yarım kalmış olabilir (örn. e-posta onayı açıkken profil yazılamadı):
        // kayıt hata verirse giriş denenir, profil yoksa şimdi yazılır.
        try { client.auth.signUpWith(Email) { email = eposta.trim(); password = sifre } } catch (_: Exception) { }
        if (uid == null) girisYap(eposta, sifre)
        val id = uid ?: error("Kayıt sonrası oturum açılamadı (e-posta onayı kapalı olmalı)")
        if (kullaniciGetir() == null) client.from("profiller").insert(Kullanici(id, bolumId, altDonem))
    }

    suspend fun kullaniciGetir(): Kullanici? {
        val id = uid ?: return null
        return client.from("profiller").select { filter { eq("id", id) } }.decodeSingleOrNull<Kullanici>()
    }

    suspend fun cikis() = client.auth.signOut()

    /** Aynı bölümün, kullanıcının alt dönemini hedefleyen notları; en yeni üstte (RLS de aynı kuralı uygular) */
    suspend fun notlar(bolumId: String, altDonem: String): List<Not> =
        client.from("notlar").select {
            filter { eq("bolum_id", bolumId); eq("hedef_alt_donem", altDonem) }
            order("olusturma_zamani", Order.DESCENDING)
        }.decodeList<Not>()

    suspend fun benimNotlarim(): List<Not> {
        val id = uid ?: return emptyList()
        return client.from("notlar").select {
            filter { eq("owner_id", id) }
            order("olusturma_zamani", Order.DESCENDING)
        }.decodeList<Not>()
    }

    suspend fun notPaylas(not: Not) {
        val id = uid ?: error("Giriş yapılmamış")
        val hata = Dogrulama.notHatasi(not.dersAdi, not.hocaAdi, not.donem, not.harfNotu, not.baslik, not.sayfaSayisi)
        require(hata == null) { hata ?: "" }
        client.from("notlar").insert(
            YeniNot(id, not.bolumId, not.dersAdi, not.hocaAdi, NotArama.normalDonem(not.donem), not.harfNotu,
                true, not.baslik, not.sayfaSayisi, not.hedefAltDonem, not.anonim)
        )
    }

    suspend fun notSil(noteId: String) {
        client.from("notlar").delete { filter { eq("id", noteId) } }
    }
}
