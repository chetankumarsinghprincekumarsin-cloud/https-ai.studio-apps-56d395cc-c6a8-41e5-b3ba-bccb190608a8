// Supabase Edge Function: run-ai-autopilot
// Picks 1 pending job, generates content, runs 2nd AI verification step, then sets status='published'.
import { serve } from "https://deno.land/std@0.224.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

serve(async () => {
  const supabase = createClient(
    Deno.env.get("SUPABASE_URL")!,
    Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!,
  );

  const { data: job } = await supabase
    .from("ai_jobs")
    .select("*")
    .eq("status", "pending")
    .lt("retry_count", 3)
    .order("created_at", { ascending: true })
    .limit(1)
    .maybeSingle();

  if (!job) return new Response(JSON.stringify({ message: "No pending jobs" }), { headers: { "Content-Type": "application/json" } });

  await supabase.from("ai_jobs").update({ status: "processing", updated_at: new Date().toISOString() }).eq("id", job.id);

  try {
    const geminiKey = Deno.env.get("GEMINI_API_KEY")!;
    const genRes = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${geminiKey}`,
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          contents: [{
            parts: [{
              text: `Generate Hindi medium NCERT ${job.job_type} JSON for board=${job.board}, class=${job.class_level}, subject=${job.subject}, syllabus_edition=${job.syllabus_edition}, exam_year=2027.`,
            }],
          }],
        }),
      },
    );
    const genJson = await genRes.json();
    const draft = genJson?.candidates?.[0]?.content?.parts?.[0]?.text ?? "";
    if (!draft) throw new Error("Empty generation output");

    // 2nd AI verification step
    const verRes = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${geminiKey}`,
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          contents: [{
            parts: [{
              text: `Verify board pattern (${job.board}), 2027 syllabus_edition (${job.syllabus_edition}), MCQ accuracy, and Handwritten copy readability. Reply PASS if valid:\n${draft.slice(0, 1200)}`,
            }],
          }],
        }),
      },
    );
    const verText = (await verRes.json())?.candidates?.[0]?.content?.parts?.[0]?.text ?? "";
    const passed = verText.toUpperCase().includes("PASS");

    await supabase.from("ai_jobs").update({
      status: passed ? "published" : "failed",
      verification_note: verText.slice(0, 240),
      retry_count: passed ? job.retry_count : job.retry_count + 1,
      updated_at: new Date().toISOString(),
    }).eq("id", job.id);

    return new Response(JSON.stringify({ id: job.id, status: passed ? "published" : "failed" }), {
      headers: { "Content-Type": "application/json" },
    });
  } catch (e) {
    const nextRetry = job.retry_count + 1;
    await supabase.from("ai_jobs").update({
      status: nextRetry >= 3 ? "failed" : "pending",
      retry_count: nextRetry,
      verification_note: String(e).slice(0, 240),
      updated_at: new Date().toISOString(),
    }).eq("id", job.id);
    return new Response(JSON.stringify({ error: String(e) }), { status: 500 });
  }
});
