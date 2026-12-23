# Veri modeli

| Tablo / alan | Sütunlar | Kim erişir |
|---|---|---|
| `profiller` | `id` (auth uid), `bolum_id`, `alt_donem` | Yalnızca kendisi (RLS) |
| `notlar` | `id`, `owner_id`, `bolum_id`, `ders_adi`, `hoca_adi`, `donem`, `harf_notu`, `harf_notu_beyan`, `baslik`, `sayfa_sayisi` (1-30), `hedef_alt_donem`, `anonim`, `aciklama`, `dosya_yolu`, `icerik` (PDF metni), `icerik_var`, `arama` (tam metin dizini), `olusturma_zamani` | Okuma: sahibi veya aynı bölüm + hedef alt dönem; ekleme: yalnızca `not-paylas` fonksiyonu; silme: sahibi; güncelleme kapalı |
| Storage: `not-dosyalari` (herkese kapalı) | `<kullanıcı id>/<dosya id>.pdf`, yalnız PDF, en çok 10 MB | Notun okunma kuralıyla aynı |
| `izinli_epostalar` | `eposta` | İstemciye kapalı; `.edu.tr` dışı izinli hesaplar |

Paylaşan adı `notlar` satırında tutulmaz; `owner_id` silme yetkisi ve "Paylaşımlarım" içindir. Cihazda veritabanı yoktur.

## Mimari seçimi: Supabase (Hafta 3'te Firebase'den geçildi)
Hafta 2'de Firebase seçilmişti. Hafta 3'te ücretli plan/kart gereksinimi (özellikle PDF depolama) nedeniyle Supabase'e geçildi: giriş, Postgres veritabanı, satır düzeyi güvenlik (RLS) ve depolama ücretsiz planda var. Kendi REST sunucusu 6 haftaya sığmaz; yalnızca yerel Room kullanıcılar arası paylaşımı çözmez. Hafta 2'de düşünülen Room önbelleği uygulanmadı.

## Hafta 6: transkript doğrulaması

| Tablo | Sütunlar | Erişim |
|---|---|---|
| `transkript_dogrulamalari` | `owner_id` (PK, auth.users'a bağlı, silinince düşer), `universite`, `kimlik_ozeti` (UNIQUE, HMAC(okul + öğrenci no)), `ders_sayisi`, `dogrulama_zamani` | Kullanıcı yalnızca kendi satırını okur; yazmayı yalnızca `transkript-dogrula` fonksiyonu (service role) yapar |
| `dogrulanmis_dersler` | `owner_id`, `ders_kodu`, `ders_adi`, `harf_notu` (PK: owner_id + ders_kodu) | Kullanıcı yalnızca kendi derslerini okur; yazma yalnızca sunucu fonksiyonundan |
| `sunucu_ayarlari` | `anahtar`, `deger` (`transkript_zorunlu` = `true`/`false`) | İstemciye kapalı; yalnızca sunucu okur |

- `transkript_durumu()` (RPC, `security definer`): çağıran kullanıcı için `{dogrulandi, zorunlu, izinli}` döner. Advisor'ın "SECURITY DEFINER çağrılabilir" uyarısı bilinçlidir: işlev yalnızca kullanıcının kendi durumunu ve herkese aynı olan zorunluluk bayrağını verir.
- `izinli_epostalar` listesindeki hesaplar (Google inceleme hesabı, hoca) doğrulamadan muaftır; notları beyan olarak kaydedilir.
- `notlar.harf_notu_beyan`: `false` ise harf notu transkriptten doğrulanmıştır ("✓ transkript"), `true` ise öğrencinin beyanıdır.
- Transkript PDF'i hiçbir tabloya ya da Storage'a yazılmaz; saklanan tek şey yukarıdaki tablolardır. T.C. kimlik no ve ad hiç okunmaz/saklanmaz.
- Zorunluluğu açmak: `update public.sunucu_ayarlari set deger = 'true' where anahtar = 'transkript_zorunlu';`

## Hafta 6: Hesabım

- `profiller`: kullanıcı yalnızca kendi satırının `alt_donem` sütununu güncelleyebilir (sütun yetkisi + RLS `profil alt donem guncelleme`); `bolum_id` ve `id` değişmez. `alt_donem` CHECK ile dört değerden biridir.
- Şifre değiştirme: uygulama önce mevcut şifreyle yeniden giriş yapar, sonra `auth.updateUser` ile yeni şifreyi yazar.
- Hesap silme: `hesap-sil` Edge Function'ı (`verify_jwt=true`). Kimlik JWT'den alınır, istekten alınmaz. Sırasıyla `not-dosyalari/<uid>/` altındaki PDF'leri siler, sonra `auth.users` satırını siler; `profiller`, `notlar`, `dogrulanmis_dersler`, `transkript_dogrulamalari` satırları `ON DELETE CASCADE` ile gider.
