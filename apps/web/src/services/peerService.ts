import { ASLLesson, PeerMatchProfile, WhiteboardProject } from '@equilearn/contracts';
import { supabase, isSupabaseConfigured } from '../lib/supabase';

const API_BASE = 'http://localhost:4000/api';
const STORAGE_KEYS = {
  MATCHES: 'equilearn_peer_matches_v1',
  WHITEBOARDS: 'equilearn_peer_whiteboards_v1',
  ASL: 'equilearn_peer_asl_v1',
};

const DEFAULT_MATCHES: PeerMatchProfile[] = [
  {
    id: 'peer-001',
    fullName: 'Jordan Kim',
    gradeLevel: 'Grade 10',
    strongSubjects: ['Mathematics', 'Physics'],
    seekingHelpIn: ['History', 'Literature'],
    studyStyle: 'visual',
    availability: 'Weekdays 4:00 PM - 6:00 PM',
    compatibilityScore: 94,
    status: 'online',
    isConnected: false,
  },
  {
    id: 'peer-002',
    fullName: 'Priya Nair',
    gradeLevel: 'Grade 10',
    strongSubjects: ['Biology', 'Chemistry'],
    seekingHelpIn: ['Mathematics'],
    studyStyle: 'structured',
    availability: 'Tue / Thu 3:30 PM - 5:30 PM',
    compatibilityScore: 89,
    status: 'online',
    isConnected: true,
  },
];

const DEFAULT_ASL: ASLLesson[] = [
  {
    id: 'asl-01',
    lessonNumber: 1,
    title: 'Greetings: Hello, Good Morning, Thank You',
    category: 'Basics & Greetings',
    difficulty: 'Beginner',
    description: 'Essential everyday greetings for welcoming peers and teachers in inclusive classrooms.',
    handshapeTip: 'Flat B-hand starting at the forehead and moving outward in a small salute for "Hello".',
    completed: true,
    lessonUrl: 'https://www.signlanguage101.com/free-lessons/asl-level-1/everyday-phrases',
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
    // Ignore
  }
}

