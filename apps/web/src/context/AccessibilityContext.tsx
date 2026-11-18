import React, { createContext, useContext, useState, useEffect, useCallback, useRef, ReactNode } from 'react';
import { AccessibilitySettings, DyslexiaFontChoice, IrlenColorTheme } from '@equilearn/contracts';
import { useAuth } from './AuthContext';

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

const defaultStudentSettings: ExtendedAccessibilitySettings = {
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

const defaultEducatorSettings: ExtendedAccessibilitySettings = {
  fontFamily: 'system',
  fontSizeScale: 1.0,
  lineHeight: 1.5,
  letterSpacing: 0.0,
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
  const { role } = useAuth();
  const isEducatorOrPeer = role === 'teacher' || role === 'peer';

  // Role-isolated storage key
  const storageKey = role ? `equilearn_accessibility_${role}_v2` : 'equilearn_accessibility_guest_v2';

  const [settings, setSettings] = useState<ExtendedAccessibilitySettings>(() => {
    try {
      const saved = localStorage.getItem(storageKey);
      if (saved) {
        return {
          ...(isEducatorOrPeer ? defaultEducatorSettings : defaultStudentSettings),
          ...JSON.parse(saved),
        };
      }
    } catch {
      // Fallback
    }
    return isEducatorOrPeer ? defaultEducatorSettings : defaultStudentSettings;
  });

  const [isDrawerOpen, setIsDrawerOpen] = useState(false);
  const [isSpeaking, setIsSpeaking] = useState(false);
  const [announcement, setAnnouncement] = useState('');
  const pageSpeechTextRef = useRef<string>('Welcome to EquiLearn. Universal inclusive learning platform.');

  // Reload role-specific settings whenever user or role changes
  useEffect(() => {
    try {
      const saved = localStorage.getItem(storageKey);
      if (saved) {
        const parsed = JSON.parse(saved);
        if (isEducatorOrPeer) {
          // Strictly restrict teacher and peer to font and color theme only!
          setSettings({
            ...defaultEducatorSettings,
            fontFamily: (parsed.fontFamily as DyslexiaFontChoice) || 'system',
            colorTheme: (parsed.colorTheme as IrlenColorTheme) || 'default',
          });
        } else {
          setSettings({ ...defaultStudentSettings, ...parsed });
        }
        return;
      }
    } catch {
      // Ignore
    }
    setSettings(isEducatorOrPeer ? defaultEducatorSettings : defaultStudentSettings);
  }, [role, isEducatorOrPeer, storageKey]);

  // Persist settings to role-specific storage key
  useEffect(() => {
    try {
      if (isEducatorOrPeer) {
        // For teacher/peer, persist only font and colorTheme
        localStorage.setItem(
          storageKey,
          JSON.stringify({
            fontFamily: settings.fontFamily,
            colorTheme: settings.colorTheme,
          })
        );
      } else {
        localStorage.setItem(storageKey, JSON.stringify(settings));
      }
    } catch (e) {
      console.warn('Could not persist accessibility settings:', e);
    }
  }, [settings, isEducatorOrPeer, storageKey]);

  // Apply CSS classes & CSS variables dynamically to <body>
  useEffect(() => {
    const body = document.body;

    // Font family mapping
    let fontValue = "system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif";
    if (settings.fontFamily === 'lexend') {
      fontValue = "'Lexend', sans-serif";
    } else if (settings.fontFamily === 'atkinson') {
      fontValue = "'Atkinson Hyperlegible', sans-serif";
    } else if (settings.fontFamily === 'opendyslexic') {
      fontValue = isEducatorOrPeer
        ? "system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif"
        : "'OpenDyslexic', 'Comic Sans MS', sans-serif";
    }

    body.style.setProperty('--font-family', fontValue);

    if (isEducatorOrPeer) {
      // Teachers and peers: standard typography rhythm
      body.style.setProperty('--font-scale', '1');
      body.style.setProperty('--line-height', '1.5');
      body.style.setProperty('--letter-spacing', '0em');
      body.classList.remove('reduced-motion');
    } else {
      // Students: customized accommodations
      body.style.setProperty('--font-scale', settings.fontSizeScale.toString());
      body.style.setProperty('--line-height', settings.lineHeight.toString());
      body.style.setProperty('--letter-spacing', `${settings.letterSpacing}em`);

      if (settings.reducedMotion) {
        body.classList.add('reduced-motion');
      } else {
        body.classList.remove('reduced-motion');
      }
    }

    // Color theme applies cleanly for all roles (Irlen color filtering)
    body.classList.remove('theme-default', 'theme-cream', 'theme-peach', 'theme-mint', 'theme-dark-amber', 'theme-high-contrast');
    if (settings.colorTheme !== 'default') {
      body.classList.add(`theme-${settings.colorTheme}`);
    }
  }, [settings, isEducatorOrPeer]);

  // Track mouse position for reading ruler if enabled (Students only)
  useEffect(() => {
    if (isEducatorOrPeer || !settings.readingRuler) return;

    const handleMouseMove = (e: MouseEvent) => {
      setSettings((prev) => ({ ...prev, readingRulerY: e.clientY }));
    };

    window.addEventListener('mousemove', handleMouseMove, { passive: true });
    return () => window.removeEventListener('mousemove', handleMouseMove);
  }, [isEducatorOrPeer, settings.readingRuler]);

  // Web Speech Synthesis wrapper
  const speak = useCallback(
    (text: string) => {
      // Speech is strictly for students and the initial auth screen
      if (isEducatorOrPeer) return;

      if (!('speechSynthesis' in window)) {
        console.warn('Speech synthesis not available in this browser');
        return;
      }
      window.speechSynthesis.cancel();

      const cleanText = text.replace(/<[^>]*>?/gm, '');
      const utterance = new SpeechSynthesisUtterance(cleanText);
      utterance.rate = settings.speechRate;
      utterance.onstart = () => setIsSpeaking(true);
      utterance.onend = () => setIsSpeaking(false);
      utterance.onerror = () => setIsSpeaking(false);

      window.speechSynthesis.speak(utterance);
    },
    [isEducatorOrPeer, settings.speechRate]
  );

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
    if (isEducatorOrPeer) return;
    if (isSpeaking) {
      stopSpeaking();
    } else {
      speak(pageSpeechTextRef.current);
    }
  }, [isEducatorOrPeer, isSpeaking, stopSpeaking, speak]);

  // Keyboard Shortcut 1: Alt + Windows (or Windows + Alt) toggles Audio Read Aloud
  // Keyboard Shortcut 2: Alt + A opens the drawer
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      // Check for Alt + Windows key combination
      const isAltWin =
        (e.altKey && (e.key === 'Meta' || e.metaKey)) ||
        (e.metaKey && (e.key === 'Alt' || e.altKey));

      if (isAltWin) {
        e.preventDefault();
        toggleSpeech();
      } else if (e.altKey && (e.key === 'a' || e.key === 'A')) {
        e.preventDefault();
        setIsDrawerOpen((prev) => !prev);
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [toggleSpeech]);

  const updateSettings = useCallback(
    (partial: Partial<ExtendedAccessibilitySettings>) => {
      if (isEducatorOrPeer) {
        // Restrict teacher and peer to font and color options only!
        const allowed: Partial<ExtendedAccessibilitySettings> = {};
        if (partial.fontFamily) allowed.fontFamily = partial.fontFamily;
        if (partial.colorTheme) allowed.colorTheme = partial.colorTheme;
        setSettings((prev) => ({ ...prev, ...allowed }));
      } else {
        setSettings((prev) => ({ ...prev, ...partial }));
      }
    },
    [isEducatorOrPeer]
  );

  const resetSettings = useCallback(() => {
    setSettings(isEducatorOrPeer ? defaultEducatorSettings : defaultStudentSettings);
    stopSpeaking();
  }, [isEducatorOrPeer, stopSpeaking]);

  // Screen reader announcer for live regions
  const announceToScreenReader = useCallback(
    (message: string) => {
      if (isEducatorOrPeer) return;
      setAnnouncement(message);
      setTimeout(() => setAnnouncement(''), 1000);
    },
    [isEducatorOrPeer]
  );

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
      {/* Visual Reading Ruler Component (Students only) */}
      {!isEducatorOrPeer && settings.readingRuler && (
        <div
          className="reading-ruler"
          style={{ top: `${settings.readingRulerY}px` }}
          aria-hidden="true"
        />
      )}
      {/* Screen Reader Live Announcer (Students only) */}
      {!isEducatorOrPeer && (
        <div role="status" aria-live="polite" aria-atomic="true" className="sr-only">
          {announcement}
        </div>
      )}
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
