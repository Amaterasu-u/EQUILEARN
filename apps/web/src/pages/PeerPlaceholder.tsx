import React from 'react';
import { Card } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { BionicText } from '../components/ui/BionicText';
import { useAccessibility } from '../context/AccessibilityContext';
import { Users, Edit3, Hand, Volume2, Square, ArrowRight } from 'lucide-react';

export const PeerPlaceholder: React.FC = () => {
  const { speak, stopSpeaking, isSpeaking } = useAccessibility();

  const pageSummary =
    "Peer Collaboration Hub. Connect with study buddies based on mutual skills, practice handwriting and whiteboard sketching, and explore the 45-lesson American Sign Language curriculum.";

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      {/* Top Banner with Read-Aloud */}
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
            <BionicText>Peer Collaborative Learning Hub</BionicText>
          </h2>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>
            <BionicText>Inclusive mutual assistance, study matching, collaborative whiteboard, and sign language training.</BionicText>
          </p>
        </div>

        <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
          {!isSpeaking ? (
            <Button
              variant="outline"
              size="sm"
              onClick={() => speak(pageSummary)}
              aria-label="Read peer hub summary aloud"
            >
              <Volume2 size={18} aria-hidden="true" />
              <span>Read Aloud</span>
            </Button>
          ) : (
            <Button variant="secondary" size="sm" onClick={stopSpeaking}>
              <Square size={16} />
              <span>Stop Reading</span>
            </Button>
          )}
        </div>
      </div>

      {/* Grid of Peer Features */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', gap: '20px' }}>
        {/* Feature 1: Study Buddy & Matching */}
        <Card>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '12px' }}>
            <Users size={22} color="var(--primary-accent)" aria-hidden="true" />
            <h3 style={{ fontSize: '1.15rem', fontWeight: '700' }}>
              <BionicText>Study Buddy Matchmaking</BionicText>
            </h3>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>
            <BionicText>Connect with peer learners based on academic strengths, study styles, and shared subjects.</BionicText>
          </p>
          <div
            style={{
              padding: '12px',
              borderRadius: '6px',
              border: '1px solid var(--border-color)',
              backgroundColor: 'var(--bg-surface-hover)',
              marginBottom: '16px',
            }}
          >
            <div style={{ fontWeight: '600' }}>Active Matching Pool: 14 Peers Online</div>
            <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Top Subjects: Physics, Mathematics, ICT</div>
          </div>
          <Button variant="primary" size="sm" fullWidth onClick={() => speak("Opening study buddy directory.")}>
            <span>Find a Study Partner</span>
            <ArrowRight size={16} />
          </Button>
        </Card>

        {/* Feature 2: Collaborative Whiteboard */}
        <Card>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '12px' }}>
            <Edit3 size={22} color="var(--primary-accent)" aria-hidden="true" />
            <h3 style={{ fontSize: '1.15rem', fontWeight: '700' }}>
              <BionicText>Interactive Whiteboard</BionicText>
            </h3>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>
            <BionicText>Canvas drawing space with stroke history, brush customization, eraser, and export for handwriting practice.</BionicText>
          </p>
          <div
            style={{
              padding: '16px',
              borderRadius: '6px',
              border: '2px dashed var(--border-color)',
              textAlign: 'center',
              marginBottom: '16px',
              color: 'var(--text-muted)',
              fontSize: '0.875rem',
            }}
          >
            🎨 Digital Drawing & Handwriting Canvas Space
          </div>
          <Button variant="accent" size="sm" fullWidth onClick={() => speak("Launching collaborative whiteboard canvas.")}>
            <span>Launch Whiteboard</span>
          </Button>
        </Card>

        {/* Feature 3: American Sign Language (45 Lessons) */}
        <Card>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '12px' }}>
            <Hand size={22} color="var(--primary-accent)" aria-hidden="true" />
            <h3 style={{ fontSize: '1.15rem', fontWeight: '700' }}>
              <BionicText>Sign Language Practice</BionicText>
            </h3>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>
            <BionicText>Structured 45-lesson curriculum for inclusive communication, covering finger spelling, numbers, and common signs.</BionicText>
          </p>
          <div
            style={{
              padding: '12px',
              borderRadius: '6px',
              border: '1px solid var(--border-color)',
              backgroundColor: 'var(--bg-surface-hover)',
              marginBottom: '16px',
            }}
          >
            <div style={{ fontWeight: '600' }}>Progress: Lesson 1 of 45</div>
            <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Next: Lesson 2 - Words You Already Know</div>
          </div>
          <Button variant="secondary" size="sm" fullWidth onClick={() => speak("Opening American Sign Language lesson plan.")}>
            <span>Continue ASL Lessons</span>
          </Button>
        </Card>
      </div>
    </div>
  );
};