export const peerService = {
  async getMatches(): Promise<PeerMatchProfile[]> {
    try {
      const res = await fetch(`${API_BASE}/peer/matches`);
      if (res.ok) {
        const json = await res.json();
        if (json.success && Array.isArray(json.data)) {
          safeSetStorage(STORAGE_KEYS.MATCHES, json.data);
          return json.data;
        }
      }
    } catch {
      // Fallback
    }
    return safeGetStorage<PeerMatchProfile[]>(STORAGE_KEYS.MATCHES, DEFAULT_MATCHES);
  },

  async toggleConnection(peerId: string): Promise<PeerMatchProfile | null> {
    try {
      const res = await fetch(`${API_BASE}/peer/matches/${peerId}/connect`, { method: 'POST' });
      if (res.ok) {
        const json = await res.json();
        if (json.success && json.data) {
          return json.data;
        }
      }
    } catch {
      // Fallback
    }
    const list = safeGetStorage<PeerMatchProfile[]>(STORAGE_KEYS.MATCHES, DEFAULT_MATCHES);
    const updated = list.map((p) => (p.id === peerId ? { ...p, isConnected: !p.isConnected } : p));
    safeSetStorage(STORAGE_KEYS.MATCHES, updated);
    return updated.find((p) => p.id === peerId) || null;
  },

  async getWhiteboards(): Promise<WhiteboardProject[]> {
    try {
      const res = await fetch(`${API_BASE}/peer/whiteboards`);
      if (res.ok) {
        const json = await res.json();
        if (json.success && Array.isArray(json.data) && json.data.length > 0) {
          safeSetStorage(STORAGE_KEYS.WHITEBOARDS, json.data);
          return json.data;
        }
      }
    } catch {
      // Fallback
    }

    if (isSupabaseConfigured && supabase) {
      try {
        const { data, error } = await supabase
          .from('whiteboard_projects')
          .select('*')
          .order('updated_at', { ascending: false });

        if (!error && Array.isArray(data) && data.length > 0) {
          const liveWbs: WhiteboardProject[] = data.map((row) => ({
            id: row.id,
            title: row.title,
            subject: row.subject || 'General',
            updatedAt: row.updated_at,
            strokes: row.strokes || [],
          }));
          safeSetStorage(STORAGE_KEYS.WHITEBOARDS, liveWbs);
          return liveWbs;
        }
      } catch (err) {
        console.warn('[peerService] Supabase getWhiteboards fallback error:', err);
      }
    }

    return safeGetStorage<WhiteboardProject[]>(STORAGE_KEYS.WHITEBOARDS, []);
  },

  async saveWhiteboard(project: {
    id?: string;
    title: string;
    subject: string;
    strokes: WhiteboardProject['strokes'];
    ownerId?: string;
  }): Promise<WhiteboardProject> {
    try {
      const res = await fetch(`${API_BASE}/peer/whiteboards`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(project),
      });
      if (res.ok) {
        const json = await res.json();
        if (json.success && json.data) {
          const current = safeGetStorage<WhiteboardProject[]>(STORAGE_KEYS.WHITEBOARDS, []);
          const filtered = current.filter((w) => w.id !== json.data.id);
          safeSetStorage(STORAGE_KEYS.WHITEBOARDS, [json.data, ...filtered]);
          return json.data;
        }
      }
    } catch {
      // Fallback
    }

    if (isSupabaseConfigured && supabase) {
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
          const { data: supaRow, error } = await supabase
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

          if (!error && supaRow) {
            const saved: WhiteboardProject = {
              id: supaRow.id,
              title: supaRow.title,
              subject: supaRow.subject,
              updatedAt: supaRow.updated_at,
              strokes: supaRow.strokes || [],
            };
            const current = safeGetStorage<WhiteboardProject[]>(STORAGE_KEYS.WHITEBOARDS, []);
            const filtered = current.filter((w) => w.id !== saved.id);
            safeSetStorage(STORAGE_KEYS.WHITEBOARDS, [saved, ...filtered]);
            return saved;
          }
        }
      } catch (err) {
        console.warn('[peerService] Direct Supabase saveWhiteboard error:', err);
      }
    }

    const saved: WhiteboardProject = {
      id: project.id || `wb-${Date.now()}`,
      title: project.title,
      subject: project.subject,
      updatedAt: new Date().toISOString(),
      strokes: project.strokes,
    };
    const current = safeGetStorage<WhiteboardProject[]>(STORAGE_KEYS.WHITEBOARDS, []);
    const filtered = current.filter((w) => w.id !== saved.id);
    safeSetStorage(STORAGE_KEYS.WHITEBOARDS, [saved, ...filtered]);
    return saved;
  },

  async getASLLessons(): Promise<ASLLesson[]> {
    try {
      const res = await fetch(`${API_BASE}/peer/asl`);
      if (res.ok) {
        const json = await res.json();
        if (json.success && Array.isArray(json.data)) {
          safeSetStorage(STORAGE_KEYS.ASL, json.data);
          return json.data;
        }
      }
    } catch {
      // Fallback
    }
    return safeGetStorage<ASLLesson[]>(STORAGE_KEYS.ASL, DEFAULT_ASL);
  },

  async toggleASLLesson(lessonId: string): Promise<ASLLesson | null> {
    try {
      const res = await fetch(`${API_BASE}/peer/asl/${lessonId}/toggle`, { method: 'POST' });
      if (res.ok) {
        const json = await res.json();
        if (json.success && json.data) {
          return json.data;
        }
      }
    } catch {
      // Fallback
    }
    const list = safeGetStorage<ASLLesson[]>(STORAGE_KEYS.ASL, DEFAULT_ASL);
    const updated = list.map((l) => (l.id === lessonId ? { ...l, completed: !l.completed } : l));
    safeSetStorage(STORAGE_KEYS.ASL, updated);
    return updated.find((l) => l.id === lessonId) || null;
  },
};
