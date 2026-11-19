-- =============================================================================
-- EquiLearn 2.0 Consolidated Migration & Seed Script
-- Run this once in Supabase Dashboard -> SQL Editor -> New Query -> Run
-- =============================================================================

-- >>> START OF supabase/migrations/20261118000000_baseline_schema.sql <<<
-- =============================================================================
-- EquiLearn Baseline Migration Placeholder
-- Version: 20261118000000
-- Note: Concrete tables, constraints, and RLS policies will be finalized in Phase 6.
-- =============================================================================

-- Enable UUID extension for secure identifiers
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Baseline schema check function
CREATE OR REPLACE FUNCTION check_equilearn_schema_version()
RETURNS TEXT AS $$
BEGIN
    RETURN 'EquiLearn 2.0 Baseline Schema Initialized';
END;
$$ LANGUAGE plpgsql;


-- >>> START OF supabase/migrations/20261119000001_core_profiles_and_classes.sql <<<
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


-- >>> START OF supabase/migrations/20261119000002_student_and_teacher_workflows.sql <<<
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


-- >>> START OF supabase/migrations/20261119000003_peer_and_collaboration_workflows.sql <<<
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


-- >>> START OF supabase/migrations/20261119000004_row_level_security.sql <<<
-- =============================================================================
-- EquiLearn Migration: Comprehensive Row-Level Security (RLS) Policies
-- Version: 20261119000004
-- =============================================================================

-- Enable RLS on every table
ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.security_question_records ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.classes ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.class_enrollments ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.assignments ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.assignment_submissions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.announcements ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.announcement_acknowledgments ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.class_schedules ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.flashcard_decks ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.flashcards ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.student_card_progress ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.educational_resources ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.iep_records ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.peer_profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.peer_connections ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.whiteboard_projects ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.asl_lessons ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_asl_progress ENABLE ROW LEVEL SECURITY;

-- Helper function to check user role
CREATE OR REPLACE FUNCTION public.get_auth_role()
RETURNS TEXT AS $$
    SELECT role FROM public.profiles WHERE id = auth.uid();
$$ LANGUAGE sql STABLE SECURITY DEFINER;

-- -----------------------------------------------------------------------------
-- 1. Profiles Policies
-- -----------------------------------------------------------------------------
DROP POLICY IF EXISTS "Profiles viewable by authenticated users" ON public.profiles;
CREATE POLICY "Profiles viewable by authenticated users"
ON public.profiles FOR SELECT
TO authenticated
USING (true);

DROP POLICY IF EXISTS "Users can update their own profile" ON public.profiles;
DROP POLICY IF EXISTS "Users can insert their own profile" ON public.profiles;
CREATE POLICY "Users can insert their own profile"
ON public.profiles FOR INSERT
TO authenticated
WITH CHECK (id = auth.uid());

CREATE POLICY "Users can update their own profile"
ON public.profiles FOR UPDATE
TO authenticated
USING (id = auth.uid())
WITH CHECK (id = auth.uid());

-- -----------------------------------------------------------------------------
-- 2. Security Questions Policies (Strict Privacy)
-- -----------------------------------------------------------------------------
DROP POLICY IF EXISTS "Users access only their own security question record" ON public.security_question_records;
CREATE POLICY "Users access only their own security question record"
ON public.security_question_records FOR ALL
TO authenticated
USING (user_id = auth.uid())
WITH CHECK (user_id = auth.uid());

-- -----------------------------------------------------------------------------
-- 3. Classes and Enrollments Policies
-- -----------------------------------------------------------------------------
DROP POLICY IF EXISTS "Classes viewable by enrolled users and teachers" ON public.classes;
CREATE POLICY "Classes viewable by enrolled users and teachers"
ON public.classes FOR SELECT
TO authenticated
USING (
    EXISTS (
        SELECT 1 FROM public.class_enrollments
        WHERE class_enrollments.class_id = classes.id
        AND class_enrollments.user_id = auth.uid()
    )
    OR public.get_auth_role() IN ('teacher', 'admin')
);

