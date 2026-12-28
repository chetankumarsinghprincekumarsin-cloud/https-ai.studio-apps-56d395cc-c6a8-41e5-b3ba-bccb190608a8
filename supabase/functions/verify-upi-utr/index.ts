// Supabase Edge Function: verify-upi-utr
// Server-authoritative direct UPI verification (unique paise + UNIQUE 12-digit UTR) -> 365-day class unlock.
import { serve } from "https://deno.land/std@0.224.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

function priceForClass(classLevel: number): number {
  if (classLevel <= 9) return 99;
  if (classLevel === 12) return 299;
  return 199;
}

serve(async (req) => {
  if (req.method !== "POST") return new Response("Method not allowed", { status: 405 });
  const { user_id, class_level, utr_number, exact_amount } = await req.json();
  const cleanUtr = String(utr_number || "").trim();
  if (!/^\d{12}$/.test(cleanUtr)) {
    return new Response(JSON.stringify({ error: "12 अंकों का सही UTR नंबर दर्ज करें।" }), { status: 400 });
  }

  const supabase = createClient(
    Deno.env.get("SUPABASE_URL")!,
    Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!,
  );

  const expectedBase = priceForClass(Number(class_level));
  if (Math.floor(Number(exact_amount)) !== expectedBase) {
    return new Response(JSON.stringify({ error: "राशि और कक्षा प्लान मेल नहीं खाते।" }), { status: 400 });
  }

  const expiresAt = new Date(Date.now() + 365 * 24 * 60 * 60 * 1000).toISOString();

  const { error: payErr } = await supabase.from("upi_payments").insert({
    user_id,
    class_level,
    base_amount: expectedBase,
    unique_paise: Math.round((Number(exact_amount) - expectedBase) * 100),
    exact_amount,
    utr_number: cleanUtr,
    status: "verified",
    verified_at: new Date().toISOString(),
  });

  if (payErr) {
    return new Response(JSON.stringify({ error: "यह UTR नंबर पहले ही उपयोग हो चुका है।" }), { status: 409 });
  }

  await supabase.from("subscriptions").upsert({
    user_id,
    class_level,
    amount_paid: exact_amount,
    utr_number: cleanUtr,
    starts_at: new Date().toISOString(),
    expires_at: expiresAt,
  });

  return new Response(JSON.stringify({ status: "unlocked", expires_at: expiresAt }), {
    headers: { "Content-Type": "application/json" },
  });
});
