import {
  Announcement,
  AnnouncementPriority,
  Assignment,
  AssignmentSubmission,
  IEPAssessmentRecord,
} from '@equilearn/contracts';
import { supabase, isSupabaseConfigured } from '../lib/supabase';

const API_BASE = 'http://localhost:4000/api';
const STORAGE_KEYS = {
  ANNOUNCEMENTS: 'equilearn_teacher_announcements_v1',
  IEP_RECORDS: 'equilearn_teacher_iep_v1',
};

export interface TeacherSubmissionItem extends AssignmentSubmission {
  assignmentTitle?: string;
  subject?: string;
  pointsPossible?: number;
}

const DEFAULT_ANNOUNCEMENTS: Announcement[] = [
  {
    id: 'ann-001',
    title: 'Midterm Review Session & Extended Time Options',
    content:
      'Our Biology and Mathematics midterm review session is scheduled for Thursday at 2:00 PM in Room 204. Students using DTS simplified instructions or audio narration may bring headphones.',
    authorId: 'usr-teacher-001',
    authorName: 'Dr. Sarah Johnson',
    priority: 'important',
    createdAt: new Date(Date.now() - 3600000 * 3).toISOString(),
    acknowledgedCount: 24,
    totalStudents: 28,
  },
  {
    id: 'ann-002',
    title: 'New Curated Flashcards Added to Learning Hub',
    content:
      'I have published the Cellular Biology & Organelles flashcard deck. Practice 10 minutes a day using Focus Mode.',
    authorId: 'usr-teacher-001',
    authorName: 'Dr. Sarah Johnson',
    priority: 'normal',
    createdAt: new Date(Date.now() - 86400000).toISOString(),
    acknowledgedCount: 27,
    totalStudents: 28,
  },
];

function safeGetStorage<T>(key: string, fallback: T): T {
  try {
    if (typeof localStorage === 'undefined') return fallback;
    const raw = localStorage.getItem(key);
    return raw ? (JSON.parse(raw) as T) : fallback;
  } catch {
    return fallback;
  }
}

function safeSetStorage<T>(key: string, value: T): void {
  try {
    if (typeof localStorage !== 'undefined') {
      localStorage.setItem(key, JSON.stringify(value));
    }
  } catch {
    // Ignore storage quota errors
  }
}

