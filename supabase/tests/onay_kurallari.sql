-- Yayın öncesi onay kuralları: 34 senaryo. Yerel, boş bir Postgres'te çalıştırılır (canlıda DEĞİL).
-- Önce stub.sql, schema.sql ve README'deki sırayla migrations, sonra bu dosya.
\set ON_ERROR_STOP 1
insert into public.izinli_epostalar values ('x@x');
insert into auth.users(id,email) values ('00000000-0000-0000-0000-0000000000a1','sahip@a.edu.tr'),('00000000-0000-0000-0000-0000000000a2','okur@a.edu.tr'),('00000000-0000-0000-0000-0000000000a3','onay@a.edu.tr'),('00000000-0000-0000-0000-0000000000a4','baska@a.edu.tr'),('00000000-0000-0000-0000-0000000000a5','eemonay@a.edu.tr');
insert into profiller values ('00000000-0000-0000-0000-0000000000a1','BM','2. sınıf Bahar'),('00000000-0000-0000-0000-0000000000a2','BM','1. sınıf Güz'),('00000000-0000-0000-0000-0000000000a3','BM','2. sınıf Bahar'),('00000000-0000-0000-0000-0000000000a4','BM','2. sınıf Güz'),('00000000-0000-0000-0000-0000000000a5','EEM','1. sınıf Güz');
insert into onaylayanlar values ('00000000-0000-0000-0000-0000000000a3','BM'),('00000000-0000-0000-0000-0000000000a5','EEM');
insert into notlar(id,owner_id,bolum_id,ders_adi,hoca_adi,donem,harf_notu,baslik,sayfa_sayisi,hedef_alt_donem,dosya_yolu,dosya_ozeti) values
 ('00000000-0000-0000-0000-0000000000b1','00000000-0000-0000-0000-0000000000a1','BM','Ders','Hoca','2025 Güz','AA','N',2,'1. sınıf Güz','00000000-0000-0000-0000-0000000000a1/00000000-0000-0000-0000-0000000000c1.pdf','oz1');
insert into storage.objects(bucket_id,name) values ('not-dosyalari','00000000-0000-0000-0000-0000000000a1/00000000-0000-0000-0000-0000000000c1.pdf');
alter table storage.objects enable row level security;
grant usage on schema public,storage,auth to authenticated, anon; grant select,delete,insert on storage.objects to authenticated; grant select,delete on notlar to authenticated; grant select on profiller to authenticated;
create or replace function pg_temp.k(ad text, kisi text, sorgu text, beklenen text) returns text language plpgsql as $$
declare r text; begin
 perform set_config('request.uid','00000000-0000-0000-0000-0000000000'||kisi,true); set local role authenticated;
 begin execute sorgu into r; exception when others then r:='HATA: '||sqlerrm; end; reset role;
 return case when coalesce(r,'') like beklenen then 'GEÇTİ ' else 'KALDI ' end||ad||' -> '||coalesce(r,'null'); end $$;
