-- Hafta 5 / hoca isteği 2: sunucuda PDF doğrulama
-- Not satırını artık yalnızca "not-paylas" Edge Function'ı (service role) yazar.
-- Fonksiyon PDF'i açar; imza, boyut ve sayfa sayısını sunucuda doğrular.
-- Uygulama tabloya doğrudan yazamadığı için istemci denetimi atlatılamaz.
-- NOT: Sürüm 6 (fonksiyonu kullanan sürüm) Play'e çıktıktan sonra uygulanır;
-- eski sürüm (5) doğrudan insert yaptığı için ondan önce uygulanırsa paylaşım kırılır.

drop policy if exists "not ekleme" on public.notlar;
revoke insert on public.notlar from anon, authenticated;
