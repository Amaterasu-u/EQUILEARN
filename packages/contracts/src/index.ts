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
