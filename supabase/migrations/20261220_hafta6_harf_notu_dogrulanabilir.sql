-- Transkriptle doğrulanan notlar harf_notu_beyan=false yazılır. Eski kısıt yalnızca true'ya izin veriyordu.
-- Tabloya istemci yazamaz (insert yetkisi kapalı); false değerini yalnızca not-paylas fonksiyonu, doğrulanmış kullanıcı için yazar.
alter table public.notlar drop constraint if exists notlar_harf_notu_beyan_check;