DROP POLICY IF EXISTS "Class enrollments viewable by classmates and teachers" ON public.class_enrollments;
CREATE POLICY "Class enrollments viewable by classmates and teachers"
ON public.class_enrollments FOR SELECT
TO authenticated
USING (
    user_id = auth.uid()
    OR public.get_auth_role() IN ('teacher', 'admin')
);

-- -----------------------------------------------------------------------------
-- 4. Assignments Policies
-- -----------------------------------------------------------------------------
DROP POLICY IF EXISTS "Assignments viewable by enrolled class members" ON public.assignments;
CREATE POLICY "Assignments viewable by enrolled class members"
ON public.assignments FOR SELECT
TO authenticated
USING (
    teacher_id = auth.uid()
    OR EXISTS (
        SELECT 1 FROM public.class_enrollments
        WHERE class_enrollments.class_id = assignments.class_id
        AND class_enrollments.user_id = auth.uid()
    )
    OR class_id IS NULL
);

DROP POLICY IF EXISTS "Teachers can insert assignments" ON public.assignments;
CREATE POLICY "Teachers can insert assignments"
ON public.assignments FOR INSERT
TO authenticated
WITH CHECK (
    teacher_id = auth.uid()
    AND public.get_auth_role() IN ('teacher', 'admin')
);

DROP POLICY IF EXISTS "Teachers can update their own assignments" ON public.assignments;
CREATE POLICY "Teachers can update their own assignments"
ON public.assignments FOR UPDATE
TO authenticated
USING (teacher_id = auth.uid())
WITH CHECK (teacher_id = auth.uid());

DROP POLICY IF EXISTS "Teachers can delete their own assignments" ON public.assignments;
CREATE POLICY "Teachers can delete their own assignments"
ON public.assignments FOR DELETE
TO authenticated
USING (teacher_id = auth.uid());

-- -----------------------------------------------------------------------------
-- 5. Submissions Policies (Strict Isolation of Student Work)
-- -----------------------------------------------------------------------------
DROP POLICY IF EXISTS "Students view only their own submissions" ON public.assignment_submissions;
CREATE POLICY "Students view only their own submissions"
ON public.assignment_submissions FOR SELECT
TO authenticated
USING (
    student_id = auth.uid()
    OR EXISTS (
        SELECT 1 FROM public.assignments
        WHERE assignments.id = assignment_submissions.assignment_id
        AND assignments.teacher_id = auth.uid()
    )
    OR public.get_auth_role() = 'admin'
);

DROP POLICY IF EXISTS "Students insert their own submissions" ON public.assignment_submissions;
CREATE POLICY "Students insert their own submissions"
ON public.assignment_submissions FOR INSERT
TO authenticated
WITH CHECK (
    student_id = auth.uid()
    AND public.get_auth_role() = 'student'
);

DROP POLICY IF EXISTS "Students update un-graded submissions" ON public.assignment_submissions;
CREATE POLICY "Students update un-graded submissions"
ON public.assignment_submissions FOR UPDATE
TO authenticated
USING (student_id = auth.uid() AND status != 'graded')
WITH CHECK (student_id = auth.uid());

DROP POLICY IF EXISTS "Teachers grade submissions for their assignments" ON public.assignment_submissions;
CREATE POLICY "Teachers grade submissions for their assignments"
ON public.assignment_submissions FOR UPDATE
TO authenticated
USING (
    EXISTS (
        SELECT 1 FROM public.assignments
        WHERE assignments.id = assignment_submissions.assignment_id
        AND assignments.teacher_id = auth.uid()
    )
);

-- -----------------------------------------------------------------------------
-- 6. Announcements Policies
-- -----------------------------------------------------------------------------
DROP POLICY IF EXISTS "Announcements viewable by all class members" ON public.announcements;
CREATE POLICY "Announcements viewable by all class members"
ON public.announcements FOR SELECT
TO authenticated
USING (true);

DROP POLICY IF EXISTS "Teachers can publish announcements" ON public.announcements;
CREATE POLICY "Teachers can publish announcements"
ON public.announcements FOR INSERT
TO authenticated
WITH CHECK (
    author_id = auth.uid()
    AND public.get_auth_role() IN ('teacher', 'admin')
);

