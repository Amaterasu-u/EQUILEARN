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

  async createAnnouncement(announcement: Announcement): Promise<Announcement> {
    if (isSupabaseConfigured) {
      try {
        const { data, error } = await supabase
          .from('announcements')
          .insert({
            title: announcement.title,
            content: announcement.content,
            priority: announcement.priority,
          })
          .select()
          .maybeSingle();

        if (!error && data) {
          announcement.id = data.id;
        }
      } catch (err) {
        console.warn('[teacherRepo] createAnnouncement insert error:', err);
      }
    }
    announcementsStore.unshift(announcement);
    return announcement;
  },

  async acknowledgeAnnouncement(announcementId: string, studentId: string): Promise<Announcement | null> {
    if (isSupabaseConfigured) {
      try {
        await supabase
          .from('announcement_acknowledgments')
          .upsert({
            announcement_id: announcementId,
            student_id: studentId,
          });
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

  async saveIEPRecord(record: IEPAssessmentRecord): Promise<IEPAssessmentRecord> {
    if (isSupabaseConfigured) {
      try {
        const { data, error } = await supabase
          .from('iep_records')
          .insert({
            student_id: record.studentId,
            student_name: record.studentName,
            grade_level: record.gradeLevel,
            evaluator_name: record.evaluatorName,
            scores: record.scores,
            domain_summaries: record.domainSummaries,
            overall_average: record.overallAverage,
            recommended_accommodations: record.recommendedAccommodations,
            educator_notes: record.educatorNotes,
          })
          .select()
          .maybeSingle();

        if (!error && data) {
          record.id = data.id;
        }
      } catch (err) {
        console.warn('[teacherRepo] saveIEPRecord error:', err);
      }
    }
    iepRecordsStore.unshift(record);
    return record;
  },
};
