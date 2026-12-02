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

## Durum (Hafta 3)
- Çekirdek özellik 1 çalışıyor: e-posta/şifre ile kayıt ve giriş, ders notu paylaşma, aynı bölüm ve alt döneme listeleme, Paylaşımlarım ve silme (Supabase Auth + Postgres + RLS). Emülatörde (Medium Phone, Android 14) denendi; ekran görüntüleri ve sunucu kayıtları Hafta 3 raporunda (Ek C, Ek D).
- Mimari: Kotlin + Jetpack Compose → ViewModel → Repository → Supabase. Hafta 2'deki Firebase yerine Supabase seçildi (ücretsiz plan, kart gerekmiyor). Ayrıntı: `docs/mimari-diyagram.png`, `docs/veri-modeli.md`, `supabase/schema.sql`
- Tasarım: Figma ekran akışı (6 ekran): https://www.figma.com/design/Gb0CQYf8ovHvzMUQ5ed07M
- Kısıt: hocanın zorunlu tuttuğu Figma kullanımıdır; ekranlar Figma'da tasarlanıp uygulamaya aktarıldı.
- Yayın: imzalı release AAB üretildi (paket adı `com.batirayrakici.notkoprusu`); Play Console iç test yüklemesi hocanın izniyle arkadaşımın geliştirici hesabında yapılıyor.

## Haftalık raporlar
- [Hafta 1](raporlar/Hafta-1-Rapor.pdf): problem, persona, fikir değişikliği
- [Hafta 2](raporlar/Hafta-2-Rapor.pdf): ekran akışı, rakipler, mimari, veri modeli
- [Hafta 3](raporlar/Hafta-3-Rapor.pdf): çekirdek özellik 1, imzalı AAB, kanıtlar

## AI kullanımı
Tüm AI kullanımı `docs/ai-gunlugu.md` dosyasında kayıtlıdır.
