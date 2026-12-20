# v8 (0.8.0, versionCode 8) Play yükleme listesi

## Yüklemeden önce
- [ ] Android Studio: Run ile uygulama açılıyor, birim testler yeşil (`Hafta6Test` dahil).
- [ ] Hesabım > alt dönem değiştirme, yanlış şifreyle şifre değiştirme denendi.
- [ ] Hesabımı sil, bir deneme hesabında denendi (sunucu fonksiyonu `hesap-sil`, Play zorunluluğu).
- [ ] Release AAB: Build > Generate Signed App Bundle. `TestHesabi` yalnızca debug'da çalışır; release'te `BuildConfig.DEBUG` false.
- [ ] Sürüm kodu 8, adı 0.8.0 (önceki yükleme 7).

## Sürüm notu (tr-TR, 500 karakter sınırı)
```
<tr-TR>
Yenilikler: Hesabım ekranı (alt dönem, şifre değiştirme, hesabı silme), kayıtta e-postana gelen kodla doğrulama, yalnızca .edu.tr e-postasıyla kayıt, transkript doğrulaması (derslerin ve harf notların transkriptinden okunur, dosyan saklanmaz), yeni renkler.
</tr-TR>
```

## Play Console formları
- **Veri güvenliği:** Transkript PDF'i yalnızca bellekte okunup atılır (geçici işleme); ders ve harf notu kaydı kalır.
  Mevcut kategoriler (Kişisel bilgiler > Diğer bilgiler, Uygulama etkinliği > Kullanıcı tarafından oluşturulan içerik) bunu kapsar; açıklamalarına "transkriptten okunan ders ve harf notu" eklenebilir.
  Hesap silme: uygulama içinden mümkün ("Hesabım > Hesabımı sil") ve e-postayla.
- **Uygulama erişimi (inceleme hesabı):** Kayıt artık e-posta kodu istiyor. Hesap, kodun gelebileceği gerçek bir adresle önceden açılmış ve doğrulanmış olmalı.
  `izinli_epostalar` listesine eklenen hesaplar transkript doğrulamasından muaftır.
- **Gizlilik politikası:** güncellendi (20 Aralık 2026), URL aynı.

## Yayından sonra (sırayla)
1. Testçiler v8'e geçsin ve transkriptlerini doğrulasın.
2. `update public.sunucu_ayarlari set deger='true' where anahtar='transkript_zorunlu';`
3. `izinli_epostalar` içindeki test adreslerini temizle.
