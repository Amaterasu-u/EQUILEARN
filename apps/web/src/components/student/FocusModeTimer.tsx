import React, { useState, useEffect, useRef } from 'react';
import { Card } from '../ui/Card';
import { Button } from '../ui/Button';
import { BionicText } from '../ui/BionicText';
import { useAccessibility } from '../../context/AccessibilityContext';
import { Play, Pause, RotateCcw, Headphones, Plus, Minus, Check, Clock } from 'lucide-react';

export const FocusModeTimer: React.FC = () => {
  const { speak } = useAccessibility();

  const [workDuration, setWorkDuration] = useState(25); // minutes
  const [breakDuration, setBreakDuration] = useState(5); // minutes
  const [customWorkInput, setCustomWorkInput] = useState('25');
  const [customBreakInput, setCustomBreakInput] = useState('5');
  const [secondsRemaining, setSecondsRemaining] = useState(25 * 60);
  const [isActive, setIsActive] = useState(false);
  const [mode, setMode] = useState<'work' | 'break'>('work');
  const [ambientSound, setAmbientSound] = useState<'none' | 'pink' | 'brown'>('none');
  const [feedbackMsg, setFeedbackMsg] = useState('');

  const audioCtxRef = useRef<AudioContext | null>(null);
  const noiseNodeRef = useRef<AudioNode | null>(null);

  // Countdown timer logic
  useEffect(() => {
    let interval: NodeJS.Timeout | null = null;
    if (isActive && secondsRemaining > 0) {
      interval = setInterval(() => {
        setSecondsRemaining((prev) => prev - 1);
      }, 1000);
    } else if (isActive && secondsRemaining === 0) {
      if (mode === 'work') {
        speak(`Focus work session complete! Take a relaxing ${breakDuration}-minute break.`);
        setMode('break');
        setSecondsRemaining(breakDuration * 60);
      } else {
        speak('Break time finished. Ready for your next focus session.');
        setMode('work');
        setSecondsRemaining(workDuration * 60);
        setIsActive(false);
      }
    }
    return () => {
      if (interval) clearInterval(interval);
    };
  }, [isActive, secondsRemaining, mode, workDuration, breakDuration, speak]);

  // Voice Command Event Listener for Focus Timer
  useEffect(() => {
    const handleTimerCmd = (e: any) => {
      const detail = e.detail || {};
      const { action, parameters } = detail;
      if (action === 'timer_start') {
        setIsActive(true);
        setFeedbackMsg('Voice: Focus timer started.');
      } else if (action === 'timer_pause') {
        setIsActive(false);
        setFeedbackMsg('Voice: Focus timer paused.');
      } else if (action === 'timer_reset') {
        setIsActive(false);
        setSecondsRemaining(workDuration * 60);
        setFeedbackMsg('Voice: Focus timer reset.');
      } else if (action === 'timer_set' && parameters?.minutes) {
        const mins = Number(parameters.minutes);
        setWorkDuration(mins);
        setSecondsRemaining(mins * 60);
        setFeedbackMsg(`Voice: Timer set to ${mins} minutes.`);
      }
    };

    window.addEventListener('equilearn:timer-command', handleTimerCmd);
    return () => window.removeEventListener('equilearn:timer-command', handleTimerCmd);
  }, [workDuration]);

  // Ambient sound synthesizer using Web Audio API
  useEffect(() => {
    if (ambientSound === 'none') {
      if (noiseNodeRef.current) {
        noiseNodeRef.current.disconnect();
        noiseNodeRef.current = null;
      }
      return;
    }

    try {
      if (!audioCtxRef.current) {
        audioCtxRef.current = new (window.AudioContext || (window as any).webkitAudioContext)();
      }
      const ctx = audioCtxRef.current;
      if (ctx.state === 'suspended') {
        ctx.resume();
      }

      // Generate 2 seconds of pink/brown noise in an audio buffer
      const bufferSize = ctx.sampleRate * 2;
      const buffer = ctx.createBuffer(1, bufferSize, ctx.sampleRate);
      const data = buffer.getChannelData(0);

      let b0 = 0,
        b1 = 0,
        b2 = 0,
        b3 = 0,
        b4 = 0,
        b5 = 0,
        b6 = 0;
      let lastOut = 0.0;

      for (let i = 0; i < bufferSize; i++) {
        const white = Math.random() * 2 - 1;
        if (ambientSound === 'pink') {
          // Paul Kellet's pink noise filter algorithm
          b0 = 0.99886 * b0 + white * 0.0555179;
          b1 = 0.99332 * b1 + white * 0.0750759;
          b2 = 0.969 * b2 + white * 0.153852;
          b3 = 0.8665 * b3 + white * 0.3104856;
          b4 = 0.55 * b4 + white * 0.5329522;
          b5 = -0.7616 * b5 - white * 0.016898;
          data[i] = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362) * 0.05;
          b6 = white * 0.115926;
        } else {
          // Brown noise (integrated white noise)
          lastOut = (lastOut + 0.02 * white) / 1.02;
          data[i] = lastOut * 0.3;
        }
      }

      const noiseSource = ctx.createBufferSource();
      noiseSource.buffer = buffer;
      noiseSource.loop = true;

      const gain = ctx.createGain();
      gain.gain.value = 0.08; // soothing low volume

      noiseSource.connect(gain);
      gain.connect(ctx.destination);
      noiseSource.start();

      noiseNodeRef.current = noiseSource;
    } catch {
      // AudioContext unavailable in headless tests
    }

    return () => {
      if (noiseNodeRef.current) {
        noiseNodeRef.current.disconnect();
        noiseNodeRef.current = null;
      }
    };
  }, [ambientSound]);

  const handleStartPause = () => {
    setIsActive((prev) => !prev);
  };

  const handleReset = () => {
    setIsActive(false);
    setMode('work');
    setSecondsRemaining(workDuration * 60);
  };

  const applyCustomDuration = (newWork: number, newBreak: number = breakDuration) => {
    const validWork = Math.max(1, Math.min(180, isNaN(newWork) ? 25 : newWork));
    const validBreak = Math.max(1, Math.min(60, isNaN(newBreak) ? 5 : newBreak));

    setWorkDuration(validWork);
    setBreakDuration(validBreak);
    setCustomWorkInput(validWork.toString());
    setCustomBreakInput(validBreak.toString());
    setIsActive(false);
    setMode('work');
    setSecondsRemaining(validWork * 60);

    const msg = `Timer set to ${validWork} minutes study and ${validBreak} minutes break.`;
    setFeedbackMsg(msg);
    speak(msg);
    setTimeout(() => setFeedbackMsg(''), 4000);
  };

  const adjustWorkMinutes = (delta: number) => {
    const current = parseInt(customWorkInput, 10) || workDuration;
    applyCustomDuration(current + delta);
  };

  const minutes = Math.floor(secondsRemaining / 60);
  const seconds = secondsRemaining % 60;
  const timeDisplay = `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
      {/* Top Banner */}
      <div
        style={{
          display: 'flex',
          flexWrap: 'wrap',
          justifyContent: 'space-between',
          alignItems: 'center',
          gap: '12px',
          padding: '16px 20px',
          backgroundColor: 'var(--bg-surface)',
          border: '1px solid var(--border-color)',
          borderRadius: '10px',
        }}
      >
        <div>
          <h3 style={{ fontSize: '1.25rem', fontWeight: '700', margin: 0 }}>
            <BionicText>Customizable Focus Mode & Pomodoro Study Timer</BionicText>
          </h3>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem', margin: '4px 0 0 0' }}>
            <BionicText>Set any custom study and break intervals with calming ambient audio.</BionicText>
          </p>
        </div>

        {/* Ambient Sound Selector */}
        <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
          <Headphones size={16} color="var(--primary-accent)" aria-hidden="true" />
          <span style={{ fontSize: '0.85rem', fontWeight: '600' }}>Ambient Audio:</span>
          {(['none', 'pink', 'brown'] as const).map((sound) => (
            <button
              key={sound}
              onClick={() => setAmbientSound(sound)}
              style={{
                minHeight: '38px',
                padding: '6px 12px',
                borderRadius: '6px',
                border: ambientSound === sound ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                backgroundColor: ambientSound === sound ? 'var(--primary-light)' : 'var(--bg-surface)',
                color: ambientSound === sound ? 'var(--primary-accent)' : 'var(--text-primary)',
                cursor: 'pointer',
                fontWeight: '600',
                fontSize: '0.82rem',
                textTransform: 'capitalize',
              }}
              className="focus-ring"
            >
              {sound === 'none' ? 'Mute' : `${sound} Noise`}
            </button>
          ))}
        </div>
      </div>

      {/* Main Timer Display Card */}
      <Card>
        <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', padding: '28px 16px', gap: '20px' }}>
          {/* Mode Pill */}
          <span
            style={{
              padding: '6px 16px',
              borderRadius: '16px',
              fontWeight: '700',
              fontSize: '0.9rem',
              backgroundColor: mode === 'work' ? 'var(--primary-light)' : '#d1fae5',
              color: mode === 'work' ? 'var(--primary-accent)' : '#047857',
              border: `1px solid ${mode === 'work' ? 'var(--primary-accent)' : '#10b981'}`,
              textTransform: 'uppercase',
              letterSpacing: '0.05em',
            }}
          >
            {mode === 'work' ? `📚 Focus Session (${workDuration} min)` : `☕ Rest Break (${breakDuration} min)`}
          </span>

          {/* Digits Display */}
          <div
            role="timer"
            aria-label={`${minutes} minutes and ${seconds} seconds remaining`}
            style={{
              fontSize: '4.8rem',
              fontWeight: '800',
              fontVariantNumeric: 'tabular-nums',
              letterSpacing: '0.04em',
              color: 'var(--text-primary)',
              lineHeight: 1,
            }}
          >
            {timeDisplay}
          </div>

          {/* Stepper Controls (-5m / +5m) */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            <Button
              variant="outline"
              size="sm"
              onClick={() => adjustWorkMinutes(-5)}
              aria-label="Subtract 5 minutes from focus duration"
            >
              <Minus size={15} />
              <span>-5 Mins</span>
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={() => adjustWorkMinutes(5)}
              aria-label="Add 5 minutes to focus duration"
            >
              <Plus size={15} />
              <span>+5 Mins</span>
            </Button>
          </div>

          {/* Quick Presets */}
          <div style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'center', gap: '8px' }}>
            {[10, 15, 25, 45, 60].map((mins) => {
              const isSelected = workDuration === mins;
              return (
                <button
                  key={mins}
                  type="button"
                  onClick={() => applyCustomDuration(mins)}
                  style={{
                    minHeight: '44px',
                    padding: '8px 16px',
                    borderRadius: '8px',
                    border: isSelected ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                    backgroundColor: isSelected ? 'var(--primary-light)' : 'var(--bg-surface)',
                    color: isSelected ? 'var(--primary-accent)' : 'var(--text-primary)',
                    fontWeight: isSelected ? '700' : '600',
                    fontSize: '0.88rem',
                    cursor: 'pointer',
                  }}
                  className="focus-ring"
                >
                  {mins} Mins
                </button>
              );
            })}
          </div>

          {/* Customizable Timer Inputs Form */}
          <form
            onSubmit={(e) => {
              e.preventDefault();
              applyCustomDuration(parseInt(customWorkInput, 10), parseInt(customBreakInput, 10));
            }}
            style={{
              display: 'flex',
              flexWrap: 'wrap',
              justifyContent: 'center',
              alignItems: 'center',
              gap: '12px',
              padding: '14px 20px',
              backgroundColor: 'var(--bg-canvas)',
              borderRadius: '10px',
              border: '1px solid var(--border-color)',
              maxWidth: '560px',
              width: '100%',
              boxSizing: 'border-box',
            }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
              <label htmlFor="custom-study-mins" style={{ fontSize: '0.85rem', fontWeight: '600' }}>
                Study (mins):
              </label>
              <input
                id="custom-study-mins"
                type="number"
                min="1"
                max="180"
                value={customWorkInput}
                onChange={(e) => setCustomWorkInput(e.target.value)}
                style={{
                  width: '64px',
                  padding: '6px 8px',
                  borderRadius: '6px',
                  border: '1px solid var(--border-color)',
                  backgroundColor: 'var(--bg-surface)',
                  color: 'var(--text-primary)',
                  fontSize: '0.95rem',
                  fontWeight: '700',
                  textAlign: 'center',
                  minHeight: '40px',
                  boxSizing: 'border-box',
                }}
                className="focus-ring"
              />
            </div>

            <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
              <label htmlFor="custom-break-mins" style={{ fontSize: '0.85rem', fontWeight: '600' }}>
                Break (mins):
              </label>
              <input
                id="custom-break-mins"
                type="number"
                min="1"
                max="60"
                value={customBreakInput}
                onChange={(e) => setCustomBreakInput(e.target.value)}
                style={{
                  width: '64px',
                  padding: '6px 8px',
                  borderRadius: '6px',
                  border: '1px solid var(--border-color)',
                  backgroundColor: 'var(--bg-surface)',
                  color: 'var(--text-primary)',
                  fontSize: '0.95rem',
                  fontWeight: '700',
                  textAlign: 'center',
                  minHeight: '40px',
                  boxSizing: 'border-box',
                }}
                className="focus-ring"
              />
            </div>

            <Button type="submit" variant="secondary" size="sm">
              <Check size={16} />
              <span>Set Custom Time</span>
            </Button>
          </form>

          {feedbackMsg && (
            <div
              role="status"
              style={{
                fontSize: '0.85rem',
                color: '#059669',
                fontWeight: '600',
                display: 'flex',
                alignItems: 'center',
                gap: '6px',
              }}
            >
              <Clock size={15} />
              <span>{feedbackMsg}</span>
            </div>
          )}

          {/* Action Buttons */}
          <div style={{ display: 'flex', gap: '14px', alignItems: 'center', marginTop: '6px' }}>
            <Button
              variant={isActive ? 'secondary' : 'primary'}
              size="lg"
              onClick={handleStartPause}
              aria-label={isActive ? 'Pause study timer' : 'Start study timer'}
              style={{ minWidth: '190px', justifyContent: 'center' }}
            >
              {isActive ? (
                <>
                  <Pause size={18} />
                  <span>Pause Timer</span>
                </>
              ) : (
                <>
                  <Play size={18} />
                  <span>Start Focus Session</span>
                </>
              )}
            </Button>

            <Button
              variant="outline"
              size="lg"
              onClick={handleReset}
              aria-label="Reset timer to beginning"
            >
              <RotateCcw size={18} />
              <span>Reset</span>
            </Button>
          </div>
        </div>
      </Card>
    </div>
  );
};
