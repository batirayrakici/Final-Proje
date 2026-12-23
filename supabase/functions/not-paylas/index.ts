// Hafta 5 / hoca isteği 1 + 2: not paylaşımının sunucu tarafı.
//
// Akış: uygulama PDF'i Storage'a "<uid>/<uuid>.pdf" yoluna yükler, sonra bu fonksiyonu çağırır.
// Fonksiyon:
//   1. Kullanıcıyı JWT'den doğrular; dosya yolunun kullanıcıya ait olduğunu denetler.
//   2. Künye alanlarını (ders, hoca, dönem, harf, başlık, hedef alt dönem, açıklama) yeniden doğrular.
//   3. PDF'i Storage'dan indirir ve İÇİNİ AÇAR: imza (%PDF-), boyut (≤10 MB), sayfa sayısı (≤30).
//      Böylece istemcideki denetim atlatılsa bile geçersiz dosya kabul edilmez.
//   4. PDF'ten metni çıkarır (tam metin arama dizini için "icerik" sütunu).
//   5. Notu service role ile tabloya yazar. Bölüm istemciden değil, profilden alınır.
// Doğrulamayı geçemeyen dosya Storage'dan silinir; kullanıcıya Türkçe hata döner.
//
// Hafta 6: transkriptini doğrulamış kullanıcı yalnızca transkriptindeki ders + harf notuyla not paylaşabilir
// (harf_notu_beyan=false). Doğrulamamış kullanıcı, sunucu_ayarlari.transkript_zorunlu='true' ise paylaşamaz;
// izinli_epostalar listesindekiler (Google inceleme hesabı, hoca) muaftır ve beyan olarak yazılır.

import { createClient } from "jsr:@supabase/supabase-js@2";
import { extractText, getDocumentProxy } from "npm:unpdf@0.12.1";

const BUCKET = "not-dosyalari";
const MAX_BAYT = 10 * 1024 * 1024;
const MAX_SAYFA = 30;
const MAX_METIN = 200_000;
const MAX_ALAN = 60;
const MAX_BASLIK = 80;
const MAX_ACIKLAMA = 500;
const HARFLER = ["AA", "BA", "BB", "CB", "CC", "DC", "DD", "FF"];
const ALT_DONEMLER = ["1. sınıf Güz", "1. sınıf Bahar", "2. sınıf Güz", "2. sınıf Bahar"];
const DONEM_DESENI = /^(19|20)\d{2}\s+(güz|bahar|yaz)$/i;
const YOL_DESENI = /^[0-9a-f-]{36}\/[0-9a-f-]{36}\.pdf$/;
const SECILEN = "id, owner_id, bolum_id, ders_adi, hoca_adi, donem, harf_notu, harf_notu_beyan, baslik, " +
  "sayfa_sayisi, hedef_alt_donem, anonim, olusturma_zamani, dosya_yolu, aciklama, icerik_var, durum";

const CORS = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

function yanit(govde: unknown, durum = 200): Response {
  return new Response(JSON.stringify(govde), {
    status: durum,
    headers: { ...CORS, "Content-Type": "application/json; charset=utf-8" },
  });
}

/** "2026  bahar" -> "2026 Bahar" (uygulamadaki NotArama.normalDonem ile aynı) */
function normalDonem(s: string): string {
  return s.trim().split(/\s+/).map((k) => {
    const kucuk = k.toLocaleLowerCase("tr-TR");
    return kucuk.charAt(0).toLocaleUpperCase("tr-TR") + kucuk.slice(1);
  }).join(" ");
}

function kunyeHatasi(b: Record<string, unknown>): string | null {
  const metin = (k: string) => (typeof b[k] === "string" ? (b[k] as string).trim() : "");
  const ders = metin("ders_adi"), hoca = metin("hoca_adi"), donem = metin("donem");
  const baslik = metin("baslik"), hedef = metin("hedef_alt_donem");
  const harf = typeof b.harf_notu === "string" ? b.harf_notu : "";
  const aciklama = typeof b.aciklama === "string" ? b.aciklama : "";
  if (!ders) return "Ders adı boş olamaz";
  if (ders.length > MAX_ALAN) return `Ders adı en çok ${MAX_ALAN} karakter olabilir`;
  if (!hoca) return "Hoca adı boş olamaz";
  if (hoca.length > MAX_ALAN) return `Hoca adı en çok ${MAX_ALAN} karakter olabilir`;
  if (!DONEM_DESENI.test(donem)) return "Dönemi \"2025 Güz\" biçiminde yaz";
  if (!HARFLER.includes(harf)) return "Harf notu listeden seçilmeli";
  if (!baslik) return "Başlık boş olamaz";
  if (baslik.length > MAX_BASLIK) return `Başlık en çok ${MAX_BASLIK} karakter olabilir`;
  if (!ALT_DONEMLER.includes(hedef)) return "Hedef alt dönem listeden seçilmeli";
  if (aciklama.length > MAX_ACIKLAMA) return `Açıklama en çok ${MAX_ACIKLAMA} karakter olabilir`;
  return null;
}

