import { Announcement, IEPAssessmentRecord } from '@equilearn/contracts';
import { supabase, isSupabaseConfigured } from './supabaseClient.js';
import { announcementsStore, iepRecordsStore } from '../store/memoryStore.js';

export const teacherRepo = {
  async getAnnouncements(): Promise<Announcement[]> {
    if (isSupabaseConfigured) {
      try {
        const { data, error } = await supabase
          .from('announcements')
          .select('*, announcement_acknowledgments(student_id)')
          .order('created_at', { ascending: false });

        if (!error && Array.isArray(data) && data.length > 0) {
          return data.map((row) => {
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
        }
      } catch (err) {
        console.warn('[teacherRepo] getAnnouncements error:', err);
      }
    }
    return announcementsStore;
  },

  async createAnnouncement(
    announcement: Announcement & { authorId?: string; classId?: string }
  ): Promise<Announcement> {
    if (isSupabaseConfigured) {
      try {
        const isUuid = (str?: string) =>
          Boolean(str && /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(str));

        let validAuthorId = announcement.authorId;
        if (!isUuid(validAuthorId)) {
          const { data: teacherProfile } = await supabase
            .from('profiles')
            .select('id')
            .eq('role', 'teacher')
            .limit(1)
            .maybeSingle();

          if (teacherProfile) {
            validAuthorId = teacherProfile.id;
          }
        }

        let validClassId = announcement.classId;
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

        if (validAuthorId) {
          const { data, error } = await supabase
            .from('announcements')
            .insert({
              author_id: validAuthorId,
              class_id: validClassId || null,
              title: announcement.title,
              content: announcement.content,
              priority: announcement.priority || 'normal',
            })
            .select()
            .maybeSingle();

          if (error) {
            console.error('[teacherRepo] createAnnouncement insert error:', error);
          } else if (data) {
            announcement.id = data.id;
            announcement.authorId = data.author_id;
          }
        } else {
          console.warn('[teacherRepo] No valid author_id found to create announcement');
        }
      } catch (err) {
        console.warn('[teacherRepo] createAnnouncement insert exception:', err);
      }
    }
    announcementsStore.unshift(announcement);
    return announcement;
  },

  async acknowledgeAnnouncement(announcementId: string, studentId: string): Promise<Announcement | null> {
    if (isSupabaseConfigured) {
      try {
        const isUuid = (str?: string) =>
          Boolean(str && /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(str));

        let validStudentId = studentId;
        if (!isUuid(validStudentId)) {
          const { data: studentProfile } = await supabase
            .from('profiles')
            .select('id')
            .eq('role', 'student')
            .limit(1)
            .maybeSingle();
          if (studentProfile) validStudentId = studentProfile.id;
        }

        if (isUuid(announcementId) && isUuid(validStudentId)) {
          await supabase
            .from('announcement_acknowledgments')
            .upsert({
              announcement_id: announcementId,
              student_id: validStudentId,
            });
        }
      } catch (err) {
        console.warn('[teacherRepo] acknowledgeAnnouncement error:', err);
      }
    }

    const ann = announcementsStore.find((a) => a.id === announcementId);
    if (ann) {
      const list = ann.acknowledgedByStudentIds || [];
      if (!list.includes(studentId)) {
        list.push(studentId);
        ann.acknowledgedByStudentIds = list;
        ann.acknowledgedCount += 1;
      }
      return ann;
    }
    return null;
  },

  async getIEPRecords(): Promise<IEPAssessmentRecord[]> {
    if (isSupabaseConfigured) {
      try {
        const { data, error } = await supabase
          .from('iep_records')
          .select('*')
          .order('evaluated_at', { ascending: false });

        if (!error && Array.isArray(data) && data.length > 0) {
          return data.map((row) => ({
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
        }
      } catch (err) {
        console.warn('[teacherRepo] getIEPRecords error:', err);
      }
    }
    return iepRecordsStore;
  },

  async saveIEPRecord(
    record: IEPAssessmentRecord & { evaluatorId?: string }
  ): Promise<IEPAssessmentRecord> {
    if (isSupabaseConfigured) {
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
          const { data, error } = await supabase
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

          if (error) {
            console.error('[teacherRepo] saveIEPRecord insert error:', error);
          } else if (data) {
            record.id = data.id;
          }
        } else {
          console.warn('[teacherRepo] Missing valid student_id or evaluator_id for IEP record');
        }
      } catch (err) {
        console.warn('[teacherRepo] saveIEPRecord exception:', err);
      }
    }
    iepRecordsStore.unshift(record);
    return record;
  },
};