-- -----------------------------------------------------------------------------
-- 7. Announcement Acknowledgments Policies
-- -----------------------------------------------------------------------------
DROP POLICY IF EXISTS "Acknowledgments viewable by student and teacher" ON public.announcement_acknowledgments;
CREATE POLICY "Acknowledgments viewable by student and teacher"
ON public.announcement_acknowledgments FOR SELECT
TO authenticated
USING (
    student_id = auth.uid()
    OR public.get_auth_role() IN ('teacher', 'admin')
);

DROP POLICY IF EXISTS "Students record their own acknowledgment" ON public.announcement_acknowledgments;
CREATE POLICY "Students record their own acknowledgment"
ON public.announcement_acknowledgments FOR INSERT
TO authenticated
WITH CHECK (student_id = auth.uid());

-- -----------------------------------------------------------------------------
-- 8. Class Schedules Policies
-- -----------------------------------------------------------------------------
DROP POLICY IF EXISTS "Schedules viewable by all authenticated users" ON public.class_schedules;
CREATE POLICY "Schedules viewable by all authenticated users"
ON public.class_schedules FOR SELECT
TO authenticated
USING (true);

DROP POLICY IF EXISTS "Teachers manage schedules" ON public.class_schedules;
CREATE POLICY "Teachers manage schedules"
ON public.class_schedules FOR ALL
TO authenticated
USING (public.get_auth_role() IN ('teacher', 'admin'))
WITH CHECK (public.get_auth_role() IN ('teacher', 'admin'));

-- -----------------------------------------------------------------------------
-- 9. Flashcards & Mastery Policies
-- -----------------------------------------------------------------------------
DROP POLICY IF EXISTS "Flashcard decks viewable by class members" ON public.flashcard_decks;
CREATE POLICY "Flashcard decks viewable by class members"
ON public.flashcard_decks FOR SELECT
TO authenticated
USING (true);

DROP POLICY IF EXISTS "Teachers and creators manage decks" ON public.flashcard_decks;
CREATE POLICY "Teachers and creators manage decks"
ON public.flashcard_decks FOR ALL
TO authenticated
USING (created_by = auth.uid() OR public.get_auth_role() IN ('teacher', 'admin'))
WITH CHECK (created_by = auth.uid() OR public.get_auth_role() IN ('teacher', 'admin'));

DROP POLICY IF EXISTS "Flashcards viewable by class or owner" ON public.flashcards;
CREATE POLICY "Flashcards viewable by class or owner"
ON public.flashcards FOR SELECT
TO authenticated
USING (
    is_personal = false
    OR student_id = auth.uid()
);

DROP POLICY IF EXISTS "Students add personal custom flashcards" ON public.flashcards;
CREATE POLICY "Students add personal custom flashcards"
ON public.flashcards FOR INSERT
TO authenticated
WITH CHECK (
    student_id = auth.uid()
    OR public.get_auth_role() IN ('teacher', 'admin')
);

DROP POLICY IF EXISTS "Students manage their own card progress" ON public.student_card_progress;
CREATE POLICY "Students manage their own card progress"
ON public.student_card_progress FOR ALL
TO authenticated
USING (student_id = auth.uid())
WITH CHECK (student_id = auth.uid());

-- -----------------------------------------------------------------------------
-- 10. Educational Resources Policies (Curated Hub)
-- -----------------------------------------------------------------------------
DROP POLICY IF EXISTS "Educational resources viewable by all learners" ON public.educational_resources;
CREATE POLICY "Educational resources viewable by all learners"
ON public.educational_resources FOR SELECT
TO authenticated
USING (true);

DROP POLICY IF EXISTS "Teachers curate educational resources" ON public.educational_resources;
CREATE POLICY "Teachers curate educational resources"
ON public.educational_resources FOR ALL
TO authenticated
USING (public.get_auth_role() IN ('teacher', 'admin'))
WITH CHECK (public.get_auth_role() IN ('teacher', 'admin'));

