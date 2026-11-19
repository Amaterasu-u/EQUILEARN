-- =============================================================================
-- EquiLearn Migration: Student & Teacher Workflows, Curriculum, and IEP
-- Version: 20261119000002
-- =============================================================================

-- 1. Assignments
CREATE TABLE IF NOT EXISTS public.assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    class_id UUID REFERENCES public.classes(id) ON DELETE CASCADE,
    teacher_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE RESTRICT,
    title TEXT NOT NULL,
    subject TEXT NOT NULL,
    grade TEXT NOT NULL DEFAULT 'Grade 10',
    description TEXT NOT NULL,
    simplified_instructions TEXT, -- Dyslexia Task Simplification (DTS) steps
    due_date TIMESTAMPTZ NOT NULL,
    estimated_minutes INT NOT NULL DEFAULT 30,
    points_possible INT NOT NULL DEFAULT 100,
    materials JSONB NOT NULL DEFAULT '[]'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_assignments_teacher ON public.assignments(teacher_id);
CREATE INDEX IF NOT EXISTS idx_assignments_due_date ON public.assignments(due_date);

-- 2. Multi-Modal Assignment Submissions
CREATE TABLE IF NOT EXISTS public.assignment_submissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    assignment_id UUID NOT NULL REFERENCES public.assignments(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    submission_type TEXT NOT NULL CHECK (submission_type IN ('file', 'text', 'audio_transcript', 'mixed')),
    text_content TEXT,
    file_attachment_url TEXT,
    file_attachment_metadata JSONB,
    audio_transcript TEXT,
    status TEXT NOT NULL DEFAULT 'submitted' CHECK (status IN ('submitted', 'under_review', 'graded')),
    grade_score NUMERIC(5,2),
    grade_max_score NUMERIC(5,2),
    feedback_notes TEXT,
    graded_at TIMESTAMPTZ,
    graded_by UUID REFERENCES public.profiles(id),
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE(assignment_id, student_id)
);

CREATE INDEX IF NOT EXISTS idx_sub_student ON public.assignment_submissions(student_id);
CREATE INDEX IF NOT EXISTS idx_sub_assignment ON public.assignment_submissions(assignment_id);
CREATE INDEX IF NOT EXISTS idx_sub_status ON public.assignment_submissions(status);

-- 3. Class Announcements
CREATE TABLE IF NOT EXISTS public.announcements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    class_id UUID REFERENCES public.classes(id) ON DELETE CASCADE,
    author_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    content TEXT NOT NULL,
    priority TEXT NOT NULL DEFAULT 'normal' CHECK (priority IN ('normal', 'important', 'urgent')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_announcements_created ON public.announcements(created_at DESC);

-- 4. Announcement Acknowledgments (tracking which students have read)
CREATE TABLE IF NOT EXISTS public.announcement_acknowledgments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    announcement_id UUID NOT NULL REFERENCES public.announcements(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    acknowledged_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE(announcement_id, student_id)
);

CREATE INDEX IF NOT EXISTS idx_ack_announcement ON public.announcement_acknowledgments(announcement_id);
CREATE INDEX IF NOT EXISTS idx_ack_student ON public.announcement_acknowledgments(student_id);

-- 5. Class Routine / Weekly Schedules
CREATE TABLE IF NOT EXISTS public.class_schedules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    class_id UUID REFERENCES public.classes(id) ON DELETE CASCADE,
    teacher_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE RESTRICT,
    subject TEXT NOT NULL,
    day_of_week TEXT NOT NULL CHECK (day_of_week IN ('Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday')),
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    room TEXT NOT NULL,
    color_accent TEXT NOT NULL DEFAULT '#3b82f6',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_schedules_day ON public.class_schedules(day_of_week);

-- 6. Spaced Repetition Flashcard Decks
CREATE TABLE IF NOT EXISTS public.flashcard_decks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    class_id UUID REFERENCES public.classes(id) ON DELETE SET NULL,
    created_by UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    subject TEXT NOT NULL,
    description TEXT,
    is_template BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 7. Flashcards (Teacher-published curriculum items or student-added terms)
CREATE TABLE IF NOT EXISTS public.flashcards (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    deck_id UUID NOT NULL REFERENCES public.flashcard_decks(id) ON DELETE CASCADE,
    student_id UUID REFERENCES public.profiles(id) ON DELETE CASCADE, -- null if teacher deck card
    is_personal BOOLEAN NOT NULL DEFAULT false,
    front TEXT NOT NULL,
    back TEXT NOT NULL,
    hint TEXT,
    subject TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_flashcards_deck ON public.flashcards(deck_id);

-- 8. Individual Student Spaced Repetition Mastery Progress
CREATE TABLE IF NOT EXISTS public.student_card_progress (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    card_id UUID NOT NULL REFERENCES public.flashcards(id) ON DELETE CASCADE,
    is_mastered BOOLEAN NOT NULL DEFAULT false,
    last_reviewed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE(student_id, card_id)
);

CREATE INDEX IF NOT EXISTS idx_card_prog_student ON public.student_card_progress(student_id);

-- 9. Curated Distraction-Free Educational Learning Hub Resources
CREATE TABLE IF NOT EXISTS public.educational_resources (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    curated_by UUID NOT NULL REFERENCES public.profiles(id) ON DELETE RESTRICT,
    title TEXT NOT NULL,
    subject TEXT NOT NULL,
    description TEXT,
    category TEXT NOT NULL CHECK (category IN ('video', 'interactive', 'article')),
    url TEXT NOT NULL,
    duration_minutes INT NOT NULL DEFAULT 15,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 10. 75-Item Individualized Education Plan (IEP) Diagnostic Support Records
CREATE TABLE IF NOT EXISTS public.iep_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    evaluator_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE RESTRICT,
    student_name TEXT NOT NULL,
    grade_level TEXT NOT NULL DEFAULT 'Grade 10',
    evaluator_name TEXT NOT NULL,
    scores JSONB NOT NULL DEFAULT '{}'::jsonb, -- 75 item matrix
    domain_summaries JSONB NOT NULL DEFAULT '[]'::jsonb, -- 5 domain scores
    overall_average NUMERIC(3,2) NOT NULL,
    recommended_accommodations JSONB NOT NULL DEFAULT '[]'::jsonb,
    educator_notes TEXT,
    evaluated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_iep_student ON public.iep_records(student_id);
CREATE INDEX IF NOT EXISTS idx_iep_evaluator ON public.iep_records(evaluator_id);
