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
CREATE POLICY "Students upload their own assignment files"
ON storage.objects FOR INSERT
TO authenticated
WITH CHECK (
    bucket_id = 'assignment-submissions'
    AND (storage.foldername(name))[1] = auth.uid()::text
);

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
CREATE POLICY "Teachers upload course materials"
ON storage.objects FOR INSERT
TO authenticated
WITH CHECK (
    bucket_id = 'course-materials'
    AND public.get_auth_role() IN ('teacher', 'admin')
);

CREATE POLICY "Everyone reads course materials"
ON storage.objects FOR SELECT
TO authenticated
USING (bucket_id = 'course-materials');
