-- Supabase > SQL Editor'a yapıştırıp çalıştır. RLS (satır düzeyi güvenlik) kuralları dahildir.

create table public.profiller (
  id uuid primary key references auth.users(id) on delete cascade,
  bolum_id text not null,
  alt_donem text not null
);

create table public.notlar (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references auth.users(id) on delete cascade,
  bolum_id text not null,
  ders_adi text not null,
  hoca_adi text not null,
  donem text not null,
  harf_notu text not null check (harf_notu in ('AA','BA','BB','CB','CC','DC','DD','FF')),
  harf_notu_beyan boolean not null default true,
  baslik text not null check (char_length(baslik) between 1 and 80),
  sayfa_sayisi int not null check (sayfa_sayisi between 1 and 30),
  hedef_alt_donem text not null,
  anonim boolean not null default true,
  olusturma_zamani timestamptz not null default now()
);
create index on public.notlar (bolum_id, hedef_alt_donem, olusturma_zamani desc);

alter table public.profiller enable row level security;
alter table public.notlar enable row level security;

-- profiller: yalnızca kendisi
create policy "profil okuma" on public.profiller for select using (auth.uid() = id);
create policy "profil ekleme" on public.profiller for insert with check (auth.uid() = id);
-- Hafta 6 (Hesabım): yalnızca kendi satırının alt_donem sütunu güncellenebilir (bölüm değişmez)
revoke update on public.profiller from anon, authenticated;
grant update (alt_donem) on public.profiller to authenticated;
create policy "profil alt donem guncelleme" on public.profiller for update to authenticated
  using ((select auth.uid()) = id) with check ((select auth.uid()) = id);

-- notlar: okuma = sahibi veya aynı bölüm + hedef alt dönemdeki kullanıcı
create policy "not okuma" on public.notlar for select using (
  owner_id = auth.uid()
  or exists (select 1 from public.profiller p
             where p.id = auth.uid() and p.bolum_id = notlar.bolum_id and p.alt_donem = notlar.hedef_alt_donem)
);
create policy "not ekleme" on public.notlar for insert with check (owner_id = auth.uid());  -- Hafta 4: bölüm kontrolü eklendi, bkz. migrations/20261209_hafta4_not_ekleme_guvenligi.sql
create policy "not silme" on public.notlar for delete using (owner_id = auth.uid());
-- update politikası yok: güncelleme kapalı
