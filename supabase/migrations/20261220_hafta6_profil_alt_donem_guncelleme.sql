-- Hafta 6 (Hesabım): kullanıcı yalnızca KENDİ profilinin alt_donem sütununu güncelleyebilir.
-- Bölüm (bolum_id) ve id değişmez. Geçersiz alt dönem yazılamaz.
revoke update on public.profiller from anon, authenticated;
grant update (alt_donem) on public.profiller to authenticated;

drop policy if exists "profil alt donem guncelleme" on public.profiller;  -- schema.sql de aynı kuralı içerir
create policy "profil alt donem guncelleme" on public.profiller
  for update to authenticated
  using ((select auth.uid()) = id)
  with check ((select auth.uid()) = id);

alter table public.profiller drop constraint if exists profiller_alt_donem_check;
alter table public.profiller add constraint profiller_alt_donem_check
  check (alt_donem in ('1. sınıf Güz', '1. sınıf Bahar', '2. sınıf Güz', '2. sınıf Bahar')) not valid;
