# NotKöprüsü

Üniversite öğrencisinin, bir dersi daha önce almış üst sınıfın notuna **doğru ders, doğru hoca ve harf notuyla** ulaştığı Android uygulaması.

**Sürüm:** 0.8.0 (versionCode 8) · Google Play kapalı test (Alpha), 20.12.2026 · **Kod donması:** 20.12.2026 (sonrasında yalnızca hata düzeltme; 23.12'de Play kurallarına uyum ve yayın öncesi onay için sürüm 9 hazırlığına açıldı, 23.12.2026'da incelemeye gönderildi, henüz yayında değil)

## Problem
Üst sınıf notları WhatsApp ve ortak klasörlerde karışık durur. Hangi dosyanın hangi derse, hangi hocaya ve hangi döneme ait olduğu yazılmaz. Alt sınıf, dersi yüksek notla veren kişinin özetini ararken ya bulamaz ya da yanlış hocanın notunu çalışır.

**Hedef kullanıcı:** aynı bölümdeki alt sınıf öğrencileri ve notunu bırakmak isteyen üst sınıflar.

## Özellikler
| Özellik | Açıklama |
|---|---|
| Öğrenciye özel kayıt | Yalnızca `.edu.tr` e-postası; e-postaya gelen 6 haneli kodla doğrulama |
| Not paylaşma | PDF + ders, hoca, dönem, harf notu, başlık, hedef alt dönem |
| Notlar listesi | Yalnızca aynı bölüm ve hedef alt dönem görür (sunucuda RLS) |
| Arama ve filtre | Ders, hoca, başlık ve **PDF'in içinde** Türkçe tam metin arama; dönem ve harf notu filtresi |
| PDF | Uygulama içinde açma, cihaza kaydetme, notu künyesiyle PDF'e aktarma |
| Transkript doğrulaması | Ders ve harf notu transkriptten okunur, dosya saklanmaz; kartta "✓ transkript" rozeti. Not paylaşmak için zorunlu |
| Hesabım | Alt dönem ve şifre değiştirme, transkript durumu, koyu/açık mod, hesabı ve tüm verileri silme |
| Hata yönetimi | İnternet yokken çökmez; Türkçe mesaj ve "Tekrar dene" gösterir |

## Kişisel kısıt
**1. Notun PDF olarak yüklenmesi.** Kısıt uygulamanın ana akışındadır: PDF seçilmeden not paylaşılamaz.
- Kurallar: yalnızca PDF (uzantı değil, dosya imzası da bakılır), en çok 10 MB, en çok 30 sayfa.
- İki katmanlı denetim: önce uygulama (`PdfKurallari.kt`, `PdfDosya.kt`), sonra sunucu (`not-paylas`). Not satırını yalnızca sunucu yazabildiği için uygulamadaki denetim atlatılsa da geçersiz dosya kaydolmaz.
- Dosya kapalı `not-dosyalari` alanında durur; yalnızca notu görebilen kişi açabilir.
- Kanıt: [raporlar/Kisit-Kaniti-PDF-Yukleme.pdf](raporlar/Kisit-Kaniti-PDF-Yukleme.pdf), test dosyaları `docs/test-dosyalari/`

**2. Tasarımda Figma kullanımı.** Ekran akışı önce Figma'da çizildi, sonra uygulamaya aktarıldı: https://www.figma.com/design/Gb0CQYf8ovHvzMUQ5ed07M

## Mimari
![Mimari diyagram](docs/mimari-diyagram.png)

Kotlin + Jetpack Compose → `NotViewModel` → `NotRepository` → Supabase (Auth, Postgres + RLS, Storage, Edge Functions). Veri modeli: [docs/veri-modeli.md](docs/veri-modeli.md).

| Soru | Dosya |
|---|---|
| Ekranlar nerede? | `app/src/main/java/com/example/notkoprusu/ui/Ekranlar.kt` |
| Ekran durumu ve olaylar? | `NotViewModel.kt` |
| Giriş, kayıt, sunucu çağrıları? | `data/NotRepository.kt` |
| Hata mesajları? | `data/Hatalar.kt` |
| Kim neyi görebilir? | `supabase/schema.sql`, `supabase/migrations/` |
| Sunucu fonksiyonları? | `supabase/functions/` |

## Kurulum
**Gerekenler:** Android Studio (JDK 17), Android SDK 36, Android 7.0+ (API 24) cihaz ya da emülatör, ücretsiz bir Supabase projesi.