export const teacherService = {
  async getAnnouncements(): Promise<Announcement[]> {
    try {
      const res = await fetch(`${API_BASE}/announcements`);
      if (res.ok) {
        const json = await res.json();
        if (json.success && Array.isArray(json.data) && json.data.length > 0) {
          safeSetStorage(STORAGE_KEYS.ANNOUNCEMENTS, json.data);
          return json.data;
        }
      }
    } catch {
      // Fallback
    }

    if (isSupabaseConfigured && supabase) {
      try {
        const { data, error } = await supabase
          .from('announcements')
          .select('*, announcement_acknowledgments(student_id)')
          .order('created_at', { ascending: false });

        if (!error && Array.isArray(data) && data.length > 0) {
          const liveAnnouncements: Announcement[] = data.map((row) => {
            const acks = Array.isArray(row.announcement_acknowledgments)
              ? row.announcement_acknowledgments.map((a: any) => a.student_id)
              : [];
            return {
              id: row.id,
              title: row.title,
              content: row.content,
              authorId: row.author_id,
              authorName: 'Dr. Sarah Johnson',
              priority: row.priority || 'normal',
              createdAt: row.created_at,
              acknowledgedCount: acks.length,
              totalStudents: 28,
              acknowledgedByStudentIds: acks,
            };
          });
          safeSetStorage(STORAGE_KEYS.ANNOUNCEMENTS, liveAnnouncements);
          return liveAnnouncements;
        }
      } catch (err) {
        console.warn('[teacherService] Supabase getAnnouncements error:', err);
      }
    }

    return safeGetStorage<Announcement[]>(STORAGE_KEYS.ANNOUNCEMENTS, DEFAULT_ANNOUNCEMENTS);
  },

  async createAnnouncement(payload: {
    title: string;
    content: string;
    priority: AnnouncementPriority;
    authorName: string;
    authorId?: string;
  }): Promise<Announcement> {
    try {
      const res = await fetch(`${API_BASE}/announcements`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      if (res.ok) {
        const json = await res.json();
        if (json.success && json.data) {
          const current = safeGetStorage<Announcement[]>(STORAGE_KEYS.ANNOUNCEMENTS, DEFAULT_ANNOUNCEMENTS);
          safeSetStorage(STORAGE_KEYS.ANNOUNCEMENTS, [json.data, ...current]);
          return json.data;
        }
      }
    } catch {
      // Offline fallback
    }

    // Direct Supabase insert fallback
    if (isSupabaseConfigured && supabase) {
      try {
        const isUuid = (str?: string) =>
          Boolean(str && /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(str));

        let validAuthorId = payload.authorId;
        if (!isUuid(validAuthorId)) {
          const { data: teacherProfile } = await supabase
            .from('profiles')
            .select('id')
            .eq('role', 'teacher')
            .limit(1)
            .maybeSingle();
          if (teacherProfile) validAuthorId = teacherProfile.id;
        }

        const { data: cls } = await supabase.from('classes').select('id').limit(1).maybeSingle();

        if (validAuthorId) {
          const { data: supaRow, error } = await supabase
            .from('announcements')
            .insert({
              author_id: validAuthorId,
              class_id: cls?.id || null,
              title: payload.title,
              content: payload.content,
              priority: payload.priority || 'normal',
            })
            .select()
            .maybeSingle();

          if (!error && supaRow) {
            const created: Announcement = {
              id: supaRow.id,
              title: supaRow.title,
              content: supaRow.content,
              authorId: supaRow.author_id,
              authorName: payload.authorName,
              priority: supaRow.priority,
              createdAt: supaRow.created_at,
              acknowledgedCount: 0,
              totalStudents: 28,
            };
            const current = safeGetStorage<Announcement[]>(STORAGE_KEYS.ANNOUNCEMENTS, DEFAULT_ANNOUNCEMENTS);
            safeSetStorage(STORAGE_KEYS.ANNOUNCEMENTS, [created, ...current]);
            return created;
          }
        }
      } catch (err) {
        console.warn('[teacherService] Direct Supabase announcement insert error:', err);
      }
    }

    const created: Announcement = {
      id: `ann-${Date.now()}`,
      title: payload.title,
      content: payload.content,
      authorId: 'usr-teacher-001',
      authorName: payload.authorName,
      priority: payload.priority,
      createdAt: new Date().toISOString(),
      acknowledgedCount: 0,
      totalStudents: 28,
    };
    const current = safeGetStorage<Announcement[]>(STORAGE_KEYS.ANNOUNCEMENTS, DEFAULT_ANNOUNCEMENTS);
    safeSetStorage(STORAGE_KEYS.ANNOUNCEMENTS, [created, ...current]);
    return created;
  },

  async getSubmissionsForGrading(): Promise<TeacherSubmissionItem[]> {
    try {
      const res = await fetch(`${API_BASE}/teacher/submissions`);
      if (res.ok) {
        const json = await res.json();
        if (json.success && Array.isArray(json.data)) {
          return json.data;
        }
      }
    } catch {
      // Offline fallback
    }
    return [];
  },

  async gradeSubmission(
    submissionId: string,
    payload: { score: number; maxScore: number; feedbackNotes: string }
  ): Promise<AssignmentSubmission | null> {
    try {
      const res = await fetch(`${API_BASE}/teacher/submissions/${submissionId}/grade`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      if (res.ok) {
        const json = await res.json();
        if (json.success && json.data) {
          return json.data;
        }
      }
    } catch {
      // Offline fallback
    }
    return {
      id: submissionId,
      assignmentId: '',
      studentId: '',
      studentName: '',
      submittedAt: new Date().toISOString(),
      submissionType: 'mixed',
      status: 'graded',
      grade: {
        score: payload.score,
        maxScore: payload.maxScore,
        feedbackNotes: payload.feedbackNotes,
        gradedAt: new Date().toISOString(),
      },
    };
  },

  async createAssignment(payload: {
    title: string;
    subject: string;
    grade: string;
    description: string;
    simplifiedInstructions?: string;
    estimatedMinutes: number;
    pointsPossible: number;
    teacherName: string;
    teacherId?: string;
    classId?: string;
  }): Promise<Assignment> {
    try {
      const res = await fetch(`${API_BASE}/teacher/assignments`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      if (res.ok) {
        const json = await res.json();
        if (json.success && json.data) {
          return json.data;
        }
      }
    } catch {
      // Offline fallback
    }

    // Direct Supabase insert if API server is not running or unreachable
    if (isSupabaseConfigured && supabase) {
      try {
        let validTeacherId = payload.teacherId;
        const isUuid = (str?: string) =>
          Boolean(str && /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(str));

        if (!isUuid(validTeacherId)) {
          const { data: teacherProfile } = await supabase
            .from('profiles')
            .select('id')
            .eq('role', 'teacher')
            .limit(1)
            .maybeSingle();
          if (teacherProfile) validTeacherId = teacherProfile.id;
        }

        let validClassId = payload.classId;
        if (!isUuid(validClassId)) {
          const { data: cls } = await supabase.from('classes').select('id').limit(1).maybeSingle();
          if (cls) validClassId = cls.id;
        }

        if (validTeacherId) {
          const { data: supaRow, error } = await supabase
            .from('assignments')
            .insert({
              teacher_id: validTeacherId,
              class_id: validClassId || null,
              title: payload.title,
              subject: payload.subject,
              grade: payload.grade || 'Grade 10',
              description: payload.description,
              simplified_instructions: payload.simplifiedInstructions || null,
              due_date: new Date(Date.now() + 86400000 * 5).toISOString(),
              estimated_minutes: payload.estimatedMinutes,
              points_possible: payload.pointsPossible,
              materials: [],
            })
            .select()
            .maybeSingle();

          if (!error && supaRow) {
            return {
              id: supaRow.id,
              title: supaRow.title,
              subject: supaRow.subject,
              grade: supaRow.grade,
              description: supaRow.description,
              simplifiedInstructions: supaRow.simplified_instructions,
              dueDate: supaRow.due_date,
              estimatedMinutes: supaRow.estimated_minutes,
              pointsPossible: supaRow.points_possible,
              teacherName: payload.teacherName,
              materials: supaRow.materials || [],
              status: 'not_started',
            };
          }
        }
      } catch (err) {
        console.warn('[teacherService] Direct Supabase insert notice:', err);
      }
    }

    return {
      id: `asg-${Date.now()}`,
      title: payload.title,
      subject: payload.subject,
      grade: payload.grade,
      description: payload.description,
      simplifiedInstructions: payload.simplifiedInstructions,
      dueDate: new Date(Date.now() + 86400000 * 5).toISOString(),
      estimatedMinutes: payload.estimatedMinutes,
      pointsPossible: payload.pointsPossible,
      teacherName: payload.teacherName,
      status: 'not_started',
    };
  },

  async getIEPRecords(): Promise<IEPAssessmentRecord[]> {
    try {
      const res = await fetch(`${API_BASE}/iep`);
      if (res.ok) {
        const json = await res.json();
        if (json.success && Array.isArray(json.data) && json.data.length > 0) {
          safeSetStorage(STORAGE_KEYS.IEP_RECORDS, json.data);
          return json.data;
        }
      }
    } catch {
      // Fallback
    }

    if (isSupabaseConfigured && supabase) {
      try {
        const { data, error } = await supabase
          .from('iep_records')
          .select('*')
          .order('evaluated_at', { ascending: false });

        if (!error && Array.isArray(data) && data.length > 0) {
          const liveRecords: IEPAssessmentRecord[] = data.map((row) => ({
            id: row.id,
            studentId: row.student_id,
            studentName: row.student_name,
            gradeLevel: row.grade_level,
            evaluatorName: row.evaluator_name,
            evaluatedAt: row.evaluated_at,
            scores: row.scores || {},
            domainSummaries: row.domain_summaries || [],
            overallAverage: Number(row.overall_average),
            recommendedAccommodations: row.recommended_accommodations || [],
            educatorNotes: row.educator_notes || '',
          }));
          safeSetStorage(STORAGE_KEYS.IEP_RECORDS, liveRecords);
          return liveRecords;
        }
      } catch (err) {
        console.warn('[teacherService] Supabase getIEPRecords fallback:', err);
      }
    }

    return safeGetStorage<IEPAssessmentRecord[]>(STORAGE_KEYS.IEP_RECORDS, []);
  },

  async saveIEPRecord(
    record: Omit<IEPAssessmentRecord, 'id' | 'evaluatedAt'> & { evaluatorId?: string }
  ): Promise<IEPAssessmentRecord> {
    try {
      const res = await fetch(`${API_BASE}/iep`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(record),
      });
      if (res.ok) {
        const json = await res.json();
        if (json.success && json.data) {
          const current = safeGetStorage<IEPAssessmentRecord[]>(STORAGE_KEYS.IEP_RECORDS, []);
          safeSetStorage(STORAGE_KEYS.IEP_RECORDS, [json.data, ...current]);
          return json.data;
        }
      }
    } catch {
      // Fallback
    }

    // Direct Supabase insert fallback
    if (isSupabaseConfigured && supabase) {
      try {
        const isUuid = (str?: string) =>
          Boolean(str && /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(str));

        let validStudentId = record.studentId;
        if (!isUuid(validStudentId)) {
          const { data: studentProfile } = await supabase
            .from('profiles')
            .select('id')
            .eq('role', 'student')
            .limit(1)
            .maybeSingle();
          if (studentProfile) validStudentId = studentProfile.id;
        }

        let validEvaluatorId = record.evaluatorId;
        if (!isUuid(validEvaluatorId)) {
          const { data: teacherProfile } = await supabase
            .from('profiles')
            .select('id')
            .eq('role', 'teacher')
            .limit(1)
            .maybeSingle();
          if (teacherProfile) validEvaluatorId = teacherProfile.id;
        }

        if (validStudentId && validEvaluatorId) {
          const { data: supaRow, error } = await supabase
            .from('iep_records')
            .insert({
              student_id: validStudentId,
              evaluator_id: validEvaluatorId,
              student_name: record.studentName,
              grade_level: record.gradeLevel || 'Grade 10',
              evaluator_name: record.evaluatorName,
              scores: record.scores || {},
              domain_summaries: record.domainSummaries || [],
              overall_average: record.overallAverage || 0,
              recommended_accommodations: record.recommendedAccommodations || [],
              educator_notes: record.educatorNotes || '',
            })
            .select()
            .maybeSingle();

          if (!error && supaRow) {
            const saved: IEPAssessmentRecord = {
              id: supaRow.id,
              studentId: supaRow.student_id,
              studentName: supaRow.student_name,
              gradeLevel: supaRow.grade_level,
              evaluatorName: supaRow.evaluator_name,
              evaluatedAt: supaRow.evaluated_at,
              scores: supaRow.scores,
              domainSummaries: supaRow.domain_summaries,
              overallAverage: Number(supaRow.overall_average),
              recommendedAccommodations: supaRow.recommended_accommodations,
              educatorNotes: supaRow.educator_notes,
            };
            const current = safeGetStorage<IEPAssessmentRecord[]>(STORAGE_KEYS.IEP_RECORDS, []);
            safeSetStorage(STORAGE_KEYS.IEP_RECORDS, [saved, ...current]);
            return saved;
          }
        }
      } catch (err) {
        console.warn('[teacherService] Direct Supabase IEP insert error:', err);
      }
    }

    const saved: IEPAssessmentRecord = {
      ...record,
      id: `iep-${Date.now()}`,
      evaluatedAt: new Date().toISOString(),
    };
    const current = safeGetStorage<IEPAssessmentRecord[]>(STORAGE_KEYS.IEP_RECORDS, []);
    safeSetStorage(STORAGE_KEYS.IEP_RECORDS, [saved, ...current]);
    return saved;
  },
};
