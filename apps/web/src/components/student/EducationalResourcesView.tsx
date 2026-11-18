import React from 'react';
import { EducationalResource } from '@equilearn/contracts';
import { Card } from '../ui/Card';
import { BionicText } from '../ui/BionicText';
import { useAccessibility } from '../../context/AccessibilityContext';
import { BookOpen, Video, Globe, Clock, ExternalLink, Volume2 } from 'lucide-react';

interface EducationalResourcesViewProps {
  resources: EducationalResource[];
}

export const EducationalResourcesView: React.FC<EducationalResourcesViewProps> = ({ resources }) => {
  const { speak } = useAccessibility();

  const categoryIcons = {
    video: <Video size={16} color="var(--primary-accent)" aria-hidden="true" />,
    interactive: <Globe size={16} color="#059669" aria-hidden="true" />,
    article: <BookOpen size={16} color="#7c3aed" aria-hidden="true" />,
  };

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
            <BionicText>Curated Educational Learning Hub</BionicText>
          </h3>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem', margin: '4px 0 0 0' }}>
            <BionicText>High-contrast, distraction-free visual and interactive subject materials.</BionicText>
          </p>
        </div>
      </div>

      {/* Grid of Resources */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))', gap: '18px' }}>
        {resources.map((res) => (
          <Card key={res.id}>
            <div style={{ display: 'flex', flexDirection: 'column', height: '100%', gap: '12px' }}>
              {/* Category & Subject */}
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <span
                  style={{
                    padding: '3px 10px',
                    borderRadius: '12px',
                    fontSize: '0.75rem',
                    fontWeight: '700',
                    backgroundColor: 'var(--primary-light)',
                    color: 'var(--primary-accent)',
                    textTransform: 'uppercase',
                  }}
                >
                  {res.subject}
                </span>

                <span
                  style={{
                    display: 'inline-flex',
                    alignItems: 'center',
                    gap: '4px',
                    fontSize: '0.8rem',
                    fontWeight: '600',
                    color: 'var(--text-muted)',
                    textTransform: 'capitalize',
                  }}
                >
                  {categoryIcons[res.category]}
                  <span>{res.category}</span>
                </span>
              </div>

              {/* Title */}
              <h4 style={{ fontSize: '1.15rem', fontWeight: '700', margin: 0, lineHeight: 1.35 }}>
                <BionicText>{res.title}</BionicText>
              </h4>

              {/* Description */}
              <p style={{ fontSize: '0.88rem', color: 'var(--text-muted)', margin: 0, lineHeight: 1.5, flex: 1 }}>
                <BionicText>{res.description}</BionicText>
              </p>

              {/* Footer Row */}
              <div
                style={{
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  paddingTop: '12px',
                  borderTop: '1px solid var(--border-color)',
                  marginTop: 'auto',
                }}
              >
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: '4px', fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                  <Clock size={14} /> {res.durationMinutes} mins
                </span>

                <div style={{ display: 'flex', gap: '6px' }}>
                  <button
                    type="button"
                    onClick={() => speak(`${res.title}. ${res.description}`)}
                    aria-label={`Listen to summary for ${res.title}`}
                    title="Hear resource summary (Alt + Windows)"
                    style={{
                      width: '44px',
                      height: '44px',
                      minWidth: '44px',
                      minHeight: '44px',
                      borderRadius: '6px',
                      border: '1px solid var(--border-color)',
                      backgroundColor: 'var(--bg-canvas)',
                      color: 'var(--primary-accent)',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      cursor: 'pointer',
                    }}
                    className="focus-ring"
                  >
                    <Volume2 size={16} aria-hidden="true" />
                  </button>

                  <a
                    href={res.url}
                    target="_blank"
                    rel="noopener noreferrer"
                    style={{
                      display: 'inline-flex',
                      alignItems: 'center',
                      gap: '6px',
                      padding: '8px 14px',
                      borderRadius: '6px',
                      backgroundColor: 'var(--primary-accent)',
                      color: '#ffffff',
                      textDecoration: 'none',
                      fontWeight: '600',
                      fontSize: '0.85rem',
                      minHeight: '44px',
                    }}
                    className="focus-ring"
                  >
                    <span>Explore</span>
                    <ExternalLink size={14} />
                  </a>
                </div>
              </div>
            </div>
          </Card>
        ))}
      </div>
    </div>
  );
};
