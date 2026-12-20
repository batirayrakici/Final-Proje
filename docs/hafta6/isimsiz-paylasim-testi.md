# İsimsiz paylaşım testi (20.12.2026)

Soru: Notu paylaşanın kimliği, aynı bölümdeki ve hedef alt dönemdeki başka bir öğrenciye gerçekten gizli mi?

## Yöntem
Canlı Supabase veritabanında, `authenticated` rolüyle ve notun sahibi OLMAYAN gerçek bir profilin kimliğiyle (JWT `sub`) bir okuyucu simüle edildi; `notlar` tablosuna uygulamanın REST isteğiyle aynı şekilde `select` atıldı. İşlem geri alındı (veri değişmedi).

## Bulgular
| Soru | Sonuç |
|---|---|
| Not tablosunda paylaşanın adı, e-postası ya da telefonu tutuluyor mu? | Hayır. Tabloda yalnızca `owner_id` (rastgele UUID) var. |
| Başka öğrenci `profiller` tablosundan başkasının profilini okuyabiliyor mu? | Hayır. `profil okuma` politikası yalnızca kendi satırına izin veriyor; tabloda zaten ad/e-posta yok (`id`, `bolum_id`, `alt_donem`). |
| `auth.users` (e-posta) istemciden okunabiliyor mu? | Hayır (Supabase varsayılanı, istemci rollerine açık değil). |
| Okuyucu `owner_id` değerini görebiliyor mu? | **Evet.** `owner_id` sütununda `authenticated` için SELECT yetkisi var ve satır okuma politikası notu görmeye izin verdiği için değer dönüyor (test sonucu: `sahip_kimligi_gorunuyor = true`). |

## Sonuç
- Ad, e-posta ve profil bilgisi hiçbir yoldan açığa çıkmıyor: "paylaşanın adı olmadan listelenir" iddiası doğru.
- Ancak `owner_id` anonim bir takma kimlik olarak okunabiliyor: aynı kişinin birden fazla notu **birbirine bağlanabiliyor** ("bu iki notu aynı kişi yüklemiş"). Kişiyi tanımak için başka bir bilgi gerekir, ama "tamamen isimsiz" demek fazla güçlü olur.
- Uygulama arayüzü `owner_id`'yi göstermiyor; bilgi yalnızca doğrudan API isteğiyle görülebilir.

## Olası düzeltme (karar bekliyor)
`owner_id` sütununu istemciden gizlemek için uygulamanın "Paylaşımlarım" ve "silme yetkisi" mantığı `owner_id` yerine sunucuda hesaplanan bir `benim` alanına (ör. güvenlik-invoker görünüm: `owner_id = auth.uid() as benim`) taşınmalı. Bu uygulama değişikliği gerektirir (yeni sürüm) ve eski sürümleri kırar. Alternatif: iddiayı "adın ve e-postan paylaşılmaz; takma kimlik aynı kişinin notlarını bağlayabilir" diye doğru yazmak (gizlilik politikası ve mağaza metni).

## Öğrenci e-postası kısıtı (20.12.2026)
`20261220_hafta6_ogrenci_eposta_kisiti.sql` canlıya uygulandı. Sınama (işlem geri alındı): `deneme@gmail.com` reddedildi, `ad.soyad@ogr.ornek.edu.tr` kabul edildi, `x@edu.tr.evil.com` reddedildi, boş e-posta reddedildi. Mevcut 11 hesap etkilenmedi (kural yalnızca yeni kayıt ve e-posta değişikliğinde çalışır).
