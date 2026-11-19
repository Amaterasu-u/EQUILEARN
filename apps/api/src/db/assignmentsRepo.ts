import { Assignment, AssignmentSubmission } from '@equilearn/contracts';
import { supabase, isSupabaseConfigured } from './supabaseClient.js';
import { assignmentsStore, submissionsStore } from '../store/memoryStore.js';

export const assignmentsRepo = {
  async getAssignments(): Promise<Assignment[]> {
    if (isSupabaseConfigured) {
      try {
        const { data, error } = await supabase
          .from('assignments')
          .select('*')
          .order('due_date', { ascending: true });

        if (!error && Array.isArray(data) && data.length > 0) {
          return data.map((row) => ({
            id: row.id,
            title: row.title,
            subject: row.subject,
            grade: row.grade,
            description: row.description,
            simplifiedInstructions: row.simplified_instructions,
            dueDate: row.due_date,
            estimatedMinutes: row.estimated_minutes,
            pointsPossible: row.points_possible,
            teacherName: row.teacher_name || 'Dr. Sarah Johnson',
            materials: row.materials || [],
            status: row.status || 'not_started',
          }));
        }
      } catch (err) {
        console.warn('[assignmentsRepo] Supabase query error, using local store:', err);
      }
    }
    return assignmentsStore;
  },

  async getAssignmentById(id: string): Promise<Assignment | null> {
    if (isSupabaseConfigured) {
      try {
        const { data, error } = await supabase
          .from('assignments')
          .select('*')
          .eq('id', id)
          .maybeSingle();

        if (!error && data) {
          return {
            id: data.id,
            title: data.title,
            subject: data.subject,
            grade: data.grade,
            description: data.description,
            simplifiedInstructions: data.simplified_instructions,
            dueDate: data.due_date,
            estimatedMinutes: data.estimated_minutes,
            pointsPossible: data.points_possible,
            teacherName: data.teacher_name || 'Dr. Sarah Johnson',
            materials: data.materials || [],
            status: data.status || 'not_started',
          };
        }
      } catch {
        // Fallback
      }
    }
    return assignmentsStore.find((a) => a.id === id) || null;
  },

  async createAssignment(
    assignment: Assignment & { teacherId?: string; classId?: string }
  ): Promise<Assignment> {
    if (isSupabaseConfigured) {
      try {
        const isUuid = (str?: string) =>
          Boolean(str && /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(str));

        let validTeacherId = assignment.teacherId;
        if (!isUuid(validTeacherId)) {
          // Look up the teacher profile from Supabase
          const { data: teacherProfile } = await supabase
            .from('profiles')
            .select('id')
            .eq('role', 'teacher')
            .limit(1)
            .maybeSingle();

          if (teacherProfile) {
            validTeacherId = teacherProfile.id;
          }
        }

        let validClassId = assignment.classId;
        if (!isUuid(validClassId)) {
          const { data: classRow } = await supabase
            .from('classes')
            .select('id')
            .limit(1)
            .maybeSingle();

          if (classRow) {
            validClassId = classRow.id;
          }
        }

        if (validTeacherId) {
          const { data, error } = await supabase
            .from('assignments')
            .insert({
              teacher_id: validTeacherId,
              class_id: validClassId || null,
              title: assignment.title,
              subject: assignment.subject,
              grade: assignment.grade || 'Grade 10',
              description: assignment.description,
              simplified_instructions: assignment.simplifiedInstructions || null,
              due_date: assignment.dueDate || new Date(Date.now() + 86400000 * 5).toISOString(),
              estimated_minutes: assignment.estimatedMinutes || 30,
              points_possible: assignment.pointsPossible || 100,
              materials: assignment.materials || [],
            })
            .select()
            .maybeSingle();

          if (error) {
            console.error('[assignmentsRepo] createAssignment insert error:', error);
          } else if (data) {
            assignment.id = data.id;
          }
        } else {
          console.warn('[assignmentsRepo] No valid teacher_id found to attach to assignment');
        }
      } catch (err) {
        console.warn('[assignmentsRepo] createAssignment insert exception:', err);
      }
    }
    assignmentsStore.unshift(assignment);
    return assignment;
  },

  async getSubmissionsByStudent(studentId: string): Promise<AssignmentSubmission[]> {
    if (isSupabaseConfigured) {
      try {
        const { data, error } = await supabase
          .from('assignment_submissions')
          .select('*')
          .eq('student_id', studentId);

        if (!error && Array.isArray(data) && data.length > 0) {
          return data.map((row) => ({
            id: row.id,
            assignmentId: row.assignment_id,
            studentId: row.student_id,
            studentName: row.student_name || 'Student',
            submittedAt: row.submitted_at,
            submissionType: row.submission_type,
            textContent: row.text_content,
            fileAttachment: row.file_attachment_metadata,
            audioTranscript: row.audio_transcript,
            status: row.status,
            grade: row.grade_score != null
              ? {
                  score: Number(row.grade_score),
                  maxScore: Number(row.grade_max_score || 100),
                  feedbackNotes: row.feedback_notes || '',
                  gradedAt: row.graded_at || row.updated_at,
                }
              : undefined,
          }));
        }
      } catch {
        // Fallback
      }
    }
    return submissionsStore.filter((s) => s.studentId === studentId);
  },

  async getAllSubmissionsForGrading(): Promise<AssignmentSubmission[]> {
    if (isSupabaseConfigured) {
      try {
        const { data, error } = await supabase
          .from('assignment_submissions')
          .select('*')
          .order('submitted_at', { ascending: false });

        if (!error && Array.isArray(data) && data.length > 0) {
          return data.map((row) => ({
            id: row.id,
            assignmentId: row.assignment_id,
            studentId: row.student_id,
            studentName: row.student_name || 'Student',
            submittedAt: row.submitted_at,
            submissionType: row.submission_type,
            textContent: row.text_content,
            fileAttachment: row.file_attachment_metadata,
            audioTranscript: row.audio_transcript,
            status: row.status,
            grade: row.grade_score != null
              ? {
                  score: Number(row.grade_score),
                  maxScore: Number(row.grade_max_score || 100),
                  feedbackNotes: row.feedback_notes || '',
                  gradedAt: row.graded_at || row.updated_at,
                }
              : undefined,
          }));
        }
      } catch {
        // Fallback
      }
    }
    return submissionsStore;
  },

  async createSubmission(sub: AssignmentSubmission): Promise<AssignmentSubmission> {
    if (isSupabaseConfigured) {
      try {
        const { data, error } = await supabase
          .from('assignment_submissions')
          .insert({
            assignment_id: sub.assignmentId,
            student_id: sub.studentId,
            submission_type: sub.submissionType,
            text_content: sub.textContent,
            file_attachment_metadata: sub.fileAttachment,
            audio_transcript: sub.audioTranscript,
            status: sub.status,
          })
          .select()
          .maybeSingle();

        if (!error && data) {
          sub.id = data.id;
        }
      } catch (err) {
        console.warn('[assignmentsRepo] createSubmission insert error:', err);
      }
    }
    submissionsStore.unshift(sub);
    return sub;
  },

  async gradeSubmission(
    submissionId: string,
    score: number,
    maxScore: number,
    feedbackNotes: string
  ): Promise<AssignmentSubmission | null> {
    if (isSupabaseConfigured) {
      try {
        const { data, error } = await supabase
          .from('assignment_submissions')
          .update({
            status: 'graded',
            grade_score: score,
            grade_max_score: maxScore,
            feedback_notes: feedbackNotes,
            graded_at: new Date().toISOString(),
          })
          .eq('id', submissionId)
          .select()
          .maybeSingle();

        if (!error && data) {
          // Also update memoryStore
          const inMem = submissionsStore.find((s) => s.id === submissionId);
          if (inMem) {
            inMem.status = 'graded';
            inMem.grade = {
              score,
              maxScore,
              feedbackNotes,
              gradedAt: new Date().toISOString(),
            };
          }
          return inMem || {
            id: submissionId,
            assignmentId: data.assignment_id,
            studentId: data.student_id,
            studentName: 'Student',
            submittedAt: data.submitted_at,
            submissionType: data.submission_type,
            status: 'graded',
            grade: { score, maxScore, feedbackNotes, gradedAt: new Date().toISOString() },
          };
        }
      } catch (err) {
        console.warn('[assignmentsRepo] gradeSubmission update error:', err);
      }
    }

    const target = submissionsStore.find((s) => s.id === submissionId);
    if (target) {
      target.status = 'graded';
      target.grade = {
        score,
        maxScore,
        feedbackNotes,
        gradedAt: new Date().toISOString(),
      };
      return target;
    }
    return null;
  },
};
