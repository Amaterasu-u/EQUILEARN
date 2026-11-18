import React from 'react';
import { Card } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { BionicText } from '../components/ui/BionicText';
import { useAccessibility } from '../context/AccessibilityContext';
import { Megaphone, CheckCircle2, ClipboardList, Volume2, Square, Plus } from 'lucide-react';

export const TeacherPlaceholder: React.FC = () => {
  const { speak, stopSpeaking, isSpeaking } = useAccessibility();

  const pageSummary =
    "Teacher Educator Portal. You have 8 student submissions waiting for evaluation and grading. 1 class announcement is active. The 75-item Individualized Education Plan diagnostic is ready.";

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      {/* Top Banner with Audio Read-Aloud */}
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
            <BionicText>Teacher & Educator Command Center</BionicText>
          </h2>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>
            <BionicText>Class management, accessibility accommodations, assignment grading, and IEP evaluation.</BionicText>
          </p>
        </div>

        <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
          {!isSpeaking ? (
            <Button
              variant="outline"
              size="sm"
              onClick={() => speak(pageSummary)}
              aria-label="Read teacher summary aloud"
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

      {/* Grid of Teacher Modules */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', gap: '20px' }}>
        {/* Module 1: Broadcast Announcements */}
        <Card>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '12px' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
              <Megaphone size={22} color="var(--primary-accent)" aria-hidden="true" />
              <h3 style={{ fontSize: '1.15rem', fontWeight: '700' }}>
                <BionicText>Class Announcements</BionicText>
              </h3>
            </div>
            <Button variant="outline" size="sm" onClick={() => speak("Create new announcement modal.")}>
              <Plus size={16} />
              <span>New</span>
            </Button>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>
            <BionicText>Broadcast notifications with real-time push and mandatory student acknowledgment.</BionicText>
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
            <div style={{ fontWeight: '600' }}>Midterm Exam Schedule Posted</div>
            <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Sent 2 hours ago • 24/28 Students Acknowledged</div>
          </div>
          <Button variant="secondary" size="sm" fullWidth onClick={() => speak("Viewing all broadcast announcements.")}>
            <span>View Announcement History</span>
          </Button>
        </Card>

        {/* Module 2: Submission Grading */}
        <Card>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '12px' }}>
            <CheckCircle2 size={22} color="var(--primary-accent)" aria-hidden="true" />
            <h3 style={{ fontSize: '1.15rem', fontWeight: '700' }}>
              <BionicText>Grading & Submissions</BionicText>
            </h3>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>
            <BionicText>Review text, uploaded files, and audio recordings. Provide multimodal audio/text feedback.</BionicText>
          </p>
          <div
            style={{
              padding: '16px',
              borderRadius: '6px',
              backgroundColor: 'var(--bg-surface-hover)',
              display: 'flex',
              justifyContent: 'space-around',
              marginBottom: '16px',
            }}
          >
            <div style={{ textAlign: 'center' }}>
              <div style={{ fontSize: '1.5rem', fontWeight: '700', color: 'var(--primary-accent)' }}>8</div>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>To Grade</div>
            </div>
            <div style={{ textAlign: 'center' }}>
              <div style={{ fontSize: '1.5rem', fontWeight: '700', color: '#10b981' }}>34</div>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Completed</div>
            </div>
          </div>
          <Button variant="primary" size="sm" fullWidth onClick={() => speak("Opening grading queue. 8 items pending.")}>
            <span>Open Grading Queue</span>
          </Button>
        </Card>

        {/* Module 3: 75-Item IEP Diagnostic Tool */}
        <Card>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '12px' }}>
            <ClipboardList size={22} color="var(--primary-accent)" aria-hidden="true" />
            <h3 style={{ fontSize: '1.15rem', fontWeight: '700' }}>
              <BionicText>Individualized Education Plans (IEP)</BionicText>
            </h3>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>
            <BionicText>5-dimensional diagnostic assessment (75 questions) covering learning habits, strengths, and special needs.</BionicText>
          </p>
          <div
            style={{
              padding: '12px',
              borderRadius: '6px',
              border: '1px solid var(--border-color)',
              backgroundColor: 'var(--bg-surface-hover)',
              fontSize: '0.85rem',
              marginBottom: '16px',
            }}
          >
            Dimensions: <b>Habits (15)</b>, <b>Interests (15)</b>, <b>Strengths (15)</b>, <b>Weaknesses (15)</b>, <b>Features (15)</b>
          </div>
          <Button variant="accent" size="sm" fullWidth onClick={() => speak("Opening 75-question IEP diagnostic form.")}>
            <span>Start Student IEP Evaluation</span>
          </Button>
        </Card>
      </div>
    </div>
  );
};
