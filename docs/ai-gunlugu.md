# AI günlüğü

Haftalık raporlardaki AI günlüğü satırlarının tek yerde toplanmış hâli. Ayrıntı için `raporlar/` klasörüne bakın.

| Hafta | Aşama | AI'a verilen görev | AI çıktısı | Benim yaptığım | Neden? |
|---|---|---|---|---|---|
| 1 | Varsayımlar | Problem ve persona taslağı | AI, herkesin tam defterini paylaştığını, yazılan harf notunun denetlenmeden doğru sayılacağını ve bir dersin tek hocası olduğunu varsaydı | Paylaşımı isteğe bağlı yaptım ve sayfa sınırı koydum; harf notu "beyan" olarak işaretlenir; aynı ders birden fazla hoca ve dönem kartına ayrıldı | Varsayımlar gerçek kullanıma uymuyordu |
| 1 | Fikir | Uygulama fikrini genişlet | Genel not duvarı, beğeni, anonim sohbet, serbest dosya yükleme önerdi | Giriş ders listesinden olur; kartta ders, hoca, dönem ve harf notu zorunlu; beğeni ve sohbet yok; dosya yalnızca aynı bölümün bir alt dönemine açık | Problem dosya biriktirmek değil, doğru hocanın notuna kısa sürede ulaşmaktır |
| 2 | Rakip | Benzer uygulamaları bul | Studocu, Knowunity ve App Store uygulamaları | Yalnız Google Play'de doğrulanan 2 rakip alındı | Mağazada doğrulanamayan uygulamalar tabloya girmemeli |
| 2 | Wireframe | Hafta 1'in 3 ekranını 6 ekrana genişlet | 6 ekranlık düşük detaylı akış | Her ekran tek iş yapar; beğeni ve sohbet yok | Hafta 1 kararlarına bağlı kalmak |
| 2 | Mimari | Firebase, REST ve Room karşılaştırması | Firebase + Room önerisi | Tabloyu savundum; REST ve yalnız Room elendi | 6 haftaya sığacak çözüm |
| 2 | Rapor | Rapor taslağı | Taslak PDF | Kanıtlar, Figma ve commit bağlantıları eklendi | Raporun kanıtlı olması |
| 3 | Giriş | Supabase e-posta/şifre girişi ve kayıt kodu | Repository + ViewModel + giriş ekranı kodu | Android Studio'yu kurdum, projeyi açıp Gradle'ı eşitledim, uygulamayı emülatörde çalıştırıp giriş ekranını denedim | Kodun gerçekten derlenip çalıştığını görmek |
| 3 | Veri | Supabase'de not paylaş/listele/sil; Firebase yerine Supabase | Repository fonksiyonları, sorgular, `schema.sql` | Firebase ücretli çıktığı için Supabase'e geçtim, hesabımı bağladım, tablolar projeme kuruldu | Kart vermeden ücretsiz kalmak |
| 3 | Güvenlik | Satır düzeyi güvenlik (RLS) kuralları | `schema.sql` (RLS) ve sahiplik/okuma politikaları | RLS kurallarını AI'dan istedim, AI projeye kurdu; kuralları gözden geçirdim, güvenlik denetiminde 0 uyarı çıktı | Başkası notumu silemesin, notlar yalnızca aynı bölüm ve alt dönemde görünsün |
| 3 | İmza | Gradle'da `keystore.properties` ile imza | `signingConfig` bloğu | Keystore'u kendim oluşturdum (şifre bende, Git'e koymadım); Android Studio'daki Generate Signed App Bundle sihirbazıyla release AAB aldım (12,5 MB); keystore'u Drive'a yedekledim | Play'e yüklemek için imzalı AAB gerekiyor |
| 3 | Hata: eksik import | (AI'ın yazdığı ekran kodu) | `MainActivity.kt` ve `Ekranlar.kt`'de `rememberSaveable` import'u yok | Android Studio'da çıkan 34 hatayı AI'a gösterdim, import eklenince derleme geçti | Derlenmeyen kodla devam edilemez |
| 3 | Hata: tür uyuşmazlığı | (AI'ın yazdığı Preview kodu) | `Onizleme.kt`'de `PaddingValues(0)`: Int verilmiş, Dp beklenir (5 hata) | Build Output'taki hatayı AI'a gösterdim, `0.dp` ile düzeltildi | Preview'ın çizilmesi için derlemenin geçmesi gerekiyordu |
| 3 | Hata: yarım kayıt | (AI'ın yazdığı kayıt ve paylaşma kodu) | `kayitOl`, oturum yoksa profil satırını yazmadan duruyor; paylaş, profil yoksa `bolum_id`'yi boş yazıyor | Emülatörde kayıt olmayı denedim, olamayınca AI'a sordum; Supabase kayıtlarında sebebi bulduk; düzeltme commit `c124f5f`, yeniden denedim | Kayıt çalışmadan listeleme ve paylaşma doğru test edilemez |
| 4 | Özellik 2 | Teslime 1 gün kala ikinci özelliği ekle | Arama + dönem/harf notu filtresi (`NotArama`, `NotlarEkrani`) | Hızlı ve ek servissiz olduğu için PDF yükleme yerine arama/filtreyi seçtim; emülatörde kendi hesabımla giriş yaptım, "ilker" araması "İlker"i buldu | Hafta 3'te planlanan iki seçenekten süreye sığanı |
| 4 | Kod denetimi | AI'ın Hafta 3'te yazdığı veri katmanını hata/güvenlik/performans açısından incele | 4 sorun listesi (aşağıda) | Her sorunun önce gerçekten var olduğunu sunucuda veya emülatörde gösterdim, sonra düzelttirdim | Kılavuz: AI kodunu körü körüne kullanmamak |
| 4 | Hata: RLS ekleme kuralı | (AI'ın yazdığı `schema.sql`) | "not ekleme" kuralı yalnız `owner_id`'yi kontrol ediyordu | Sunucuda denendi: başka bölüme boş alanlarla not yazılabildi; bölüm kontrolü + CHECK kısıtları eklendi, tekrar denendi: reddedildi (commit `8a97c0e`) | Uygulamayı atlayan istek veriyi bozabiliyordu |
| 4 | Hata: doğrulama | (AI'ın yazdığı `Dogrulama.notHatasi`) | Dönem alanı hiç kontrol edilmiyordu | Dönem biçimi ve uzunluk sınırları eklendi; emülatörde "gecen yil" yazınca uyarı çıktı; 8 birim testi geçti | Boş/anlamsız dönemle not kaydedilebiliyordu |
| 4 | Hata: hata yönetimi | (AI'ın yazdığı `NotViewModel.yenile`) | Ağ hatasında liste boş kalıp "Henüz not yok" yazıyordu; her hata aynı mesaj | Kalıcı hata bandı + Tekrar dene, ayrı mesajlar; uçak modunda denendi (commit `29f43de`) | Kullanıcı ağ hatasını boş veri sanıyordu |
| 4 | Test bulgusu | Döndürme ve offline testi | AI kodunda 2 yeni hata: dönem "2026 bahar"/"2026 Bahar" iki çip; offline paylaşımda "profil eksik, yeniden kayıt ol" | İkisi düzeltildi ve aynı testle doğrulandı (commit `5877957`, `dbf1ff9`) | Hatalar yalnız gerçek denemede ortaya çıktı |
| 4 | AI'ın kendi işlem hatası | Arama demosu için deneme notu ekle | Sorgu, notları yalnız benim değil 3 hesabın hepsine yazdı | Fark edilince diğer 2 hesaptaki 8 not silindi; deneme notları yalnız benim hesabımda, başlıkları "(deneme)" | Başkasının hesabına veri yazılmamalı |
| 4 | Play | Sürüm kodunu artırıp yeni imzalı AAB | versionCode 3, versionName 0.4.0 | Keystore şifresini kendim girdim; AAB'yi Play dahili teste yükledim | Kılavuz: her hafta güncel sürüm iç testte |
| 5 | Play | Kapalı test formlarını (derecelendirme, hedef kitle, veri güvenliği) doldur | Form cevapları ve mağaza metinleri (`docs/kapali-test-rehberi.md`) | Formları kendim doldurdum; hedef kitleyi 18+ seçtim; AI'ın yazdığı mağaza metnini uygulamada olan özelliklere göre bıraktım | Kılavuz: olmayan özelliği vaat etmek Play politikasına aykırı |
| 5 | Mağaza | Mağaza ekran görüntüleri | 9:19 oranlı ekranlar | Play en çok 2:1 oranı kabul etti, ekranlar reddedildi; temiz görüntüleri 1080×1920'ye yerleştirip yükledim | Play ekran görüntüsü oran kuralı |
| 5 | Hoca özelliği 1 | PDF içinde tam metin arama | Postgres Türkçe tam metin arama (`icerik` sütunu, `not_ara`) | Önerisini kabul ettim: OCR yok, taranmış PDF'te kartta "PDF içinde aranabilir metin yok" yazar | 6 haftalık sürede OCR kapsam dışı; arama RLS ile sınırlı kalır |
| 5 | Hoca özelliği 2 | Sunucuda PDF doğrulama | `not-paylas` Edge Function (tip, boyut, sayfa sayısı, metin çıkarma) | Emülatörde uçtan uca denedim: not sunucuda 5 sayfa ve 5.844 karakter metinle kaydoldu | İstemci denetimi atlatılabilir; sunucu ikinci katman |
| 5 | Hoca özelliği 3 | Notu PDF'e aktar | `PdfAktarici` (künye + açıklama, A4) | Emülatörde aktarıp çıkan PDF'i açtım; künye alanları doğru | Hoca: ders, hoca, harf notu ve metin içermeli |
| 5 | Test | PDF içi aramayı emülatörde sına | `not_ara` fonksiyonu | "karmaşıklık" aramasında not bulundu ama kalın vurgu yoktu; ı'lı kelime hatasını bulup düzelttim | Sorgu katlanmış, alıntı özgün metinden üretiliyordu |
| 5 | Güvenlik | Eski notların metnini çıkaracak tek seferlik fonksiyon | Kimlik doğrulaması olmayan bir Edge Function | Dağıtım güvenlik denetiminde durdu; fonksiyonu dağıtmadım | Kimliksiz fonksiyon herkese açık olurdu |

## AI'ın yanlış / zayıf çıktıları
- Hafta 2, rakip araştırması: sonuçlarda App Store ve mağaza dışı sayfalar vardı; VayeApp ve Binotat'ın Google Play karşılığı doğrulanamadı, tabloya alınmadı.
- Hafta 3, eksik import (commit `3b0dc49`): `rememberSaveable` kullanıldı ama import yazılmadı, 34 derleme hatası.
- Hafta 3, tür uyuşmazlığı (commit `d9daee7`): `PaddingValues(0)` yerine `0.dp` gerekiyordu.
- Hafta 3, yarım kayıt (commit `c124f5f`): e-posta onayı açıkken kayıt profil satırını yazmadan duruyordu, paylaşılan not boş bölümle kaydedildi. Düzeltme sonrası emülatörde ve Supabase kayıtlarında doğrulandı.
- Hafta 4, RLS ekleme kuralı (commit `8a97c0e`): bölüm kontrolü yoktu; sunucuda başka bölüme boş alanlı not yazılabildiği gösterildi, düzeltme sonrası reddedildi.
- Hafta 4, doğrulama (commit `8a97c0e`): `notHatasi` dönemi kontrol etmiyordu.
- Hafta 4, hata yönetimi (commit `29f43de`): ağ hatası boş liste gibi görünüyordu; `catch (Exception)` coroutine iptalini de yutuyordu; profil her yenilemede yeniden çekiliyordu.
- Hafta 4, test bulguları (commit `5877957`, `dbf1ff9`): dönem büyük/küçük harfe duyarlı gruplanıyordu; offline paylaşımda yanıltıcı "profil eksik" mesajı.
- Hafta 4, AI'ın veritabanı işlemi: deneme notları 3 hesaba birden yazıldı, diğer 2 hesaptakiler hemen silindi.
- Hafta 5, `not_ara` vurgusu (commit `c653c9e`): sorgu `tr_katla` ile katlanıyor (ı→i) ama alıntı özgün metinden üretiliyordu; "karmaşıklık" bulunuyor, kalın gösterilmiyordu. Sunucuda "…sıralama, ⟦karmaşıklık⟧…" çıktısıyla doğrulandı.
- Hafta 5, kimliksiz fonksiyon: AI eski notları dizinlemek için doğrulamasız (`verify_jwt = false`) bir Edge Function önerdi. Güvenlik denetimi dağıtımı durdurdu; dağıtılmadı.
