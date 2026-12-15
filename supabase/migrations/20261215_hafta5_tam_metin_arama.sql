-- Hafta 5 / hoca isteği 1 ve 3: PDF içinde tam metin arama + not açıklaması
-- Metni sunucudaki "not-paylas" Edge Function'ı PDF'ten çıkarır ve icerik sütununa yazar.

alter table public.notlar
  add column if not exists aciklama text
    check (aciklama is null or char_length(aciklama) <= 500),
  add column if not exists icerik text
    check (icerik is null or char_length(icerik) <= 200000);

-- PDF'ten metin çıktı mı? (taranmış/resim PDF'lerde çıkmaz; kartta "aranabilir metin yok" yazar)
alter table public.notlar
  add column if not exists icerik_var boolean
    generated always as (icerik is not null and char_length(btrim(icerik)) > 0) stored;

-- Türkçe İ/I/ı/i farkını katlar: PDF'te "ISI", kullanıcı "ısı" yazsa da eşleşir
create or replace function public.tr_katla(t text) returns text
language sql immutable parallel safe set search_path = ''
as $$ select translate(lower(translate(coalesce(t, ''), 'İI', 'ii')), 'ı', 'i') $$;

-- Arama dizini: künye (ağırlık A) + PDF metni (ağırlık B), Türkçe sözlük
alter table public.notlar
  add column if not exists arama tsvector
    generated always as (
      setweight(to_tsvector('turkish', public.tr_katla(
        coalesce(ders_adi, '') || ' ' || coalesce(hoca_adi, '') || ' ' ||
        coalesce(baslik, '') || ' ' || coalesce(aciklama, ''))), 'A') ||
      setweight(to_tsvector('turkish', public.tr_katla(icerik)), 'B')
    ) stored;

create index if not exists notlar_arama_idx on public.notlar using gin (arama);

-- Arama fonksiyonu. security invoker: "not okuma" RLS kuralı (bölüm + alt dönem) aynen uygulanır.
-- Her kelime önek olarak aranır ("kütle akt" -> kütle:* & akt:*).
-- alinti: eşleşme PDF metnindeyse ⟦ ⟧ ile işaretlenmiş kısa parça; yoksa null.
create or replace function public.not_ara(sorgu text)
returns table (id uuid, alinti text)
language sql
stable
security invoker
set search_path = public
as $$
  with kelimeler as (
    select regexp_replace(k, '[^[:alnum:]]', '', 'g') as k
    from regexp_split_to_table(public.tr_katla(sorgu), '\s+') as k
  ),
  q as (
    select to_tsquery('turkish', string_agg(quote_literal(k) || ':*', ' & ')) as q
    from kelimeler
    where char_length(k) >= 2
  )
  select n.id,
         case when to_tsvector('turkish', public.tr_katla(n.icerik)) @@ q.q
              then ts_headline('turkish', n.icerik, q.q,
                     'StartSel=⟦, StopSel=⟧, MaxWords=18, MinWords=6, MaxFragments=1')
         end as alinti
  from public.notlar n, q
  where q.q is not null and n.arama @@ q.q
  order by ts_rank(n.arama, q.q) desc
  limit 100;
$$;

revoke all on function public.not_ara(text) from public, anon;
grant execute on function public.not_ara(text) to authenticated;
