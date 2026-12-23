// Hafta 6: "Öğrenci Not Durum Belgesi" (OBS / e-Devlet çıktısı) ayrıştırıcısı.
// Saf fonksiyonlar: ağ ve veritabanı yok, Deno ve Node'da aynı çalışır (testlenebilir).
//
// Belge iki sütunlu: solda tek, sağda çift yarıyıl. Her ders satırı kendi hücrelerinden oluşur:
//   Ders Kodu | Ders Adı | AKTS | Kredi | Not (katsayı) | Harf
// PDF'in düz metni sütunları karıştırır; bu yüzden metin değil, hücrelerin KONUMU (x, y) kullanılır.

export type Oge = { s: string; x: number; y: number };
export type Sayfa = { genislik: number; ogeler: Oge[] };
export type Ders = { kod: string; ad: string; harf: string; katsayi: number };
export type Belge = { universite: string; ogrenciNo: string; dersler: Ders[] };

/** Harf -> katsayı. Belgedeki "Not" sütunuyla tutmayan satır geçersiz sayılır. */
export const KATSAYI: Record<string, number> = {
  AA: 4, BA: 3.5, BB: 3, CB: 2.5, CC: 2, DC: 1.5, DD: 1, FD: 0.5, FF: 0,
};

const KOD = /^[A-ZÇĞİÖŞÜ]{2,5}\d{3}$/;
const KATSAYI_METNI = /^\d,\d{2}$/;
const SAYI = /^\d{1,2}$/;

/** Türkçe karakterleri ASCII büyük harfe indirir: "Muş Alparslan" -> "MUS ALPARSLAN" */
export function katla(s: string): string {
  return s.toLocaleUpperCase("tr-TR")
    .replace(/Ç/g, "C").replace(/Ğ/g, "G").replace(/İ/g, "I").replace(/Ö/g, "O").replace(/Ş/g, "S").replace(/Ü/g, "U")
    .replace(/\s+/g, " ").trim();
}

/** Ders adı karşılaştırma anahtarı: "SEÇ : Akademik İngilizce I" ile "AKADEMİK İNGİLİZCE I" aynı olur */
export function dersAnahtar(ad: string): string {
  return katla(ad).replace(/^SEC\s*:\s*/, "");
}

/** Görüntü adı: "SEÇ : " ön ekini atar, "BİLGİSAYAR AĞLARI VE" -> "Bilgisayar Ağları Ve"; I/V/X rakamları büyük kalır */
export function gorunenAd(ad: string): string {
  const temiz = ad.replace(/^SEÇ\s*:\s*/i, "").replace(/\s+/g, " ").trim();
  return temiz.split(" ").map((k) => {
    if (/^[IVX]+$/.test(k)) return k;
    if (k === "VE") return "ve";
    const kucuk = k.toLocaleLowerCase("tr-TR");
    return kucuk.charAt(0).toLocaleUpperCase("tr-TR") + kucuk.slice(1);
  }).join(" ");
}

function satirlaraAyir(ogeler: Oge[]): Oge[][] {
  const sirali = [...ogeler].filter((o) => o.s.trim() !== "").sort((a, b) => b.y - a.y || a.x - b.x);
  const satirlar: Oge[][] = [];
  for (const o of sirali) {
    const son = satirlar[satirlar.length - 1];
    if (son && Math.abs(son[0].y - o.y) <= 1.5) son.push(o);
    else satirlar.push([o]);
  }
  return satirlar;
}

/** Bir yarım satır (tek yarıyıl sütunu) bir ders satırıysa Ders'e çevirir, değilse null */
function dersSatiri(h: Oge[]): Ders | null {
  const g = [...h].sort((a, b) => a.x - b.x).map((o) => o.s.trim());
  if (g.length < 6 || !KOD.test(g[0])) return null;
  const harf = g[g.length - 1];
  const notMetni = g[g.length - 2];
  if (!(harf in KATSAYI) || !KATSAYI_METNI.test(notMetni)) return null;
  if (!SAYI.test(g[g.length - 3]) || !SAYI.test(g[g.length - 4])) return null;   // kredi, AKTS
  const katsayi = parseFloat(notMetni.replace(",", "."));
  if (Math.abs(katsayi - KATSAYI[harf]) > 0.001) return null;                   // harf ile not tutmuyor
  const ad = g.slice(1, g.length - 4).join(" ").trim();
  if (!ad) return null;
  return { kod: g[0], ad, harf, katsayi };
}

