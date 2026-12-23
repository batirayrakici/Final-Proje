-- Sürüm 9 kurallarını geri alır (acil durum). Sütunlar ve şikâyetler silinmez; yalnızca okuma kuralı eski hâline döner.
-- Ayrıca not-paylas fonksiyonunun önceki sürümü yeniden yüklenmelidir (git: b6333ab).
begin;
drop policy if exists "onaylayan okuma" on public.notlar;
drop policy if exists "not okuma" on public.notlar;
create policy "not okuma" on public.notlar for select using (
  owner_id = (select auth.uid())
  or exists (select 1 from public.profiller p
             where p.id = (select auth.uid()) and p.bolum_id = notlar.bolum_id and p.alt_donem = notlar.hedef_alt_donem)
);
drop policy if exists "pdf okuma" on storage.objects;
create policy "pdf okuma" on storage.objects for select to authenticated using (
  bucket_id = 'not-dosyalari' and ((storage.foldername(name))[1] = (select auth.uid())::text
    or exists (select 1 from public.notlar n join public.profiller p on p.id = (select auth.uid())
               where n.dosya_yolu = storage.objects.name and p.bolum_id = n.bolum_id and p.alt_donem = n.hedef_alt_donem))
);
commit;
