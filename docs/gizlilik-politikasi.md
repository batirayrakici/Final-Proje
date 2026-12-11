# NotKöprüsü – Gizlilik Politikası

Son güncelleme: 12 Aralık 2026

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

Uygulama konum, rehber, fotoğraf galerisi, mikrofon, kamera veya cihaz kimliği **toplamaz**. Reklam ve analiz (analytics) araçları **kullanılmaz**.

## 2. Verilerin kullanımı ve kimlerin görebildiği

- Paylaşılan notlar ve PDF dosyaları **yalnızca aynı bölümde ve notun hedeflendiği alt dönemdeki** kullanıcılara gösterilir. Bu sınır sunucu tarafında satır düzeyi güvenlik (RLS) kurallarıyla uygulanır.
- Notlar paylaşan kişinin adı gösterilmeden (anonim) listelenir. E-posta adresiniz diğer kullanıcılara gösterilmez.
- Harf notu, paylaşan öğrencinin kendi beyanıdır; uygulama bunu doğrulamaz.
- Veriler satılmaz, reklam amacıyla kullanılmaz ve üçüncü kişilerle paylaşılmaz.

## 3. Verilerin saklandığı yer

Veriler, hizmet sağlayıcı **Supabase** (veritabanı, kimlik doğrulama ve dosya depolama) üzerinde, AB bölgesindeki (Frankfurt, eu-central-1) sunucularda saklanır. Uygulama ile sunucu arasındaki tüm iletişim HTTPS ile şifrelenir. PDF dosyaları herkese açık olmayan bir depolama alanında tutulur.

## 4. Saklama süresi

Hesabınız ve paylaştığınız notlar, siz silene ya da silinmesini isteyene kadar saklanır.

## 5. Verilerinizi silme

- **Bir notu silmek:** Uygulamada "Paylaşımlarım" ekranında notun altındaki "Sil" düğmesine basın. Not ve bağlı PDF dosyası sunucudan silinir.
- **Hesabınızı ve tüm verilerinizi silmek:** Kayıtlı e-posta adresinizden **batirayr@gmail.com** adresine "NotKöprüsü hesap silme" konulu bir e-posta gönderin. Hesabınız, profil bilgileriniz, paylaştığınız tüm notlar ve PDF dosyaları en geç 30 gün içinde kalıcı olarak silinir ve size bilgi verilir.

## 6. Çocuklar

Uygulama üniversite öğrencilerine yöneliktir; 18 yaşından küçük kişilere yönelik değildir.

## 7. Değişiklikler

Bu politika değişirse bu sayfa güncellenir ve üstteki tarih değiştirilir.