-- -----------------------------------------------------------------------------
-- 11. IEP Diagnostic Support Records Policies (High Privacy)
-- -----------------------------------------------------------------------------
DROP POLICY IF EXISTS "IEP records viewable only by evaluated student and evaluator" ON public.iep_records;
CREATE POLICY "IEP records viewable only by evaluated student and evaluator"
ON public.iep_records FOR SELECT
TO authenticated
USING (
    student_id = auth.uid()
    OR evaluator_id = auth.uid()
    OR public.get_auth_role() = 'admin'
);

DROP POLICY IF EXISTS "Evaluators can create IEP diagnostic records" ON public.iep_records;
CREATE POLICY "Evaluators can create IEP diagnostic records"
ON public.iep_records FOR INSERT
TO authenticated
WITH CHECK (
    evaluator_id = auth.uid()
    AND public.get_auth_role() IN ('teacher', 'admin')
);

DROP POLICY IF EXISTS "Evaluators can update their own IEP diagnostic records" ON public.iep_records;
CREATE POLICY "Evaluators can update their own IEP diagnostic records"
ON public.iep_records FOR UPDATE
TO authenticated
USING (evaluator_id = auth.uid())
WITH CHECK (evaluator_id = auth.uid());

-- -----------------------------------------------------------------------------
-- 12. Peer Matchmaking Policies
-- -----------------------------------------------------------------------------
DROP POLICY IF EXISTS "Matchable peer profiles viewable by peers and students" ON public.peer_profiles;
CREATE POLICY "Matchable peer profiles viewable by peers and students"
ON public.peer_profiles FOR SELECT
TO authenticated
USING (is_matchable = true OR user_id = auth.uid());

DROP POLICY IF EXISTS "Peers update their own profile" ON public.peer_profiles;
CREATE POLICY "Peers update their own profile"
ON public.peer_profiles FOR ALL
TO authenticated
USING (user_id = auth.uid())
WITH CHECK (user_id = auth.uid());

DROP POLICY IF EXISTS "Peer connections viewable by involved users" ON public.peer_connections;
CREATE POLICY "Peer connections viewable by involved users"
ON public.peer_connections FOR SELECT
TO authenticated
USING (requester_id = auth.uid() OR receiver_id = auth.uid());

DROP POLICY IF EXISTS "Users manage their own peer connections" ON public.peer_connections;
CREATE POLICY "Users manage their own peer connections"
ON public.peer_connections FOR ALL
TO authenticated
USING (requester_id = auth.uid() OR receiver_id = auth.uid())
WITH CHECK (requester_id = auth.uid());

-- -----------------------------------------------------------------------------
-- 13. Whiteboard Projects Policies
-- -----------------------------------------------------------------------------
DROP POLICY IF EXISTS "Users access their own whiteboard projects" ON public.whiteboard_projects;
CREATE POLICY "Users access their own whiteboard projects"
ON public.whiteboard_projects FOR ALL
TO authenticated
USING (owner_id = auth.uid())
WITH CHECK (owner_id = auth.uid());

-- -----------------------------------------------------------------------------
-- 14. ASL Lessons Policies
-- -----------------------------------------------------------------------------
DROP POLICY IF EXISTS "ASL lessons viewable by all learners" ON public.asl_lessons;
CREATE POLICY "ASL lessons viewable by all learners"
ON public.asl_lessons FOR SELECT
TO authenticated
USING (true);

DROP POLICY IF EXISTS "Users manage their own ASL progress" ON public.user_asl_progress;
CREATE POLICY "Users manage their own ASL progress"
ON public.user_asl_progress FOR ALL
TO authenticated
USING (user_id = auth.uid())
WITH CHECK (user_id = auth.uid());


-- >>> START OF supabase/migrations/20261119000005_storage_and_buckets.sql <<<
-- =============================================================================
-- EquiLearn Migration: Supabase Storage Buckets and Storage Policies
-- Version: 20261119000005
-- =============================================================================

-- 1. Create Storage Buckets if storage schema exists
INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES
    ('assignment-submissions', 'assignment-submissions', false, 52428800, ARRAY['application/pdf', 'audio/wav', 'audio/mpeg', 'audio/webm', 'image/png', 'image/jpeg']),
    ('whiteboard-snapshots', 'whiteboard-snapshots', false, 10485760, ARRAY['image/png', 'image/jpeg']),
    ('course-materials', 'course-materials', true, 52428800, ARRAY['application/pdf', 'image/png', 'image/jpeg'])
