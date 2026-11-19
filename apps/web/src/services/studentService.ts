import {
  Assignment,
  AssignmentSubmission,
  ClassScheduleItem,
  FlashcardDeck,
  EducationalResource,
} from '@equilearn/contracts';
import { supabase, isSupabaseConfigured } from '../lib/supabase';

const API_BASE_URL = 'http://localhost:4000/api';

const STORAGE_KEYS = {
  ASSIGNMENTS: 'equilearn_student_assignments_v2',
  SUBMISSIONS: 'equilearn_student_submissions_v2',
  FLASHCARDS: 'equilearn_student_flashcards_v2',
};

// Default seed data for resilient offline / local development
const SEED_ASSIGNMENTS: Assignment[] = [
  {
    id: 'asg-001',
    title: 'Cell Structure & Organelle Functions',
    subject: 'Biology',
    grade: 'Grade 10',
    description:
      'Examine the biological structure of plant and animal cells. Compare the endoplasmic reticulum, mitochondria, and cell membrane. Prepare a 300-word summary or upload a labeled diagram.',
    simplifiedInstructions:
      '1. Pick plant or animal cell.\n2. List 3 key parts (e.g., nucleus, mitochondria, cell wall).\n3. Explain what each part does in 1-2 simple sentences.\n4. Type your answer or attach a PDF.',
    dueDate: new Date(Date.now() + 86400000 * 2).toISOString(),
    estimatedMinutes: 45,
    pointsPossible: 100,
    teacherName: 'Dr. Sarah Johnson',
    materials: [
      {
        id: 'mat-001',
        title: 'Cell_Structure_Diagram_Reference.pdf',
        type: 'pdf',
        sizeBytes: 1024 * 512,
      },
      {
        id: 'mat-002',
        title: 'Organelle Function Guide (Interactive Link)',
        type: 'link',
        url: 'https://en.wikipedia.org/wiki/Organelle',
      },
    ],
    status: 'in_progress',
  },
  {
    id: 'asg-002',
    title: 'World War II: The Home Front & Economic Impact',
    subject: 'History',
    grade: 'Grade 10',
    description:
      'Analyze how civilian industry, rationing, and societal roles transformed during World War II between 1939 and 1945. Address how women joined the workforce and how propaganda was utilized.',
    simplifiedInstructions:
      '1. Focus on civilian life during World War II.\n2. Describe rationing (how food/fuel was limited).\n3. Mention how women entered factories and offices.\n4. Write at least 2 paragraphs or record a short audio explanation.',
    dueDate: new Date(Date.now() + 86400000 * 4).toISOString(),
    estimatedMinutes: 60,
    pointsPossible: 50,
    teacherName: 'Prof. Marcus Vance',
    materials: [
      {
        id: 'mat-003',
        title: 'WWII_Homefront_Primary_Sources.pdf',
        type: 'pdf',
        sizeBytes: 1024 * 1024,
      },
    ],
    status: 'not_started',
  },
  {
    id: 'asg-003',
    title: 'Quadratic Functions & Parabolic Trajectories',
    subject: 'Mathematics',
    grade: 'Grade 10',
    description:
      'Solve the given quadratic equations using factoring, completing the square, and the quadratic formula. Plot the vertex and roots for equation f(x) = x^2 - 4x + 3.',
    simplifiedInstructions:
      '1. Look at equation f(x) = x^2 - 4x + 3.\n2. Find the roots: (x - 1)(x - 3) = 0, so x = 1 and x = 3.\n3. Find the vertex point: (2, -1).\n4. Submit your step-by-step calculation.',
    dueDate: new Date(Date.now() - 86400000 * 2).toISOString(),
    estimatedMinutes: 30,
    pointsPossible: 100,
    teacherName: 'Dr. Sarah Johnson',
    status: 'graded',
  },
];

