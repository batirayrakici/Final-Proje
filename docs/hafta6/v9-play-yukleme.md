# v9 (0.9.0, versionCode 9) Play yükleme listesi

## Yapılanlar (23.12.2026)
- [x] Sunucu kuralları canlıda (onay, şikâyet, aynı PDF engeli, öğrenci numarası eşleşmesi). Geri alma: `v9-geri-alma.sql`
- [x] 49 birim testi, 9 transkript testi ve 34 kural senaryosu geçti
- [x] Emülatörde denendi: uygulama açılışı, "Onaya gönder", "Onay bekliyor" durumu, PDF açma, kullanım koşulları bağlantısı
- [x] İmzalı AAB: `teslim/NotKoprusu-0.9.0-v9.aab`

## Göndermeden önce
- [ ] Onay ekranı onaylayan hesapla denendi (onayla ve reddet)
- [ ] "2. sınıf Güz" için en az 1-2 gerçek, onaylı not var (inceleyici boş ekran görmesin)
- [ ] "Oturum açma bilgileri" talimatı aşağıdaki metinle güncellendi

## Sürüm notu
```
<tr-TR>
Yenilikler: Paylaşılan notlar artık yayınlanmadan önce kontrol ediliyor. Notunun durumunu (onay bekliyor, yayında, reddedildi) Paylaşımlarım'da görebilirsin. Yanlış ya da uygunsuz notları "Şikâyet et" ile bildirebilirsin. Aynı PDF ikinci kez paylaşılamaz. Kullanım koşulları eklendi.
</tr-TR>
```

## İnceleyici talimatı (İngilizce, en çok 500 karakter)
```
Tap "Giriş yap" and sign in with this account; no sign-up needed (new sign-ups need an emailed code). The account is a 2nd-year Fall Computer Engineering student. "Notlar" lists approved notes; "PDF'i aç" opens one; "Şikâyet et" reports content or its author. "+ Paylaş" uploads a PDF, which stays pending ("Onay bekliyor" under "Paylaşımlarım") until a moderator approves it. "Hesabım" has settings, terms, privacy policy and account deletion.
```
