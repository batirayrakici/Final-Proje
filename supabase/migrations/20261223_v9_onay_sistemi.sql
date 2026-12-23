-- Sürüm 9: yayın öncesi onay. Kural: onaylanmayan not, paylaşan ve onaylayan dışında kimseye görünmez.
-- Hoca adı ve PDF'in içeriği transkriptten kanıtlanamadığı için bir insan bakmadan yayınlanmaz.
-- NOT: Sürüm 9 yayına girerken uygulanır. Uygulandığı anda var olan notlar da 'bekliyor' olur.

alter table public.notlar
  add column if not exists durum text not null default 'bekliyor'
    check (durum in ('bekliyor', 'onayli', 'reddedildi')),
  add column if not exists onaylayan uuid references auth.users (id) on delete set null,
  add column if not exists onay_zamani timestamptz,
  add column if not exists red_nedeni text check (red_nedeni is null or char_length(red_nedeni) between 1 and 300),
  add column if not exists kosul_zamani timestamptz,   -- paylaşanın kullanım koşullarını kabul ettiği an
  add column if not exists dosya_ozeti text;   -- PDF'in SHA-256'sı; aynı dosya ikinci kez paylaşılamaz

create unique index if not exists notlar_dosya_ozeti_tek on public.notlar (dosya_ozeti)
  where dosya_ozeti is not null and durum <> 'reddedildi';
create index if not exists notlar_bekleyen_idx on public.notlar (olusturma_zamani) where durum = 'bekliyor';
create index if not exists notlar_onaylayan_idx on public.notlar (onaylayan);

-- Onaylayabilen kişiler. bolum_id boşsa bütün bölümler. Yalnızca panelden eklenir.
create table if not exists public.onaylayanlar (
  kullanici_id uuid primary key references auth.users (id) on delete cascade,
  bolum_id text
);
alter table public.onaylayanlar enable row level security;   -- politika yok: istemciler okuyamaz, yazamaz
revoke all on public.onaylayanlar from anon, authenticated;

create or replace function public.onaylayabilir(bolum text)
returns boolean language sql stable security definer set search_path = ''
as $$
  select exists (select 1 from public.onaylayanlar o
                 where o.kullanici_id = (select auth.uid()) and (o.bolum_id is null or o.bolum_id = bolum));
$$;
revoke all on function public.onaylayabilir(text) from public, anon;
grant execute on function public.onaylayabilir(text) to authenticated;

-- Okuma: paylaşan kendi notunu her durumda, öğrenciler yalnız onaylıyı, onaylayan kendi bölümünü görür
drop policy if exists "not okuma" on public.notlar;
create policy "not okuma" on public.notlar for select using (
  owner_id = (select auth.uid())
  or (durum = 'onayli' and exists (select 1 from public.profiller p
        where p.id = (select auth.uid()) and p.bolum_id = notlar.bolum_id and p.alt_donem = notlar.hedef_alt_donem))
);
drop policy if exists "onaylayan okuma" on public.notlar;
create policy "onaylayan okuma" on public.notlar for select to authenticated using (public.onaylayabilir(bolum_id));

-- Durumu istemci değiştiremez; tek yol not_karar()
revoke insert, update on public.notlar from anon, authenticated;

create or replace function public.not_karar(not_id uuid, karar text, neden text default null)
returns void language plpgsql security definer set search_path = ''
as $$
declare
  n record;
  sebep text := nullif(btrim(coalesce(neden, '')), '');
begin
  select owner_id, bolum_id, durum into n from public.notlar where id = not_id for update;
  if n is null or not public.onaylayabilir(n.bolum_id) then
    raise exception 'NK: Bu notu onaylama yetkin yok' using errcode = '42501';
  end if;
  if n.owner_id = (select auth.uid()) then
    raise exception 'NK: Kendi notunu onaylayamazsın' using errcode = '42501';
  end if;
  if karar not in ('onayli', 'reddedildi') then
    raise exception 'NK: Karar onayli ya da reddedildi olmalı' using errcode = '22023';
  end if;
  if karar = 'reddedildi' and sebep is null then
    raise exception 'NK: Reddederken neden yazılmalı' using errcode = '22023';
  end if;
  update public.notlar
     set durum = karar, onaylayan = (select auth.uid()), onay_zamani = now(),
         red_nedeni = case when karar = 'reddedildi' then left(sebep, 300) end
   where id = not_id;
end;
$$;
revoke all on function public.not_karar(uuid, text, text) from public, anon;
grant execute on function public.not_karar(uuid, text, text) to authenticated;

-- PDF erişimi de aynı kurala uyar
drop policy if exists "pdf okuma" on storage.objects;
create policy "pdf okuma" on storage.objects for select to authenticated using (
  bucket_id = 'not-dosyalari' and (
    (storage.foldername(name))[1] = (select auth.uid())::text
    or exists (select 1 from public.notlar n join public.profiller p on p.id = (select auth.uid())
               where n.dosya_yolu = storage.objects.name and n.durum = 'onayli'
                 and p.bolum_id = n.bolum_id and p.alt_donem = n.hedef_alt_donem)
    or exists (select 1 from public.notlar n
               where n.dosya_yolu = storage.objects.name and public.onaylayabilir(n.bolum_id))
  )
);

-- Bir nota bağlı PDF silinemez: yoksa onaydan sonra silinip aynı adla başka PDF yüklenebilirdi.
-- Uygulama önce notu, sonra dosyayı sildiği için "Sil" çalışmaya devam eder.
drop policy if exists "pdf silme" on storage.objects;
create policy "pdf silme" on storage.objects for delete to authenticated using (
  bucket_id = 'not-dosyalari'
  and (storage.foldername(name))[1] = (select auth.uid())::text
  and not exists (select 1 from public.notlar n where n.dosya_yolu = storage.objects.name)
);
