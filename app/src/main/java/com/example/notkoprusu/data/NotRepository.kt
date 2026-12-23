package com.example.notkoprusu.data

import com.example.notkoprusu.BuildConfig
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.functions.functions
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID

/** Hafta 2 mimarisindeki Repository katmanı: ViewModel Supabase'i doğrudan bilmez. */
class NotRepository {
    private val client = createSupabaseClient(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY) {
        install(Auth)
        install(Postgrest)
        install(Storage)
        install(Functions)   // Hafta 5: sunucuda PDF doğrulama + metin çıkarma
    }
    private val dosyalar get() = client.storage.from(BUCKET)

    companion object {
        const val BUCKET = "not-dosyalari"
        /** PDF metni (icerik) listeye çekilmez: büyük olabilir, aramayı sunucu yapar */
        private val NOT_SUTUNLARI = Columns.list(
            "id", "owner_id", "bolum_id", "ders_adi", "hoca_adi", "donem", "harf_notu", "harf_notu_beyan",
            "baslik", "sayfa_sayisi", "hedef_alt_donem", "anonim", "olusturma_zamani", "dosya_yolu",
            "aciklama", "icerik_var", "durum", "red_nedeni"
        )
        private val json = Json { ignoreUnknownKeys = true }
    }

    val uid: String? get() = client.auth.currentUserOrNull()?.id
    val eposta: String? get() = client.auth.currentUserOrNull()?.email

    suspend fun oturumuYukle(): Boolean {
        client.auth.awaitInitialization()
        return client.auth.currentUserOrNull() != null
    }

    suspend fun girisYap(eposta: String, sifre: String) {
        client.auth.signInWith(Email) { email = eposta.trim(); password = sifre }
    }

    /**
     * @return true: oturum açıldı; false: e-posta doğrulaması bekleniyor (bağlantıya basınca Giriş yapılır).
     * Bölüm ve alt dönem kayıt verisiyle gider; profili sunucudaki tetikleyici oluşturur (onay beklerken
     * oturum olmadığı için istemci profili yazamaz). Eski akış için profil yoksa burada yazılır.
     */
    suspend fun kayitOl(eposta: String, sifre: String, bolumId: String, altDonem: String): Boolean {
        require(EpostaKurallari.ogrenciMi(eposta) || TestHesabi.izinli(eposta)) { EpostaKurallari.HATA }
        // Hesap daha önce yarım kalmış olabilir: kayıt "zaten var" hatası verirse giriş denenir.
        try {
            client.auth.signUpWith(Email) {
                email = eposta.trim(); password = sifre
                data = buildJsonObject { put("bolum_id", bolumId); put("alt_donem", altDonem) }
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException || e.message.orEmpty().contains("Database error", ignoreCase = true)) throw e
        }
        if (uid == null) {
            try { girisYap(eposta, sifre) } catch (e: Exception) {
                if (HataMesaji.onayBekliyor(e)) return false
                throw e
            }
        }
        val id = uid ?: return false
        if (kullaniciGetir() == null) client.from("profiller").insert(Kullanici(id, bolumId, altDonem))
        return true
    }

    /**
     * Hafta 6: e-postaya gelen 6 haneli kodla hesabı doğrular; başarılıysa oturum açılır.
     * (Bağlantı yerine kod: üniversite e-posta güvenlik tarayıcıları bağlantıyı önceden açıp bitirebiliyor.)
     */
    suspend fun epostaKodunuDogrula(eposta: String, kod: String) {
        client.auth.verifyEmailOtp(type = OtpType.Email.SIGNUP, email = eposta.trim(), token = kod.trim())
    }

    suspend fun kodTekrarGonder(eposta: String) {
        client.auth.resendEmail(OtpType.Email.SIGNUP, eposta.trim())
    }

    suspend fun kullaniciGetir(): Kullanici? {
        val id = uid ?: return null
        return client.from("profiller").select { filter { eq("id", id) } }.decodeSingleOrNull<Kullanici>()
    }

    suspend fun cikis() = client.auth.signOut()

