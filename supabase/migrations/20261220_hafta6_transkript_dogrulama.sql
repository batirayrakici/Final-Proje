-- Hafta 6: not paylaşmak için transkript doğrulaması.
-- Transkript PDF'i HİÇBİR YERDE saklanmaz; sunucu fonksiyonu okur, dersleri çıkarır, dosyayı atar.
-- Yalnızca "bu kullanıcı şu dersi şu harfle almış" bilgisi ve tekrar kullanımı engelleyen
-- tek yönlü bir özet (HMAC) tutulur. Ad, T.C. kimlik no ve okul numarası saklanmaz.

create table if not exists public.transkript_dogrulamalari (
  owner_id uuid primary key references auth.users (id) on delete cascade,
  universite text not null,
  kimlik_ozeti text not null unique,        -- HMAC(okul + öğrenci no); geri çözülemez
  ders_sayisi int not null check (ders_sayisi > 0),
  dogrulama_zamani timestamptz not null default now()
);

create table if not exists public.dogrulanmis_dersler (
  owner_id uuid not null references auth.users (id) on delete cascade,
  ders_kodu text not null,
  ders_adi text not null,
  harf_notu text not null,
  primary key (owner_id, ders_kodu)
);

create table if not exists public.sunucu_ayarlari (
  anahtar text primary key,
  deger text not null
);
-- v8 yayında ve testçiler doğrulandıktan sonra 'true' yapılır; o zamana kadar eski sürüm paylaşabilir.
insert into public.sunucu_ayarlari (anahtar, deger) values ('transkript_zorunlu', 'false')
  on conflict (anahtar) do nothing;

alter table public.transkript_dogrulamalari enable row level security;
alter table public.dogrulanmis_dersler enable row level security;
alter table public.sunucu_ayarlari enable row level security;

create policy "kendi dogrulamam" on public.transkript_dogrulamalari for select to authenticated using (owner_id = auth.uid());
create policy "kendi derslerim" on public.dogrulanmis_dersler for select to authenticated using (owner_id = auth.uid());

revoke all on public.transkript_dogrulamalari, public.dogrulanmis_dersler, public.sunucu_ayarlari from anon, authenticated;
grant select on public.transkript_dogrulamalari, public.dogrulanmis_dersler to authenticated;

-- Uygulama: doğrulandı mı, zorunlu mu, muaf mı?
create or replace function public.transkript_durumu()
returns jsonb
language sql
stable
security definer
set search_path = ''
as $$
  select jsonb_build_object(
    'dogrulandi', exists (select 1 from public.transkript_dogrulamalari where owner_id = auth.uid()),
    'zorunlu', coalesce((select deger = 'true' from public.sunucu_ayarlari where anahtar = 'transkript_zorunlu'), false),
    'izinli', exists (select 1 from public.izinli_epostalar where eposta = lower(coalesce(auth.jwt() ->> 'email', '')))
  );
$$;
revoke all on function public.transkript_durumu() from public, anon;
grant execute on function public.transkript_durumu() to authenticated;
