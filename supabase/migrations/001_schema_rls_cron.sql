-- Vidya Path (विद्या पथ) — Complete Supabase Schema, Zero-Trust RLS & pg_cron Schedules
-- Includes all 12 tables with medium ('hi'|'en'), syllabus_edition ('ncf_new'|'existing_2027'), dynamic exam_year & 10-year PYQ

CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE EXTENSION IF NOT EXISTS pg_cron;

-- 1. profiles (two distinct names: private real_name + result-only study_name; UNIQUE phone_number)
CREATE TABLE IF NOT EXISTS public.profiles (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid UNIQUE NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  phone_number text UNIQUE NOT NULL,
  real_name text NOT NULL,
  study_name text NOT NULL,
  board text NOT NULL CHECK (board IN ('BSEB', 'UPMSP', 'MPBSE')),
  class_level int NOT NULL CHECK (class_level BETWEEN 5 AND 12),
  medium text NOT NULL DEFAULT 'hi' CHECK (medium IN ('hi', 'en')),
  syllabus_edition text NOT NULL DEFAULT 'ncf_new' CHECK (syllabus_edition IN ('ncf_new', 'existing_2027')),
  exam_year int NOT NULL DEFAULT 2027,
  referral_code text UNIQUE NOT NULL,
  verified_installs int NOT NULL DEFAULT 0,
  ai_pass_expires_at timestamptz,
  is_admin boolean NOT NULL DEFAULT false,
  created_at timestamptz NOT NULL DEFAULT now()
);

-- 2. chapters
CREATE TABLE IF NOT EXISTS public.chapters (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  board text NOT NULL CHECK (board IN ('BSEB', 'UPMSP', 'MPBSE')),
  class_level int NOT NULL CHECK (class_level BETWEEN 5 AND 12),
  subject text NOT NULL,
  chapter_number int NOT NULL,
  title text NOT NULL,
  syllabus_edition text NOT NULL CHECK (syllabus_edition IN ('ncf_new', 'existing_2027')),
  exam_year int NOT NULL DEFAULT 2027,
  medium text NOT NULL DEFAULT 'hi' CHECK (medium IN ('hi', 'en')),
  content_json jsonb NOT NULL DEFAULT '{}'::jsonb,
  formula_notes_json jsonb NOT NULL DEFAULT '[]'::jsonb,
  source_url text DEFAULT 'https://ncert.nic.in/textbook.php',
  is_free_default boolean NOT NULL DEFAULT false,
  created_at timestamptz NOT NULL DEFAULT now()
);

-- 3. guess_sheets (Last 10-year PYQ + Model Set + Important Q&A Combined Guess Paper for ALL classes 5-12)
CREATE TABLE IF NOT EXISTS public.guess_sheets (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  board text NOT NULL CHECK (board IN ('BSEB', 'UPMSP', 'MPBSE')),
  class_level int NOT NULL CHECK (class_level BETWEEN 5 AND 12),
  subject text NOT NULL,
  syllabus_edition text NOT NULL DEFAULT 'existing_2027' CHECK (syllabus_edition IN ('ncf_new', 'existing_2027')),
  exam_year int NOT NULL DEFAULT 2027,
  medium text NOT NULL DEFAULT 'hi' CHECK (medium IN ('hi', 'en')),
  questions_json jsonb NOT NULL DEFAULT '[]'::jsonb,
  updated_at timestamptz NOT NULL DEFAULT now()
);

-- 4. tests (monthly, annual, chapter — NO public leaderboard!)
CREATE TABLE IF NOT EXISTS public.tests (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  test_number text NOT NULL,
  test_type text NOT NULL CHECK (test_type IN ('chapter_test', 'monthly_test', 'annual_test')),
  board text NOT NULL CHECK (board IN ('BSEB', 'UPMSP', 'MPBSE')),
  class_level int NOT NULL CHECK (class_level BETWEEN 5 AND 12),
  subject text NOT NULL,
  syllabus_edition text NOT NULL CHECK (syllabus_edition IN ('ncf_new', 'existing_2027')),
  exam_year int NOT NULL DEFAULT 2027,
  medium text NOT NULL DEFAULT 'hi' CHECK (medium IN ('hi', 'en')),
  questions_json jsonb NOT NULL DEFAULT '[]'::jsonb,
  total_marks int NOT NULL DEFAULT 0,
  created_at timestamptz NOT NULL DEFAULT now()
);

