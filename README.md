# NotKöprüsü

Alt sınıfın, bir dersin hangi hocadan nasıl işlendiğini ve o dersi yüksek notla veren üst sınıfın düzenli notunu bulabildiği mobil uygulama (Android).

## Problem
Üst sınıf notları WhatsApp ve ortak klasörlerde karışık durur. Hangi dosyanın hangi derse, hangi hocaya ve hangi döneme ait olduğu yazılmaz. Alt sınıf, dersi yüksek notla veren kişinin özetini ararken ya bulamaz ya da yanlış hocanın notunu çalışır.

NotKöprüsü notu derse böler. Her kayıtta **hoca, dönem ve paylaşanın o dersten aldığı harf notu** görünür (harf notu "beyan"dır, doğrulanmamıştır).

## Hedef kullanıcı
Aynı bölümdeki alt sınıf öğrencileri ve notunu bırakmak isteyen üst sınıflar.

## Tasarım kararları
- Beğeni ve sohbet yok; güvenilirlik harf notuyla gösterilir.
- Kartta üç zorunlu alan: ders, hoca + dönem, alınan harf notu.
- Dosya yalnızca aynı bölümün ilgili alt dönemine açıktır; paylaşan adı gizlenebilir.

## Kişisel kısıt: notun PDF olarak yüklenmesi
- Paylaşırken PDF seçilir; uygulama tipi (yalnız PDF, içerik imzası dahil), boyutu (≤ 10 MB) ve sayfa sayısını (≤ 30) denetler. Yanlış dosya çökme olmadan reddedilir.
- Dosya Supabase Storage'daki özel `not-dosyalari` bucket'ına yüklenir; `notlar.dosya_yolu` sütununda yolu tutulur.
- Aynı bölümün hedef alt dönemindeki kullanıcı PDF'i uygulama içinde açar ve cihaza kaydeder; dosya erişimi Storage RLS ile bölüm + alt dönemle sınırlıdır.
- Kanıt: [raporlar/Kisit-Kaniti-PDF-Yukleme.pdf](raporlar/Kisit-Kaniti-PDF-Yukleme.pdf), göç dosyası `supabase/migrations/20261209_kisit_pdf_dosya.sql`, test dosyaları `docs/test-dosyalari/`.

## Durum (Hafta 4)
- Çekirdek özellik 2: Notlar ekranında arama (ders, hoca, başlık) ve dönem / harf notu filtresi; Türkçe İ/ı farkına duyarsız arama.
- AI kodu sorgulandı: 6 sorun bulundu ve düzeltildi (RLS ekleme kuralında bölüm açığı, dönem doğrulaması, hata yönetimi, gereksiz sorgu, dönem gruplama, offline paylaşım mesajı). Ayrıntı: Hafta 4 raporu, `docs/ai-gunlugu.md`, `supabase/migrations/`.
- Hata yönetimi ve offline: internet yokken çökmez, kalıcı hata bandı ve Tekrar dene gösterir.
- Sürüm 3 (0.4.0), hedef SDK 36; Play dahili test kanalında.
- Birim testleri: `app/src/test/.../AramaVeDogrulamaTest.kt` (8 test).

## Hafta 3 özeti
- Çekirdek özellik 1 çalışıyor: e-posta/şifre ile kayıt ve giriş, ders notu paylaşma, aynı bölüm ve alt döneme listeleme, Paylaşımlarım ve silme (Supabase Auth + Postgres + RLS). Emülatörde (Medium Phone, Android 14) denendi; ekran görüntüleri ve sunucu kayıtları Hafta 3 raporunda (Ek C, Ek D).
- Mimari: Kotlin + Jetpack Compose → ViewModel → Repository → Supabase. Hafta 2'deki Firebase yerine Supabase seçildi (ücretsiz plan, kart gerekmiyor). Ayrıntı: `docs/mimari-diyagram.png`, `docs/veri-modeli.md`, `supabase/schema.sql`
- Tasarım: Figma ekran akışı (6 ekran): https://www.figma.com/design/Gb0CQYf8ovHvzMUQ5ed07M
- Kısıt: hocanın zorunlu tuttuğu Figma kullanımıdır; ekranlar Figma'da tasarlanıp uygulamaya aktarıldı.
- Yayın: paket adı `com.batirayrakici.notkoprusu`; hocanın izniyle arkadaşımın geliştirici hesabında dahili test kanalında yayında (2 (0.3.1) 08.12.2026, 3 (0.4.0) 09.12.2026; 4 (0.5.0) PDF kısıtıyla).

## Haftalık raporlar
- [Hafta 1](raporlar/Hafta-1-Rapor.pdf): problem, persona, fikir değişikliği
- [Hafta 2](raporlar/Hafta-2-Rapor.pdf): ekran akışı, rakipler, mimari, veri modeli
- [Hafta 3](raporlar/Hafta-3-Rapor.pdf): çekirdek özellik 1, imzalı AAB, kanıtlar
- [Hafta 4](raporlar/Hafta-4-Rapor.pdf): çekirdek özellik 2 (arama/filtre), AI hataları tablosu, offline davranış, Play kanıtı

## AI kullanımı
Tüm AI kullanımı `docs/ai-gunlugu.md` dosyasında kayıtlıdır.
