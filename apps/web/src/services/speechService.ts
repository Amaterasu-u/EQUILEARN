const API_BASE_URL = 'http://localhost:4000/api';

export interface CommandParseResult {
  success: boolean;
  rawTranscript: string;
  intent: string;
  action: string;
  target?: string;
  parameters: Record<string, any>;
  feedbackSpeech: string;
}

export interface SynthesizeResult {
  success: boolean;
  text: string;
  voice: string;
  rate: number;
  durationEstimateSeconds: number;
  audioFormat: string;
  audioBase64?: string;
  charCount: number;
}

export const speechService = {
  /**
   * Speak text out loud using browser speech synthesis with rate adjustments
   */
  speak(text: string, rate: number = 1.0): void {
    if (typeof window === 'undefined' || !('speechSynthesis' in window)) {
      return;
    }

    try {
      window.speechSynthesis.cancel();
      const utterance = new SpeechSynthesisUtterance(text);
      utterance.rate = Math.max(0.7, Math.min(rate, 1.6));
      utterance.pitch = 1.0;
      utterance.lang = 'en-US';

      // Pick clear English voice if available
      const voices = window.speechSynthesis.getVoices();
      const naturalVoice = voices.find(
        (v) => (v.name.includes('Natural') || v.name.includes('Jenny') || v.name.includes('Google US English')) && v.lang.startsWith('en')
      );
      if (naturalVoice) {
        utterance.voice = naturalVoice;
      }

      window.speechSynthesis.speak(utterance);
    } catch (e) {
      console.warn('Browser speech synthesis error:', e);
    }
  },

  /**
   * Stop any current speech playback
   */
  stopSpeech(): void {
    if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
      window.speechSynthesis.cancel();
    }
  },

  /**
   * Request TTS synthesis from backend speech pipeline
   */
  async synthesize(text: string, rate: number = 1.0): Promise<SynthesizeResult> {
    try {
      const res = await fetch(`${API_BASE_URL}/speech/synthesize`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ text, rate }),
      });
      if (res.ok) {
        return (await res.json()) as SynthesizeResult;
      }
    } catch (_err) {
      // Fallback
    }

    return {
      success: true,
      text,
      voice: 'en-US-JennyNeural',
      rate,
      durationEstimateSeconds: Math.max(1, (text.split(' ').length / (150 * rate)) * 60),
      audioFormat: 'audio/wav',
      charCount: text.length,
    };
  },

  /**
   * Parse a student voice command string using the backend microservice with resilient client-side fallback
   */
  async parseCommand(transcript: string, context: 'student_dashboard' | 'auth_page' = 'student_dashboard'): Promise<CommandParseResult> {
    try {
      const res = await fetch(`${API_BASE_URL}/speech/command`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ transcript, context }),
      });
      if (res.ok) {
        return (await res.json()) as CommandParseResult;
      }
    } catch (_err) {
      // Use local rule engine fallback
    }

    // Client-side fallback semantic engine
    const clean = transcript.trim().toLowerCase();

    // Audio controls
    if (/^(stop|quiet|silence|pause audio|shut up)$/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'audio_control',
        action: 'stop_speech',
        parameters: {},
        feedbackSpeech: 'Audio stopped.',
      };
    }
    if (/^(read page|read screen|read summary|narrate|listen)$/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'audio_control',
        action: 'read_page',
        parameters: {},
        feedbackSpeech: 'Reading screen summary.',
      };
    }
    if (/^(open accessibility|accessibility options|reading ruler|reading settings)$/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'accessibility',
        action: 'open_accessibility',
        parameters: {},
        feedbackSpeech: 'Opening accessibility preferences.',
      };
    }
    if (/^(close accessibility|close settings|hide accessibility)$/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'accessibility',
        action: 'close_accessibility',
        parameters: {},
        feedbackSpeech: 'Closing accessibility preferences.',
      };
    }
    if (/^(help|what can i say|voice commands|command list)$/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'help',
        action: 'open_help',
        parameters: {},
        feedbackSpeech: 'You can say: go to assignments, start focus timer, flip card, read schedule, or sign out.',
      };
    }
    if (/^(sign out|log out|exit account)$/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'auth',
        action: 'sign_out',
        parameters: {},
        feedbackSpeech: 'Signing out.',
      };
    }

    if (context === 'auth_page') {
      if (/^(student|i am a student|learner)$/i.test(clean)) {
        return {
          success: true,
          rawTranscript: transcript,
          intent: 'auth_role',
          action: 'select_role',
          target: 'student',
          parameters: {},
          feedbackSpeech: 'Selected Student role.',
        };
      }
      if (/^(login|sign in|existing account)$/i.test(clean)) {
        return {
          success: true,
          rawTranscript: transcript,
          intent: 'auth_tab',
          action: 'select_tab',
          target: 'login',
          parameters: {},
          feedbackSpeech: 'Switched to sign in.',
        };
      }
      if (/^(sign up|register|new account)$/i.test(clean)) {
        return {
          success: true,
          rawTranscript: transcript,
          intent: 'auth_tab',
          action: 'select_tab',
          target: 'signup',
          parameters: {},
          feedbackSpeech: 'Switched to registration.',
        };
      }
      if (/^(security question|dyslexic login|question)$/i.test(clean)) {
        return {
          success: true,
          rawTranscript: transcript,
          intent: 'auth_mode',
          action: 'select_student_mode',
          target: 'question',
          parameters: {},
          feedbackSpeech: 'Switched to Security Question sign in.',
        };
      }
      if (/^(use password|password login)$/i.test(clean)) {
        return {
          success: true,
          rawTranscript: transcript,
          intent: 'auth_mode',
          action: 'select_student_mode',
          target: 'password',
          parameters: {},
          feedbackSpeech: 'Switched to Password sign in.',
        };
      }
      if (/^(submit|log me in|let me in|enter)$/i.test(clean)) {
        return {
          success: true,
          rawTranscript: transcript,
          intent: 'auth_submit',
          action: 'submit_form',
          parameters: {},
          feedbackSpeech: 'Submitting login credentials.',
        };
      }
      if (clean.startsWith('my name is ') || clean.startsWith('name ')) {
        const val = clean.replace(/^(my name is|name)\s+/, '').trim();
        return {
          success: true,
          rawTranscript: transcript,
          intent: 'auth_input',
          action: 'set_field',
          target: 'fullName',
          parameters: { value: val },
          feedbackSpeech: `Name set to ${val}.`,
        };
      }
      if (clean.startsWith('email ') || clean.startsWith('my email is ')) {
        const val = clean
          .replace(/^(my email is|email)\s+/, '')
          .replace(/ at /g, '@')
          .replace(/ dot /g, '.')
          .replace(/\s+/g, '')
          .trim();
        return {
          success: true,
          rawTranscript: transcript,
          intent: 'auth_input',
          action: 'set_field',
          target: 'email',
          parameters: { value: val },
          feedbackSpeech: `Email entered: ${val}.`,
        };
      }
      if (clean.startsWith('answer ') || clean.startsWith('my answer is ')) {
        const val = clean.replace(/^(my answer is|answer)\s+/, '').trim();
        return {
          success: true,
          rawTranscript: transcript,
          intent: 'auth_input',
          action: 'set_field',
          target: 'securityAnswer',
          parameters: { value: val },
          feedbackSpeech: `Security answer entered: ${val}.`,
        };
      }
    }

    // Student Dashboard Controls
    // 1. Timer Controls
    if (/^(start timer|begin timer|start focus|play timer)$/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'focus_timer',
        action: 'timer_start',
        parameters: {},
        feedbackSpeech: 'Focus session started.',
      };
    }
    if (/^(pause timer|stop timer|pause focus)$/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'focus_timer',
        action: 'timer_pause',
        parameters: {},
        feedbackSpeech: 'Focus timer paused.',
      };
    }
    if (/^(reset timer|restart timer|clear timer)$/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'focus_timer',
        action: 'timer_reset',
        parameters: {},
        feedbackSpeech: 'Focus timer reset.',
      };
    }
    const timerMatch = clean.match(/set timer (?:to )?(\d+)(?: minutes)?/);
    if (timerMatch) {
      const mins = parseInt(timerMatch[1], 10);
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'focus_timer',
        action: 'timer_set',
        parameters: { minutes: mins },
        feedbackSpeech: `Timer duration set to ${mins} minutes.`,
      };
    }

    // 2. Navigation
    if (/assignment|assignments|homework|coursework/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'navigate',
        action: 'switch_tab',
        target: 'assignments',
        parameters: {},
        feedbackSpeech: 'Opening Assignments workspace.',
      };
    }
    if (/schedule|routine|timetable|classes|my classes/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'navigate',
        action: 'switch_tab',
        target: 'schedule',
        parameters: {},
        feedbackSpeech: 'Opening Class Schedule.',
      };
    }
    if (/flashcard|flashcards|cards|study cards/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'navigate',
        action: 'switch_tab',
        target: 'flashcards',
        parameters: {},
        feedbackSpeech: 'Opening Spaced Repetition Flashcards.',
      };
    }
    if (/focus|focus mode|timer|pomodoro/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'navigate',
        action: 'switch_tab',
        target: 'focus',
        parameters: {},
        feedbackSpeech: 'Opening Focus Mode.',
      };
    }
    if (/resource|resources|learning hub|videos/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'navigate',
        action: 'switch_tab',
        target: 'resources',
        parameters: {},
        feedbackSpeech: 'Opening Curated Learning Hub.',
      };
    }

    // 3. Flashcards
    if (/flip card|turn card|flip|show answer/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'flashcards',
        action: 'card_flip',
        parameters: {},
        feedbackSpeech: 'Flipping flashcard.',
      };
    }
    if (/next card|next|forward/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'flashcards',
        action: 'card_next',
        parameters: {},
        feedbackSpeech: 'Next card.',
      };
    }
    if (/previous card|prev card|previous|go back/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'flashcards',
        action: 'card_prev',
        parameters: {},
        feedbackSpeech: 'Previous card.',
      };
    }
    if (/mastered|mark mastered|i know this/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'flashcards',
        action: 'card_master',
        parameters: {},
        feedbackSpeech: 'Card marked as mastered.',
      };
    }

    // 4. Assignments filter
    if (/filter biology|show biology/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'assignments',
        action: 'filter_subject',
        parameters: { subject: 'biology' },
        feedbackSpeech: 'Filtering for Biology coursework.',
      };
    }
    if (/filter history|show history/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'assignments',
        action: 'filter_subject',
        parameters: { subject: 'history' },
        feedbackSpeech: 'Filtering for History coursework.',
      };
    }
    if (/filter math|show math/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'assignments',
        action: 'filter_subject',
        parameters: { subject: 'mathematics' },
        feedbackSpeech: 'Filtering for Mathematics coursework.',
      };
    }
    if (/all assignments|show all|clear filter/i.test(clean)) {
      return {
        success: true,
        rawTranscript: transcript,
        intent: 'assignments',
        action: 'filter_subject',
        parameters: { subject: 'all' },
        feedbackSpeech: 'Showing all assignments.',
      };
    }

    // Generic dictation fallback
    return {
      success: true,
      rawTranscript: transcript,
      intent: 'dictation',
      action: 'dictate_text',
      parameters: { text: transcript.trim() },
      feedbackSpeech: `Recognized: ${transcript.trim()}`,
    };
  },
};
