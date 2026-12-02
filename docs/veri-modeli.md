# Veri modeli

| Koleksiyon / tablo | Alanlar | Kim erişir |
|---|---|---|
| profiller (Postgres) | id (auth uid), bolum_id, alt_donem | Yalnızca kendisi (RLS) |
| notlar | id, owner_id, bolum_id, ders_adi, hoca_adi, donem, harf_notu, harf_notu_beyan=true, baslik, sayfa_sayisi (1-30), hedef_alt_donem, anonim, olusturma_zamani | Okuma: sahibi veya aynı bölüm + hedef alt dönem; ekleme/silme: sahibi; güncelleme kapalı |
| Storage (Hafta 4): notlar-pdf bucket | PDF dosyaları | Notun okunma kuralıyla aynı |
| Room (kısıta göre): CachedNote, DraftNote | son bakılan notlar, yarım paylaşım taslağı | Yalnızca cihazda |

Paylaşan adı `notlar` satırında tutulmaz; `owner_id` yalnızca silme yetkisi içindir.

## Mimari seçimi: Supabase (Hafta 3'te Firebase'den geçildi)
Hafta 2'de Firebase seçilmişti. Hafta 3'te ücretli plan/kart gereksinimi (özellikle PDF depolama) nedeniyle Supabase'e geçildi: giriş, Postgres veritabanı, satır düzeyi güvenlik (RLS) ve depolama ücretsiz planda var. Kendi REST sunucusu 6 haftaya sığmaz; yalnızca yerel Room kullanıcılar arası paylaşımı çözmez, offline/taslak için yerel katman olarak kalır.
