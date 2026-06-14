-- ==========================================
-- GAMETERACT Supabase Database Schema
-- Run this in Supabase Dashboard → SQL Editor
-- Safe to run multiple times (idempotent)
-- ==========================================

-- 1. USERS (profiles)
CREATE TABLE IF NOT EXISTS public.users (
    uid UUID PRIMARY KEY DEFAULT auth.uid(),
    gamer_tag TEXT NOT NULL DEFAULT '',
    platform TEXT NOT NULL DEFAULT 'PC',
    top_games TEXT[] DEFAULT '{}',
    aggression REAL DEFAULT 0.5,
    teamwork REAL DEFAULT 0.5,
    strategy REAL DEFAULT 0.5,
    bio TEXT DEFAULT '',
    avatar_url TEXT,
    created_at BIGINT DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

ALTER TABLE public.users ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users can read all profiles" ON public.users;
CREATE POLICY "Users can read all profiles"
    ON public.users FOR SELECT
    USING (true);

DROP POLICY IF EXISTS "Users can insert own profile" ON public.users;
CREATE POLICY "Users can insert own profile"
    ON public.users FOR INSERT
    WITH CHECK (auth.uid() = uid);

DROP POLICY IF EXISTS "Users can update own profile" ON public.users;
CREATE POLICY "Users can update own profile"
    ON public.users FOR UPDATE
    USING (auth.uid() = uid);


-- 2. SWIPES
CREATE TABLE IF NOT EXISTS public.swipes (
    id TEXT PRIMARY KEY,
    swiper_id UUID REFERENCES public.users(uid) NOT NULL,
    swiped_id UUID REFERENCES public.users(uid) NOT NULL,
    action TEXT NOT NULL CHECK (action IN ('LEFT', 'RIGHT')),
    timestamp BIGINT DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT,
    UNIQUE(swiper_id, swiped_id)
);

ALTER TABLE public.swipes ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users can read own swipes" ON public.swipes;
CREATE POLICY "Users can read own swipes"
    ON public.swipes FOR SELECT
    USING (auth.uid() = swiper_id);

DROP POLICY IF EXISTS "Users can insert own swipes" ON public.swipes;
CREATE POLICY "Users can insert own swipes"
    ON public.swipes FOR INSERT
    WITH CHECK (auth.uid() = swiper_id);


-- 3. MATCHES
CREATE TABLE IF NOT EXISTS public.matches (
    match_id TEXT PRIMARY KEY,
    user_ids UUID[] NOT NULL,
    matched_at BIGINT DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT,
    last_message TEXT
);

ALTER TABLE public.matches ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users can read own matches" ON public.matches;
CREATE POLICY "Users can read own matches"
    ON public.matches FOR SELECT
    USING (auth.uid() = ANY(user_ids));

DROP POLICY IF EXISTS "Users can insert matches" ON public.matches;
CREATE POLICY "Users can insert matches"
    ON public.matches FOR INSERT
    WITH CHECK (auth.uid() = ANY(user_ids));

DROP POLICY IF EXISTS "Users can update own matches" ON public.matches;
CREATE POLICY "Users can update own matches"
    ON public.matches FOR UPDATE
    USING (auth.uid() = ANY(user_ids));


-- 4. MESSAGES
CREATE TABLE IF NOT EXISTS public.messages (
    id TEXT PRIMARY KEY,
    match_id TEXT REFERENCES public.matches(match_id) NOT NULL,
    sender_id UUID REFERENCES public.users(uid) NOT NULL,
    text TEXT NOT NULL,
    timestamp BIGINT DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

ALTER TABLE public.messages ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users can read messages in own matches" ON public.messages;
CREATE POLICY "Users can read messages in own matches"
    ON public.messages FOR SELECT
    USING (
        EXISTS (
            SELECT 1 FROM public.matches
            WHERE matches.match_id = messages.match_id
            AND auth.uid() = ANY(matches.user_ids)
        )
    );

DROP POLICY IF EXISTS "Users can send messages in own matches" ON public.messages;
CREATE POLICY "Users can send messages in own matches"
    ON public.messages FOR INSERT
    WITH CHECK (
        auth.uid() = sender_id
        AND EXISTS (
            SELECT 1 FROM public.matches
            WHERE matches.match_id = messages.match_id
            AND auth.uid() = ANY(matches.user_ids)
        )
    );


-- ==========================================
-- INDEXES for performance
-- ==========================================
CREATE INDEX IF NOT EXISTS idx_swipes_swiper ON public.swipes(swiper_id);
CREATE INDEX IF NOT EXISTS idx_swipes_swiped ON public.swipes(swiped_id);
CREATE INDEX IF NOT EXISTS idx_messages_match ON public.messages(match_id);
CREATE INDEX IF NOT EXISTS idx_messages_timestamp ON public.messages(match_id, timestamp);


-- ==========================================
-- ENABLE REALTIME for chat & matches
-- (Also enable via Dashboard → Database → Replication)
-- ==========================================
DO $$
BEGIN
    ALTER PUBLICATION supabase_realtime ADD TABLE public.messages;
EXCEPTION WHEN duplicate_object THEN
    NULL;
END $$;

DO $$
BEGIN
    ALTER PUBLICATION supabase_realtime ADD TABLE public.matches;
EXCEPTION WHEN duplicate_object THEN
    NULL;
END $$;

DO $$
BEGIN
    ALTER PUBLICATION supabase_realtime ADD TABLE public.users;
EXCEPTION WHEN duplicate_object THEN
    NULL;
END $$;


-- ==========================================
-- STORAGE: Create 'avatars' bucket
-- Do this via Dashboard → Storage → New Bucket
-- Set it to PUBLIC for direct URL access
-- ==========================================

-- ==========================================
-- MODERATION: Blocks and Reports
-- ==========================================
CREATE TABLE IF NOT EXISTS public.user_blocks (
    block_id UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    blocker_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    blocked_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(blocker_id, blocked_id)
);

ALTER TABLE public.user_blocks ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can insert their own blocks"
    ON public.user_blocks FOR INSERT
    WITH CHECK (auth.uid() = blocker_id);

CREATE POLICY "Users can read their own blocks"
    ON public.user_blocks FOR SELECT
    USING (auth.uid() = blocker_id);

CREATE TABLE IF NOT EXISTS public.user_reports (
    report_id UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    reporter_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    reported_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    reason TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

ALTER TABLE public.user_reports ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can insert their own reports"
    ON public.user_reports FOR INSERT
    WITH CHECK (auth.uid() = reporter_id);
