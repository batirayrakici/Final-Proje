# Hafta 5 — Test kullanıcısı geri bildirimleri

Kaynak: Alpha kapalı test kullanıcısı "Mert" (WhatsApp, 16.12.2026 01:27–01:28). Ekran görüntüleri rapor Ek F'de.

| # | Geri bildirim (kullanıcının sözleriyle) | Karar | Durum |
|---|---|---|---|
| 1 | "Uygulamanın renkleri gözümü alıyor" | Karanlık ortamda parlak sarı zemin yorucu. Gece modu ile çözülüyor (#2) | Sürüm 0.7.0'da yansıtıldı |
| 2 | "Gece modu gelmeli" | Varsayılan olarak sistem temasını izler; Notlar ekranındaki "Koyu mod / Açık mod" düğmesiyle uygulama içinden de değiştirilir ve saklanır (`KoyuPalet`). Okunabilirlik: tüm metin/zemin çiftleri ≥ 4,5:1 (WCAG AA) | Sürüm 0.7.0'da yapıldı; emülatörde doğrulandı (16.12.2026 10:43), gerçek telefonda doğrulama bekliyor |
| 3 | "Notları dönem dönem görmek işime yarıyor" | Olumlu. Dönem filtresi korunur, değişiklik yok | Kaydedildi |

Not: Üç geri bildirimin üçü de aynı kullanıcıdan geldi. Farklı kullanıcılardan ek geri bildirim toplanırsa buraya eklenecek.

Ayrıca aynı kullanıcının telefonundan gelen ekran görüntüsünde durum çubuğu simgelerinin okunmadığı görüldü (hata 4, `test-plani.md`).
