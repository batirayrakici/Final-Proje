# NotKöprüsü – Kapalı teste geçiş rehberi (Play Console)

Bu rehber, Play Console'da istenen her formun cevabını içerir. Sırayla ilerle; metinleri olduğu gibi kopyalayıp yapıştırabilirsin.
Dosyalar: `docs/magaza/` (simge, kapak, ekran görüntüleri), gizlilik politikası: `docs/gizlilik-politikasi.md`.

**Gizlilik politikası URL'si:**
`https://github.com/batirayrakici/Final-Proje/blob/main/docs/gizlilik-politikasi.md`

**Hesap silme URL'si:**
`https://github.com/batirayrakici/Final-Proje/blob/main/docs/gizlilik-politikasi.md#5-verilerinizi-silme`

---

## 0. Hazırlık: inceleme hesabı (sen yaparsın)

Uygulama girişle açıldığı için Google'ın inceleme ekibine bir deneme hesabı vermen gerekir. Kendi şifreni verme.

1. Emülatörde ya da telefonunda NotKöprüsü'nü aç → **Hesap oluştur**.
2. E-posta: `play.inceleme@notkoprusu.app` (gerçek olması gerekmez, uygulama e-posta doğrulaması istemiyor)
3. Şifre: yeni, başka hiçbir yerde kullanmadığın bir şifre belirle (en az 6 karakter).
4. Bölüm: **Bilgisayar Mühendisliği**, alt dönem: **2. sınıf Bahar** (böylece inceleyici örnek notları ve PDF'i görür).
5. Bu e-posta ve şifreyi 4. adımdaki "Uygulama erişimi" formuna yazacaksın.

---

## 1. Mağaza girişi (Büyüme → Mağaza varlığı → Ana mağaza girişi)

**Uygulama adı** (≤ 30):
```
NotKöprüsü
```

**Kısa açıklama** (≤ 80):
```
Bölümünün bir üst dönemindeki öğrencilerden ders notu, hoca ve dönem bilgisi.
```

**Tam açıklama** (≤ 4000):
```
NotKöprüsü, aynı bölümde okuyan öğrencilerin ders notlarını bir alt döneme aktarmasını sağlar. Bir dersi bitiren öğrenci, notunun PDF dosyasını dersin hocası ve dönemiyle birlikte paylaşır; ders adı ve harf notu transkriptinden gelir. Dersi sonraki dönem alacak öğrenciler de "bu hocanın bu dersinde hangi not işe yaradı?" sorusunun cevabını bulur.

Neler yapabilirsin?
• Ders notunu PDF olarak paylaş (en çok 10 MB ve 30 sayfa); istersen kısa bir açıklama ekle
• Ders, hoca veya başlıkla ara; dönem ve harf notuna göre filtrele
• PDF'lerin içinde kelime ara: eşleşen yer, aranan kelime kalın yazılmış bir alıntıyla kartta görünür (taranmış sayfalarda aranabilir metin olmadığı için bulunmaz)
• PDF'i uygulamanın içinde aç, istersen cihazına kaydet
• Kayıtlı notu künyesiyle (ders, hoca, dönem, harf notu) PDF olarak cihazına aktar
• Açık ve koyu tema; tercihin hatırlanır
• Paylaştığın notları "Paylaşımlarım" ekranında gör ve sil

Gizlilik ve güvenlik
• Notlar yalnızca senin bölümündeki ve notun hedeflendiği alt dönemdeki öğrencilere görünür; bu kural sunucuda uygulanır.
• Notlar paylaşan kişinin adı olmadan listelenir.
• Kayıt yalnızca üniversite (.edu.tr) e-postasıyla yapılır ve e-postana gelen kodla doğrulanır.
• Not paylaşmak için transkriptini bir kez doğrularsın; ders ve harf notu transkriptinden okunur, dosyan saklanmaz. "beyan" yazan eski notlarda harf notu paylaşanın kendi beyanıdır.
• Hesabını ve tüm verilerini uygulama içinden silebilirsin.
• Reklam ve analiz aracı yoktur.

NotKöprüsü bir üniversite dersi kapsamında geliştirilmiştir. Görüş ve hata bildirimi için: batirayr@gmail.com
```

**Görseller:**
| Alan | Dosya |
|---|---|
| Uygulama simgesi (512 × 512) | `docs/magaza/simge_512.png` |
| Öne çıkan görsel (1024 × 500) | `docs/magaza/kapak_1024x500.png` |
| Telefon ekran görüntüleri (en az 2) | `docs/magaza/ekran_*.png` |

## 2. Mağaza ayarları (Büyüme → Mağaza varlığı → Mağaza ayarları)

- Uygulama mı oyun mu: **Uygulama**
- Kategori: **Eğitim**
- Etiketler: isteğe bağlı (ör. "Eğitim", "Verimlilik")
- E-posta adresi: `batirayr@gmail.com`
- Web sitesi / telefon: boş bırakılabilir

## 3. Uygulama içeriği (Politika → Uygulama içeriği)

**Gizlilik politikası:** yukarıdaki URL.

**Uygulama erişimi:** "Tüm işlevler veya bazı işlevler kısıtlı" → **Talimat ekle**
- Ad: `İnceleme hesabı`
- Kullanıcı adı / e-posta: `play.inceleme@notkoprusu.app`
- Şifre: 0. adımda belirlediğin şifre
- Diğer bilgiler:
```
Uygulama açılınca e-posta ve şifreyle "Giriş yap"a basın. Bu hesap Bilgisayar Mühendisliği, 2. sınıf Bahar öğrencisidir; Notlar ekranında örnek notlar ve "PDF'i aç" düğmesi görünür. "+ Paylaş" ile PDF yüklenebilir.
```

**Reklamlar:** Hayır, uygulamam reklam içermiyor.

**İçerik derecelendirmesi:** Anketi başlat → e-posta `batirayr@gmail.com` → Kategori: **Referans, Haberler veya Eğitim** (ya da "Diğer tüm uygulama türleri")
- Şiddet, cinsellik, küfür, uyuşturucu, kumar, korku: **Hayır**
- Kullanıcılar birbiriyle etkileşim kurabiliyor / içerik paylaşabiliyor mu: **Evet** (kullanıcılar PDF not paylaşıyor)
- Kullanıcının konumu paylaşılıyor mu: **Hayır**
- Dijital ürün satın alma: **Hayır**
- Web tarayıcısı / arama motoru mu: **Hayır**

**Hedef kitle ve içerik:** Yaş grubu yalnızca **18 ve üzeri**. Çocuklara hitap ediyor mu: **Hayır**.

**Haber uygulaması:** Hayır. **Sağlık / finans / devlet uygulaması:** Hayır.

**Reklam kimliği (Advertising ID):** Hayır, kullanmıyor.

**Veri güvenliği:**
- Uygulama kullanıcı verisi topluyor veya paylaşıyor mu: **Evet**
- Toplanan verilerin tamamı aktarım sırasında şifreleniyor mu: **Evet**
- Hesap oluşturma: **Kullanıcı adı ve şifre ile**
- Hesap silme URL'si: yukarıdaki URL
- Kullanıcılar verilerinin silinmesini isteyebilir mi: **Evet**

Toplanan veri türleri (hepsi için "Paylaşılıyor mu" = **Hayır**; Supabase hizmet sağlayıcısıdır, sayılmaz):

| Veri türü | Toplanıyor | Zorunlu / isteğe bağlı | Amaç |
|---|---|---|---|
| Kişisel bilgiler → E-posta adresi | Evet | Zorunlu | Uygulama işlevi, Hesap yönetimi |
| Kişisel bilgiler → Kullanıcı kimlikleri | Evet | Zorunlu | Uygulama işlevi, Hesap yönetimi |
| Kişisel bilgiler → Diğer bilgiler (bölüm, alt dönem) | Evet | Zorunlu | Uygulama işlevi |
| Dosyalar ve dokümanlar | Evet | İsteğe bağlı | Uygulama işlevi |
| Uygulama etkinliği → Kullanıcı tarafından oluşturulan diğer içerikler (not künyesi) | Evet | İsteğe bağlı | Uygulama işlevi |

Konum, kişiler, fotoğraf/video, ses, sağlık, finans, mesajlar, tarama geçmişi, cihaz kimlikleri, kilitlenme kayıtları: **Toplanmıyor.**

## 4. Kapalı test kanalı (Test et ve yayınla → Kapalı test)

1. **Kapalı test – Alpha** kanalında **Kanalı yönet** (yoksa "Kanal oluştur").
2. **Ülkeler/bölgeler** sekmesi: **Türkiye** ekle (istersen tümü).
3. **Test kullanıcıları** sekmesi: dahili testte kullandığın e-posta listesini işaretle → **Değişiklikleri kaydet**. Geri bildirim URL'si/e-postası: `batirayr@gmail.com`.
4. **Sürümler** sekmesi → **Yeni sürüm oluştur** → **Kitaplıktan ekle** → **5 (0.5.1)** → Ekle.
   Sürüm adı: `5 (0.5.1)`, sürüm notu:
```
<tr-TR>
Kapalı test sürümü: PDF not paylaşma, arama/filtre ve yeni logo.
</tr-TR>
```
5. **İleri** → **Kaydet**.
6. **Yayın özeti** sayfası → **Değişiklikleri incelemeye gönder**.

İnceleme birkaç saatten birkaç güne sürebilir. Onaylanınca Kapalı test → Test kullanıcıları sekmesinde "Test kullanıcılarının teste nasıl katılabileceği" altında yeni **katılım bağlantısı** çıkar; arkadaşlarına bu bağlantıyı gönder.

## 5. Bilmen gerekenler

- Bu geliştirici hesabı kişisel hesap. Uygulamayı herkese açık (üretim) yayınlamak için kapalı testte **en az 12 test kullanıcısının 14 gün kesintisiz** kayıtlı kalması gerekir. Sayaç, test kullanıcıları katılım bağlantısından "Test kullanıcısı ol"a bastığında başlar.
- İnceleme reddedilirse Play Console'daki **Gelen kutusu**'na neden yazılır; ekran görüntüsünü at, düzeltiriz.
- Dahili test kanalı açık kalabilir; iki kanal birbirini etkilemez.
