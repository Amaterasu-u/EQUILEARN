-- =============================================================================
-- EquiLearn Migration: Peer Collaboration, Whiteboard, and ASL Inclusion
-- Version: 20261119000003
-- =============================================================================

-- 1. Peer Profiles (Academic matchmaking with privacy controls)
CREATE TABLE IF NOT EXISTS public.peer_profiles (
    user_id UUID PRIMARY KEY REFERENCES public.profiles(id) ON DELETE CASCADE,
    grade_level TEXT NOT NULL DEFAULT 'Grade 10',
    strong_subjects TEXT[] NOT NULL DEFAULT '{}',
    seeking_help_in TEXT[] NOT NULL DEFAULT '{}',
    study_style TEXT NOT NULL CHECK (study_style IN ('visual', 'auditory', 'collaborative', 'structured')),
    availability TEXT NOT NULL DEFAULT 'Weekdays',
    is_matchable BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2. Peer Study Buddy Connections
CREATE TABLE IF NOT EXISTS public.peer_connections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    requester_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    receiver_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    status TEXT NOT NULL DEFAULT 'connected' CHECK (status IN ('pending', 'connected', 'rejected', 'blocked')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE(requester_id, receiver_id)
);

CREATE INDEX IF NOT EXISTS idx_peer_conn_req ON public.peer_connections(requester_id);
CREATE INDEX IF NOT EXISTS idx_peer_conn_rec ON public.peer_connections(receiver_id);

-- 3. Collaborative Whiteboard Projects
CREATE TABLE IF NOT EXISTS public.whiteboard_projects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    subject TEXT NOT NULL DEFAULT 'General',
    strokes JSONB NOT NULL DEFAULT '[]'::jsonb,
    storage_path TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_wb_owner ON public.whiteboard_projects(owner_id);

-- 4. American Sign Language (ASL) Lessons
CREATE TABLE IF NOT EXISTS public.asl_lessons (
    id TEXT PRIMARY KEY,
    lesson_number INT NOT NULL UNIQUE,
    title TEXT NOT NULL,
    category TEXT NOT NULL,
    difficulty TEXT NOT NULL,
    description TEXT NOT NULL,
    handshape_tip TEXT NOT NULL,
    lesson_url TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_asl_lesson_number ON public.asl_lessons(lesson_number);

-- 5. Individual Learner ASL Lesson Completion
CREATE TABLE IF NOT EXISTS public.user_asl_progress (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    lesson_id TEXT NOT NULL REFERENCES public.asl_lessons(id) ON DELETE CASCADE,
    completed BOOLEAN NOT NULL DEFAULT true,
    completed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE(user_id, lesson_id)
);

CREATE INDEX IF NOT EXISTS idx_user_asl_user ON public.user_asl_progress(user_id);
