-- E-posta doğrulaması açıkken kayıt sonrası oturum olmaz; profili sunucu kayıt verisinden oluşturur.
create or replace function public.profil_olustur()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
  b text := new.raw_user_meta_data ->> 'bolum_id';
  a text := new.raw_user_meta_data ->> 'alt_donem';
begin
  if b is not null and a is not null and length(b) between 1 and 60 and length(a) between 1 and 40 then
    begin
      insert into public.profiller (id, bolum_id, alt_donem) values (new.id, b, a) on conflict (id) do nothing;
    exception when others then
      null;  -- profil yazılamasa da kayıt başarısız olmasın; uygulama eski yolla tamamlar
    end;
  end if;
  return new;
end;
$$;
revoke all on function public.profil_olustur() from public, anon, authenticated;

drop trigger if exists profil_olustur on auth.users;
create trigger profil_olustur
  after insert on auth.users
  for each row execute function public.profil_olustur();