ON CONFLICT (id) DO UPDATE SET
    public = EXCLUDED.public,
    file_size_limit = EXCLUDED.file_size_limit,
    allowed_mime_types = EXCLUDED.allowed_mime_types;

-- 2. Storage Objects Access Policies for assignment-submissions
DROP POLICY IF EXISTS "Students upload their own assignment files" ON storage.objects;
CREATE POLICY "Students upload their own assignment files"
ON storage.objects FOR INSERT
TO authenticated
WITH CHECK (
    bucket_id = 'assignment-submissions'
    AND (storage.foldername(name))[1] = auth.uid()::text
);

DROP POLICY IF EXISTS "Students and teachers access assignment files" ON storage.objects;
CREATE POLICY "Students and teachers access assignment files"
ON storage.objects FOR SELECT
TO authenticated
USING (
    bucket_id = 'assignment-submissions'
    AND (
        (storage.foldername(name))[1] = auth.uid()::text
        OR public.get_auth_role() IN ('teacher', 'admin')
    )
);

-- 3. Storage Objects Access Policies for whiteboard-snapshots
DROP POLICY IF EXISTS "Users upload and view their own whiteboard snapshots" ON storage.objects;
CREATE POLICY "Users upload and view their own whiteboard snapshots"
ON storage.objects FOR ALL
TO authenticated
USING (
    bucket_id = 'whiteboard-snapshots'
    AND (storage.foldername(name))[1] = auth.uid()::text
)
WITH CHECK (
    bucket_id = 'whiteboard-snapshots'
    AND (storage.foldername(name))[1] = auth.uid()::text
);

-- 4. Storage Objects Access Policies for course-materials
DROP POLICY IF EXISTS "Teachers upload course materials" ON storage.objects;
CREATE POLICY "Teachers upload course materials"
ON storage.objects FOR INSERT
TO authenticated
WITH CHECK (
    bucket_id = 'course-materials'
    AND public.get_auth_role() IN ('teacher', 'admin')
);

DROP POLICY IF EXISTS "Everyone reads course materials" ON storage.objects;
CREATE POLICY "Everyone reads course materials"
ON storage.objects FOR SELECT
TO authenticated
USING (bucket_id = 'course-materials');



-- -----------------------------------------------------------------------------
-- Profile Auto-creation Trigger on auth.users Signup
-- -----------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO public.profiles (id, email, full_name, role)
    VALUES (
        new.id,
        new.email,
        COALESCE(new.raw_user_meta_data->>'full_name', split_part(new.email, '@', 1)),
        COALESCE(new.raw_user_meta_data->>'role', 'student')
    )
    ON CONFLICT (id) DO UPDATE SET
        email = EXCLUDED.email,
        full_name = EXCLUDED.full_name,
        role = EXCLUDED.role,
        updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created
    AFTER INSERT ON auth.users
    FOR EACH ROW EXECUTE FUNCTION public.handle_new_user();

-- >>> START OF supabase/seed.sql <<<
-- =============================================================================
-- EquiLearn Safe Development Seed Data
-- =============================================================================