/** Belgeyi okur. Tanınmayan biçimde Error("...") fırlatır; mesaj kullanıcıya gösterilebilir. */
export function ayristir(sayfalar: Sayfa[]): Belge {
  const tum = sayfalar.flatMap((p) => p.ogeler);
  const metin = katla(tum.map((o) => o.s).join(" "));
  if (!metin.includes("NOT DURUM BELGESI")) {
    throw new Error("Bu bir \"Öğrenci Not Durum Belgesi\" gibi görünmüyor");
  }

  const uniOge = tum.find((o) => katla(o.s).includes("UNIVERSITESI"));
  const universite = uniOge ? katla(uniOge.s) : "";
  if (!universite) throw new Error("Üniversite adı belgede bulunamadı");

  // Öğrenci no: "Öğrenci No" etiketiyle aynı satırdaki sayı (T.C. kimlik no'ya hiç bakılmaz)
  const etiket = tum.find((o) => katla(o.s) === "OGRENCI NO");
  let ogrenciNo = "";
  if (etiket) {
    const aday = tum.filter((o) => Math.abs(o.y - etiket.y) <= 2 && o.x > etiket.x)
      .sort((a, b) => a.x - b.x).map((o) => o.s.replace(/^[:\s]+/, "").trim()).find((s) => /^\d{6,12}$/.test(s));
    if (aday) ogrenciNo = aday;
  }
  if (!ogrenciNo) throw new Error("Belgede öğrenci numarası bulunamadı");

  const enIyi = new Map<string, Ders>();
  for (const sayfa of sayfalar) {
    const orta = sayfa.genislik / 2;
    for (const satir of satirlaraAyir(sayfa.ogeler)) {
      for (const yarim of [satir.filter((o) => o.x < orta), satir.filter((o) => o.x >= orta)]) {
        const d = dersSatiri(yarim);
        if (!d) continue;
        const onceki = enIyi.get(d.kod);   // dersi tekrar alanlarda en yüksek harf geçerli
        if (!onceki || d.katsayi > onceki.katsayi) enIyi.set(d.kod, d);
      }
    }
  }
  const dersler = [...enIyi.values()];
  if (dersler.length < 3) throw new Error("Belgede ders satırları okunamadı");
  return { universite, ogrenciNo, dersler };
}

/** "ogr.alparslan.edu.tr" -> "ALPARSLAN"; edu.tr ile bitmiyorsa null */
export function okulEtiketi(eposta: string): string | null {
  const alan = eposta.toLowerCase().split("@")[1] ?? "";
  const parcalar = alan.split(".");
  if (parcalar.length < 3 || parcalar[parcalar.length - 1] !== "tr" || parcalar[parcalar.length - 2] !== "edu") return null;
  const etiket = parcalar[parcalar.length - 3];
  return etiket ? katla(etiket) : null;
}

/** E-posta alan adındaki okul etiketi, belgedeki üniversite adının içinde geçmeli */
export function okulUyumlu(eposta: string, universite: string): boolean {
  const e = okulEtiketi(eposta);
  return !!e && katla(universite).includes(e);
}

/**
 * Sürüm 9: başkasının transkripti kullanılamasın. E-postanın "@" öncesinde öğrenci numarası (6-12 haneli sayı)
 * varsa belgedeki numarayla aynı olmalı. İsimle başlayan e-postada numara olmadığı için karşılaştırılamaz: "bilinmiyor".
 */
export function numaraUyumu(eposta: string, ogrenciNo: string): "uyumlu" | "farkli" | "bilinmiyor" {
  const numaralar = (eposta.split("@")[0] ?? "").match(/\d+/g)?.filter((n) => n.length >= 6 && n.length <= 12) ?? [];
  if (numaralar.length === 0) return "bilinmiyor";
  return numaralar.includes(ogrenciNo) ? "uyumlu" : "farkli";
}
