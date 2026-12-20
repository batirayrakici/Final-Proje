# E-posta doğrulaması (kayıtta kodla)

Kayıt olan kişi e-postasına gelen **6 haneli kodu** uygulamada yazar. Kod doğru olunca hesap doğrulanır ve oturum açılır.
Kod, bağlantıdan seçildi: üniversite e-posta güvenlik tarayıcıları tek kullanımlık bağlantıları önceden açıp bitirebiliyor;
kodda bu sorun olmaz, Site URL ya da yönlendirme ayarı da gerekmez.

## Uygulama tarafı (yapıldı)
- Kayıt sonrası oturum yoksa kod ekranı açılır (`kodBekleyenEposta`).
- Kayıtlı ama doğrulamamış biri giriş yapmaya çalışırsa yine kod ekranı açılır; "Kodu tekrar gönder" yeni kod ister.
- Kod: yalnızca rakam, 6-10 hane. Yanlış ya da süresi dolmuş kod Türkçe mesajla bildirilir.

## Kurulum durumu (20 Aralık 2026, 21:50)
- Özel SMTP açık: smtp.gmail.com:465, gönderen "NotKöprüsü". Parola panelde şifreli saklanır, depoda yoktur.
- "Confirm signup" şablonu kodlu şablonla değiştirildi (kayıt sonrası panelde yeniden yüklenip doğrulandı).
- "Confirm email" açık. Mevcut 11 hesabın hepsi zaten doğrulanmıştı, etkilenmedi.
- Henüz denenmedi: gerçek bir e-posta kutusuyla uçtan uca kayıt > kod > giriş.
- Henüz yok: Google Play inceleme hesabı ve hoca hesabı (`izinli_epostalar` boş).
- Geri alma: Authentication > Sign In / Providers > Confirm email kapatılır.

## Supabase paneli (yalnızca hesap sahibi yapar)

Sıra önemli. Eski sürüm (v7) kod ekranını bilmez; yeni kayıt olmaya çalışırsa takılır.
**Ayarı, v8 testçilere ulaştıktan sonra aç.**

1. **Önce** Google Play inceleme hesabını ve hoca hesabını normal kayıtla oluştur (ayar kapalıyken hemen giriş açılır).
   Bu e-postalar `.edu.tr` değilse `izinli_epostalar` listesinde olmalı. Ayar açıldıktan sonra bu adreslere kod gitmez.
2. **Project Settings > Authentication > SMTP Settings > Enable custom SMTP.**
   Supabase'in dahili e-posta servisi yalnızca proje ekibinin adreslerine gönderir; öğrencilere ulaşmaz. Özel SMTP şart.
   - Örnek (Gmail): host `smtp.gmail.com`, port `465`, kullanıcı adı Gmail adresin, parola: Google hesabında 2 adımlı doğrulama
     açıkken oluşturulan **uygulama parolası** (normal şifren değil). Parolayı yalnızca panele sen yaz.
   - Gönderen adı: NotKöprüsü. Günlük sınır Gmail'de yaklaşık 500 e-postadır.
3. **Authentication > Email Templates > Confirm signup:** konu ve içeriği aşağıdakiyle değiştir (içinde `{{ .Token }}` olmalı).
4. **Authentication > Providers > Email > Confirm email:** aç. Kod uzunluğu 6, süre 3600 sn varsayılanları uygundur.
5. Kaydet. Sonra emülatörde yeni bir `.edu.tr` hesabıyla dene: kayıt > e-postaya gelen kod > Doğrula.

### Şablon

Konu: `NotKöprüsü doğrulama kodun: {{ .Token }}`

```html
<h2>NotKöprüsü'ne hoş geldin</h2>
<p>E-postanı doğrulamak için uygulamaya şu kodu yaz:</p>
<p style="font-size:28px;font-weight:bold;letter-spacing:4px">{{ .Token }}</p>
<p>Kod 1 saat geçerli. Bu kaydı sen yapmadıysan bu e-postayı yok sayabilirsin.</p>
```

## Bilinen sınırlar
- Üniversite e-postası gelmezse gereksiz klasörüne düşmüş olabilir; kullanıcıya ekranda bu söylenir.
- Aynı adresle tekrar "Kayıt ol" da doğrulanmamış hesaba yeni kod gönderir.
- Resmi test için emülatörde gerçek bir e-posta kutusuna ihtiyaç var.
