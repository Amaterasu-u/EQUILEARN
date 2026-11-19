import { ASLLesson, PeerMatchProfile, WhiteboardProject } from '@equilearn/contracts';
import { supabase, isSupabaseConfigured } from './supabaseClient.js';
import { aslLessonsStore, peerMatchesStore, whiteboardProjectsStore } from '../store/memoryStore.js';

export const peerRepo = {
  async getMatches(): Promise<PeerMatchProfile[]> {
    if (isSupabaseConfigured) {
      try {
        const { data, error } = await supabase
          .from('peer_profiles')
          .select('*, profiles(full_name)')
          .eq('is_matchable', true);

        if (!error && Array.isArray(data) && data.length > 0) {
          return data.map((row) => ({
            id: row.user_id,
            fullName: row.profiles?.full_name || 'Peer Learner',
            gradeLevel: row.grade_level,
            strongSubjects: row.strong_subjects || [],
            seekingHelpIn: row.seeking_help_in || [],
            studyStyle: row.study_style,
            availability: row.availability,
            compatibilityScore: 92,
            status: 'online',
            isConnected: false,
          }));
        }
      } catch (err) {
        console.warn('[peerRepo] getMatches error:', err);
      }
    }
    return peerMatchesStore;
  },

  async toggleConnection(peerId: string): Promise<PeerMatchProfile | null> {
    const peer = peerMatchesStore.find((p) => p.id === peerId);
    if (peer) {
      peer.isConnected = !peer.isConnected;
      return peer;
    }
    if (isSupabaseConfigured) {
      const matches = await this.getMatches();
      const match = matches.find((m) => m.id === peerId);
      if (match) {
        match.isConnected = !match.isConnected;
        return match;
      }
    }
    return null;
  },

  async getWhiteboards(): Promise<WhiteboardProject[]> {
    if (isSupabaseConfigured) {
      try {
        const { data, error } = await supabase
          .from('whiteboard_projects')
          .select('*')
          .order('updated_at', { ascending: false });

        if (!error && Array.isArray(data) && data.length > 0) {
          return data.map((row) => ({
            id: row.id,
            title: row.title,
            subject: row.subject,
            updatedAt: row.updated_at,
            strokes: row.strokes || [],
          }));
        }
      } catch (err) {
        console.warn('[peerRepo] getWhiteboards error:', err);
      }
    }
    return whiteboardProjectsStore;
  },

  async saveWhiteboard(
    project: WhiteboardProject & { ownerId?: string }
  ): Promise<WhiteboardProject> {
    if (isSupabaseConfigured) {
      try {
        const isUuid = (str?: string) =>
          Boolean(str && /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(str));

        let validOwnerId = project.ownerId;
        if (!isUuid(validOwnerId)) {
          const { data: userProfile } = await supabase
            .from('profiles')
            .select('id')
            .limit(1)
            .maybeSingle();
          if (userProfile) validOwnerId = userProfile.id;
        }

        if (validOwnerId) {
          const isExistingUuid = isUuid(project.id);
          const { data, error } = await supabase
            .from('whiteboard_projects')
            .upsert({
              ...(isExistingUuid ? { id: project.id } : {}),
              owner_id: validOwnerId,
              title: project.title,
              subject: project.subject || 'General',
              strokes: project.strokes || [],
              updated_at: new Date().toISOString(),
            })
            .select()
            .maybeSingle();

          if (error) {
            console.error('[peerRepo] saveWhiteboard error:', error);
          } else if (data) {
            project.id = data.id;
          }
        }
      } catch (err) {
        console.warn('[peerRepo] saveWhiteboard exception:', err);
      }
    }
    const idx = whiteboardProjectsStore.findIndex((w) => w.id === project.id);
    if (idx >= 0) {
      whiteboardProjectsStore[idx] = project;
    } else {
      whiteboardProjectsStore.unshift(project);
    }
    return project;
  },

  async getASLLessons(): Promise<ASLLesson[]> {
    if (isSupabaseConfigured) {
      try {
        const { data, error } = await supabase
          .from('asl_lessons')
          .select('*')
          .order('lesson_number', { ascending: true });

        if (!error && Array.isArray(data) && data.length > 0) {
          return data.map((row) => ({
            id: row.id,
            lessonNumber: row.lesson_number,
            title: row.title,
            category: row.category,
            difficulty: row.difficulty,
            description: row.description,
            handshapeTip: row.handshape_tip,
            completed: false,
            lessonUrl: row.lesson_url,
          }));
        }
      } catch (err) {
        console.warn('[peerRepo] getASLLessons error:', err);
      }
    }
    return aslLessonsStore;
  },

  async toggleASLLesson(lessonId: string): Promise<ASLLesson | null> {
    const lesson = aslLessonsStore.find((l) => l.id === lessonId);
    if (lesson) {
      lesson.completed = !lesson.completed;
      return lesson;
    }
    return null;
  },
};
