# Hafta 3 kontrol listesi (kılavuz: "APK/AAB ve Play Console" bölümü)

Her kutuyu işaretlerken ilgili ekran görüntüsünü al; rapora gerekecek.

## A. Supabase kurulumu (kodu çalıştırmadan önce) — ücretsiz plan yeterli
- [ ] supabase.com → New project (kart gerekmez); bölge olarak Frankfurt seç
- [ ] SQL Editor → `supabase/schema.sql` içeriğini yapıştır → Run (tablolar ve RLS kuralları oluşur)
- [ ] Authentication → Providers → Email açık; **"Confirm email" kapalı** olmalı (yoksa kayıttan sonra oturum açılmaz)
- [ ] Project Settings → API: `Project URL` ve `anon public` anahtarını kopyala
- [ ] Proje kökündeki `local.properties` dosyasına (Git'e girmez) iki satır ekle:
      SUPABASE_URL=https://xxxx.supabase.co
      SUPABASE_ANON_KEY=eyJ...
- [ ] `service_role` anahtarını ASLA uygulamaya veya Git'e koyma (yalnızca `anon`)

## B. Çalıştır ve kanıt topla
- [ ] Android Studio'da aç, emülatörde veya telefonda çalıştır
- [ ] Kayıt ol → not paylaş → listede gör → sil akışını 1 dk ekran kaydına al (Çekirdek özellik 1 kanıtı)
- [ ] Ağı kapatıp (uçak modu) paylaşmayı dene; uygulamanın çökmeden mesaj gösterdiğini doğrula
- [ ] Ekranı döndür; yazdığın alanların kaybolmadığını doğrula

## C. Kişisel kısıt
- [ ] Kısıt hocadan alındı: ____________
- [ ] En küçük çalışan prototip yazıldı ve kanıtı (ekran görüntüsü/kayıt) alındı

## D. Keystore ve imzalı AAB (Android Studio)
- [ ] `applicationId`, `versionCode`, `versionName` kontrol edildi (`app/build.gradle.kts`)
- [ ] Build → Generate Signed App Bundle / APK → Android App Bundle → Create new keystore
- [ ] `.jks` dosyası ve şifreler Git DIŞINDA en az 2 yere yedeklendi (ör. USB + şifre yöneticisi)
- [ ] Proje köküne `keystore.properties` konuldu (Git'e girmez, `.gitignore`'da):
      storeFile=..., storePassword=..., keyAlias=..., keyPassword=...
- [ ] Release AAB üretildi; release APK de üretilip gerçek telefona kuruldu, çökmeden açıldı
- [ ] Release'de çökme olursa: R8 için `proguard-rules.pro`'yu kontrol et (Supabase model sınıfları korunuyor)

## E. Play Console
- [ ] Hesabı kimin açtığı hocayla netleştirildi: ____________
- [ ] Create app → ad, dil, uygulama, ücretsiz
- [ ] Testing → Internal testing → Create new release → Play App Signing'i kabul et → AAB'yi yükle
- [ ] Testers: e-posta listesi oluştur, kendini ekle, "Copy link" ile telefondan katıl, Play Store'dan kur
- [ ] İç test kanalı ekran görüntüsü alındı
- [ ] Hata çıktıysa not al: hata / çözüm (rapora "imzalama notu" olarak girecek)

## F. Git ve AI günlüğü
- [ ] Bu hafta en az 3 commit (bağlantıları rapora koy)
- [ ] AI günlüğüne en az 6 satır; en az 1 satırda AI'ın yanlış/eksik çıktısı ve senin düzeltmen
- [ ] Anlamadığın kod satırı kalmadı (savunmada sorulabilir)
