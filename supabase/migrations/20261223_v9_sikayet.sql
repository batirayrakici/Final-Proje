-- Sürüm 9: uygulama içinden içerik ve kullanıcı şikâyeti (Google Play kullanıcı içeriği kuralı) ve onay listesi.
-- 20261223_v9_onay_sistemi.sql'den SONRA çalıştırılır.

create table if not exists public.sikayetler (
  id uuid primary key default gen_random_uuid(),
  not_id uuid not null references public.notlar (id) on delete cascade,
  sikayet_eden uuid not null references auth.users (id) on delete cascade,
  sebep text not null check (sebep in ('hoca_yanlis', 'ders_yanlis', 'alakasiz', 'telif', 'uygunsuz', 'kullanici')),
  aciklama text check (aciklama is null or char_length(aciklama) <= 300),
  kapandi boolean not null default false,          -- onaylayan karar verince kapanır
  olusturma_zamani timestamptz not null default now(),
  unique (not_id, sikayet_eden)                    -- bir kişi bir notu bir kez şikâyet eder
);
create index if not exists sikayetler_eden_idx on public.sikayetler (sikayet_eden);
alter table public.sikayetler enable row level security;   -- politika yok: kimin şikâyet ettiği istemciden okunamaz
revoke all on public.sikayetler from anon, authenticated;

-- Açık şikâyet 3 kişiye ulaşınca not kendiliğinden yayından kalkar ve onay listesine döner
create or replace function public.not_sikayet(not_id uuid, sebep text, aciklama text default null)
returns void language plpgsql security definer set search_path = ''
as $$
#variable_conflict use_variable
declare
  ben uuid := (select auth.uid());
  n record;
begin
  select x.owner_id, x.durum into n from public.notlar x
    join public.profiller p on p.id = ben and p.bolum_id = x.bolum_id and p.alt_donem = x.hedef_alt_donem
   where x.id = not_id and x.durum = 'onayli' for update of x;
  if n is null then raise exception 'NK: Bu not artık yayında değil' using errcode = '42501'; end if;
  if n.owner_id = ben then raise exception 'NK: Kendi notunu şikâyet edemezsin' using errcode = '42501'; end if;
  if sebep not in ('hoca_yanlis', 'ders_yanlis', 'alakasiz', 'telif', 'uygunsuz', 'kullanici') then
    raise exception 'NK: Şikâyet nedenini listeden seç' using errcode = '22023';
  end if;
  insert into public.sikayetler as s (not_id, sikayet_eden, sebep, aciklama)
    values (not_id, ben, sebep, left(nullif(btrim(coalesce(aciklama, '')), ''), 300))
    on conflict on constraint sikayetler_not_id_sikayet_eden_key do nothing;
  if not found then raise exception 'NK: Bu notu zaten şikâyet ettin' using errcode = '23505'; end if;
  if (select count(*) from public.sikayetler s where s.not_id = not_sikayet.not_id and not s.kapandi) >= 3 then
    update public.notlar x set durum = 'bekliyor' where x.id = not_id;
  end if;
end;
$$;
revoke all on function public.not_sikayet(uuid, text, text) from public, anon;
grant execute on function public.not_sikayet(uuid, text, text) to authenticated;

create or replace function public.onay_yetkim()
returns boolean language sql stable security definer set search_path = ''
as $$ select exists (select 1 from public.onaylayanlar o where o.kullanici_id = (select auth.uid())); $$;
revoke all on function public.onay_yetkim() from public, anon;
grant execute on function public.onay_yetkim() to authenticated;

-- Onaylayanın listesi: bekleyenler ve açık şikâyeti olan yayındaki notlar. Kendi notları gelmez.
create or replace function public.onay_listesi()
returns table (id uuid, bolum_id text, ders_adi text, hoca_adi text, donem text, harf_notu text, harf_notu_beyan boolean,
               baslik text, sayfa_sayisi int, hedef_alt_donem text, olusturma_zamani timestamptz, dosya_yolu text,
               aciklama text, icerik_var boolean, durum text, sikayetler text[])
language sql stable security definer set search_path = ''
as $$
  select n.id, n.bolum_id, n.ders_adi, n.hoca_adi, n.donem, n.harf_notu, n.harf_notu_beyan, n.baslik, n.sayfa_sayisi,
         n.hedef_alt_donem, n.olusturma_zamani, n.dosya_yolu, n.aciklama, n.icerik_var, n.durum,
         coalesce(s.liste, '{}')
  from public.notlar n
  left join lateral (
    select array_agg(k.sebep || coalesce(': ' || k.aciklama, '') order by k.olusturma_zamani) as liste
    from public.sikayetler k where k.not_id = n.id and not k.kapandi
  ) s on true
  where public.onaylayabilir(n.bolum_id) and n.owner_id <> (select auth.uid())
    and (n.durum = 'bekliyor' or (n.durum = 'onayli' and s.liste is not null))
  order by (s.liste is not null) desc, n.olusturma_zamani
  limit 100;
$$;
revoke all on function public.onay_listesi() from public, anon;
grant execute on function public.onay_listesi() to authenticated;

-- Karar verilince o notun açık şikâyetleri kapanır
create or replace function public.sikayetleri_kapat()
returns trigger language plpgsql security definer set search_path = ''
as $$
begin
  update public.sikayetler set kapandi = true where not_id = new.id and not kapandi;
  return new;
end;
$$;
revoke all on function public.sikayetleri_kapat() from public, anon, authenticated;
drop trigger if exists sikayetleri_kapat on public.notlar;
create trigger sikayetleri_kapat after update of onay_zamani on public.notlar
  for each row when (new.onay_zamani is distinct from old.onay_zamani) execute function public.sikayetleri_kapat();
