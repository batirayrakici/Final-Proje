// Hafta 6: transkript doğrulaması.
//
// Uygulama transkript PDF'ini (base64) bu fonksiyona yollar. Dosya Storage'a YAZILMAZ, diske de yazılmaz:
// bellekte okunur, dersler ve harf notları çıkarılır, dosya atılır. Saklanan tek şey
//   - dogrulanmis_dersler: "bu kullanıcı şu dersi şu harfle almış"
//   - transkript_dogrulamalari: okul adı + HMAC(okul + öğrenci no) (aynı transkriptin başka hesaba kullanılmasını önler)
// Ad, T.C. kimlik no ve okul numarası saklanmaz, günlüğe yazılmaz.
//
// Sınır: bu kontrol belgenin iç tutarlılığına bakar (harf ↔ katsayı, e-posta ↔ üniversite, tekrar kullanım).
// Sahte düzenlenmiş bir PDF'i kesin olarak yakalayamaz; e-Devlet barkodunu doğrulayan resmi bir API yoktur.

import { createClient } from "jsr:@supabase/supabase-js@2";
import { getDocumentProxy } from "npm:unpdf@0.12.1";
import { ayristir, gorunenAd, numaraUyumu, okulUyumlu, type Sayfa } from "./ayristir.ts";

const MAX_BAYT = 2 * 1024 * 1024;
const MAX_SAYFA = 10;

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

async function ozet(anahtar: string, metin: string): Promise<string> {
  const k = await crypto.subtle.importKey("raw", new TextEncoder().encode(anahtar),
    { name: "HMAC", hash: "SHA-256" }, false, ["sign"]);
  const imza = await crypto.subtle.sign("HMAC", k, new TextEncoder().encode(metin));
  return Array.from(new Uint8Array(imza)).map((b) => b.toString(16).padStart(2, "0")).join("");
}

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: CORS });
  if (req.method !== "POST") return yanit({ hata: "Yalnızca POST" }, 405);

  const url = Deno.env.get("SUPABASE_URL")!;
  const anon = Deno.env.get("SUPABASE_ANON_KEY")!;
  const servis = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;

  const yetki = req.headers.get("Authorization") ?? "";
  const kullaniciIstemcisi = createClient(url, anon, { global: { headers: { Authorization: yetki } } });
  const { data: kd, error: ke } = await kullaniciIstemcisi.auth.getUser();
  if (ke || !kd?.user) return yanit({ hata: "Oturum geçersiz, yeniden giriş yap" }, 401);
  const uid = kd.user.id;
  const eposta = (kd.user.email ?? "").toLowerCase();

  let govde: Record<string, unknown>;
  try {
    govde = await req.json();
  } catch {
    return yanit({ hata: "İstek okunamadı" }, 400);
  }
  if (govde.riza !== true) return yanit({ hata: "Devam etmek için açık rızanı onaylaman gerekiyor" }, 400);

  const b64 = typeof govde.pdf_base64 === "string" ? govde.pdf_base64 : "";
  if (!b64 || b64.length > Math.ceil(MAX_BAYT * 4 / 3) + 8) return yanit({ hata: "Dosya yok ya da 2 MB'dan büyük" }, 400);
  let baytlar: Uint8Array;
  try {
    baytlar = Uint8Array.from(atob(b64), (c) => c.charCodeAt(0));
  } catch {
    return yanit({ hata: "Dosya okunamadı" }, 400);
  }
  if (baytlar.length > MAX_BAYT) return yanit({ hata: "Dosya en çok 2 MB olabilir" }, 400);
  if (new TextDecoder().decode(baytlar.subarray(0, 5)) !== "%PDF-") return yanit({ hata: "Dosya PDF değil" }, 400);

  // PDF'in hücreleri konumlarıyla okunur
  let sayfalar: Sayfa[];
  try {
    const pdf = await getDocumentProxy(baytlar);
    if (pdf.numPages > MAX_SAYFA) return yanit({ hata: `Belge ${pdf.numPages} sayfa; transkript en çok ${MAX_SAYFA} sayfa olabilir` }, 400);
    sayfalar = [];
    for (let i = 1; i <= pdf.numPages; i++) {
      const sayfa = await pdf.getPage(i);
      const vp = sayfa.getViewport({ scale: 1 });
      const tc = await sayfa.getTextContent();
      sayfalar.push({
        genislik: vp.width,
        // deno-lint-ignore no-explicit-any
        ogeler: tc.items.filter((o: any) => "str" in o).map((o: any) => ({ s: o.str, x: o.transform[4], y: o.transform[5] })),
      });
    }
  } catch (e) {
    const ad = (e as { name?: string })?.name ?? "";
    if (ad === "PasswordException") return yanit({ hata: "Şifreli PDF okunamaz" }, 400);
    return yanit({ hata: "PDF açılamadı; dosya bozuk olabilir" }, 400);
  }

  let belge;
  try {
    belge = ayristir(sayfalar);
  } catch (e) {
    return yanit({
      hata: `${(e as Error).message}. Okulundan aldığın "Öğrenci Not Durum Belgesi" PDF'ini yükle (metin içeren, taranmamış).`,
    }, 422);
  }
  if (!okulUyumlu(eposta, belge.universite)) {
    return yanit({ hata: "Belgedeki üniversite, kayıt olduğun okul e-postasıyla uyuşmuyor" }, 422);
  }
  if (numaraUyumu(eposta, belge.ogrenciNo) === "farkli") {
    return yanit({ hata: "Belgedeki öğrenci numarası okul e-postandaki numarayla aynı değil. Kendi transkriptini yükle." }, 422);
  }

  const admin = createClient(url, servis, { auth: { persistSession: false } });

  // Aynı transkript başka bir hesapta kullanıldıysa reddedilir (öğrenci no saklanmaz, yalnızca özeti)
  const kimlik = await ozet(servis, `${belge.universite}|${belge.ogrenciNo}`);
  const { data: varOlan } = await admin.from("transkript_dogrulamalari").select("owner_id")
    .eq("kimlik_ozeti", kimlik).maybeSingle();
  if (varOlan && varOlan.owner_id !== uid) {
    return yanit({ hata: "Bu transkript başka bir hesapla zaten doğrulanmış" }, 409);
  }

  const dersler = belge.dersler.map((d) => ({
    owner_id: uid,
    ders_kodu: d.kod,
    ders_adi: gorunenAd(d.ad).slice(0, 60),
    harf_notu: d.harf,
  }));

  // Yeniden doğrulama: eski satırlar silinip yenileri yazılır
  await admin.from("dogrulanmis_dersler").delete().eq("owner_id", uid);
  const { error: de } = await admin.from("dogrulanmis_dersler").insert(dersler);
  if (de) return yanit({ hata: "Dersler kaydedilemedi" }, 500);
  const { error: te } = await admin.from("transkript_dogrulamalari").upsert({
    owner_id: uid,
    universite: belge.universite,
    kimlik_ozeti: kimlik,
    ders_sayisi: dersler.length,
    dogrulama_zamani: new Date().toISOString(),
  });
  if (te) {
    await admin.from("dogrulanmis_dersler").delete().eq("owner_id", uid);
    return yanit({ hata: "Doğrulama kaydedilemedi" }, 500);
  }

  return yanit({
    universite: belge.universite,
    dersler: dersler.map((d) => ({ ders_kodu: d.ders_kodu, ders_adi: d.ders_adi, harf_notu: d.harf_notu })),
  });
});
