import { Router, Request, Response } from 'express';
import { ClassScheduleItem, FlashcardDeck, EducationalResource } from '@equilearn/contracts';
import { supabase, isSupabaseConfigured } from '../db/supabaseClient.js';

export const scheduleRouter = Router();

const classSchedule: ClassScheduleItem[] = [
  {
    id: 'sch-001',
    dayOfWeek: 'Monday',
    startTime: '09:00 AM',
    endTime: '10:15 AM',
    subject: 'Biology (Cell Biology)',
    teacherName: 'Dr. Sarah Johnson',
    room: 'Science Lab 204',
    color: '#059669',
  },
  {
    id: 'sch-002',
    dayOfWeek: 'Monday',
    startTime: '10:30 AM',
    endTime: '11:45 AM',
    subject: 'World History (Modern Era)',
    teacherName: 'Prof. Marcus Vance',
    room: 'Humanities Hall 102',
    color: '#d97706',
  },
  {
    id: 'sch-003',
    dayOfWeek: 'Tuesday',
    startTime: '09:00 AM',
    endTime: '10:15 AM',
    subject: 'Mathematics (Calculus & Functions)',
    teacherName: 'Dr. Sarah Johnson',
    room: 'Math Building 301',
    color: '#2563eb',
  },
  {
    id: 'sch-004',
    dayOfWeek: 'Wednesday',
    startTime: '11:00 AM',
    endTime: '12:15 PM',
    subject: 'English Literature & Reading Skills',
    teacherName: 'Ms. Clara Davis',
    room: 'Language Wing 105',
    color: '#7c3aed',
  },
  {
    id: 'sch-005',
    dayOfWeek: 'Thursday',
    startTime: '01:00 PM',
    endTime: '02:30 PM',
    subject: 'Physics (Mechanics & Waves)',
    teacherName: 'Prof. Marcus Vance',
    room: 'Physics Lab 110',
    color: '#dc2626',
  },
  {
    id: 'sch-006',
    dayOfWeek: 'Friday',
    startTime: '10:00 AM',
    endTime: '11:30 AM',
    subject: 'Computer Science & Accessible Coding',
    teacherName: 'Alex Rivera (TA)',
    room: 'Computer Lab 402',
    color: '#0891b2',
  },
];

const flashcardDecks: FlashcardDeck[] = [
  {
    id: 'deck-bio-01',
    title: 'Biology: Cell Organelles & Functions',
    subject: 'Biology',
    description: 'Key vocabulary terms for cell biology, membranes, and cellular energy.',
    cards: [
      {
        id: 'c-01',
        deckId: 'deck-bio-01',
        front: 'Mitochondria',
        back: 'The powerhouse of the cell; produces ATP energy through cellular respiration.',
        hint: 'Think: Power generator',
        subject: 'Biology',
        mastered: false,
      },
      {
        id: 'c-02',
        deckId: 'deck-bio-01',
        front: 'Ribosome',
        back: 'Cellular molecular machine that synthesizes proteins by translating mRNA.',
        hint: 'Think: Protein factory',
        subject: 'Biology',
        mastered: true,
      },
      {
        id: 'c-03',
        deckId: 'deck-bio-01',
        front: 'Endoplasmic Reticulum',
        back: 'Network of membranous tubules within cytoplasm; rough ER has ribosomes for protein folding.',
        hint: 'Think: Cellular transport highway',
        subject: 'Biology',
        mastered: false,
      },
      {
        id: 'c-04',
        deckId: 'deck-bio-01',
        front: 'Chloroplast',
        back: 'Organelle found in plant cells that conducts photosynthesis using chlorophyll pigments.',
        hint: 'Think: Solar panel of plant cells',
        subject: 'Biology',
        mastered: false,
      },
    ],
  },
  {
    id: 'deck-math-01',
    title: 'Mathematics: Quadratic Equations & Roots',
    subject: 'Mathematics',
    description: 'Quadratic formula, discriminant, vertex form, and parabola behavior.',
    cards: [
      {
        id: 'c-05',
        deckId: 'deck-math-01',
        front: 'Quadratic Formula',
        back: 'x = (-b ± √(b² - 4ac)) / (2a)',
        hint: 'Sing it to "Pop Goes the Weasel"',
        subject: 'Mathematics',
        mastered: true,
      },
      {
        id: 'c-06',
        deckId: 'deck-math-01',
        front: 'Discriminant (Δ)',
        back: 'b² - 4ac. If Δ > 0: two real roots; if Δ = 0: one repeated root; if Δ < 0: two complex roots.',
        hint: 'The expression under the square root',
        subject: 'Mathematics',
        mastered: false,
      },
      {
        id: 'c-07',
        deckId: 'deck-math-01',
        front: 'Parabola Vertex x-coordinate',
        back: 'x = -b / (2a)',
        hint: 'Axis of symmetry',
        subject: 'Mathematics',
        mastered: true,
      },
    ],
  },
];

