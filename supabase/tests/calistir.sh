#!/usr/bin/env bash
# Onay ve şikâyet kurallarını boş, yerel bir Postgres 16'da dener. Kullanım (depo kökünden): PGURL="host=... user=postgres" bash supabase/tests/calistir.sh
set -euo pipefail
P=(psql "${PGURL:?PGURL gerekli}" -v ON_ERROR_STOP=1 -qtA); M=supabase/migrations
for f in supabase/tests/stub.sql supabase/schema.sql $M/20261209_hafta4_not_ekleme_guvenligi.sql $M/20261209_kisit_pdf_dosya.sql \
  $M/20261215_hafta5_tam_metin_arama.sql $M/20261215_hafta5_alinti_vurgu_duzeltme.sql $M/20261215_hafta5_sunucu_dogrulama.sql \
  $M/20261220_hafta6_ogrenci_eposta_kisiti.sql $M/20261220_hafta6_profil_tetikleyici.sql $M/20261220_hafta6_transkript_dogrulama.sql \
  $M/20261220_hafta6_harf_notu_dogrulanabilir.sql $M/20261220_hafta6_profil_alt_donem_guncelleme.sql \
  $M/20261223_v9_onay_sistemi.sql $M/20261223_v9_sikayet.sql; do "${P[@]}" -f "$f" 2>&1 | grep -v NOTICE || true; done
"${P[@]}" -f supabase/tests/onay_kurallari.sql 2>&1 | grep -v NOTICE
