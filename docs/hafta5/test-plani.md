# NotKöprüsü – Hafta 5 test planı

Sürüm: 6 (0.6.0). Ortam: Android Studio emülatörü (Medium Phone, 5554), Supabase projesi `lyrynuiqwaaemfvyzhmz`.
"Gerçek sonuç" sütunu yalnızca gerçekten denenenleri içerir; denenmemiş satır "BEKLİYOR" diye işaretlidir.

| # | Senaryo | Adımlar | Beklenen sonuç | Gerçek sonuç | Durum |
|---|---|---|---|---|---|
| 1 | Geçerli PDF ile paylaşma | Paylaş → 5 sayfalık PDF seç → formu doldur → Paylaş | Not kaydolur; sayfa sayısı PDF'ten okunur; sunucu metni çıkarır | Not kaydoldu; `sayfa_sayisi` 5, `icerik_var` true, 5.844 karakter metin, açıklama kayıtlı (15.12.2026 22:19) | GEÇTİ |
| 2 | PDF içinde arama | Notlar → "karmaşıklık" ara | PDF içinde geçen kelimeyle not bulunur, alıntıda kelime kalın görünür | İlk denemede 0 sonuç: test notu başka alt dönemi hedefliyordu (bkz. hata 2). Doğru alt dönemle: not bulundu, ama "ı" içeren kelimede vurgu çıkmadı (bkz. hata 1). Düzeltmeden sonra "…sıralama, **karmaşıklık**…" | GEÇTİ (2 hata bulundu) |
| 3 | Notu PDF'e aktarma | Kart → PDF'e aktar → Kaydet → dosyayı aç | Künye (ders, hoca, dönem, harf notu beyan, sayfa, hedef, tarih, not metni) içeren PDF oluşur | "Nots - NotKöprüsü.pdf" 51,69 kB oluştu; tüm alanlar doğru; açıklama yoksa "Paylaşan açıklama yazmamış." | GEÇTİ |
| 4 | Sayfa sınırı (35 sayfa) | PDF seç → cok-sayfali-35.pdf | Reddedilir, açıklayıcı mesaj | "PDF 35 sayfa; en çok 30 sayfa yüklenebilir" | GEÇTİ |
| 5 | Yanlış dosya türü | PDF seç → foto.png | Reddedilir | "Yalnızca PDF yüklenebilir (seçilen dosya: image/png)" | GEÇTİ |
| 6 | Boyut sınırı (16 MB) | PDF seç → buyuk-16mb.pdf | Reddedilir | "Dosya çok büyük: 15,8 MB (en çok 10,0 MB)" | GEÇTİ |
| 7 | Boş sonuç | Arama kutusuna eşleşmeyen alt dönemle "karmaşıklık" | "Aramana uyan not bulunamadı" ve "0 / 6 not" | Aynen görüldü | GEÇTİ |
| 8 | Metni çıkarılmamış eski not | Eski "Vize ozeti PDF" kartı | "PDF içinde aranabilir metin yok" yazar | Aynen görüldü (15.12.2026 22:19). Ama bu notun PDF'inde aslında metin var (bkz. hata 3) | GEÇTİ (hata 3 bulundu) |
| 9 | Dosyanın PDF'ini görüntüleme | Kart → PDF'i aç | PDF indirilir ve uygulama içinde gösterilir | 5 sayfa yüklendi, "Cihaza kaydet" görünüyor | GEÇTİ |
| 10 | Bölüm ve alt dönem izolasyonu (RLS) | Sunucuda başka bölüm / başka alt dönem hesabıyla `not_ara` | Başka dönem/bölüm notu göremez | Hafta 5 DB testinde: aynı alt dönem alıntıyı gördü; farklı alt dönem ve farklı bölüm hiçbir şey görmedi | GEÇTİ |
| 11 | Ağ yok (uçak modu) | Uçak modunda aç / paylaş | Çökmez, anlamlı mesaj | Wi-Fi ve hücresel veri kapalıyken uygulama kapatılıp açıldı (16.12.2026 10:14, sürüm 7): çökmedi; "İnternet bağlantısı yok. Bağlantı gelince tekrar dene." kutusu ve "Tekrar dene" düğmesi çıktı, liste yerinde "Notlar şu an gösterilemiyor." yazdı. Bağlantı açılıp "Tekrar dene"ye basılınca liste geri geldi (10:15) | GEÇTİ |
| 12 | Ekran döndürme | Aramayla yatay çevir | Arama ve filtre korunur | "ağaç" aranıp ekran yatay çevrildi (16.12.2026 10:16, sürüm 7): çökmedi, arama kutusunda "ağaç" ve "2 / 7 not" sonucu korundu, PDF içi alıntı ve kalın vurgu yerinde | GEÇTİ |
| 13 | **Gerçek Android cihaz** | Arkadaşın (Mert) telefonunda uygulamayı aç, "ağaç" ara, PDF'i aç | Emülatörle aynı | 16.12.2026 01:26, gerçek telefon (durum çubuğunda Wi-Fi, şebeke, pil %100): "2 / 7 not", PDF içi alıntıda kalın **Ağaç**, "PDF'i aç" ile 5 sayfalık PDF görüntülendi. Paylaşma adımı bu telefonda denenmedi. Telefonda ayrıca durum çubuğu hatası bulundu (bkz. hata 4) | GEÇTİ (hata 4 bulundu) |
| 14 | İzin reddi | — | — | Uygulama özel izin istemiyor (dosya sistem seçicisiyle seçiliyor); bu senaryo uygulanamaz | UYGULANAMAZ |

