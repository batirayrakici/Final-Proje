# NotKöprüsü – Gizlilik Politikası

Son güncelleme: 23 Aralık 2026

NotKöprüsü, üniversite öğrencilerinin aldıkları dersin notlarını (PDF), dersi veren hocayı, dönemi ve kendi beyan ettikleri harf notunu aynı bölümün alt dönemindeki öğrencilerle paylaşmasını sağlayan bir mobil uygulamadır. Uygulama, Batıray Rakıcı tarafından bir üniversite dersi kapsamında geliştirilmiştir.

İletişim: **batirayr@gmail.com**

## 1. Toplanan veriler

| Veri | Neden | Zorunlu mu |
|---|---|---|
| E-posta adresi | Hesap oluşturma ve giriş | Evet |
| Şifre | Giriş. Şifre uygulamada saklanmaz; Supabase Auth tarafından tek yönlü şifrelenmiş (hash) olarak tutulur | Evet |
| Bölüm ve alt dönem (ör. "Bilgisayar Mühendisliği, 2. sınıf Bahar") | Notları yalnızca ilgili öğrencilere göstermek | Evet |
| Paylaşılan not bilgileri: ders adı, hoca adı, dönem, beyan edilen harf notu, başlık, sayfa sayısı | Notun künyesini göstermek | Not paylaşırken |
| Not dosyası (PDF, en çok 10 MB) | Notun kendisini paylaşmak | Not paylaşırken |
| Transkript doğrulaması: transkriptinizdeki ders adları ve harf notları, okul adı ve tek yönlü bir özet (aşağıya bakın) | Paylaşılan notların gerçekten o dersi almış öğrencilerden geldiğini denetlemek | Not paylaşmak için (açık rızayla) |
| Şikâyet: seçtiğiniz neden ve isteğe bağlı açıklama (sürüm 0.9.0'dan itibaren) | Yanlış ya da uygunsuz içeriği incelemek | Yalnızca şikâyet ederseniz |

Uygulama konum, rehber, fotoğraf galerisi, mikrofon, kamera veya cihaz kimliği **toplamaz**. Reklam ve analiz (analytics) araçları **kullanılmaz**.

## 2. Verilerin kullanımı ve kimlerin görebildiği

- Paylaşılan notlar ve PDF dosyaları **yalnızca aynı bölümde ve notun hedeflendiği alt dönemdeki** kullanıcılara gösterilir. Bu sınır sunucu tarafında satır düzeyi güvenlik (RLS) kurallarıyla uygulanır.
- **Sürüm 0.9.0'dan itibaren** notlar yayınlanmadan önce yetkili bir kişi tarafından kontrol edilir. Bu kişi notun künyesini ve PDF'ini görür; uygulamada paylaşanın adı ya da e-postası gösterilmez. Şikâyet edenin kimliği ne paylaşana ne de uygulamadaki onay ekranında gösterilir.
- Notlar paylaşan kişinin adı gösterilmeden (anonim) listelenir. E-posta adresiniz diğer kullanıcılara gösterilmez.
- Transkriptini doğrulayan öğrencinin notları, harf notunun transkriptten geldiğini gösteren "✓ transkript" rozeti taşır. Doğrulamayan öğrencilerin harf notu kendi beyanıdır ve "(beyan)" olarak gösterilir.
- Veriler satılmaz, reklam amacıyla kullanılmaz ve üçüncü kişilerle paylaşılmaz.

## 2a. Transkript doğrulaması

- Transkript PDF'i yalnızca **açık rızanızla** ve bir kez gönderilir. Dosya sunucuda bellekte okunur; **hiçbir yerde saklanmaz, depolamaya ya da günlüğe yazılmaz** ve okunduktan hemen sonra atılır.
- Dosyadan yalnızca **ders adları, ders kodları ve harf notları** ile **üniversite adı** kaydedilir. **Adınız, T.C. kimlik numaranız ve okul numaranız saklanmaz.**
- Aynı transkriptin başka bir hesapla kullanılmasını önlemek için okul numarasından **geri çözülemeyen tek yönlü bir özet (HMAC)** üretilir ve saklanır. Bu özetten numara geri elde edilemez.
- Doğrulama, belgenin içindeki ders ve notların tutarlılığına ve belgedeki üniversitenin kayıt e-postanızla eşleşmesine bakar. Düzenlenerek sahte yapılmış bir belgeyi kesin olarak yakalayamaz.
- Doğrulama kaydınızı ve okunan dersleri hesabınızı sildiğinizde birlikte silinir. Yeni bir transkript yüklediğinizde önceki dersler yenilenir.

## 3. Verilerin saklandığı yer

Veriler, hizmet sağlayıcı **Supabase** (veritabanı, kimlik doğrulama ve dosya depolama) üzerinde, AB bölgesindeki (Frankfurt, eu-central-1) sunucularda saklanır. Uygulama ile sunucu arasındaki tüm iletişim HTTPS ile şifrelenir. PDF dosyaları herkese açık olmayan bir depolama alanında tutulur.

## 4. Saklama süresi

Hesabınız ve paylaştığınız notlar, siz silene ya da silinmesini isteyene kadar saklanır.

## 5. Verilerinizi silme

- **Bir notu silmek:** Uygulamada "Paylaşımlarım" ekranında notun altındaki "Sil" düğmesine basın. Not ve bağlı PDF dosyası sunucudan silinir.
- **Hesabınızı ve tüm verilerinizi silmek (uygulama içinden):** Notlar ekranında "Hesabım" > "Hesabımı sil" yolunu izleyin, açılan kutuya SİL yazarak onaylayın. Hesabınız, profil bilgileriniz, paylaştığınız tüm notlar, PDF dosyaları ve transkriptten okunan dersler hemen ve kalıcı olarak silinir; geri alınamaz.
- **Uygulamaya erişemiyorsanız:** Kayıtlı e-posta adresinizden **batirayr@gmail.com** adresine "NotKöprüsü hesap silme" konulu bir e-posta gönderin. Aynı veriler en geç 30 gün içinde silinir ve size bilgi verilir.
- **Alt dönem ve şifre:** "Hesabım" ekranından alt dönemini ve şifreni değiştirebilirsin. Bölüm bilgisi değiştirilemez.

## 6. Çocuklar

Uygulama üniversite öğrencilerine yöneliktir; 18 yaşından küçük kişilere yönelik değildir.

## 7. Değişiklikler

Bu politika değişirse bu sayfa güncellenir ve üstteki tarih değiştirilir.