-- 0. Pre-seed auth.users so foreign keys in public.profiles succeed
INSERT INTO auth.users (
    instance_id,
    id,
    aud,
    role,
    email,
    encrypted_password,
    email_confirmed_at,
    raw_app_meta_data,
    raw_user_meta_data,
    created_at,
    updated_at,
    confirmation_token,
    recovery_token
) VALUES
(
    '00000000-0000-0000-0000-000000000000',
    '00000000-0000-0000-0000-000000000001'::uuid,
    'authenticated',
    'authenticated',
    'alex.rivera@equilearn.edu',
    crypt('DemoPass123!', gen_salt('bf')),
    NOW(),
    '{"provider":"email","providers":["email"]}'::jsonb,
    '{"full_name":"Alex Rivera","role":"student"}'::jsonb,
    NOW(),
    NOW(),
    '',
    ''
),
(
    '00000000-0000-0000-0000-000000000000',
    '00000000-0000-0000-0000-000000000002'::uuid,
    'authenticated',
    'authenticated',
    'dr.johnson@equilearn.edu',
    crypt('DemoPass123!', gen_salt('bf')),
    NOW(),
    '{"provider":"email","providers":["email"]}'::jsonb,
    '{"full_name":"Dr. Sarah Johnson","role":"teacher"}'::jsonb,
    NOW(),
    NOW(),
    '',
    ''
),
(
    '00000000-0000-0000-0000-000000000000',
    '00000000-0000-0000-0000-000000000003'::uuid,
    'authenticated',
    'authenticated',
    'jordan.kim@equilearn.edu',
    crypt('DemoPass123!', gen_salt('bf')),
    NOW(),
    '{"provider":"email","providers":["email"]}'::jsonb,
    '{"full_name":"Jordan Kim","role":"peer"}'::jsonb,
    NOW(),
    NOW(),
    '',
    ''
)
ON CONFLICT (id) DO NOTHING;

-- 1. Pre-seeded Core Profiles
-- Note: UUIDs match deterministic demo IDs for seamless frontend and API testing
INSERT INTO public.profiles (id, email, full_name, role, accessibility_settings)
VALUES
    (
        '00000000-0000-0000-0000-000000000001'::uuid,
        'alex.rivera@equilearn.edu',
        'Alex Rivera',
        'student',
        '{"fontFamily":"lexend","fontSizeScale":1.15,"letterSpacing":0.08,"lineHeight":1.8,"colorTheme":"cream","bionicReading":true,"readingRuler":false,"screenReaderOptimized":false,"voiceControlEnabled":true,"reducedMotion":false}'::jsonb
    ),
    (
        '00000000-0000-0000-0000-000000000002'::uuid,
        'dr.johnson@equilearn.edu',
        'Dr. Sarah Johnson',
        'teacher',
        '{"fontFamily":"lexend","fontSizeScale":1.0,"letterSpacing":0.05,"lineHeight":1.6,"colorTheme":"default","bionicReading":false,"readingRuler":false,"screenReaderOptimized":false,"voiceControlEnabled":false,"reducedMotion":false}'::jsonb
    ),
    (
        '00000000-0000-0000-0000-000000000003'::uuid,
        'jordan.kim@equilearn.edu',
        'Jordan Kim',
        'peer',
        '{"fontFamily":"lexend","fontSizeScale":1.0,"letterSpacing":0.05,"lineHeight":1.6,"colorTheme":"default","bionicReading":false,"readingRuler":false,"screenReaderOptimized":false,"voiceControlEnabled":false,"reducedMotion":false}'::jsonb
    )
ON CONFLICT (id) DO NOTHING;

-- 2. Security Question Record for Alex Rivera (Dyslexic student flow)
-- Question: "What was the name of your first elementary school?" -> "lincoln"
INSERT INTO public.security_question_records (user_id, question_id, question_text, salt, answer_hash)
VALUES (
    '00000000-0000-0000-0000-000000000001'::uuid,
    'school',
    'What was the name of your first elementary school?',
    'demo_salt_alex_rivera_2026',
    '23783a2fa80872ff724497e74d1264c924f74d008bbbb55fa4bb3bf483321d23'
)
ON CONFLICT (user_id) DO NOTHING;

-- 3. Academic Class
INSERT INTO public.classes (id, name, grade_level, academic_year, description)
VALUES (
    '10000000-0000-0000-0000-000000000001'::uuid,
    'Grade 10 Inclusive STEM & Humanities',
    'Grade 10',
    '2026-2027',
    'Cohort class integrating universal design for learning across Biology, Math, and History.'
)
ON CONFLICT (id) DO NOTHING;

-- 4. Class Enrollments
INSERT INTO public.class_enrollments (class_id, user_id, role)
VALUES
    ('10000000-0000-0000-0000-000000000001'::uuid, '00000000-0000-0000-0000-000000000001'::uuid, 'student'),
    ('10000000-0000-0000-0000-000000000001'::uuid, '00000000-0000-0000-0000-000000000002'::uuid, 'teacher'),
    ('10000000-0000-0000-0000-000000000001'::uuid, '00000000-0000-0000-0000-000000000003'::uuid, 'peer')
