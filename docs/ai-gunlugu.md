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

## AI'ın yanlış / zayıf çıktıları
- Hafta 2, rakip araştırması: sonuçlarda App Store ve mağaza dışı sayfalar vardı; VayeApp ve Binotat'ın Google Play karşılığı doğrulanamadı, tabloya alınmadı.
- Hafta 3, eksik import (commit `3b0dc49`): `rememberSaveable` kullanıldı ama import yazılmadı, 34 derleme hatası.
- Hafta 3, tür uyuşmazlığı (commit `d9daee7`): `PaddingValues(0)` yerine `0.dp` gerekiyordu.
- Hafta 3, yarım kayıt (commit `c124f5f`): e-posta onayı açıkken kayıt profil satırını yazmadan duruyordu, paylaşılan not boş bölümle kaydedildi. Düzeltme sonrası emülatörde ve Supabase kayıtlarında doğrulandı.
