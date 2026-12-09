-- Kişisel kısıt (hoca, 09.12.2026): notun kendisi PDF olarak yüklenir.
-- Dosya Supabase Storage'da özel (public olmayan) bir bucket'ta durur; erişim not gibi
-- bölüm + hedef alt dönemle sınırlıdır.

-- 1) Özel bucket: yalnız PDF, en çok 10 MB (sunucu da reddeder)
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('not-dosyalari', 'not-dosyalari', false, 10485760, array['application/pdf'])
on conflict (id) do update set public = false, file_size_limit = excluded.file_size_limit,
  allowed_mime_types = excluded.allowed_mime_types;

-- 2) notlar tablosuna dosya yolu: "<sahip uid>/<rastgele uuid>.pdf"
alter table public.notlar add column if not exists dosya_yolu text;
alter table public.notlar add constraint notlar_dosya_yolu_check check (
  dosya_yolu is null
  or dosya_yolu ~ '^[0-9a-f-]{36}/[0-9a-f-]{36}\.pdf$'
);

-- 3) Not ekleme kuralı: dosya yolu yalnız sahibin kendi klasörünü gösterebilir
drop policy "not ekleme" on public.notlar;
create policy "not ekleme" on public.notlar for insert to authenticated
with check (
  owner_id = (select auth.uid())
  and exists (select 1 from public.profiller p
              where p.id = (select auth.uid()) and p.bolum_id = notlar.bolum_id)
  and (dosya_yolu is null or split_part(dosya_yolu, '/', 1) = (select auth.uid())::text)
);

-- 4) Storage RLS (storage.objects)
-- Yükleme: yalnız kendi klasörüne, .pdf uzantılı
create policy "pdf yukleme" on storage.objects for insert to authenticated
with check (
  bucket_id = 'not-dosyalari'
  and (storage.foldername(name))[1] = (select auth.uid())::text
  and lower(storage.extension(name)) = 'pdf'
);

-- Okuma/indirme: dosyanın sahibi, ya da dosyanın bağlı olduğu notun bölümü ve
-- hedef alt dönemi kendi profiliyle eşleşen kullanıcı (notlar tablosundaki kuralın aynısı)
create policy "pdf okuma" on storage.objects for select to authenticated
using (
  bucket_id = 'not-dosyalari'
  and (
    (storage.foldername(name))[1] = (select auth.uid())::text
    or exists (
      select 1 from public.notlar n
      join public.profiller p on p.id = (select auth.uid())
      where n.dosya_yolu = storage.objects.name
        and p.bolum_id = n.bolum_id
        and p.alt_donem = n.hedef_alt_donem
    )
  )
);

-- Silme: yalnız sahibi (not silinince dosyası da silinir)
create policy "pdf silme" on storage.objects for delete to authenticated
using (
  bucket_id = 'not-dosyalari'
  and (storage.foldername(name))[1] = (select auth.uid())::text
);
-- Güncelleme (üzerine yazma) politikası yok: kapalı.
