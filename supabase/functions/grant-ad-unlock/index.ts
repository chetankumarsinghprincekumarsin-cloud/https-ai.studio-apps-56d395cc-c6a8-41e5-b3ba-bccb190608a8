// Supabase Edge Function: grant-ad-unlock
// Server-authoritative 24-hour unlock after Rewarded Ad completion.
import { serve } from "https://deno.land/std@0.224.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

serve(async (req) => {
  if (req.method !== "POST") return new Response("Method not allowed", { status: 405 });
  const { user_id, item_key, item_type } = await req.json();
  if (!user_id || !item_key) return new Response(JSON.stringify({ error: "Missing fields" }), { status: 400 });

  const supabase = createClient(
    Deno.env.get("SUPABASE_URL")!,
    Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!,
  );

  const expiresAt = new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString();
  const { error } = await supabase.from("ad_unlocks").upsert({
    user_id,
    item_key,
    item_type,
    expires_at: expiresAt,
  });

  if (error) return new Response(JSON.stringify({ error: error.message }), { status: 500 });
  return new Response(JSON.stringify({ unlocked: true, expires_at: expiresAt }), {
    headers: { "Content-Type": "application/json" },
  });
});