const SEED_SUBMISSIONS: AssignmentSubmission[] = [
  {
    id: 'sub-001',
    assignmentId: 'asg-003',
    studentId: 'usr-student-001',
    studentName: 'Alex Rivera',
    submittedAt: new Date(Date.now() - 86400000 * 3).toISOString(),
    submissionType: 'text',
    textContent:
      'Quadratic equation solved: f(x) = x^2 - 4x + 3. Factoring gives (x - 1)(x - 3) = 0. Therefore roots are x = 1 and x = 3. Vertex formula x = -b/(2a) = 4/2 = 2. f(2) = 4 - 8 + 3 = -1. Vertex is at (2, -1). Parabola opens upwards.',
    status: 'graded',
    grade: {
      score: 96,
      maxScore: 100,
      feedbackNotes:
        'Excellent mathematical reasoning and clear stepwise solution, Alex! Both roots and vertex are perfectly computed.',
      gradedAt: new Date(Date.now() - 86400000 * 1).toISOString(),
    },
  },
];

const SEED_SCHEDULE: ClassScheduleItem[] = [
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

const SEED_FLASHCARDS: FlashcardDeck[] = [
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

const SEED_RESOURCES: EducationalResource[] = [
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

function getStored<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    if (!raw) {
      localStorage.setItem(key, JSON.stringify(fallback));
      return fallback;
    }
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

function setStored<T>(key: string, value: T): void {
  try {
    localStorage.setItem(key, JSON.stringify(value));
  } catch {
    // Ignore storage quota errors in demo mode
  }
}

export const studentService = {
  // Fetch assignments (try API first, then live Supabase, fallback to persistent local cache)
  async getAssignments(): Promise<Assignment[]> {
    try {
      const res = await fetch(`${API_BASE_URL}/assignments`, { signal: AbortSignal.timeout(1500) });
      if (res.ok) {
        const json = await res.json();
        if (json.data && Array.isArray(json.data) && json.data.length > 0) {
          // Merge with any local submissions to keep statuses updated
          const localSubs = getStored<AssignmentSubmission[]>(STORAGE_KEYS.SUBMISSIONS, SEED_SUBMISSIONS);
          const merged = json.data.map((a: Assignment) => {
            const hasSub = localSubs.some((s) => s.assignmentId === a.id);
            return hasSub && a.status === 'not_started' ? { ...a, status: 'submitted' } : a;
          });
          setStored(STORAGE_KEYS.ASSIGNMENTS, merged);
          return merged;
        }
      }
    } catch {
      // Offline fallback
    }

    // Direct Supabase query if API server is not running
    if (isSupabaseConfigured && supabase) {
      try {
        const { data, error } = await supabase
          .from('assignments')
          .select('*')
          .order('due_date', { ascending: true });

        if (!error && Array.isArray(data) && data.length > 0) {
          const liveAssignments: Assignment[] = data.map((row) => ({
            id: row.id,
            title: row.title,
            subject: row.subject,
            grade: row.grade || 'Grade 10',
            description: row.description,
            simplifiedInstructions: row.simplified_instructions,
            dueDate: row.due_date,
            estimatedMinutes: row.estimated_minutes || 30,
            pointsPossible: row.points_possible || 100,
            teacherName: 'Dr. Sarah Johnson',
            materials: row.materials || [],
            status: 'not_started',
          }));
          setStored(STORAGE_KEYS.ASSIGNMENTS, liveAssignments);
          return liveAssignments;
        }
      } catch (err) {
        console.warn('[studentService] Supabase direct query notice:', err);
      }
    }

    return getStored<Assignment[]>(STORAGE_KEYS.ASSIGNMENTS, SEED_ASSIGNMENTS);
  },

  // Fetch single assignment
  async getAssignmentById(id: string): Promise<Assignment | null> {
    const assignments = await this.getAssignments();
    return assignments.find((a) => a.id === id) || null;
  },

  // Fetch submissions for student
  async getSubmissions(studentId: string): Promise<AssignmentSubmission[]> {
    try {
      const res = await fetch(`${API_BASE_URL}/submissions/${studentId}`, { signal: AbortSignal.timeout(1500) });
      if (res.ok) {
        const json = await res.json();
        if (json.data && json.data.length > 0) {
          setStored(STORAGE_KEYS.SUBMISSIONS, json.data);
          return json.data;
        }
      }
    } catch {
      // Fallback
    }
    const local = getStored<AssignmentSubmission[]>(STORAGE_KEYS.SUBMISSIONS, SEED_SUBMISSIONS);
    return local.filter((s) => s.studentId === studentId);
  },

  // Get single submission for an assignment
  async getSubmissionForAssignment(assignmentId: string, studentId: string): Promise<AssignmentSubmission | null> {
    const subs = await this.getSubmissions(studentId);
    return subs.find((s) => s.assignmentId === assignmentId) || null;
  },

  // Submit student work
  async submitAssignment(params: {
    assignmentId: string;
    studentId: string;
    studentName: string;
    submissionType: 'file' | 'text' | 'audio_transcript' | 'mixed';
    textContent?: string;
    fileAttachment?: { name: string; sizeBytes: number; type: string };
    audioTranscript?: string;
  }): Promise<AssignmentSubmission> {
    let newSubmission: AssignmentSubmission | null = null;

    try {
      const res = await fetch(`${API_BASE_URL}/submissions`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(params),
        signal: AbortSignal.timeout(2000),
      });
      if (res.ok) {
        const json = await res.json();
        newSubmission = json.data;
      }
    } catch {
      // Offline mode
    }

    if (!newSubmission) {
      newSubmission = {
        id: `sub-${Date.now()}`,
        assignmentId: params.assignmentId,
        studentId: params.studentId,
        studentName: params.studentName,
        submittedAt: new Date().toISOString(),
        submissionType: params.submissionType,
        textContent: params.textContent,
        fileAttachment: params.fileAttachment,
        audioTranscript: params.audioTranscript,
        status: 'submitted',
      };
    }

    // Update local storage
    const localSubs = getStored<AssignmentSubmission[]>(STORAGE_KEYS.SUBMISSIONS, SEED_SUBMISSIONS);
    const updatedSubs = [newSubmission, ...localSubs.filter((s) => s.assignmentId !== params.assignmentId)];
    setStored(STORAGE_KEYS.SUBMISSIONS, updatedSubs);

    // Update assignment status to 'submitted'
    const localAsgs = getStored<Assignment[]>(STORAGE_KEYS.ASSIGNMENTS, SEED_ASSIGNMENTS);
    const updatedAsgs = localAsgs.map((a) => (a.id === params.assignmentId ? { ...a, status: 'submitted' as const } : a));
    setStored(STORAGE_KEYS.ASSIGNMENTS, updatedAsgs);

    return newSubmission;
  },

  // Get class routine schedule
  async getClassSchedule(): Promise<ClassScheduleItem[]> {
    try {
      const res = await fetch(`${API_BASE_URL}/schedule`, { signal: AbortSignal.timeout(1500) });
      if (res.ok) {
        const json = await res.json();
        if (json.data) return json.data;
      }
    } catch {
      // Fallback
    }
    return SEED_SCHEDULE;
  },

  // Get flashcards
  async getFlashcardDecks(): Promise<FlashcardDeck[]> {
    return getStored<FlashcardDeck[]>(STORAGE_KEYS.FLASHCARDS, SEED_FLASHCARDS);
  },

  // Toggle flashcard mastery
  async toggleCardMastery(deckId: string, cardId: string): Promise<void> {
    const decks = await this.getFlashcardDecks();
    const updated = decks.map((deck) => {
      if (deck.id !== deckId) return deck;
      return {
        ...deck,
        cards: deck.cards.map((c) => (c.id === cardId ? { ...c, mastered: !c.mastered } : c)),
      };
    });
    setStored(STORAGE_KEYS.FLASHCARDS, updated);
  },

  // Add a custom flashcard to a deck
  async addCustomFlashcard(
    deckId: string,
    card: { front: string; back: string; hint?: string; subject: string }
  ): Promise<void> {
    const decks = await this.getFlashcardDecks();
    const newCard = {
      id: `c-custom-${Date.now()}`,
      deckId,
      front: card.front,
      back: card.back,
      hint: card.hint,
      subject: card.subject,
      mastered: false,
    };
    const updated = decks.map((deck) => {
      if (deck.id !== deckId) return deck;
      return {
        ...deck,
        cards: [...deck.cards, newCard],
      };
    });
    setStored(STORAGE_KEYS.FLASHCARDS, updated);
  },

  // Get educational resources
  async getEducationalResources(): Promise<EducationalResource[]> {
    try {
      const res = await fetch(`${API_BASE_URL}/resources`, { signal: AbortSignal.timeout(1500) });
      if (res.ok) {
        const json = await res.json();
        if (json.data) return json.data;
      }
    } catch {
      // Fallback
    }
    return SEED_RESOURCES;
  },
};