    /**
     * Hafta 6 (Hesabım): alt dönemi değiştirir. Sunucuda yalnızca kendi satırının alt_donem sütunu
     * güncellenebilir (RLS + sütun yetkisi); bölüm değişmez. Güncel profili döndürür.
     */
    suspend fun altDonemGuncelle(yeni: String): Kullanici {
        val id = uid ?: throw IllegalStateException("Oturum yok")
        require(yeni in HesapKurallari.ALT_DONEMLER) { "Alt dönemi listeden seç" }
        client.from("profiller").update({ set("alt_donem", yeni) }) { filter { eq("id", id) } }
        val k = kullaniciGetir()
        if (k == null || k.altDonem != yeni) throw IllegalStateException("Alt dönem güncellenemedi")
        return k
    }

    /** Hafta 6 (Hesabım): mevcut şifre yeniden doğrulanır, sonra yeni şifre yazılır */
    suspend fun sifreDegistir(mevcut: String, yeni: String) {
        val eposta = client.auth.currentUserOrNull()?.email ?: throw IllegalStateException("Oturum yok")
        try {
            client.auth.signInWith(Email) { email = eposta; password = mevcut }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException || HataMesaji.agHatasi(e)) throw e
            throw IllegalArgumentException("Mevcut şifren yanlış")
        }
        client.auth.updateUser { password = yeni }
    }

    /**
     * Hafta 6 (Hesabım): "hesap-sil" fonksiyonu çağıranın hesabını, PDF'lerini ve tüm satırlarını siler.
     * Başarılıysa yerel oturum da kapatılır.
     */
    suspend fun hesapSil() {
        client.functions.invoke("hesap-sil", HesapSilIstegi(onay = true))
        try { client.auth.signOut() } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e }
    }

    /** Aynı bölümün, kullanıcının alt dönemini hedefleyen notları; en yeni üstte (RLS de aynı kuralı uygular) */
    suspend fun notlar(bolumId: String, altDonem: String): List<Not> =
        client.from("notlar").select(NOT_SUTUNLARI) {
            filter { eq("bolum_id", bolumId); eq("hedef_alt_donem", altDonem); eq("durum", NotDurumu.ONAYLI) }
            order("olusturma_zamani", Order.DESCENDING)
        }.decodeList<Not>()

    suspend fun benimNotlarim(): List<Not> {
        val id = uid ?: return emptyList()
        return client.from("notlar").select(NOT_SUTUNLARI) {
            filter { eq("owner_id", id) }
            order("olusturma_zamani", Order.DESCENDING)
        }.decodeList<Not>()
    }

    /**
     * Kısıt + Hafta 5: önce PDF Storage'a "<uid>/<uuid>.pdf" yoluna yüklenir, sonra "not-paylas"
     * Edge Function'ı çağrılır. Fonksiyon PDF'in içini sunucuda açıp doğrular (imza, boyut,
     * sayfa ≤ 30), metnini çıkarır ve notu kendisi yazar; uygulama tabloya doğrudan yazmaz.
     * Fonksiyon reddederse dosyayı kendisi siler; ağ hatasında dosya burada silinir.
     * @return sunucunun kaydettiği not (sayfa sayısı ve icerik_var sunucudan gelir)
     */
    suspend fun notPaylas(not: Not, pdf: ByteArray): Not {
        val id = uid ?: error("Giriş yapılmamış")
        val hata = Dogrulama.notHatasi(not.dersAdi, not.hocaAdi, not.donem, not.harfNotu, not.baslik, not.sayfaSayisi)
        require(hata == null) { hata ?: "" }
        require((not.aciklama?.length ?: 0) <= Dogrulama.MAX_ACIKLAMA) { "Açıklama en çok ${Dogrulama.MAX_ACIKLAMA} karakter olabilir" }
        require(pdf.size <= PdfKurallari.MAX_BAYT) { "Dosya çok büyük (en çok ${PdfKurallari.mb(PdfKurallari.MAX_BAYT)})" }
        val yol = "$id/${UUID.randomUUID()}.pdf"
        dosyalar.upload(yol, pdf) { upsert = false; contentType = ContentType.Application.Pdf }
        try {
            val yanit = client.functions.invoke(
                "not-paylas",
                PaylasIstegi(yol, not.dersAdi, not.hocaAdi, NotArama.normalDonem(not.donem), not.harfNotu,
                    not.baslik, not.hedefAltDonem, not.aciklama?.trim()?.ifEmpty { null }, kosulKabul = true)
            )
            return json.decodeFromString<Not>(yanit.bodyAsText())
        } catch (e: Exception) {
            try { dosyalar.delete(yol) } catch (_: Exception) { }
            throw e
        }
    }

    /** Hafta 6: doğrulandı mı, paylaşım zorunlu mu, hesap muaf mı */
    suspend fun transkriptDurumu(): TranskriptDurumu =
        client.postgrest.rpc("transkript_durumu", buildJsonObject { }).decodeAs<TranskriptDurumu>()

    /** Hafta 6: sunucunun transkriptten okuduğu dersler (RLS: yalnızca kendi satırların) */
    suspend fun dogrulanmisDersler(): List<DogrulanmisDers> =
        client.from("dogrulanmis_dersler").select(Columns.list("ders_kodu", "ders_adi", "harf_notu")) {
            order("ders_adi", Order.ASCENDING)
        }.decodeList<DogrulanmisDers>()

    /**
     * Hafta 6: transkript PDF'i "transkript-dogrula" fonksiyonuna base64 olarak gider. Storage'a yazılmaz;
     * sunucu dersleri okuyup dosyayı atar. Hata olursa sunucunun Türkçe mesajı HataMesaji ile gösterilir.
     */
    suspend fun transkriptDogrula(pdf: ByteArray): TranskriptYaniti {
        TranskriptKurallari.hata(pdf)?.let { throw IllegalArgumentException(it) }
        val yanit = client.functions.invoke(
            "transkript-dogrula",
            TranskriptIstegi(android.util.Base64.encodeToString(pdf, android.util.Base64.NO_WRAP), riza = true)
        )
        return json.decodeFromString<TranskriptYaniti>(yanit.bodyAsText())
    }

    /**
     * Hafta 5: tam metin arama. Sunucudaki not_ara() künyede ve PDF metninde arar;
     * RLS (bölüm + alt dönem) aynen geçerlidir.
     */
    suspend fun icerikAra(sorgu: String): List<AramaSonucu> =
        client.postgrest.rpc("not_ara", buildJsonObject { put("sorgu", sorgu) }).decodeList<AramaSonucu>()

    /** PDF'i indirir; erişim Storage RLS ile bölüm + hedef alt dönemle sınırlıdır */
    suspend fun pdfIndir(yol: String): ByteArray = dosyalar.downloadAuthenticated(yol)

    /** Sürüm 9: bu hesap not onaylayabiliyor mu? (onaylayanlar tablosu, yalnızca panelden eklenir) */
    suspend fun onayYetkim(): Boolean =
        client.postgrest.rpc("onay_yetkim", buildJsonObject { }).decodeAs<Boolean>()

    /** Onay bekleyen ve şikâyet edilen notlar. Kendi notların gelmez; kimse kendi notunu onaylayamaz. */
    suspend fun onayListesi(): List<Not> =
        client.postgrest.rpc("onay_listesi", buildJsonObject { }).decodeList<Not>()

    suspend fun notKarar(notId: String, onayla: Boolean, neden: String?) {
        client.postgrest.rpc("not_karar", buildJsonObject {
            put("not_id", notId)
            put("karar", if (onayla) NotDurumu.ONAYLI else NotDurumu.REDDEDILDI)
            put("neden", neden)
        })
    }

    suspend fun sikayetEt(notId: String, sebep: String, aciklama: String?) {
        client.postgrest.rpc("not_sikayet", buildJsonObject {
            put("not_id", notId)
            put("sebep", sebep)
            put("aciklama", aciklama)
        })
    }

    suspend fun notSil(not: Not) {
        client.from("notlar").delete { filter { eq("id", not.id) } }
        // Not silindiyse dosyası da silinir; dosya silinemezse not yine silinmiş sayılır
        not.dosyaYolu?.let { yol -> try { dosyalar.delete(yol) } catch (_: Exception) { } }
    }
}
