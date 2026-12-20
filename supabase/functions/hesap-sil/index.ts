// Hafta 6: hesabı silme (Google Play: hesap açtıran uygulamada uygulama içi silme yolu şart).
//
// Yalnızca ÇAĞIRANIN KENDİ hesabı silinir: kimlik, JWT'den sunucuda çıkarılır; istekte kullanıcı kimliği
// alınmaz. Sırasıyla:
//   1) Kullanıcının Storage'daki tüm PDF'leri ("<uid>/…") silinir
//   2) auth.users satırı silinir -> ON DELETE CASCADE ile profiller, notlar, dogrulanmis_dersler,
//      transkript_dogrulamalari satırları da silinir
// Günlüğe kimlik, e-posta ya da dosya adı yazılmaz.

import { createClient } from "jsr:@supabase/supabase-js@2";

const BUCKET = "not-dosyalari";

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

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: CORS });
  if (req.method !== "POST") return yanit({ hata: "Yalnızca POST" }, 405);

  const url = Deno.env.get("SUPABASE_URL")!;
  const anon = Deno.env.get("SUPABASE_ANON_KEY")!;
  const servis = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;

  const kullaniciIstemcisi = createClient(url, anon, {
    global: { headers: { Authorization: req.headers.get("Authorization") ?? "" } },
  });
  const { data: kd, error: ke } = await kullaniciIstemcisi.auth.getUser();
  if (ke || !kd?.user) return yanit({ hata: "Oturum geçersiz, yeniden giriş yap" }, 401);
  const uid = kd.user.id;

  let govde: Record<string, unknown> = {};
  try {
    govde = await req.json();
  } catch { /* boş gövde: onay eksik sayılır */ }
  if (govde.onay !== true) return yanit({ hata: "Silmeyi onaylaman gerekiyor" }, 400);

  const yonetici = createClient(url, servis, { auth: { persistSession: false } });

  // 1) Storage: kullanıcının klasörü. Sayfalayarak listele, 100'erli sil.
  let silinen = 0;
  for (let tur = 0; tur < 50; tur++) {
    const { data: dosyalar, error: le } = await yonetici.storage.from(BUCKET).list(uid, { limit: 100 });
    if (le) return yanit({ hata: "Dosyalar silinemedi, tekrar dene" }, 500);
    if (!dosyalar || dosyalar.length === 0) break;
    const yollar = dosyalar.map((d) => `${uid}/${d.name}`);
    const { error: se } = await yonetici.storage.from(BUCKET).remove(yollar);
    if (se) return yanit({ hata: "Dosyalar silinemedi, tekrar dene" }, 500);
    silinen += yollar.length;
  }

  // 2) Hesap (+ CASCADE ile tüm satırlar)
  const { error: de } = await yonetici.auth.admin.deleteUser(uid);
  if (de) return yanit({ hata: "Hesap silinemedi, tekrar dene" }, 500);

  return yanit({ tamam: true, silinen_dosya: silinen });
});
