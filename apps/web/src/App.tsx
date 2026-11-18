import React, { useState, useEffect } from 'react';
import { ServiceHealthStatus } from '@equilearn/contracts';

export const App: React.FC = () => {
  const [apiHealth, setApiHealth] = useState<ServiceHealthStatus | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetch('/api/health')
      .then((res) => {
        if (!res.ok) throw new Error(`HTTP error ${res.status}`);
        return res.json();
      })
      .then((data: ServiceHealthStatus) => {
        setApiHealth(data);
        setLoading(false);
      })
      .catch((err) => {
        setError(err.message);
        setLoading(false);
      });
  }, []);

  return (
    <div>
      <a href="#main-content" className="skip-link">
        Skip to main content
      </a>

      <header
        role="banner"
        style={{
          borderBottom: '1px solid var(--border-color)',
          backgroundColor: 'var(--bg-surface)',
          padding: '16px 24px',
        }}
      >
        <div style={{ maxWidth: '1200px', margin: '0 auto', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div>
            <h1 style={{ fontSize: '1.5rem', fontWeight: '700', color: 'var(--primary-hover)' }}>
              EquiLearn 2.0
            </h1>
            <p style={{ fontSize: '0.875rem', color: 'var(--text-muted)' }}>
              Inclusive, Accessible Education Platform for Neurodivergent and Visually Impaired Learners
            </p>
          </div>
          <nav aria-label="Main Navigation">
            <span
              style={{
                fontSize: '0.85rem',
                padding: '4px 10px',
                backgroundColor: '#e0f2fe',
                color: '#0369a1',
                borderRadius: '12px',
                fontWeight: '600',
              }}
            >
              Phase 1 Active: Monorepo Foundation
            </span>
          </nav>
        </div>
      </header>

      <main id="main-content" tabIndex={-1} style={{ maxWidth: '1200px', margin: '32px auto', padding: '0 24px' }}>
        <section aria-labelledby="status-heading" style={{ marginBottom: '32px' }}>
          <h2 id="status-heading" style={{ fontSize: '1.25rem', marginBottom: '16px' }}>
            System Architecture & Health Verification
          </h2>

          <div
            style={{
              display: 'grid',
              gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))',
              gap: '20px',
            }}
          >
            {/* Frontend Card */}
            <article
              style={{
                backgroundColor: 'var(--bg-surface)',
                border: '1px solid var(--border-color)',
                borderRadius: '8px',
                padding: '20px',
              }}
            >
              <h3 style={{ fontSize: '1.1rem', marginBottom: '8px' }}>Web Frontend</h3>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '12px' }}>
                React 19 + TypeScript + Vite accessible shell running on port 3000.
              </p>
              <div style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
                <span
                  style={{
                    width: '10px',
                    height: '10px',
                    borderRadius: '50%',
                    backgroundColor: '#10b981',
                    display: 'inline-block',
                  }}
                  aria-hidden="true"
                />
                <span style={{ fontWeight: '600', color: '#065f46', fontSize: '0.875rem' }}>
                  Operational (Client-Side)
                </span>
              </div>
            </article>

            {/* API Card */}
            <article
              style={{
                backgroundColor: 'var(--bg-surface)',
                border: '1px solid var(--border-color)',
                borderRadius: '8px',
                padding: '20px',
              }}
            >
              <h3 style={{ fontSize: '1.1rem', marginBottom: '8px' }}>Node Application API</h3>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '12px' }}>
                Express + TypeScript server endpoint (/api/health) on port 4000.
              </p>
              {loading && <p style={{ fontSize: '0.875rem', color: 'var(--text-muted)' }}>Probing API status...</p>}
              {error && (
                <div style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
                  <span
                    style={{
                      width: '10px',
                      height: '10px',
                      borderRadius: '50%',
                      backgroundColor: '#f59e0b',
                      display: 'inline-block',
                    }}
                    aria-hidden="true"
                  />
                  <span style={{ fontWeight: '600', color: '#92400e', fontSize: '0.875rem' }}>
                    Standby (Start with npm run dev)
                  </span>
                </div>
              )}
              {apiHealth && (
                <div style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
                  <span
                    style={{
                      width: '10px',
                      height: '10px',
                      borderRadius: '50%',
                      backgroundColor: '#10b981',
                      display: 'inline-block',
                    }}
                    aria-hidden="true"
                  />
                  <span style={{ fontWeight: '600', color: '#065f46', fontSize: '0.875rem' }}>
                    Connected ({apiHealth.service} - v{apiHealth.version})
                  </span>
                </div>
              )}
            </article>

            {/* Speech Service Card */}
            <article
              style={{
                backgroundColor: 'var(--bg-surface)',
                border: '1px solid var(--border-color)',
                borderRadius: '8px',
                padding: '20px',
              }}
            >
              <h3 style={{ fontSize: '1.1rem', marginBottom: '8px' }}>Python Speech Microservice</h3>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '12px' }}>
                FastAPI microservice providing decoupled STT and TTS on port 8000.
              </p>
              <div style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
                <span
                  style={{
                    width: '10px',
                    height: '10px',
                    borderRadius: '50%',
                    backgroundColor: '#10b981',
                    display: 'inline-block',
                  }}
                  aria-hidden="true"
                />
                <span style={{ fontWeight: '600', color: '#065f46', fontSize: '0.875rem' }}>
                  Ready (Python 3.14 Isolated Service)
                </span>
              </div>
            </article>
          </div>
        </section>

        <section
          aria-labelledby="roadmap-heading"
          style={{
            backgroundColor: 'var(--bg-surface)',
            border: '1px solid var(--border-color)',
            borderRadius: '8px',
            padding: '24px',
          }}
        >
          <h2 id="roadmap-heading" style={{ fontSize: '1.25rem', marginBottom: '12px' }}>
            Next Planned Stage: Phase 2 Design System & Accessible Shell
          </h2>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.95rem' }}>
            In Phase 2, the shared React application shell will introduce patient-centric dyslexia typography controls
            (Lexend / OpenDyslexic / Atkinson), Irlen color spectrum overlays (cream, peach, mint, dark amber),
            Bionic reading saccadic anchors, and an accessible screen-reader navigation bar.
          </p>
        </section>
      </main>
    </div>
  );
};
