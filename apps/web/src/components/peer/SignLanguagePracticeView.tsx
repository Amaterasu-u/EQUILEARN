import React, { useState } from 'react';
import { ASLLesson } from '@equilearn/contracts';
import { Card } from '../ui/Card';
import { Button } from '../ui/Button';
import { Hand, CheckCircle2, Circle, Sparkles, ExternalLink } from 'lucide-react';

interface SignLanguagePracticeViewProps {
  lessons: ASLLesson[];
  onToggleComplete: (lessonId: string) => Promise<void>;
}

export const SignLanguagePracticeView: React.FC<SignLanguagePracticeViewProps> = ({
  lessons,
  onToggleComplete,
}) => {
  const [categoryFilter, setCategoryFilter] = useState<string>('All');
  const categories = ['All', 'Basics & Greetings', 'Alphabet & Numbers', 'Classroom & Study', 'STEM & Concepts'];

  const completedCount = lessons.filter((l) => l.completed).length;
  const pct = lessons.length > 0 ? Math.round((completedCount / lessons.length) * 100) : 0;

  const filtered = categoryFilter === 'All' ? lessons : lessons.filter((l) => l.category === categoryFilter);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
      {/* Progress Banner */}
      <Card>
        <div style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'space-between', alignItems: 'center', gap: '16px', marginBottom: '12px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            <Hand size={24} color="var(--primary-accent)" aria-hidden="true" />
            <div>
              <h3 style={{ fontSize: '1.2rem', fontWeight: '700', margin: 0 }}>
                American Sign Language (ASL) Inclusion Practice
              </h3>
              <p style={{ margin: '2px 0 0 0', fontSize: '0.875rem', color: 'var(--text-muted)' }}>
                Build inclusive communication skills for peer tutoring and accessible study sessions.
              </p>
            </div>
          </div>
          <div style={{ fontWeight: '700', color: 'var(--primary-accent)' }}>
            {completedCount} / {lessons.length} Lessons Completed ({pct}%)
          </div>
        </div>

        <div style={{ height: '10px', borderRadius: '999px', backgroundColor: 'var(--border-color)', overflow: 'hidden' }}>
          <div style={{ width: `${pct}%`, height: '100%', backgroundColor: '#10b981', transition: 'width 0.3s ease' }} />
        </div>
      </Card>

      {/* Category Filter */}
      <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px' }}>
        {categories.map((cat) => {
          const selected = categoryFilter === cat;
          return (
            <button
              key={cat}
              onClick={() => setCategoryFilter(cat)}
              className="focus-ring"
              style={{
                minHeight: '44px',
                padding: '6px 14px',
                borderRadius: '6px',
                border: selected ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                backgroundColor: selected ? 'var(--primary-light)' : 'var(--bg-surface)',
                color: selected ? 'var(--primary-accent)' : 'var(--text-primary)',
                fontWeight: selected ? '700' : '500',
                cursor: 'pointer',
              }}
            >
              {cat}
            </button>
          );
        })}
      </div>

      {/* Lessons Grid */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))', gap: '20px' }}>
        {filtered.map((lesson) => (
          <Card key={lesson.id}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '10px' }}>
              <span
                style={{
                  fontSize: '0.75rem',
                  fontWeight: '700',
                  padding: '4px 10px',
                  borderRadius: '999px',
                  backgroundColor: 'var(--primary-light)',
                  color: 'var(--primary-accent)',
                }}
              >
                Lesson {lesson.lessonNumber} • {lesson.difficulty}
              </span>
              <span style={{ fontSize: '0.78rem', color: 'var(--text-muted)' }}>{lesson.category}</span>
            </div>

            <h4 style={{ fontSize: '1.1rem', fontWeight: '700', margin: '0 0 8px 0' }}>{lesson.title}</h4>
            <p style={{ margin: '0 0 12px 0', fontSize: '0.9rem', color: 'var(--text-secondary)' }}>
              {lesson.description}
            </p>

            <div
              style={{
                padding: '12px',
                borderRadius: '8px',
                backgroundColor: 'var(--bg-surface-hover)',
                border: '1px solid var(--border-color)',
                fontSize: '0.85rem',
                marginBottom: '16px',
                display: 'flex',
                alignItems: 'flex-start',
                gap: '8px',
              }}
            >
              <Sparkles size={16} color="var(--primary-accent)" style={{ flexShrink: 0, marginTop: '2px' }} aria-hidden="true" />
              <div>
                <strong>Handshape Tip:</strong> {lesson.handshapeTip}
              </div>
            </div>

            <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
              <a
                href={lesson.lessonUrl || 'https://www.signlanguage101.com/free-lessons/asl-level-1'}
                target="_blank"
                rel="noopener noreferrer"
                className="focus-ring"
                style={{
                  display: 'inline-flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  gap: '8px',
                  minHeight: '44px',
                  padding: '8px 16px',
                  borderRadius: '8px',
                  backgroundColor: 'var(--primary-light)',
                  color: 'var(--primary-accent)',
                  textDecoration: 'none',
                  fontWeight: '700',
                  fontSize: '0.875rem',
                  border: '1px solid var(--border-color)',
                  boxSizing: 'border-box',
                  width: '100%',
                }}
              >
                <ExternalLink size={16} aria-hidden="true" />
                <span>Open ASL Video & Tutorial</span>
              </a>

              <Button
                variant={lesson.completed ? 'secondary' : 'primary'}
                size="sm"
                fullWidth
                onClick={() => onToggleComplete(lesson.id)}
              >
                {lesson.completed ? (
                  <>
                    <CheckCircle2 size={16} color="#10b981" aria-hidden="true" />
                    <span>Completed (Click to Reset)</span>
                  </>
                ) : (
                  <>
                    <Circle size={16} aria-hidden="true" />
                    <span>Mark Lesson Practiced</span>
                  </>
                )}
              </Button>
            </div>
          </Card>
        ))}
      </div>
    </div>
  );
};
