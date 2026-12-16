# NotKöprüsü – Hafta 5: ASO, tanıtım planı, gelir modeli

Taslaktır; öğrenci son kararı verir. Mağaza metinleri yalnızca uygulamada gerçekten olan özellikleri anlatır.

## 1. ASO: 10 anahtar kelime

| # | Anahtar kelime | Neden | Nerede kullanılacak |
|---|---|---|---|
| 1 | ders notu | Kullanıcının aradığı ana ifade; uygulamanın tek işi | Başlık, kısa açıklama, tam açıklama |
| 2 | üniversite ders notları | Daha uzun, rekabeti az; "üniversite" ayırıcı | Tam açıklama ilk paragraf |
| 3 | not paylaşma | Eylemi anlatır (paylaş) | Kısa açıklama, tam açıklama |
| 4 | vize özeti | Vize haftası aramalarında yoğun | Tam açıklama (özellik maddeleri) |
| 5 | final notları | Final haftası aramaları | Tam açıklama |
| 6 | ders özeti | "Not"a alternatif söyleniş | Tam açıklama |
| 7 | PDF not | PDF yükleme/arama/aktarma özelliğini yakalar | Tam açıklama (özellik maddeleri) |
| 8 | öğrenci notları | Kullanıcı kitlesini adlandırır | Tam açıklama |
| 9 | hoca ve ders | Uygulamanın farkı: not hocayla birlikte etiketli | Kısa açıklama, tam açıklama |
| 10 | not arama | PDF içinde tam metin arama özelliğini yakalar | Tam açıklama (özellik maddeleri) |

Başlık önerisi (≤ 30 karakter): `NotKöprüsü: Ders Notu Paylaş` (28 karakter). Şu an başlık yalnızca "NotKöprüsü"; değiştirmek isteğe bağlı.

Kısa açıklama önerisi (≤ 80): `Bir üst dönemdeki öğrencilerden hocaya göre ders notu bul, PDF içinde ara.` (74 karakter; "ders notu", "hoca", "PDF", "ara" geçiyor)

Tam açıklamaya eklenen maddeler (docs/kapali-test-rehberi.md; özellikler uygulamada gerçekten var, 16.12.2026'da Play'e girilecek):
- PDF'lerin içinde kelime ara; eşleşen yer kartta gösterilir
- Kayıtlı notu künyesiyle (ders, hoca, dönem, harf notu) PDF olarak cihazına kaydet

Kaçınılacaklar: "hoca yorumu / hoca puanı" (uygulamada yok), "çıkmış sorular" (yok), "ücretsiz not satın al" (yok).

## 2. Gelir modeli: ücretsiz, reklamsız

Seçim: ücretsiz ve reklamsız.
Gerekçe:
1. Değerin kaynağı kullanıcıların paylaştığı not; çok kullanıcı = çok not. Ücret duvarı ilk 100 kullanıcıyı büyütmeyi zorlaştırır.
2. Gizlilik politikası ve Play "Veri güvenliği" formu "reklam yok, üçüncü tarafla paylaşım yok" diyor; reklam bunu bozar.
3. Maliyet düşük: Supabase ücretsiz katmanı bu ölçekte yetiyor.
Ölçeklenince olası yol: bölüm/üniversite bazlı kurumsal destek ya da bağış. Şimdilik uygulanmıyor.

## 3. 4 haftalık tanıtım planı (yayın haftasından başlayarak)

Hedef kitle Hafta 1 personaları: **Ece** (1. sınıf, vize öncesi özet arıyor), **Mert** (3. sınıf, notunu isimsiz paylaşmak istiyor), **Deniz** (bölüm temsilcisi, hangi dersin notu eksik görmek istiyor).

| Hafta | Persona | Kanal | İçerik | Ölçüm |
|---|---|---|---|---|
| 1 | Deniz | Bölüm WhatsApp grupları, bölüm temsilcisi aracılığıyla | "Bir dersi bitirdin mi? 1 dakikada PDF'ini alt sınıfa bırak" duyurusu + Play bağlantısı | Kayıt sayısı (Supabase profiller), kurulum (Play Console) |
| 2 | Ece | Bölüm Instagram/Discord grupları, vize haftası | "Vize haftası: hoca adına göre ara, PDF içinde kelime bul" ekran görüntülü kısa gönderi | Paylaşılan not sayısı, arama yapan kullanıcı sayısı (geri bildirimle) |
| 3 | Mert | Kulüpler, 3-4. sınıf grupları | "Notun isimsiz gider; sadece hedef alt dönem görür" gizlilik odaklı mesaj | Yeni not paylaşan farklı kullanıcı sayısı |
| 4 | Hepsi | Bölüm panosu/afiş (QR kod), WhatsApp hatırlatma | QR kodlu A4 afiş, final haftası hatırlatması | Toplam kurulum, 3 testçi/kullanıcı geri bildirimi |

Ölçüm kriterleri (4 hafta sonunda hedef): en az 30 kayıtlı kullanıcı, en az 20 paylaşılan not, en az 5 farklı kişinin not paylaşması, en az 5 yazılı geri bildirim. Hedefler tahmindir; gerçekleşeni rapora yazarım.