-- 5. test_attempts (auto-saved without Submit; study_name snapshot only, never real_name/phone_number)
CREATE TABLE IF NOT EXISTS public.test_attempts (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  test_id uuid NOT NULL REFERENCES public.tests(id) ON DELETE CASCADE,
  test_number text NOT NULL,
  subject text NOT NULL,
  study_name_snapshot text NOT NULL,
  status text NOT NULL DEFAULT 'in_progress' CHECK (status IN ('in_progress', 'completed')),
  obtained_marks numeric NOT NULL DEFAULT 0,
  correct_count int NOT NULL DEFAULT 0,
  wrong_count int NOT NULL DEFAULT 0,
  medium text NOT NULL DEFAULT 'hi' CHECK (medium IN ('hi', 'en')),
  updated_at timestamptz NOT NULL DEFAULT now(),
  UNIQUE (user_id, test_id)
);

-- 6. test_answers (auto-saved per question)
CREATE TABLE IF NOT EXISTS public.test_answers (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  attempt_id uuid NOT NULL REFERENCES public.test_attempts(id) ON DELETE CASCADE,
  question_id text NOT NULL,
  selected_option int,
  written_answer text,
  is_correct boolean DEFAULT false,
  marks_awarded numeric DEFAULT 0,
  medium text NOT NULL DEFAULT 'hi' CHECK (medium IN ('hi', 'en')),
  saved_at timestamptz NOT NULL DEFAULT now(),
  UNIQUE (attempt_id, question_id)
);

-- 7. doubt_cache (shared read cache written server-side by solve-doubt Edge Function)
CREATE TABLE IF NOT EXISTS public.doubt_cache (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  normalized_question text UNIQUE NOT NULL,
  board text NOT NULL,
  class_level int NOT NULL,
  syllabus_edition text NOT NULL,
  medium text NOT NULL DEFAULT 'hi' CHECK (medium IN ('hi', 'en')),
  answer_markdown text NOT NULL,
  provider_used text NOT NULL,
  created_at timestamptz NOT NULL DEFAULT now()
);

-- 8. ai_jobs (100% automatic background engine)
CREATE TABLE IF NOT EXISTS public.ai_jobs (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  job_type text NOT NULL CHECK (job_type IN ('chapter_notes', 'monthly_test', 'annual_test', 'guess_sheet_2027')),
  board text NOT NULL CHECK (board IN ('BSEB', 'UPMSP', 'MPBSE')),
  class_level int NOT NULL CHECK (class_level BETWEEN 5 AND 12),
  subject text NOT NULL,
  syllabus_edition text NOT NULL CHECK (syllabus_edition IN ('ncf_new', 'existing_2027')),
  medium text NOT NULL DEFAULT 'hi' CHECK (medium IN ('hi', 'en')),
  status text NOT NULL DEFAULT 'pending' CHECK (status IN ('pending', 'processing', 'published', 'failed')),
  retry_count int NOT NULL DEFAULT 0 CHECK (retry_count <= 3),
  verification_note text,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);

-- 9. ad_unlocks (server-issued 24-hour unlock only)
CREATE TABLE IF NOT EXISTS public.ad_unlocks (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  item_key text NOT NULL,
  item_type text NOT NULL CHECK (item_type IN ('chapter', 'pdf', 'guess_sheet', 'test')),
  medium text NOT NULL DEFAULT 'hi' CHECK (medium IN ('hi', 'en')),
  expires_at timestamptz NOT NULL,
  created_at timestamptz NOT NULL DEFAULT now(),
  UNIQUE (user_id, item_key)
);

-- 10. upi_payments (zero-fee direct UPI with unique paise & UNIQUE 12-digit utr_number)
CREATE TABLE IF NOT EXISTS public.upi_payments (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  class_level int NOT NULL CHECK (class_level BETWEEN 5 AND 12),
  base_amount numeric(10,2) NOT NULL,
  unique_paise int NOT NULL,
  exact_amount numeric(10,2) NOT NULL,
  utr_number text UNIQUE,
  status text NOT NULL DEFAULT 'pending' CHECK (status IN ('pending', 'verified', 'rejected')),
  medium text NOT NULL DEFAULT 'hi' CHECK (medium IN ('hi', 'en')),
  created_at timestamptz NOT NULL DEFAULT now(),
  verified_at timestamptz
);

-- 11. subscriptions (365-day course unlock per class)
CREATE TABLE IF NOT EXISTS public.subscriptions (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid UNIQUE NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  class_level int NOT NULL CHECK (class_level BETWEEN 5 AND 12),
  amount_paid numeric(10,2) NOT NULL,
  utr_number text UNIQUE NOT NULL,
  starts_at timestamptz NOT NULL DEFAULT now(),
  expires_at timestamptz NOT NULL,
  medium text NOT NULL DEFAULT 'hi' CHECK (medium IN ('hi', 'en'))
);

