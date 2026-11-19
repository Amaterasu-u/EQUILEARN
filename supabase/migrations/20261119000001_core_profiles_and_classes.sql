-- =============================================================================
-- EquiLearn Migration: Core Profiles, Auth Security, and Classes
-- Version: 20261119000001
-- =============================================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 1. User Profiles linked directly to auth.users
CREATE TABLE IF NOT EXISTS public.profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    email TEXT NOT NULL UNIQUE,
    full_name TEXT NOT NULL,
    role TEXT NOT NULL CHECK (role IN ('student', 'teacher', 'peer', 'admin')),
    accessibility_settings JSONB NOT NULL DEFAULT '{
        "fontFamily": "lexend",
        "fontSizeScale": 1.0,
        "letterSpacing": 0.05,
        "lineHeight": 1.6,
        "colorTheme": "default",
        "bionicReading": false,
        "readingRuler": false,
        "screenReaderOptimized": false,
        "voiceControlEnabled": false,
        "reducedMotion": false
    }'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Index for role-based lookups
CREATE INDEX IF NOT EXISTS idx_profiles_role ON public.profiles(role);

-- 2. Dyslexic Student Security Question Records
-- Uses cryptographic salt and SHA-256 hash
CREATE TABLE IF NOT EXISTS public.security_question_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE UNIQUE,
    question_id TEXT NOT NULL,
    question_text TEXT NOT NULL,
    salt TEXT NOT NULL,
    answer_hash TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_sec_q_user_id ON public.security_question_records(user_id);

-- 3. Academic Classes / Cohorts
CREATE TABLE IF NOT EXISTS public.classes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    grade_level TEXT NOT NULL DEFAULT 'Grade 10',
    academic_year TEXT NOT NULL DEFAULT '2026-2027',
    description TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 4. Class Enrollments & Role Membership
CREATE TABLE IF NOT EXISTS public.class_enrollments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    class_id UUID NOT NULL REFERENCES public.classes(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    role TEXT NOT NULL CHECK (role IN ('student', 'teacher', 'peer')),
    enrolled_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE(class_id, user_id)
);

CREATE INDEX IF NOT EXISTS idx_class_enroll_class ON public.class_enrollments(class_id);
CREATE INDEX IF NOT EXISTS idx_class_enroll_user ON public.class_enrollments(user_id);