/** Ders adı karşılaştırma anahtarı. supabase/functions/transkript-dogrula/ayristir.ts içindeki dersAnahtar ile AYNI olmalı. */
function dersAnahtar(ad: string): string {
  return ad.toLocaleUpperCase("tr-TR")
    .replace(/Ç/g, "C").replace(/Ğ/g, "G").replace(/İ/g, "I").replace(/Ö/g, "O").replace(/Ş/g, "S").replace(/Ü/g, "U")
    .replace(/\s+/g, " ").trim().replace(/^SEC\s*:\s*/, "");
}

/** PDF metnini dizin için sadeleştirir: kontrol karakterleri ve fazla boşluk atılır */
function sadelestir(metin: string): string {
  return metin.replace(/[\u0000-\u0008\u000B\u000C\u000E-\u001F]/g, " ")
    .replace(/[ \t]+/g, " ")
    .replace(/\s*\n\s*/g, "\n")
    .trim()
    .slice(0, MAX_METIN);
}

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: CORS });
  if (req.method !== "POST") return yanit({ hata: "Yalnızca POST" }, 405);

  const url = Deno.env.get("SUPABASE_URL")!;
  const anon = Deno.env.get("SUPABASE_ANON_KEY")!;
  const servis = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;

  // 1) Kullanıcı
  const yetki = req.headers.get("Authorization") ?? "";
  const kullaniciIstemcisi = createClient(url, anon, { global: { headers: { Authorization: yetki } } });
  const { data: kd, error: ke } = await kullaniciIstemcisi.auth.getUser();
  if (ke || !kd?.user) return yanit({ hata: "Oturum geçersiz, yeniden giriş yap" }, 401);
  const uid = kd.user.id;

  let govde: Record<string, unknown>;
  try {
    govde = await req.json();
  } catch {
    return yanit({ hata: "İstek okunamadı" }, 400);
  }

  const yol = typeof govde.dosya_yolu === "string" ? govde.dosya_yolu : "";
  if (!YOL_DESENI.test(yol) || yol.split("/")[0] !== uid) {
    return yanit({ hata: "Dosya yolu geçersiz" }, 400);
  }

  const admin = createClient(url, servis, { auth: { persistSession: false } });
  const reddet = async (mesaj: string, durum = 400) => {
    await admin.storage.from(BUCKET).remove([yol]); // geçersiz dosya Storage'da kalmasın
    return yanit({ hata: mesaj }, durum);
  };

  // Bir nota bağlı dosya için ikinci istek kabul edilmez; reddet() yayındaki notun PDF'ini silmesin
  const { data: bagli } = await admin.from("notlar").select("id").eq("dosya_yolu", yol).limit(1);
  if (bagli && bagli.length > 0) return yanit({ hata: "Bu dosya zaten bir nota bağlı" }, 409);

  // Sürüm 9: her paylaşımda kullanım koşulları ve doğruluk beyanı kabul edilir (eski sürümler bu alanı göndermez)
  if (govde.kosul_kabul !== true) {
    return await reddet("Paylaşmak için kullanım koşullarını kabul etmelisin. Uygulamayı Play Store'dan güncelle.", 400);
  }

  // 2) Künye
  const kh = kunyeHatasi(govde);
  if (kh) return await reddet(kh);

  const { data: profil } = await admin.from("profiller").select("bolum_id").eq("id", uid).maybeSingle();
  if (!profil) return await reddet("Profil bilgin eksik. Çıkış yapıp aynı e-posta ile Kayıt ol'u yeniden dene.");

  // 2b) Hafta 6: transkript doğrulaması
  const eposta = (kd.user.email ?? "").toLowerCase();
  const { data: izinli } = await admin.from("izinli_epostalar").select("eposta").eq("eposta", eposta).maybeSingle();
  let dogrulanmis = false;
  if (!izinli) {
    const { data: dogrulama } = await admin.from("transkript_dogrulamalari").select("owner_id").eq("owner_id", uid).maybeSingle();
    if (dogrulama) {
      const { data: dersler } = await admin.from("dogrulanmis_dersler").select("ders_adi, harf_notu").eq("owner_id", uid);
      const aranan = dersAnahtar(govde.ders_adi as string);
      const eslesen = (dersler ?? []).some((d) => dersAnahtar(d.ders_adi) === aranan && d.harf_notu === govde.harf_notu);
      if (!eslesen) return await reddet("Seçtiğin ders ve harf notu transkriptinde yok. Dersi transkriptinden gelen listeden seç.");
      dogrulanmis = true;
    } else {
      const { data: ayar } = await admin.from("sunucu_ayarlari").select("deger").eq("anahtar", "transkript_zorunlu").maybeSingle();
      if (ayar?.deger === "true") return await reddet("Not paylaşmak için önce transkriptini doğrulaman gerekiyor.", 403);
    }
  }

  // 3) PDF'in içi
  const { data: blob, error: ie } = await admin.storage.from(BUCKET).download(yol);
  if (ie || !blob) return yanit({ hata: "Yüklenen dosya sunucuda bulunamadı" }, 400);
  if (blob.size > MAX_BAYT) return await reddet("PDF en çok 10 MB olabilir");
  const baytlar = new Uint8Array(await blob.arrayBuffer());
  const imza = new TextDecoder().decode(baytlar.subarray(0, 5));
  if (imza !== "%PDF-") return await reddet("Dosya PDF değil (sunucu denetimi)");

  // Sürüm 9: aynı dosya ikinci kez paylaşılamaz (başkasının notunu indirip kendi notu gibi yüklemek).
  // Özet, PDF okuyucuya verilmeden önce alınır; okuyucu bayt dizisini devralabilir.
  const ozet = Array.from(new Uint8Array(await crypto.subtle.digest("SHA-256", baytlar)))
    .map((b) => b.toString(16).padStart(2, "0")).join("");
  const { data: ayni } = await admin.from("notlar").select("id").eq("dosya_ozeti", ozet).neq("durum", "reddedildi").limit(1);
  if (ayni && ayni.length > 0) return await reddet("Bu PDF daha önce paylaşılmış. Kendi hazırladığın notu yükle.", 409);

  let sayfa = 0;
  let metin = "";
  try {
    const pdf = await getDocumentProxy(baytlar);
    sayfa = pdf.numPages;
    if (sayfa < 1) return await reddet("PDF'te sayfa yok");
    if (sayfa > MAX_SAYFA) return await reddet(`PDF ${sayfa} sayfa; en çok ${MAX_SAYFA} sayfa yüklenebilir`);
    // 4) Metin (taranmış PDF'te boş çıkar; bu bir hata değildir)
    try {
      const { text } = await extractText(pdf, { mergePages: true });
      metin = sadelestir(Array.isArray(text) ? text.join("\n") : text);
    } catch {
      metin = "";
    }
  } catch (e) {
    const ad = (e as { name?: string })?.name ?? "";
    if (ad === "PasswordException") return await reddet("Şifreli PDF yüklenemez");
    return await reddet("PDF açılamadı; dosya bozuk olabilir");
  }

  // 5) Kayıt
  const { data: not, error: ye } = await admin.from("notlar").insert({
    owner_id: uid,
    bolum_id: profil.bolum_id,
    ders_adi: (govde.ders_adi as string).trim(),
    hoca_adi: (govde.hoca_adi as string).trim(),
    donem: normalDonem(govde.donem as string),
    harf_notu: govde.harf_notu,
    harf_notu_beyan: !dogrulanmis,
    baslik: (govde.baslik as string).trim(),
    sayfa_sayisi: sayfa,
    hedef_alt_donem: (govde.hedef_alt_donem as string).trim(),
    anonim: true,
    dosya_yolu: yol,
    aciklama: typeof govde.aciklama === "string" && govde.aciklama.trim() ? govde.aciklama.trim() : null,
    icerik: metin || null,
    dosya_ozeti: ozet,
    kosul_zamani: new Date().toISOString(),
    durum: "bekliyor", // onaylayan bakmadan kimseye görünmez
  }).select(SECILEN).single();

  if (ye?.code === "23505") return await reddet("Bu PDF daha önce paylaşılmış. Kendi hazırladığın notu yükle.", 409);
  if (ye || !not) return await reddet("Not kaydedilemedi", 500);
  return yanit(not, 201);
});
