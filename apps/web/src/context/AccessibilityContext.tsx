import React, { createContext, useContext, useState, useEffect, useCallback, useRef, ReactNode } from 'react';
import { AccessibilitySettings } from '@equilearn/contracts';

interface ExtendedAccessibilitySettings extends AccessibilitySettings {
  readingRulerY: number;
  speechRate: number; // 0.8 to 1.5
  audioHoverAnnounce: boolean;
}

interface AccessibilityContextValue {
  settings: ExtendedAccessibilitySettings;
  updateSettings: (partial: Partial<ExtendedAccessibilitySettings>) => void;
  resetSettings: () => void;
  isDrawerOpen: boolean;
  setIsDrawerOpen: (open: boolean) => void;
  speak: (text: string) => void;
  stopSpeaking: () => void;
  toggleSpeech: () => void;
  setPageSpeechContent: (text: string) => void;
  isSpeaking: boolean;
  announcement: string;
  announceToScreenReader: (message: string) => void;
}

const STORAGE_KEY = 'equilearn_accessibility_preferences_v1';

const defaultSettings: ExtendedAccessibilitySettings = {
  fontFamily: 'lexend',
  fontSizeScale: 1.0,
  lineHeight: 1.7,
  letterSpacing: 0.02,
  colorTheme: 'default',
  bionicReading: false,
  readingRuler: false,
  readingRulerY: 200,
  reducedMotion: false,
  screenReaderOptimized: false,
  voiceControlEnabled: false,
  speechRate: 1.0,
  audioHoverAnnounce: false,
};

const AccessibilityContext = createContext<AccessibilityContextValue | undefined>(undefined);

export const AccessibilityProvider: React.FC<{ children: ReactNode }> = ({ children }) => {
  const [settings, setSettings] = useState<ExtendedAccessibilitySettings>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) return { ...defaultSettings, ...JSON.parse(saved) };
    } catch {
      // Fallback to default
    }
    return defaultSettings;
  });

  const [isDrawerOpen, setIsDrawerOpen] = useState(false);
  const [isSpeaking, setIsSpeaking] = useState(false);
  const [announcement, setAnnouncement] = useState('');
  const pageSpeechTextRef = useRef<string>('Welcome to EquiLearn. Universal inclusive learning platform.');

  // Persist settings to localStorage
  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(settings));
    } catch (e) {
      console.warn('Could not persist accessibility settings:', e);
    }
  }, [settings]);

  // Apply CSS classes & CSS variables dynamically to <body>
  useEffect(() => {
    const body = document.body;

    // Font family mapping
    let fontValue = "'Lexend', sans-serif";
    if (settings.fontFamily === 'atkinson') {
      fontValue = "'Atkinson Hyperlegible', sans-serif";
    } else if (settings.fontFamily === 'opendyslexic') {
      fontValue = "'OpenDyslexic', 'Comic Sans MS', sans-serif";
    } else if (settings.fontFamily === 'system') {
      fontValue = "system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif";
    }

    body.style.setProperty('--font-family', fontValue);
    body.style.setProperty('--font-scale', settings.fontSizeScale.toString());
    body.style.setProperty('--line-height', settings.lineHeight.toString());
    body.style.setProperty('--letter-spacing', `${settings.letterSpacing}em`);

    // Reset and apply theme classes
    body.classList.remove('theme-default', 'theme-cream', 'theme-peach', 'theme-mint', 'theme-dark-amber', 'theme-high-contrast');
    if (settings.colorTheme !== 'default') {
      body.classList.add(`theme-${settings.colorTheme}`);
    }

    // Reduced motion class
    if (settings.reducedMotion) {
      body.classList.add('reduced-motion');
    } else {
      body.classList.remove('reduced-motion');
    }
  }, [settings]);

  // Track mouse position for reading ruler if enabled
  useEffect(() => {
    if (!settings.readingRuler) return;

    const handleMouseMove = (e: MouseEvent) => {
      setSettings((prev) => ({ ...prev, readingRulerY: e.clientY }));
    };

    window.addEventListener('mousemove', handleMouseMove, { passive: true });
    return () => window.removeEventListener('mousemove', handleMouseMove);
  }, [settings.readingRuler]);

  // Web Speech Synthesis wrapper
  const speak = useCallback((text: string) => {
    if (!('speechSynthesis' in window)) {
      console.warn('Speech synthesis not available in this browser');
      return;
    }
    window.speechSynthesis.cancel();

    const cleanText = text.replace(/<[^>]*>?/gm, ''); // Strip any HTML tags
    const utterance = new SpeechSynthesisUtterance(cleanText);
    utterance.rate = settings.speechRate;
    utterance.onstart = () => setIsSpeaking(true);
    utterance.onend = () => setIsSpeaking(false);
    utterance.onerror = () => setIsSpeaking(false);

    window.speechSynthesis.speak(utterance);
  }, [settings.speechRate]);

  const stopSpeaking = useCallback(() => {
    if ('speechSynthesis' in window) {
      window.speechSynthesis.cancel();
    }
    setIsSpeaking(false);
  }, []);

  const setPageSpeechContent = useCallback((text: string) => {
    pageSpeechTextRef.current = text;
  }, []);

  const toggleSpeech = useCallback(() => {
    if (isSpeaking) {
      stopSpeaking();
    } else {
      speak(pageSpeechTextRef.current);
    }
  }, [isSpeaking, stopSpeaking, speak]);

  // Global keyboard shortcuts:
  // Alt + A: Open/close Accessibility Drawer
  // Alt + R: Play/pause Audio Read Aloud
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.altKey && (e.key === 'a' || e.key === 'A')) {
        e.preventDefault();
        setIsDrawerOpen((prev) => !prev);
      } else if (e.altKey && (e.key === 'r' || e.key === 'R')) {
        e.preventDefault();
        toggleSpeech();
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [toggleSpeech]);

  const updateSettings = useCallback((partial: Partial<ExtendedAccessibilitySettings>) => {
    setSettings((prev) => ({ ...prev, ...partial }));
  }, []);

  const resetSettings = useCallback(() => {
    setSettings(defaultSettings);
    stopSpeaking();
  }, [stopSpeaking]);

  // Screen reader announcer for live regions
  const announceToScreenReader = useCallback((message: string) => {
    setAnnouncement(message);
    setTimeout(() => setAnnouncement(''), 1000);
  }, []);

  return (
    <AccessibilityContext.Provider
      value={{
        settings,
        updateSettings,
        resetSettings,
        isDrawerOpen,
        setIsDrawerOpen,
        speak,
        stopSpeaking,
        toggleSpeech,
        setPageSpeechContent,
        isSpeaking,
        announcement,
        announceToScreenReader,
      }}
    >
      {children}
      {/* Visual Reading Ruler Component */}
      {settings.readingRuler && (
        <div
          className="reading-ruler"
          style={{ top: `${settings.readingRulerY}px` }}
          aria-hidden="true"
        />
      )}
      {/* Invisible Screen Reader Live Announcer */}
      <div role="status" aria-live="polite" aria-atomic="true" className="sr-only">
        {announcement}
      </div>
    </AccessibilityContext.Provider>
  );
};

export const useAccessibility = (): AccessibilityContextValue => {
  const context = useContext(AccessibilityContext);
  if (!context) {
    throw new Error('useAccessibility must be used within an AccessibilityProvider');
  }
  return context;
};
