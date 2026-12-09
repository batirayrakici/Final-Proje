-- Hafta 4 – AI hatası 1 düzeltmesi (Supabase'e uygulandı: 2026-12-09)
-- Sorun: "not ekleme" kuralı yalnızca owner_id'yi kontrol ediyordu; API'ye doğrudan istekle
-- başka bir bölüme ve boş ders/hoca/dönem ile not yazılabiliyordu (sunucuda denendi, kabul edildi).
drop policy "not ekleme" on public.notlar;
create policy "not ekleme" on public.notlar for insert to authenticated
with check (
  owner_id = (select auth.uid())
  and exists (select 1 from public.profiller p
              where p.id = (select auth.uid()) and p.bolum_id = notlar.bolum_id)
);

-- Sunucu tarafı doğrulama (uygulamadaki Dogrulama ile aynı kurallar)
alter table public.notlar
  add constraint notlar_ders_adi_check check (char_length(btrim(ders_adi)) between 1 and 60),
  add constraint notlar_hoca_adi_check check (char_length(btrim(hoca_adi)) between 1 and 60),
  add constraint notlar_donem_check check (donem ~* '^(19|20)[0-9]{2}\s+(güz|bahar|yaz)$');
