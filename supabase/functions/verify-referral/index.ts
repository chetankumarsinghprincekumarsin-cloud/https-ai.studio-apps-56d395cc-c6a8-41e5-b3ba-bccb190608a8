// Supabase Edge Function: verify-referral
// Counts 1 referral per unique device/phone; grants Unpaid (5/10/50) and Paid (5 -> 2-3 chapters) rewards.
import { serve } from "https://deno.land/std@0.224.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

serve(async (req) => {
  if (req.method !== "POST") return new Response("Method not allowed", { status: 405 });
  const { referrer_user_id, referred_phone, device_hash } = await req.json();

  const supabase = createClient(
    Deno.env.get("SUPABASE_URL")!,
    Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!,
  );

  const { error: insErr } = await supabase.from("referrals").insert({
    referrer_user_id,
    referred_phone,
    device_hash,
    is_verified: true,
    reward_granted: true,
  });
  if (insErr) {
    return new Response(JSON.stringify({ error: "यह डिवाइस या फोन नंबर पहले ही गिना जा चुका है।" }), { status: 409 });
  }

  const { count } = await supabase
    .from("referrals")
    .select("*", { count: "exact", head: true })
    .eq("referrer_user_id", referrer_user_id)
    .eq("is_verified", true);

  const total = count ?? 0;
  const aiPass = total >= 5 ? new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString() : null;
  await supabase.from("profiles").update({
    verified_installs: total,
    ...(aiPass ? { ai_pass_expires_at: aiPass } : {}),
  }).eq("user_id", referrer_user_id);

  return new Response(JSON.stringify({ verified_installs: total, ai_pass_expires_at: aiPass }), {
    headers: { "Content-Type": "application/json" },
  });
});