grant execute on all functions in schema pg_temp to public;
select pg_temp.k('bekleyen not: sahibi görür','a1','select count(*) from public.notlar','1');
select pg_temp.k('bekleyen not: hedef öğrenci görmez','a2','select count(*) from public.notlar','0');
select pg_temp.k('bekleyen PDF: hedef öğrenci açamaz','a2','select count(*) from storage.objects','0');
select pg_temp.k('onaylayan bekleyeni görür','a3','select count(*) from public.notlar','1');
select pg_temp.k('onaylayan PDF açar','a3','select count(*) from storage.objects','1');
select pg_temp.k('başka bölüm onaylayanı görmez','a5','select count(*) from public.notlar','0');
select pg_temp.k('öğrenci onaylayamaz','a2',$q$select public.not_karar('00000000-0000-0000-0000-0000000000b1','onayli')$q$,'HATA: NK: Bu notu onaylama yetkin yok');
select pg_temp.k('başka bölüm onaylayamaz','a5',$q$select public.not_karar('00000000-0000-0000-0000-0000000000b1','onayli')$q$,'HATA: NK: Bu notu onaylama yetkin yok');
select pg_temp.k('istemci durumu elle değiştiremez','a1',$q$update public.notlar set durum='onayli' returning durum$q$,'HATA: permission denied%');
select pg_temp.k('onaylayan listesi okunamaz','a3','select count(*) from public.onaylayanlar','HATA: permission denied%');
select pg_temp.k('nedensiz ret olmaz','a3',$q$select public.not_karar('00000000-0000-0000-0000-0000000000b1','reddedildi')$q$,'HATA: NK: Reddederken%');
select pg_temp.k('onay verilir','a3',$q$select coalesce(public.not_karar('00000000-0000-0000-0000-0000000000b1','onayli')::text,'tamam')$q$,'%');
select pg_temp.k('onaylı not: hedef öğrenci görür','a2','select count(*) from public.notlar','1');
select pg_temp.k('onaylı PDF: hedef öğrenci açar','a2','select count(*) from storage.objects','1');
select pg_temp.k('onaylı not: başka alt dönem görmez','a4','select count(*) from public.notlar','0');
select pg_temp.k('onaylı notun PDF''i silinip değiştirilemez','a1','with d as (delete from storage.objects returning 1) select count(*) from d','0');
insert into onaylayanlar values ('00000000-0000-0000-0000-0000000000a1','BM');
select pg_temp.k('kendi notunu onaylayamaz','a1',$q$select public.not_karar('00000000-0000-0000-0000-0000000000b1','onayli')$q$,'HATA: NK: Kendi notunu%');
-- Şikâyet
insert into auth.users(id,email) values ('00000000-0000-0000-0000-0000000000a6','okur2@a.edu.tr'),('00000000-0000-0000-0000-0000000000a7','okur3@a.edu.tr');
insert into profiller values ('00000000-0000-0000-0000-0000000000a6','BM','1. sınıf Güz'),('00000000-0000-0000-0000-0000000000a7','BM','1. sınıf Güz');
select pg_temp.k('notu göremeyen şikâyet edemez','a4',$q$select public.not_sikayet('00000000-0000-0000-0000-0000000000b1','alakasiz')$q$,'HATA: NK: Bu not artık yayında değil');
select pg_temp.k('geçersiz neden reddedilir','a2',$q$select public.not_sikayet('00000000-0000-0000-0000-0000000000b1','baska')$q$,'HATA: NK: Şikâyet nedenini%');
select pg_temp.k('şikâyet 1','a2',$q$select public.not_sikayet('00000000-0000-0000-0000-0000000000b1','hoca_yanlis','Dersi Ayşe Hoca verdi')$q$,'');
select pg_temp.k('aynı kişi ikinci kez edemez','a2',$q$select public.not_sikayet('00000000-0000-0000-0000-0000000000b1','alakasiz')$q$,'HATA: NK: Bu notu zaten%');
select pg_temp.k('şikâyet edeni kimse okuyamaz','a3','select count(*) from public.sikayetler','HATA: permission denied%');
select pg_temp.k('1 şikâyet: not hâlâ yayında','a6','select count(*) from public.notlar','1');
select pg_temp.k('onay listesinde nedeniyle görünür','a3','select sikayetler::text from public.onay_listesi()','%hoca_yanlis: Dersi%');
select pg_temp.k('yetkisize onay listesi boş','a2','select count(*) from public.onay_listesi()','0');
select pg_temp.k('şikâyet 2','a6',$q$select public.not_sikayet('00000000-0000-0000-0000-0000000000b1','hoca_yanlis')$q$,'');
select pg_temp.k('şikâyet 3','a7',$q$select public.not_sikayet('00000000-0000-0000-0000-0000000000b1','alakasiz')$q$,'');
select pg_temp.k('3 şikâyet: not yayından kalktı','a2','select count(*) from public.notlar','0');
select pg_temp.k('ret: not yayından kalkar (karar)','a3',$q$select coalesce(public.not_karar('00000000-0000-0000-0000-0000000000b1','reddedildi','Hoca bu dersi vermemiş')::text,'tamam')$q$,'%');
select case when (select bool_and(kapandi) from public.sikayetler) then 'GEÇTİ ' else 'KALDI ' end||'karar verilince şikâyetler kapandı';
select pg_temp.k('reddedilen: hedef öğrenci görmez','a2','select count(*) from public.notlar','0');
select pg_temp.k('reddedilen: sahibi nedeni görür','a1','select red_nedeni from public.notlar','Hoca bu dersi vermemiş');
select pg_temp.k('sahibi notu siler','a1','with d as (delete from public.notlar returning 1) select count(*) from d','1');
select pg_temp.k('not silinince PDF silinir','a1','with d as (delete from storage.objects returning 1) select count(*) from d','1');
