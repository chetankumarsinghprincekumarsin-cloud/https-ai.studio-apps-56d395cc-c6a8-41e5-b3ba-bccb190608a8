// Supabase Edge Function: solve-doubt
// Checks doubt_cache first; calls Gemini API with automatic Groq API failover.
// Secrets live ONLY in Supabase Edge Function Secrets (GEMINI_API_KEY, GROQ_API_KEY).
import { serve } from "https://deno.land/std@0.224.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

serve(async (req) => {
  if (req.method !== "POST") return new Response("Method not allowed", { status: 405 });
  const { question, board, class_level, syllabus_edition = "existing_2027", medium = "hi" } = await req.json();
  const normalized = String(question || "").trim().toLowerCase();
  if (!normalized) return new Response(JSON.stringify({ error: "Empty question" }), { status: 400 });

  const supabase = createClient(
    Deno.env.get("SUPABASE_URL")!,
    Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!,
  );

  // 1. Instant cache check
  const { data: cached } = await supabase
    .from("doubt_cache")
    .select("answer_markdown, provider_used")
    .eq("normalized_question", normalized)
    .eq("board", board)
    .eq("class_level", class_level)
    .maybeSingle();

  if (cached) {
    return new Response(JSON.stringify({ answer: cached.answer_markdown, provider: "cache" }), {
      headers: { "Content-Type": "application/json" },
    });
  }

  const prompt = `बोर्ड: ${board}, कक्षा: ${class_level}, सिलेबस: ${syllabus_edition} (2027), हिंदी मीडियम NCERT।
सवाल: ${question}
सरल हिंदी में (1) सीधा उत्तर, (2) बिंदुवार व्याख्या, (3) सूत्र/उदाहरण और (4) मुख्य कीवर्ड्स लिखें।`;

  let answer = "";
  let provider = "gemini";

  // 2. Gemini API primary
  try {
    const geminiKey = Deno.env.get("GEMINI_API_KEY");
    const r = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${geminiKey}`,
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ contents: [{ parts: [{ text: prompt }] }] }),
      },
    );
    if (!r.ok) throw new Error(`Gemini HTTP ${r.status}`);
    const j = await r.json();
    answer = j?.candidates?.[0]?.content?.parts?.[0]?.text ?? "";
  } catch (_err) {
    // 3. Automatic failover to Groq API
    provider = "groq";
    const groqKey = Deno.env.get("GROQ_API_KEY");
    const r = await fetch("https://api.groq.com/openai/v1/chat/completions", {
      method: "POST",
      headers: { "Content-Type": "application/json", Authorization: `Bearer ${groqKey}` },
      body: JSON.stringify({
        model: "llama-3.3-70b-versatile",
        messages: [{ role: "user", content: prompt }],
      }),
    });
    const j = await r.json();
    answer = j?.choices?.[0]?.message?.content ?? "";
  }

  if (answer) {
    await supabase.from("doubt_cache").upsert({
      normalized_question: normalized,
      board,
      class_level,
      syllabus_edition,
      medium,
      answer_markdown: answer,
      provider_used: provider,
    });
  }

  return new Response(JSON.stringify({ answer, provider }), {
    headers: { "Content-Type": "application/json" },
  });
});
