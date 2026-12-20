-- Hafta 6: yalnızca üniversite (.edu.tr) e-postasıyla kayıt; test/inceleme hesapları için izin listesi.
-- Kural sunucuda (auth.users tetikleyicisi) olduğu için API'ye doğrudan istekle de atlatılamaz.
create table if not exists public.izinli_epostalar (
  eposta text primary key check (eposta = lower(eposta))
);
alter table public.izinli_epostalar enable row level security;  -- politika yok: istemciler okuyamaz/yazamaz

create or replace function public.ogrenci_eposta_kontrol()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if new.email is not null and (
       lower(new.email) ~ '^[^@[:space:]]+@([a-z0-9-]+\.)+edu\.tr$'
       or exists (select 1 from public.izinli_epostalar i where i.eposta = lower(new.email))
     ) then
    return new;
  end if;
  raise exception 'Yalnizca universite e-postasi (.edu.tr) ile kayit olunabilir';
end;
$$;
revoke all on function public.ogrenci_eposta_kontrol() from public, anon, authenticated;

drop trigger if exists ogrenci_eposta_kontrol on auth.users;
create trigger ogrenci_eposta_kontrol
  before insert or update of email on auth.users
  for each row execute function public.ogrenci_eposta_kontrol();
