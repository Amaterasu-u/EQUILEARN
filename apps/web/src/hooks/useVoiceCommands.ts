import { useState, useEffect, useRef, useCallback } from 'react';
import { speechService, CommandParseResult } from '../services/speechService';

interface UseVoiceCommandsProps {
  enabled: boolean;
  context?: 'student_dashboard' | 'auth_page';
  onCommand?: (command: CommandParseResult) => void;
  onDictate?: (text: string) => void;
}

export function useVoiceCommands({
  enabled,
  context = 'student_dashboard',
  onCommand,
  onDictate,
}: UseVoiceCommandsProps) {
  const [isListening, setIsListening] = useState(false);
  const [transcript, setTranscript] = useState('');
  const [interimTranscript, setInterimTranscript] = useState('');
  const [lastCommand, setLastCommand] = useState<CommandParseResult | null>(null);
  const [feedbackMessage, setFeedbackMessage] = useState<string | null>(null);
  const [isSupported, setIsSupported] = useState(false);

  const recognitionRef = useRef<any>(null);
  const onCommandRef = useRef(onCommand);
  onCommandRef.current = onCommand;
  const onDictateRef = useRef(onDictate);
  onDictateRef.current = onDictate;

  // Check speech recognition capability
  useEffect(() => {
    if (typeof window !== 'undefined') {
      const SpeechRecognition =
        (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;
      setIsSupported(Boolean(SpeechRecognition));
    }
  }, []);

  const handleProcessTranscript = useCallback(
    async (spokenText: string) => {
      const clean = spokenText.trim();
      if (!clean) return;

      setTranscript(clean);

      try {
        const parsed = await speechService.parseCommand(clean, context);
        setLastCommand(parsed);
        setFeedbackMessage(parsed.feedbackSpeech);

        // Audio feedback for accessibility
        if (parsed.intent !== 'dictation' && parsed.feedbackSpeech) {
          speechService.speak(parsed.feedbackSpeech, 1.0);
        }

        if (onCommandRef.current) {
          onCommandRef.current(parsed);
        }

        if (parsed.intent === 'dictation' && onDictateRef.current) {
          onDictateRef.current(parsed.parameters?.text || clean);
        }

        // Auto-clear feedback after 4 seconds
        setTimeout(() => {
          setFeedbackMessage((current) => (current === parsed.feedbackSpeech ? null : current));
        }, 4000);
      } catch (err) {
        console.error('Error parsing student voice command:', err);
      }
    },
    [context]
  );

  const startListening = useCallback(() => {
    if (!enabled) return;

    if (typeof window === 'undefined') return;
    const SpeechRecognition =
      (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;

    if (!SpeechRecognition) {
      setFeedbackMessage('Speech recognition not supported in this browser. You can type commands.');
      return;
    }

    try {
      if (recognitionRef.current) {
        recognitionRef.current.abort();
      }

      const recognition = new SpeechRecognition();
      recognition.continuous = true;
      recognition.interimResults = true;
      recognition.lang = 'en-US';

      recognition.onstart = () => {
        setIsListening(true);
        setFeedbackMessage('Listening... Speak a command or dictation.');
      };

      recognition.onresult = (event: any) => {
        let interim = '';
        let finalStr = '';

        for (let i = event.resultIndex; i < event.results.length; ++i) {
          if (event.results[i].isFinal) {
            finalStr += event.results[i][0].transcript;
          } else {
            interim += event.results[i][0].transcript;
          }
        }

        setInterimTranscript(interim);

        if (finalStr.trim()) {
          setInterimTranscript('');
          handleProcessTranscript(finalStr);
        }
      };

      recognition.onerror = (event: any) => {
        console.warn('Speech recognition status:', event.error);
        if (event.error === 'not-allowed') {
          setFeedbackMessage('Microphone access blocked. Please enable mic permissions.');
          setIsListening(false);
        }
      };

      recognition.onend = () => {
        setIsListening(false);
      };

      recognitionRef.current = recognition;
      recognition.start();
    } catch (e) {
      console.warn('Failed to start speech recognition:', e);
      setIsListening(false);
    }
  }, [enabled, handleProcessTranscript]);

  const stopListening = useCallback(() => {
    if (recognitionRef.current) {
      recognitionRef.current.stop();
    }
    setIsListening(false);
  }, []);

  const toggleListening = useCallback(() => {
    if (isListening) {
      stopListening();
    } else {
      startListening();
    }
  }, [isListening, startListening, stopListening]);

  // Keyboard shortcut: Alt + V toggles speech recognition for students
  useEffect(() => {
    if (!enabled) return;

    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.altKey && (e.key === 'v' || e.key === 'V')) {
        e.preventDefault();
        toggleListening();
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => {
      window.removeEventListener('keydown', handleKeyDown);
      if (recognitionRef.current) {
        recognitionRef.current.abort();
      }
    };
  }, [enabled, toggleListening]);

  return {
    isListening,
    isSupported,
    transcript,
    interimTranscript,
    lastCommand,
    feedbackMessage,
    startListening,
    stopListening,
    toggleListening,
    simulateCommand: handleProcessTranscript,
  };
}
