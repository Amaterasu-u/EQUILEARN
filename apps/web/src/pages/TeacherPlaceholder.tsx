import React from 'react';
import { Card } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { Megaphone, CheckCircle2, ClipboardList, Plus } from 'lucide-react';

export const TeacherPlaceholder: React.FC = () => {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      {/* Top Banner */}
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
          <h2 style={{ fontSize: '1.4rem', fontWeight: '700', margin: 0 }}>
            Teacher & Educator Command Center
          </h2>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', margin: '4px 0 0 0' }}>
            Class management, curriculum tracking, assignment evaluation, and IEP diagnostic records.
          </p>
        </div>
      </div>

      {/* Grid of Teacher Modules */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', gap: '20px' }}>
        {/* Module 1: Broadcast Announcements */}
        <Card>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '12px' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
              <Megaphone size={22} color="var(--primary-accent)" aria-hidden="true" />
              <h3 style={{ fontSize: '1.15rem', fontWeight: '700', margin: 0 }}>
                Class Announcements
              </h3>
            </div>
            <Button variant="outline" size="sm">
              <Plus size={16} />
              <span>New</span>
            </Button>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>
            Broadcast notifications with real-time push and student acknowledgment tracking.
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
          <Button variant="secondary" size="sm" fullWidth>
            <span>View Announcement History</span>
          </Button>
        </Card>

        {/* Module 2: Submission Grading */}
        <Card>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '12px' }}>
            <CheckCircle2 size={22} color="var(--primary-accent)" aria-hidden="true" />
            <h3 style={{ fontSize: '1.15rem', fontWeight: '700', margin: 0 }}>
              Grading & Submissions
            </h3>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>
            Review student text, uploaded documents, and audio submissions. Provide written feedback.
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
          <Button variant="primary" size="sm" fullWidth>
            <span>Open Grading Queue</span>
          </Button>
        </Card>

        {/* Module 3: 75-Item IEP Diagnostic Tool */}
        <Card>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '12px' }}>
            <ClipboardList size={22} color="var(--primary-accent)" aria-hidden="true" />
            <h3 style={{ fontSize: '1.15rem', fontWeight: '700', margin: 0 }}>
              Individualized Education Plans (IEP)
            </h3>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>
            Standardized 5-dimensional diagnostic assessment (75 items) mapping student habits, strengths, and accommodation profiles.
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
          <Button variant="accent" size="sm" fullWidth>
            <span>Start Student IEP Evaluation</span>
          </Button>
        </Card>
      </div>
    </div>
  );
};
