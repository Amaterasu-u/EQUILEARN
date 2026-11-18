/**
 * EquiLearn Shared Contracts and Types
 */

export type UserRole = 'student' | 'teacher' | 'peer' | 'admin';

export type DyslexiaFontChoice = 'lexend' | 'opendyslexic' | 'atkinson' | 'system';

export type IrlenColorTheme = 'default' | 'cream' | 'peach' | 'mint' | 'dark-amber' | 'high-contrast';

export interface AccessibilitySettings {
  fontFamily: DyslexiaFontChoice;
  fontSizeScale: number; // 1.0 to 1.6
  letterSpacing: number; // 0.0 to 0.25 em
  lineHeight: number; // 1.4 to 2.2
  colorTheme: IrlenColorTheme;
  bionicReading: boolean;
  readingRuler: boolean;
  screenReaderOptimized: boolean;
  voiceControlEnabled: boolean;
  reducedMotion: boolean;
}

export interface ServiceHealthStatus {
  service: string;
  status: 'ok' | 'degraded' | 'down';
  version: string;
  uptimeSeconds: number;
  timestamp: string;
}

export interface UserProfile {
  id: string;
  email: string;
  fullName: string;
  role: UserRole;
  accessibilitySettings: AccessibilitySettings;
  createdAt: string;
}

export interface SecurityQuestion {
  id: string;
  question: string;
}

export const LEGACY_SECURITY_QUESTIONS: readonly SecurityQuestion[] = [
  { id: 'pet', question: 'What is the name of your first pet?' },
  { id: 'color', question: 'What is your favorite color?' },
  { id: 'maiden', question: "What is your mother's maiden name?" },
  { id: 'school', question: 'What was the name of your first elementary school?' },
  { id: 'city', question: 'What is the city or town where you were born?' },
] as const;

export interface SecurityQuestionRecord {
  questionId: string;
  questionText: string;
  salt: string;
  answerHash: string;
}

export type AuthMethod = 'password' | 'magic_link' | 'passkey' | 'security_question';

export interface AuthSession {
  user: UserProfile;
  accessToken: string;
  expiresAt: number;
}

// ==========================================
// Phase 4: Core Student Workflow Contracts
// ==========================================

export type AssignmentStatus = 'not_started' | 'in_progress' | 'submitted' | 'graded';

export interface AssignmentMaterial {
  id: string;
  title: string;
  type: 'pdf' | 'doc' | 'link';
  sizeBytes?: number;
  url?: string;
}

export interface Assignment {
  id: string;
  title: string;
  subject: string;
  grade: string;
  description: string;
  simplifiedInstructions?: string;
  dueDate: string; // ISO date string
  estimatedMinutes: number;
  pointsPossible: number;
  teacherName: string;
  materials?: AssignmentMaterial[];
  status: AssignmentStatus;
}

export type SubmissionType = 'file' | 'text' | 'audio_transcript' | 'mixed';

export interface AssignmentSubmission {
  id: string;
  assignmentId: string;
  studentId: string;
  studentName: string;
  submittedAt: string; // ISO timestamp
  submissionType: SubmissionType;
  textContent?: string;
  fileAttachment?: {
    name: string;
    sizeBytes: number;
    type: string;
  };
  audioTranscript?: string;
  status: 'submitted' | 'under_review' | 'graded';
  grade?: {
    score: number;
    maxScore: number;
    feedbackNotes: string;
    gradedAt: string;
  };
}

export interface ClassScheduleItem {
  id: string;
  dayOfWeek: 'Monday' | 'Tuesday' | 'Wednesday' | 'Thursday' | 'Friday';
  startTime: string; // e.g. "09:00 AM"
  endTime: string;   // e.g. "10:15 AM"
  subject: string;
  teacherName: string;
  room: string;
  color: string;
}

export interface FlashcardItem {
  id: string;
  deckId: string;
  front: string;
  back: string;
  hint?: string;
  subject: string;
  mastered: boolean;
}

export interface FlashcardDeck {
  id: string;
  title: string;
  subject: string;
  description: string;
  cards: FlashcardItem[];
}

export interface FocusSessionConfig {
  workMinutes: number;
  breakMinutes: number;
  ambientSound: 'none' | 'pink_noise' | 'brown_noise' | 'soft_rain';
}

export interface EducationalResource {
  id: string;
  title: string;
  subject: string;
  description: string;
  durationMinutes: number;
  category: 'video' | 'interactive' | 'article';
  url: string;
}

