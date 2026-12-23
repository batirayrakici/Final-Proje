// Çalıştırma: node --experimental-strip-types --test supabase/functions/transkript-dogrula/test/ayristir.test.mts
// Gerçek bir transkript PDF'i depoya konmaz (kişisel veri). Bu sınama, gerçek belgenin hücre düzenini
// (sol sütun x≈12..280, sağ sütun x≈307..575, sayfa genişliği 595) uydurma kimlik ve derslerle yeniden kurar.
import test from "node:test";
import assert from "node:assert/strict";
import { ayristir, dersAnahtar, gorunenAd, numaraUyumu, okulUyumlu, type Oge, type Sayfa } from "../ayristir.ts";

const SOL = { kod: 12, ad: 63, akts: 222, kredi: 245, not: 258, harf: 280 };
const SAG = { kod: 307, ad: 358, akts: 517, kredi: 540, not: 553, harf: 575 };

function ders(x: typeof SOL, y: number, kod: string, ad: string, akts: string, kredi: string, not: string, harf: string): Oge[] {
  return [
    { s: kod, x: x.kod, y }, { s: ad, x: x.ad, y }, { s: akts, x: x.akts, y }, { s: kredi, x: x.kredi, y },
    { s: not, x: x.not, y }, { s: harf, x: x.harf, y },
  ];
}

function belge(uni = "MUŞ ALPARSLAN ÜNİVERSİTESİ", baslik = "Öğrenci Not Durum Belgesi"): Sayfa {
  const ogeler: Oge[] = [
    { s: "T.C.", x: 280, y: 800 }, { s: uni, x: 230, y: 790 }, { s: baslik, x: 240, y: 780 },
    { s: "Öğrenci No", x: 13, y: 747 }, { s: ":", x: 120, y: 747 }, { s: "100200300", x: 130, y: 747.2 },
    { s: "T.C. Kimlik No", x: 13, y: 756 }, { s: "99999999999", x: 130, y: 756 },
    // sol: 1. yarıyıl, sağ: 2. yarıyıl (aynı y'de iki ders)
    ...ders(SOL, 682, "AİT129", "ATATÜRK İLKELERİ VE İNKILÂP TARİHİ I", "2", "2", "2,00", "CC"),
    ...ders(SAG, 682, "AİT130", "ATATÜRK İLKELERİ VE İNKILÂP TARİHİ II", "2", "2", "2,50", "CB"),
    ...ders(SOL, 670, "BST101", "BİLİŞİM SİSTEMLERİ VE TEKNOLOJİLERİ I", "7", "4", "3,00", "BB"),
    ...ders(SAG, 670, "BST102", "BİLİŞİM SİSTEMLERİ VE TEKNOLOJİLERİ II", "6", "4", "4,00", "AA"),
    ...ders(SOL, 658, "BST321", "SEÇ : AKADEMİK İNGİLİZCE I", "2", "2", "3,50", "BA"),
  ];
  return { genislik: 595.28, ogeler };
}

test("iki sütunlu belgeden dersler okunur", () => {
  const b = ayristir([belge()]);
  assert.equal(b.universite, "MUS ALPARSLAN UNIVERSITESI");
  assert.equal(b.ogrenciNo, "100200300");
  assert.deepEqual(b.dersler.map((d) => `${d.kod}:${d.harf}`).sort(), ["AİT129:CC", "AİT130:CB", "BST101:BB", "BST102:AA", "BST321:BA"]);
});

test("T.C. kimlik numarası öğrenci numarası sanılmaz", () => {
  assert.notEqual(ayristir([belge()]).ogrenciNo, "99999999999");
});

test("harf ile not tutmayan satır atlanır", () => {
  const s = belge();
  s.ogeler.push(...ders(SOL, 646, "BST999", "SAHTE DERS", "5", "3", "1,00", "AA"));   // AA ama 1,00
  assert.ok(!ayristir([s]).dersler.some((d) => d.kod === "BST999"));
});

test("dersi tekrar alanda en yüksek harf geçer", () => {
  const s = belge();
  s.ogeler.push(...ders(SAG, 634, "BST101", "BİLİŞİM SİSTEMLERİ VE TEKNOLOJİLERİ I", "7", "4", "4,00", "AA"));
  assert.equal(ayristir([s]).dersler.find((d) => d.kod === "BST101")?.harf, "AA");
});

test("not durum belgesi olmayan PDF reddedilir", () => {
  assert.throws(() => ayristir([belge("MUŞ ALPARSLAN ÜNİVERSİTESİ", "Öğrenci Belgesi")]), /Not Durum Belgesi/);
});

test("ders satırı olmayan belge reddedilir", () => {
  const s = belge();
  s.ogeler = s.ogeler.filter((o) => o.y > 740);
  assert.throws(() => ayristir([s]), /ders satırları/);
});

test("e-posta alan adı üniversiteyle eşleşmeli", () => {
  const uni = "MUS ALPARSLAN UNIVERSITESI";
  assert.ok(okulUyumlu("ad@alparslan.edu.tr", uni));
  assert.ok(okulUyumlu("231903022@ogr.alparslan.edu.tr", uni));
  assert.ok(!okulUyumlu("ad@baska.edu.tr", uni));
  assert.ok(!okulUyumlu("ad@gmail.com", uni));
  assert.ok(!okulUyumlu("ad@alparslan.edu.tr.evil.com", uni));
});

test("ders adı anahtarı SEÇ önekini ve büyük/küçük harf farkını yok sayar", () => {
  assert.equal(dersAnahtar("SEÇ : Akademik İngilizce I"), dersAnahtar("Akademik İngilizce I"));
  assert.equal(gorunenAd("SEÇ : AKADEMİK İNGİLİZCE I"), "Akademik İngilizce I");
  assert.equal(gorunenAd("BİLGİSAYAR AĞLARI VE VERİ İLETİŞİMİ"), "Bilgisayar Ağları ve Veri İletişimi");
});

test("başkasının transkripti: e-postadaki numara belgedekiyle aynı olmalı", () => {
  assert.equal(numaraUyumu("100200300@ogr.alparslan.edu.tr", "100200300"), "uyumlu");
  assert.equal(numaraUyumu("o100200300@alparslan.edu.tr", "100200300"), "uyumlu");
  assert.equal(numaraUyumu("100200301@alparslan.edu.tr", "100200300"), "farkli");
  assert.equal(numaraUyumu("ad.soyad@alparslan.edu.tr", "100200300"), "bilinmiyor");
  assert.equal(numaraUyumu("ad.soyad12@alparslan.edu.tr", "100200300"), "bilinmiyor");
});
