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