## Hata listesi (önem sırasıyla)

| Sıra | Hata | Önem | Durum |
|---|---|---|---|
| 1 | `not_ara`: "ı" içeren kelimede ("karmaşıklık") eşleşme bulunuyor ama alıntıda kalın vurgu çıkmıyor. Sebep: sorgu `tr_katla` ile katlanıyor (ı→i), alıntı özgün metinden üretiliyor | Orta | Düzeltildi: `supabase/migrations/20261215_hafta5_alinti_vurgu_duzeltme.sql`, commit c653c9e. Sunucuda tekrar denendi |
| 2 | Başka alt dönemi hedefleyerek paylaşınca "Not paylaşıldı" deniyor ama not paylaşanın Notlar ekranında çıkmıyor; kullanıcı notu kaybettiğini sanıyor (testte ben de yanlış yorumladım) | Orta | Düzeltildi: `PaylasimMesaji.kt`, commit 46205a6 (sürüm 7). Emülatörde doğrulandı (16.12.2026 10:08): mesaj "Not \"2. sınıf Güz\" öğrencilerine görünür; senin Notlar listende çıkmaz, Paylaşımlarım'dan görebilirsin" diyor |
| 3 | Sunucu doğrulaması eklenmeden önce paylaşılan eski notlarda PDF metni yok: kartta "PDF içinde aranabilir metin yok" yazıyor, oysa PDF'te metin var | Düşük | AÇIK |
| 4 | Gerçek telefonda (Android 15+, kenardan kenara çizim) durum çubuğundaki saat ve simgeler açık sarı zeminde beyaz görünüyor, okunmuyor. Emülatörde görünmüyordu | Orta | Düzeltildi: simge rengi zemine göre seçiliyor (`MainActivity.kt`, `isAppearanceLightStatusBars`), sürüm 0.7.0. Gerçek telefonda (Mert, 16.12.2026 22:16) doğrulandı: açık modda saat ve simgeler koyu, sarı zeminde okunuyor; koyu modda açık renkli, koyu zeminde okunuyor |

## Sunucu doğrulaması kapatıldı (20.12.2026)

`20261215_hafta5_sunucu_dogrulama.sql` canlı veritabanına uygulandı: `notlar` tablosundaki "not ekleme" politikası kaldırıldı ve `anon`/`authenticated` rollerinin INSERT yetkisi alındı. Artık not satırını yalnızca `not-paylas` Edge Function'ı (service role) yazabilir; PDF imzası, boyutu ve ≤30 sayfa sınırı istemci tarafından atlatılamaz. Kontrol: `pg_policies` yalnızca okuma ve silme politikalarını gösteriyor, istemci rollerinde INSERT yetkisi yok, `service_role` yazabiliyor. Güvenlik denetiminde kalan tek uyarı Supabase Auth'taki "sızdırılmış parola koruması" (panel ayarı).