ON CONFLICT (class_id, user_id) DO NOTHING;

-- 5. Seed Assignments
INSERT INTO public.assignments (id, class_id, teacher_id, title, subject, grade, description, simplified_instructions, due_date, estimated_minutes, points_possible)
VALUES
    (
        '20000000-0000-0000-0000-000000000001'::uuid,
        '10000000-0000-0000-0000-000000000001'::uuid,
        '00000000-0000-0000-0000-000000000002'::uuid,
        'Cell Structure & Organelle Functions',
        'Biology',
        'Grade 10',
        'Examine biological structure of plant and animal cells. Compare the endoplasmic reticulum, mitochondria, and cell membrane. Prepare a 300-word summary or upload a labeled diagram.',
        '1. Pick plant or animal cell.\n2. List 3 key parts (e.g., nucleus, mitochondria, cell wall).\n3. Explain what each part does in 1-2 simple sentences.\n4. Type your answer or attach a PDF.',
        NOW() + INTERVAL '2 days',
        45,
        100
    ),
    (
        '20000000-0000-0000-0000-000000000002'::uuid,
        '10000000-0000-0000-0000-000000000001'::uuid,
        '00000000-0000-0000-0000-000000000002'::uuid,
        'World War II: The Home Front & Economic Impact',
        'History',
        'Grade 10',
        'Analyze how civilian industry, rationing, and societal roles transformed during World War II between 1939 and 1945.',
        '1. Focus on civilian life during World War II.\n2. Describe rationing (how food/fuel was limited).\n3. Mention how women entered factories and offices.\n4. Write at least 2 paragraphs or record a short audio explanation.',
        NOW() + INTERVAL '4 days',
        60,
        50
    ),
    (
        '20000000-0000-0000-0000-000000000003'::uuid,
        '10000000-0000-0000-0000-000000000001'::uuid,
        '00000000-0000-0000-0000-000000000002'::uuid,
        'Quadratic Functions & Parabolic Trajectories',
        'Mathematics',
        'Grade 10',
        'Solve the given quadratic equations using factoring, completing the square, and the quadratic formula. Plot vertex and roots for f(x) = x^2 - 4x + 3.',
        '1. Look at equation f(x) = x^2 - 4x + 3.\n2. Find the roots: (x - 1)(x - 3) = 0, so x = 1 and x = 3.\n3. Find vertex point: (2, -1).\n4. Submit your step-by-step calculation.',
        NOW() - INTERVAL '2 days',
        30,
        100
    )
ON CONFLICT (id) DO NOTHING;

-- 6. Graded Submission for Alex Rivera
INSERT INTO public.assignment_submissions (
    id, assignment_id, student_id, submission_type, text_content, status, grade_score, grade_max_score, feedback_notes, graded_at, graded_by
)
VALUES (
    '30000000-0000-0000-0000-000000000001'::uuid,
    '20000000-0000-0000-0000-000000000003'::uuid,
    '00000000-0000-0000-0000-000000000001'::uuid,
    'text',
    'Quadratic equation solved: f(x) = x^2 - 4x + 3. Factoring gives (x - 1)(x - 3) = 0. Therefore roots are x = 1 and x = 3. Vertex formula x = -b/(2a) = 4/2 = 2. f(2) = 4 - 8 + 3 = -1. Vertex is at (2, -1). Parabola opens upwards.',
    'graded',
    96,
    100,
    'Excellent mathematical reasoning and clear stepwise solution, Alex! Both roots and vertex are perfectly computed.',
    NOW() - INTERVAL '1 day',
    '00000000-0000-0000-0000-000000000002'::uuid
)
ON CONFLICT (id) DO NOTHING;

