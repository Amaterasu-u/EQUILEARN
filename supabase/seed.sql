-- =============================================================================
-- EquiLearn Safe Development Seed Data
-- =============================================================================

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