-- 12. referrals (one referral per unique device/phone)
CREATE TABLE IF NOT EXISTS public.referrals (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  referrer_user_id uuid NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
  referred_phone text UNIQUE NOT NULL,
  device_hash text UNIQUE NOT NULL,
  is_verified boolean NOT NULL DEFAULT false,
  reward_granted boolean NOT NULL DEFAULT false,
  medium text NOT NULL DEFAULT 'hi' CHECK (medium IN ('hi', 'en')),
  created_at timestamptz NOT NULL DEFAULT now()
);

-- Enable Row Level Security (RLS) on ALL 12 tables
ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.chapters ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.guess_sheets ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.tests ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.test_attempts ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.test_answers ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.doubt_cache ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.ai_jobs ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.ad_unlocks ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.upi_payments ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.subscriptions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.referrals ENABLE ROW LEVEL SECURITY;

-- Strict zero-trust RLS policies (auth.uid() = user_id)
CREATE POLICY profiles_self ON public.profiles FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);
CREATE POLICY chapters_read_auth ON public.chapters FOR SELECT USING (auth.role() = 'authenticated');
CREATE POLICY guess_sheets_read_auth ON public.guess_sheets FOR SELECT USING (auth.role() = 'authenticated');
CREATE POLICY tests_read_auth ON public.tests FOR SELECT USING (auth.role() = 'authenticated');
CREATE POLICY test_attempts_self ON public.test_attempts FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);
CREATE POLICY test_answers_self ON public.test_answers FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);
CREATE POLICY doubt_cache_read_auth ON public.doubt_cache FOR SELECT USING (auth.role() = 'authenticated');
CREATE POLICY ai_jobs_admin_read ON public.ai_jobs FOR SELECT USING (
  EXISTS (SELECT 1 FROM public.profiles p WHERE p.user_id = auth.uid() AND p.is_admin = true)
);
CREATE POLICY ad_unlocks_self_read ON public.ad_unlocks FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY upi_payments_self_read ON public.upi_payments FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY subscriptions_self_read ON public.subscriptions FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY referrals_self_read ON public.referrals FOR SELECT USING (auth.uid() = referrer_user_id);

-- pg_cron schedules (auto-queue jobs)
-- 1st of every month: Monthly Test jobs
SELECT cron.schedule(
  'monthly_test_queue',
  '0 2 1 * *',
  $$
    INSERT INTO public.ai_jobs (job_type, board, class_level, subject, syllabus_edition)
    SELECT 'monthly_test', b.board, c.lvl, 'विज्ञान',
      CASE WHEN c.lvl <= 9 THEN 'ncf_new' ELSE 'existing_2027' END
    FROM (VALUES ('BSEB'), ('UPMSP'), ('MPBSE')) AS b(board)
    CROSS JOIN generate_series(5, 12) AS c(lvl);
  $$
);

-- Every Sunday: All Classes (5-12) Combined Guess Paper (10-Year PYQ + Model Set + Important, yearly auto-pattern)
SELECT cron.schedule(
  'weekly_guess_sheet_auto',
  '0 3 * * 0',
  $$
    INSERT INTO public.ai_jobs (job_type, board, class_level, subject, syllabus_edition)
    SELECT 'guess_sheet_2027', b.board, c.lvl, 'विज्ञान',
      CASE WHEN c.lvl <= 9 THEN 'ncf_new' ELSE 'existing_2027' END
    FROM (VALUES ('BSEB'), ('UPMSP'), ('MPBSE')) AS b(board)
    CROSS JOIN generate_series(5, 12) AS c(lvl);
  $$
);

-- 60 days before annual exams (example: Dec 15 yearly)
SELECT cron.schedule(
  'annual_test_60d_before',
  '0 4 15 12 *',
  $$
    INSERT INTO public.ai_jobs (job_type, board, class_level, subject, syllabus_edition)
    SELECT 'annual_test', b.board, c.lvl, 'सभी मुख्य विषय',
      CASE WHEN c.lvl <= 9 THEN 'ncf_new' ELSE 'existing_2027' END
    FROM (VALUES ('BSEB'), ('UPMSP'), ('MPBSE')) AS b(board)
    CROSS JOIN generate_series(5, 12) AS c(lvl);
  $$
);
