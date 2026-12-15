-- Hafta 5 düzeltme: "ı" içeren kelimelerde (karmaşıklık) eşleşme bulunuyor ama alıntıda kalın vurgu çıkmıyordu.
-- Sebep: arama sorgusu tr_katla ile katlanıyor (ı->i), alıntı ise özgün metinden üretiliyor.
-- Çözüm: alıntı sorgusu hem katlanmış hem özgün yazımı (OR) içerir.
create or replace function public.not_ara(sorgu text)
returns table(id uuid, alinti text)
language sql stable
set search_path to 'public'
as $function$
  with kelimeler as (
    select regexp_replace(k, '[^[:alnum:]]', '', 'g') as k
    from regexp_split_to_table(public.tr_katla(sorgu), '\s+') as k
  ),
  ozgun as (
    select regexp_replace(k, '[^[:alnum:]]', '', 'g') as k
    from regexp_split_to_table(sorgu, '\s+') as k
  ),
  q as (
    select to_tsquery('turkish', string_agg(quote_literal(k) || ':*', ' & ')) as q
    from kelimeler
    where char_length(k) >= 2
  ),
  hq as (
    select to_tsquery('turkish', string_agg(quote_literal(k) || ':*', ' & ')) as q
    from ozgun
    where char_length(k) >= 2
  )
  select n.id,
         case when to_tsvector('turkish', public.tr_katla(n.icerik)) @@ q.q
              then ts_headline('turkish', n.icerik, q.q || hq.q,
                     'StartSel=⟦, StopSel=⟧, MaxWords=18, MinWords=6, MaxFragments=1')
         end as alinti
  from public.notlar n, q, hq
  where q.q is not null and n.arama @@ q.q
  order by ts_rank(n.arama, q.q) desc
  limit 100;
$function$;