-- 7. Announcements
INSERT INTO public.announcements (id, class_id, author_id, title, content, priority)
VALUES (
    '40000000-0000-0000-0000-000000000001'::uuid,
    '10000000-0000-0000-0000-000000000001'::uuid,
    '00000000-0000-0000-0000-000000000002'::uuid,
    'Midterm Review Session & Extended Time Options',
    'Our Biology and Mathematics midterm review session is scheduled for Thursday at 2:00 PM in Room 204. Students using DTS simplified instructions or audio narration may bring headphones.',
    'important'
)
ON CONFLICT (id) DO NOTHING;

-- 8. Class Schedule
INSERT INTO public.class_schedules (class_id, teacher_id, subject, day_of_week, start_time, end_time, room, color_accent)
VALUES
    ('10000000-0000-0000-0000-000000000001'::uuid, '00000000-0000-0000-0000-000000000002'::uuid, 'Cellular Biology', 'Monday', '09:00:00', '10:15:00', 'Room 204', '#10b981'),
    ('10000000-0000-0000-0000-000000000001'::uuid, '00000000-0000-0000-0000-000000000002'::uuid, 'Algebra & Functions', 'Monday', '10:30:00', '11:45:00', 'Room 108', '#3b82f6'),
    ('10000000-0000-0000-0000-000000000001'::uuid, '00000000-0000-0000-0000-000000000002'::uuid, 'Modern World History', 'Tuesday', '09:00:00', '10:15:00', 'Room 302', '#f59e0b')
ON CONFLICT DO NOTHING;

-- 9. ASL Lessons
INSERT INTO public.asl_lessons (id, lesson_number, title, category, difficulty, description, handshape_tip, lesson_url)
VALUES
    ('asl-01', 1, 'Greetings: Hello, Good Morning, Thank You', 'Basics & Greetings', 'Beginner', 'Essential everyday greetings for welcoming peers and teachers.', 'Flat B-hand starting at the forehead in a small salute.', 'https://www.signlanguage101.com/free-lessons/asl-level-1/everyday-phrases'),
    ('asl-02', 2, 'Fingerspelling A–M', 'Alphabet & Numbers', 'Beginner', 'Clear handshape articulation for the first half of the manual alphabet.', 'Keep elbow relaxed at side, palm forward without bouncing.', 'https://www.signlanguage101.com/free-lessons/asl-level-1/the-abcs'),
    ('asl-03', 3, 'Fingerspelling N–Z', 'Alphabet & Numbers', 'Beginner', 'Distinguishing M, N, T, and S handshapes with crisp thumb placement.', 'Tuck the thumb cleanly between fingers.', 'https://www.signlanguage101.com/free-lessons/asl-level-1/how-to-improve-fingerspelling'),
    ('asl-04', 4, 'Classroom Actions: Read, Write, Study, Help', 'Classroom & Study', 'Beginner', 'Directional verbs for collaborating with a study buddy.', 'Help moves toward the person receiving help.', 'https://www.signlanguage101.com/free-lessons/asl-level-1/verbs'),
    ('asl-05', 5, 'Questions: Who, What, Where, When, Why', 'Classroom & Study', 'Intermediate', 'WH-question signs paired with furrowed-eyebrow non-manual markers.', 'Always furrow eyebrows downward for WH-questions in ASL.', 'https://www.signlanguage101.com/free-lessons/asl-level-1/common-phrases'),
    ('asl-06', 6, 'STEM Vocabulary: Science, Math, Equation, Cell', 'STEM & Concepts', 'Intermediate', 'Core academic signs for Biology and Algebra peer tutoring.', 'Science alternates A-hands pouring test tubes in smooth arcs.', 'https://www.lifeprint.com/asl101/pages-signs/s/science.htm')
ON CONFLICT (id) DO NOTHING;

-- 10. Peer Matchmaking Profile for Jordan Kim
INSERT INTO public.peer_profiles (user_id, grade_level, strong_subjects, seeking_help_in, study_style, availability, is_matchable)
VALUES (
    '00000000-0000-0000-0000-000000000003'::uuid,
    'Grade 10',
    ARRAY['Mathematics', 'Physics'],
    ARRAY['History', 'Literature'],
    'visual',
    'Weekdays 4:00 PM - 6:00 PM',
    true
)
ON CONFLICT (user_id) DO NOTHING;