1. Depoyu indir ve Android Studio ile aç:
   ```
   git clone https://github.com/batirayrakici/Final-Proje.git
   ```
2. Supabase'de SQL Editor'da dosyaları **bu sırayla** çalıştır (dosya adı sırası değil):
   1. `supabase/schema.sql`
   2. `migrations/20261209_hafta4_not_ekleme_guvenligi.sql`
   3. `migrations/20261209_kisit_pdf_dosya.sql`
   4. `migrations/20261215_hafta5_tam_metin_arama.sql`
   5. `migrations/20261215_hafta5_alinti_vurgu_duzeltme.sql`
   6. `migrations/20261215_hafta5_sunucu_dogrulama.sql`
   7. `migrations/20261220_hafta6_ogrenci_eposta_kisiti.sql`
   8. `migrations/20261220_hafta6_profil_tetikleyici.sql`
   9. `migrations/20261220_hafta6_transkript_dogrulama.sql`
   10. `migrations/20261220_hafta6_harf_notu_dogrulanabilir.sql`
   11. `migrations/20261220_hafta6_profil_alt_donem_guncelleme.sql`
   12. `migrations/20261223_v9_onay_sistemi.sql` (sürüm 9)
   13. `migrations/20261223_v9_sikayet.sql` (sürüm 9)
   14. Not onaylayacak hesabı ekle: `insert into public.onaylayanlar (kullanici_id, bolum_id) values ('<kullanıcı id>', null);`
3. Üç sunucu fonksiyonunu yükle (JWT doğrulaması açık kalmalı):
   ```
   supabase functions deploy not-paylas
   supabase functions deploy transkript-dogrula
   supabase functions deploy hesap-sil
   ```
4. E-posta kodunu aç: [docs/hafta6/eposta-dogrulama.md](docs/hafta6/eposta-dogrulama.md)
5. Proje kökündeki `local.properties` dosyasına ekle (Git'e girmez):
   ```
   SUPABASE_URL=https://<proje>.supabase.co
   SUPABASE_ANON_KEY=<anon anahtarı>
   ```
6. Android Studio'da **Run**.

**Testler:** `./gradlew testDebugUnitTest` (49 birim testi) ve `node --experimental-strip-types --test supabase/functions/transkript-dogrula/test/ayristir.test.mts` (9 test, Node 22+). Onay ve şikâyet kuralları: `supabase/tests/calistir.sh` (34 senaryo, boş yerel Postgres).

**İmzalı sürüm:** Build > Generate Signed App Bundle / APK > release. Mağaza için AAB, cihazda demo için APK. Keystore ve şifreler depoda yoktur.

## Bilinen sınırlar
- Taranmış (resim) PDF'te metin olmadığı için içinde arama yapılamaz; OCR yok.
- Sunucu doğrulamasından önce paylaşılmış eski notlarda PDF içi arama çalışmaz (Hafta 5, hata 3).
- Transkript denetimi belgenin tutarlılığına bakar; ustaca değiştirilmiş bir PDF'i kesin olarak yakalayamaz.
- Paylaşanın adı ve e-postası gösterilmez; ancak API'de görünen rastgele kimlik, aynı kişinin notlarını birbirine bağlayabilir ([inceleme](docs/hafta6/isimsiz-paylasim-testi.md)).
- İnternetsiz çalışma yok; bağlantı gelince yeniden denenir.

## Haftalık raporlar
- [Hafta 1](raporlar/Hafta-1-Rapor.pdf): problem, persona, fikir değişikliği
- [Hafta 2](raporlar/Hafta-2-Rapor.pdf): ekran akışı, rakipler, mimari, veri modeli
- [Hafta 3](raporlar/Hafta-3-Rapor.pdf): çekirdek özellik 1, imzalı AAB
- [Hafta 4](raporlar/Hafta-4-Rapor.pdf): çekirdek özellik 2, AI hataları tablosu, offline davranış, PDF kısıtı
- [Hafta 5](raporlar/Hafta-5-Rapor.pdf): test planı, mağaza sayfası, ASO, tanıtım planı, hocanın 3 özelliği
- [Hafta 6](raporlar/Hafta-6-Rapor.pdf): kapanış raporu

## AI kullanımı
Bütün AI kullanımı ve AI'ın hataları [docs/ai-gunlugu.md](docs/ai-gunlugu.md) dosyasında kayıtlıdır.

## Gizlilik
[docs/gizlilik-politikasi.md](docs/gizlilik-politikasi.md)
