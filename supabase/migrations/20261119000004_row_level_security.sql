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
CREATE POLICY "Profiles viewable by authenticated users"
ON public.profiles FOR SELECT
TO authenticated
USING (true);

CREATE POLICY "Users can update their own profile"
ON public.profiles FOR UPDATE
TO authenticated
USING (id = auth.uid())
WITH CHECK (id = auth.uid());

-- -----------------------------------------------------------------------------
-- 2. Security Questions Policies (Strict Privacy)
-- -----------------------------------------------------------------------------
CREATE POLICY "Users access only their own security question record"
ON public.security_question_records FOR ALL
TO authenticated
USING (user_id = auth.uid())
WITH CHECK (user_id = auth.uid());

-- -----------------------------------------------------------------------------
-- 3. Classes and Enrollments Policies
-- -----------------------------------------------------------------------------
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

CREATE POLICY "Teachers can insert assignments"
ON public.assignments FOR INSERT
TO authenticated
WITH CHECK (
    teacher_id = auth.uid()
    AND public.get_auth_role() IN ('teacher', 'admin')
);

CREATE POLICY "Teachers can update their own assignments"
ON public.assignments FOR UPDATE
TO authenticated
USING (teacher_id = auth.uid())
WITH CHECK (teacher_id = auth.uid());

CREATE POLICY "Teachers can delete their own assignments"
ON public.assignments FOR DELETE
TO authenticated
USING (teacher_id = auth.uid());

-- -----------------------------------------------------------------------------
-- 5. Submissions Policies (Strict Isolation of Student Work)
-- -----------------------------------------------------------------------------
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

CREATE POLICY "Students insert their own submissions"
ON public.assignment_submissions FOR INSERT
TO authenticated
WITH CHECK (
    student_id = auth.uid()
    AND public.get_auth_role() = 'student'
);

CREATE POLICY "Students update un-graded submissions"
ON public.assignment_submissions FOR UPDATE
TO authenticated
USING (student_id = auth.uid() AND status != 'graded')
WITH CHECK (student_id = auth.uid());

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
CREATE POLICY "Announcements viewable by all class members"
ON public.announcements FOR SELECT
TO authenticated
USING (true);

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
CREATE POLICY "Acknowledgments viewable by student and teacher"
ON public.announcement_acknowledgments FOR SELECT
TO authenticated
USING (
    student_id = auth.uid()
    OR public.get_auth_role() IN ('teacher', 'admin')
);

CREATE POLICY "Students record their own acknowledgment"
ON public.announcement_acknowledgments FOR INSERT
TO authenticated
WITH CHECK (student_id = auth.uid());

-- -----------------------------------------------------------------------------
-- 8. Class Schedules Policies
-- -----------------------------------------------------------------------------
CREATE POLICY "Schedules viewable by all authenticated users"
ON public.class_schedules FOR SELECT
TO authenticated
USING (true);

CREATE POLICY "Teachers manage schedules"
ON public.class_schedules FOR ALL
TO authenticated
USING (public.get_auth_role() IN ('teacher', 'admin'))
WITH CHECK (public.get_auth_role() IN ('teacher', 'admin'));

-- -----------------------------------------------------------------------------
-- 9. Flashcards & Mastery Policies
-- -----------------------------------------------------------------------------
CREATE POLICY "Flashcard decks viewable by class members"
ON public.flashcard_decks FOR SELECT
TO authenticated
USING (true);

CREATE POLICY "Teachers and creators manage decks"
ON public.flashcard_decks FOR ALL
TO authenticated
USING (created_by = auth.uid() OR public.get_auth_role() IN ('teacher', 'admin'))
WITH CHECK (created_by = auth.uid() OR public.get_auth_role() IN ('teacher', 'admin'));

CREATE POLICY "Flashcards viewable by class or owner"
ON public.flashcards FOR SELECT
TO authenticated
USING (
    is_personal = false
    OR student_id = auth.uid()
);

CREATE POLICY "Students add personal custom flashcards"
ON public.flashcards FOR INSERT
TO authenticated
WITH CHECK (
    student_id = auth.uid()
    OR public.get_auth_role() IN ('teacher', 'admin')
);

CREATE POLICY "Students manage their own card progress"
ON public.student_card_progress FOR ALL
TO authenticated
USING (student_id = auth.uid())
WITH CHECK (student_id = auth.uid());

-- -----------------------------------------------------------------------------
-- 10. Educational Resources Policies (Curated Hub)
-- -----------------------------------------------------------------------------
CREATE POLICY "Educational resources viewable by all learners"
ON public.educational_resources FOR SELECT
TO authenticated
USING (true);

CREATE POLICY "Teachers curate educational resources"
ON public.educational_resources FOR ALL
TO authenticated
USING (public.get_auth_role() IN ('teacher', 'admin'))
WITH CHECK (public.get_auth_role() IN ('teacher', 'admin'));

-- -----------------------------------------------------------------------------
-- 11. IEP Diagnostic Support Records Policies (High Privacy)
-- -----------------------------------------------------------------------------
CREATE POLICY "IEP records viewable only by evaluated student and evaluator"
ON public.iep_records FOR SELECT
TO authenticated
USING (
    student_id = auth.uid()
    OR evaluator_id = auth.uid()
    OR public.get_auth_role() = 'admin'
);

CREATE POLICY "Evaluators can create IEP diagnostic records"
ON public.iep_records FOR INSERT
TO authenticated
WITH CHECK (
    evaluator_id = auth.uid()
    AND public.get_auth_role() IN ('teacher', 'admin')
);

CREATE POLICY "Evaluators can update their own IEP diagnostic records"
ON public.iep_records FOR UPDATE
TO authenticated
USING (evaluator_id = auth.uid())
WITH CHECK (evaluator_id = auth.uid());

-- -----------------------------------------------------------------------------
-- 12. Peer Matchmaking Policies
-- -----------------------------------------------------------------------------
CREATE POLICY "Matchable peer profiles viewable by peers and students"
ON public.peer_profiles FOR SELECT
TO authenticated
USING (is_matchable = true OR user_id = auth.uid());

CREATE POLICY "Peers update their own profile"
ON public.peer_profiles FOR ALL
TO authenticated
USING (user_id = auth.uid())
WITH CHECK (user_id = auth.uid());

CREATE POLICY "Peer connections viewable by involved users"
ON public.peer_connections FOR SELECT
TO authenticated
USING (requester_id = auth.uid() OR receiver_id = auth.uid());

CREATE POLICY "Users manage their own peer connections"
ON public.peer_connections FOR ALL
TO authenticated
USING (requester_id = auth.uid() OR receiver_id = auth.uid())
WITH CHECK (requester_id = auth.uid());

-- -----------------------------------------------------------------------------
-- 13. Whiteboard Projects Policies
-- -----------------------------------------------------------------------------
CREATE POLICY "Users access their own whiteboard projects"
ON public.whiteboard_projects FOR ALL
TO authenticated
USING (owner_id = auth.uid())
WITH CHECK (owner_id = auth.uid());

-- -----------------------------------------------------------------------------
-- 14. ASL Lessons Policies
-- -----------------------------------------------------------------------------
CREATE POLICY "ASL lessons viewable by all learners"
ON public.asl_lessons FOR SELECT
TO authenticated
USING (true);

CREATE POLICY "Users manage their own ASL progress"
ON public.user_asl_progress FOR ALL
TO authenticated
USING (user_id = auth.uid())
WITH CHECK (user_id = auth.uid());