const educationalResources: EducationalResource[] = [
  {
    id: 'res-001',
    title: 'Interactive 3D Cell Explorer',
    subject: 'Biology',
    description: 'Explore plant and animal organelles with high-contrast tactile labeling and auditory narration.',
    durationMinutes: 15,
    category: 'interactive',
    url: 'https://learn.genetics.utah.edu/content/cells/insideacell/',
  },
  {
    id: 'res-002',
    title: 'Visual Quadratic Graphing & Parabolas',
    subject: 'Mathematics',
    description: 'Visual step-by-step parabola transformation with accessible audio pitch tracing.',
    durationMinutes: 12,
    category: 'video',
    url: 'https://www.khanacademy.org/math/algebra/x2f8bb11595b61c86:quadratic-functions-equations',
  },
  {
    id: 'res-003',
    title: 'World War II Timeline & Audio Transcripts',
    subject: 'History',
    description: 'High-contrast chronological timeline of pivotal WWII events with audio speech synthesis support.',
    durationMinutes: 20,
    category: 'article',
    url: 'https://www.nationalww2museum.org/war/articles',
  },
];

// GET /api/schedule
scheduleRouter.get('/schedule', async (_req: Request, res: Response) => {
  if (isSupabaseConfigured) {
    try {
      const { data, error } = await supabase
        .from('class_schedules')
        .select('*')
        .order('start_time', { ascending: true });

      if (!error && Array.isArray(data) && data.length > 0) {
        const liveItems: ClassScheduleItem[] = data.map((row) => ({
          id: row.id,
          dayOfWeek: row.day_of_week,
          startTime: row.start_time,
          endTime: row.end_time,
          subject: row.subject,
          teacherName: 'Dr. Sarah Johnson',
          room: row.room || 'Room 204',
          color: row.color_accent || '#059669',
        }));
        res.json({ success: true, count: liveItems.length, data: liveItems });
        return;
      }
    } catch (e) {
      console.warn('[scheduleRouter] Supabase schedule query notice:', e);
    }
  }
  res.json({ success: true, count: classSchedule.length, data: classSchedule });
});

// GET /api/flashcards
scheduleRouter.get('/flashcards', async (_req: Request, res: Response) => {
  if (isSupabaseConfigured) {
    try {
      const { data, error } = await supabase
        .from('flashcard_decks')
        .select('*, flashcards(*)');

      if (!error && Array.isArray(data) && data.length > 0) {
        const liveDecks: FlashcardDeck[] = data.map((d) => ({
          id: d.id,
          title: d.title,
          subject: d.subject,
          description: d.description || '',
          cards: Array.isArray(d.flashcards)
            ? d.flashcards.map((c: any) => ({
                id: c.id,
                deckId: c.deck_id,
                front: c.front,
                back: c.back,
                hint: c.hint,
                subject: c.subject,
                mastered: false,
              }))
            : [],
        }));
        res.json({ success: true, count: liveDecks.length, data: liveDecks });
        return;
      }
    } catch (e) {
      console.warn('[scheduleRouter] Supabase flashcards query notice:', e);
    }
  }
  res.json({ success: true, count: flashcardDecks.length, data: flashcardDecks });
});

// GET /api/resources
scheduleRouter.get('/resources', async (_req: Request, res: Response) => {
  if (isSupabaseConfigured) {
    try {
      const { data, error } = await supabase
        .from('educational_resources')
        .select('*');

      if (!error && Array.isArray(data) && data.length > 0) {
        const liveResources: EducationalResource[] = data.map((r) => ({
          id: r.id,
          title: r.title,
          subject: r.subject,
          description: r.description || '',
          durationMinutes: r.duration_minutes || 15,
          category: r.category as any,
          url: r.url,
        }));
        res.json({ success: true, count: liveResources.length, data: liveResources });
        return;
      }
    } catch (e) {
      console.warn('[scheduleRouter] Supabase resources query notice:', e);
    }
  }
  res.json({ success: true, count: educationalResources.length, data: educationalResources });
});
