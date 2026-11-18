import React from 'react';
import { Card } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { BionicText } from '../components/ui/BionicText';
import { useAccessibility } from '../context/AccessibilityContext';
import { BookOpen, Clock, Layers, Volume2, Square, ArrowRight } from 'lucide-react';

export const StudentPlaceholder: React.FC = () => {
  const { speak, stopSpeaking, isSpeaking } = useAccessibility();

  const pageSummary =
    "Student Learning Dashboard. You have 2 assignments due this week: Introduction to Quantum Physics and Cell Division Biology. Your next class is Mathematics at 2:00 PM.";

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      {/* Top Banner with Screen Read-Aloud */}
      <div
        style={{
          display: 'flex',
          flexWrap: 'wrap',
          justifyContent: 'space-between',
          alignItems: 'center',
          gap: '16px',
          padding: '16px 20px',
          backgroundColor: 'var(--bg-surface)',
          border: '1px solid var(--border-color)',
          borderRadius: '8px',
        }}
      >
        <div>
          <h2 style={{ fontSize: '1.4rem', fontWeight: '700' }}>
            <BionicText>Student Learning Dashboard</BionicText>
          </h2>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>
            <BionicText>Welcome back, Alex. Your study rhythm and tailored accessibility aids are active.</BionicText>
          </p>
        </div>

        {/* Global Read-Aloud Button for Blind & Dyslexic Students */}
        <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
          {!isSpeaking ? (
            <Button
              variant="outline"
              size="sm"
              onClick={() => speak(pageSummary)}
              aria-label="Read page summary aloud (Keyboard shortcut: Alt + Windows)"
              title="Keyboard shortcut: Alt + Windows"
            >
              <Volume2 size={18} aria-hidden="true" />
              <span>Read Aloud (Alt + Windows)</span>
            </Button>
          ) : (
            <Button
              variant="secondary"
              size="sm"
              onClick={stopSpeaking}
              aria-label="Stop reading audio"
            >
              <Square size={16} aria-hidden="true" />
              <span>Stop Reading</span>
            </Button>
          )}
        </div>
      </div>

      {/* Grid of Core Student Workflows (Preserved from JavaFX) */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', gap: '20px' }}>
        {/* Card 1: Assignments Slice (Phase 4 Target) */}
        <Card>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '12px' }}>
            <BookOpen size={22} color="var(--primary-accent)" aria-hidden="true" />
            <h3 style={{ fontSize: '1.15rem', fontWeight: '700' }}>
              <BionicText>Pending Assignments</BionicText>
            </h3>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>
            <BionicText>Review teacher instructions, view simplified text, and submit work.</BionicText>
          </p>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '10px', marginBottom: '16px' }}>
            <div
              style={{
                padding: '12px',
                borderRadius: '6px',
                border: '1px solid var(--border-color)',
                backgroundColor: 'var(--bg-surface-hover)',
              }}
            >
              <div style={{ fontWeight: '600' }}>Physics: Newton's Laws Lab</div>
              <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Due: Tomorrow at 11:59 PM • Audio instructions attached</div>
            </div>
            <div
              style={{
                padding: '12px',
                borderRadius: '6px',
                border: '1px solid var(--border-color)',
                backgroundColor: 'var(--bg-surface-hover)',
              }}
            >
              <div style={{ fontWeight: '600' }}>Biology: Plant Cell Photosynthesis</div>
              <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Due: Friday • 1 file submission required</div>
            </div>
          </div>
          <Button
            variant="primary"
            size="sm"
            fullWidth
            onClick={() => speak("Opening assignments list. You have 2 assignments pending.")}
          >
            <span>View All Assignments</span>
            <ArrowRight size={16} />
          </Button>
        </Card>

        {/* Card 2: Interactive Focus & Pacing */}
        <Card>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '12px' }}>
            <Clock size={22} color="var(--primary-accent)" aria-hidden="true" />
            <h3 style={{ fontSize: '1.15rem', fontWeight: '700' }}>
              <BionicText>Focus Mode & Study Timer</BionicText>
            </h3>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>
            <BionicText>Pomodoro study session with calming auditory pink noise and scheduled cognitive breaks.</BionicText>
          </p>
          <div
            style={{
              padding: '16px',
              borderRadius: '6px',
              backgroundColor: 'var(--bg-surface-hover)',
              textAlign: 'center',
              marginBottom: '16px',
            }}
          >
            <div style={{ fontSize: '2rem', fontWeight: '700', letterSpacing: '0.05em' }}>25:00</div>
            <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>Target: 25 min Study • 5 min Calm Break</div>
          </div>
          <Button variant="accent" size="sm" fullWidth onClick={() => speak("Focus session timer ready.")}>
            <span>Start Focus Session</span>
          </Button>
        </Card>

        {/* Card 3: Spatial Mind Mapping & Flashcards */}
        <Card>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '12px' }}>
            <Layers size={22} color="var(--primary-accent)" aria-hidden="true" />
            <h3 style={{ fontSize: '1.15rem', fontWeight: '700' }}>
              <BionicText>Neurodivergent Learning Tools</BionicText>
            </h3>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>
            <BionicText>Spatial mind-mapping canvas and spaced-repetition flashcards designed for non-linear learners.</BionicText>
          </p>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '10px', marginBottom: '16px' }}>
            <div
              style={{
                padding: '12px',
                borderRadius: '6px',
                border: '1px solid var(--border-color)',
                textAlign: 'center',
              }}
            >
              <div style={{ fontWeight: '600', fontSize: '0.9rem' }}>Mind Maps</div>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>4 Concept maps</div>
            </div>
            <div
              style={{
                padding: '12px',
                borderRadius: '6px',
                border: '1px solid var(--border-color)',
                textAlign: 'center',
              }}
            >
              <div style={{ fontWeight: '600', fontSize: '0.9rem' }}>Flashcards</div>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>18 Due for review</div>
            </div>
          </div>
          <Button variant="secondary" size="sm" fullWidth onClick={() => speak("Opening visual concept tools.")}>
            <span>Launch Concept Canvas</span>
          </Button>
        </Card>
      </div>
    </div>
  );
};
