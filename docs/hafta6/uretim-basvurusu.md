# Üretim erişimi başvurusu: cevap taslağı

**Durum:** Başvuru 26.12.2026 17:10'da yapıldı (hesap sahibi gönderdi), Google inceliyor. Kanıt: [ekran görüntüsü](uretim-basvurusu-alindi-26-12-2026.jpg). Aşağıdaki metin 23.12 taslağıdır; form cevapları 300 karakterle sınırlı olduğu için bu taslaktan kısaltılarak hazırlandı.

Hazırlandı: 23.12.2026. Koşul: 12 testçi kesintisiz 14 gün (23.12'de 11. gün, 26.12 civarında doluyor).
Sorular Google'ın [yardım sayfasından](https://support.google.com/googleplay/android-developer/answer/14151465) alındı; formdaki sözcükler farklı olabilir.
**Göndermeden önce sayıları güncelle.** Yeni testçi yorumu gelirse 2. ve 4. cevaba ekle; gelmeyen yorumu yazma.

## 1. Kapalı test
**Testçi bulmak ne kadar kolaydı?** Seçenekli soru; kendi deneyimine göre seç.

**Testçiler uygulamayı nasıl kullandı?**
> 12 testçi arkadaşlarımdan oluşuyor. Play istatistiğine göre (son 28 gün, 20.12.2026) uygulama 16 cihaza yüklendi, 13 cihazda açıldı. Toplam 12 hesap açıldı, bunlardan 2'si not paylaştı. Gerçek bir telefonda arama, filtre ve PDF açma denendi.

**Kullanım gerçek kullanıcılardan beklediğine benziyor mu?**
> Büyük ölçüde. Gerçek kullanımda da çoğu öğrencinin not arayıp okumasını, daha azının paylaşmasını bekliyoruz. Fark: testte az sayıda not vardı; gerçek kullanımda, özellikle sınavdan önce, arama ve indirmenin daha çok olmasını bekliyoruz.

**Geri bildirim ve nasıl toplandı?**
> WhatsApp üzerinden yazılı yorum ve ekran görüntüsü. Bir testçi açık renklerin gözünü yorduğunu söyledi ve gece modu istedi; dönem filtresini yararlı buldu. Gönderdiği görüntüde durum çubuğu simgelerinin okunmadığını gördük.

## 2. Uygulama
**Hedef kitle:** 18 yaş üstü üniversite öğrencileri; önce aynı bölümde okuyan 1. ve 2. sınıflar.

**Kullanıcıya değeri:**
> Ders notları mesaj gruplarında kayboluyor ve hangi hocaya ait olduğu bilinmiyor. NotKöprüsü notu ders, hoca, dönem ve harf notuyla birlikte gösterir; harf notu transkriptten doğrulanır ve PDF'lerin içinde arama yapılabilir.

**İlk yıl tahmini yükleme:** En düşük aralık.

## 3. Üretime hazırlık
**Testten öğrendiklerinle ne değiştirdin?**
> Koyu mod ve uygulama içi mod düğmesi eklendi, durum çubuğu okunurluğu düzeltildi (0.7.0). Kayıt okul e-postası ve doğrulama koduyla sınırlandı, transkript doğrulaması ve uygulama içinden hesap silme eklendi (0.8.0). Notlar yayınlanmadan önce onaylanıyor; şikâyet düğmesi ve kullanım koşulları eklendi (0.9.0).

**Hazır olduğuna nasıl karar verdin?**
> 14 senaryoluk test planının uygulanabilir 13 senaryosu geçti (biri gerçek telefonda). 49 birim testi, 9 transkript testi ve 34 veritabanı kuralı senaryosu geçiyor. Erişim kuralları farklı bölüm ve dönemdeki hesaplarla sunucuda denendi. Sürüm 0.9.0 Google incelemesinden geçti.

## Başvurudan önce kontrol
- [ ] Panelde "12 test kullanıcısı kesintisiz 14 gün" işaretli
- [ ] İnceleme hesabıyla (Oturum açma bilgileri) giriş yapılabiliyor
- [ ] `izinli_epostalar` içindeki inceleme hesabı satırı duruyor
