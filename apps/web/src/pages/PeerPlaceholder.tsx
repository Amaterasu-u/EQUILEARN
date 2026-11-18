import React from 'react';
import { Card } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { Users, Edit3, Hand, ArrowRight } from 'lucide-react';

export const PeerPlaceholder: React.FC = () => {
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
            Peer Collaborative Learning Hub
          </h2>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', margin: '4px 0 0 0' }}>
            Mutual academic assistance, study partner matching, shared canvas whiteboard, and sign language practice.
          </p>
        </div>
      </div>

      {/* Grid of Peer Features */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', gap: '20px' }}>
        {/* Feature 1: Study Buddy & Matching */}
        <Card>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '12px' }}>
            <Users size={22} color="var(--primary-accent)" aria-hidden="true" />
            <h3 style={{ fontSize: '1.15rem', fontWeight: '700', margin: 0 }}>
              Study Buddy Matchmaking
            </h3>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>
            Connect with peer learners based on academic strengths, study styles, and shared subjects.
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
          <Button variant="primary" size="sm" fullWidth>
            <span>Find a Study Partner</span>
            <ArrowRight size={16} />
          </Button>
        </Card>

        {/* Feature 2: Collaborative Whiteboard */}
        <Card>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '12px' }}>
            <Edit3 size={22} color="var(--primary-accent)" aria-hidden="true" />
            <h3 style={{ fontSize: '1.15rem', fontWeight: '700', margin: 0 }}>
              Interactive Whiteboard
            </h3>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>
            Digital canvas space for collaborative diagrams, notes, problem-solving, and handwriting practice.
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
            Digital Drawing & Handwriting Canvas Space
          </div>
          <Button variant="accent" size="sm" fullWidth>
            <span>Launch Whiteboard</span>
          </Button>
        </Card>

        {/* Feature 3: American Sign Language */}
        <Card>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '12px' }}>
            <Hand size={22} color="var(--primary-accent)" aria-hidden="true" />
            <h3 style={{ fontSize: '1.15rem', fontWeight: '700', margin: 0 }}>
              Sign Language Practice
            </h3>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '16px' }}>
            Structured 45-lesson curriculum for inclusive communication, covering finger spelling, numbers, and common signs.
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
          <Button variant="secondary" size="sm" fullWidth>
            <span>Continue ASL Lessons</span>
          </Button>
        </Card>
      </div>
    </div>
  );
};
