import React, { useEffect, useRef } from 'react';
import { DyslexiaFontChoice, IrlenColorTheme } from '@equilearn/contracts';
import { useAccessibility } from '../context/AccessibilityContext';
import { useAuth } from '../context/AuthContext';
import { Button } from './ui/Button';
import { X, Volume2, Square, Type, Palette, Sparkles, RotateCcw } from 'lucide-react';

export const AccessibilityDrawer: React.FC = () => {
  const { settings, updateSettings, resetSettings, isDrawerOpen, setIsDrawerOpen, speak, stopSpeaking, isSpeaking } =
    useAccessibility();
  const { role } = useAuth();
  const isEducatorOrPeer = role === 'teacher' || role === 'peer';

  const drawerRef = useRef<HTMLDivElement>(null);
  const closeButtonRef = useRef<HTMLButtonElement>(null);

  // Focus trap inside drawer when opened
  useEffect(() => {
    if (isDrawerOpen) {
      closeButtonRef.current?.focus();
    }
  }, [isDrawerOpen]);

  // Handle ESC key to close drawer
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape' && isDrawerOpen) {
        setIsDrawerOpen(false);
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [isDrawerOpen, setIsDrawerOpen]);

  if (!isDrawerOpen) return null;

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="accessibility-drawer-title"
      style={{
        position: 'fixed',
        inset: 0,
        backgroundColor: 'rgba(0, 0, 0, 0.4)',
        zIndex: 10000,
        display: 'flex',
        justifyContent: 'flex-end',
      }}
      onClick={(e) => {
        if (e.target === e.currentTarget) setIsDrawerOpen(false);
      }}
    >
      <div
        ref={drawerRef}
        style={{
          width: '100%',
          maxWidth: '460px',
          height: '100%',
          backgroundColor: 'var(--bg-surface)',
          borderLeft: '2px solid var(--border-color)',
          display: 'flex',
          flexDirection: 'column',
          boxShadow: '-4px 0 24px rgba(0, 0, 0, 0.25)',
        }}
        onClick={(e) => e.stopPropagation()}
      >
        {/* Drawer Header */}
        <div
          style={{
            padding: '20px',
            borderBottom: '1px solid var(--border-color)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
          }}
        >
          <div>
            <h2 id="accessibility-drawer-title" style={{ fontSize: '1.25rem', fontWeight: '700', margin: 0 }}>
              {isEducatorOrPeer ? 'Display Preferences' : 'Reading & Accessibility Tools'}
            </h2>
            <p style={{ fontSize: '0.82rem', color: 'var(--text-muted)', margin: '4px 0 0 0' }}>
              {isEducatorOrPeer
                ? 'Select your preferred font and color contrast theme.'
                : 'Fine-tuned accommodations for dyslexia, visual stress, and screen reading.'}
            </p>
          </div>
          <button
            ref={closeButtonRef}
            type="button"
            onClick={() => setIsDrawerOpen(false)}
            aria-label="Close preferences panel"
            style={{
              minWidth: '44px',
              minHeight: '44px',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              backgroundColor: 'transparent',
              border: 'none',
              cursor: 'pointer',
              color: 'var(--text-muted)',
              borderRadius: '6px',
            }}
            className="focus-ring"
          >
            <X size={22} aria-hidden="true" />
          </button>
        </div>

        {/* Drawer Scrollable Content */}
        <div style={{ flex: 1, overflowY: 'auto', padding: '20px', display: 'flex', flexDirection: 'column', gap: '24px' }}>
          {/* Quick Audio Read-Aloud (Students only) */}
          {!isEducatorOrPeer && (
            <div
              style={{
                padding: '16px',
                backgroundColor: 'var(--bg-canvas)',
                borderRadius: '8px',
                border: '1px solid var(--border-color)',
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
                <Volume2 size={18} color="var(--primary-accent)" aria-hidden="true" />
                <h3 style={{ fontSize: '0.95rem', fontWeight: '700', margin: 0 }}>Audio Read-Aloud</h3>
              </div>
              <p style={{ fontSize: '0.82rem', color: 'var(--text-muted)', margin: '0 0 12px 0' }}>
                Hear text spoken aloud. Tip: Press <b>Alt + Windows</b> anywhere on the page to toggle audio.
              </p>
              <div style={{ display: 'flex', gap: '8px', marginBottom: '14px' }}>
                {!isSpeaking ? (
                  <Button
                    size="sm"
                    variant="outline"
                    onClick={() => speak('Testing audio speech synthesis. Rate and speed configured.')}
                    aria-label="Test audio speech"
                    style={{ minWidth: '130px', justifyContent: 'center' }}
                  >
                    <Volume2 size={16} aria-hidden="true" />
                    <span>Test Audio</span>
                  </Button>
                ) : (
                  <Button
                    size="sm"
                    variant="secondary"
                    onClick={stopSpeaking}
                    style={{ minWidth: '130px', justifyContent: 'center' }}
                  >
                    <Square size={16} aria-hidden="true" />
                    <span>Stop Audio</span>
                  </Button>
                )}
              </div>

              {/* Audio Speed / Speech Rate Selector */}
              <div style={{ paddingTop: '12px', borderTop: '1px solid var(--border-color)' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', fontSize: '0.85rem', marginBottom: '8px' }}>
                  <span style={{ fontWeight: '600' }}>Audio Speed</span>
                  <span style={{ fontWeight: '700', color: 'var(--primary-accent)' }}>{settings.speechRate.toFixed(1)}x</span>
                </div>
                <div style={{ display: 'flex', gap: '6px' }}>
                  {[0.8, 1.0, 1.2, 1.5].map((rate) => (
                    <button
                      key={rate}
                      type="button"
                      onClick={() => updateSettings({ speechRate: rate })}
                      style={{
                        flex: 1,
                        padding: '6px 0',
                        minHeight: '38px',
                        borderRadius: '6px',
                        border: settings.speechRate === rate ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                        backgroundColor: settings.speechRate === rate ? 'var(--primary-light)' : 'var(--bg-surface)',
                        color: settings.speechRate === rate ? 'var(--primary-accent)' : 'var(--text-primary)',
                        fontWeight: settings.speechRate === rate ? '700' : '500',
                        fontSize: '0.82rem',
                        cursor: 'pointer',
                      }}
                      className="focus-ring"
                    >
                      {rate}x
                    </button>
                  ))}
                </div>
              </div>
            </div>
          )}

          {/* Section: Typography & Fonts (Available to all roles) */}
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '12px' }}>
              <Type size={18} color="var(--primary-accent)" aria-hidden="true" />
              <h3 style={{ fontSize: '0.95rem', fontWeight: '700', margin: 0 }}>Font Family</h3>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '8px', marginBottom: '16px' }}>
              {[
                { id: 'lexend', label: 'Lexend', desc: 'Reading fluency font' },
                { id: 'atkinson', label: 'Atkinson', desc: 'Braille Institute' },
                ...(!isEducatorOrPeer ? [{ id: 'opendyslexic', label: 'OpenDyslexic', desc: 'Heavy gravity base' }] : []),
                { id: 'system', label: 'System Clean', desc: 'Standard UI font' },
              ].map((f) => (
                <button
                  key={f.id}
                  type="button"
                  onClick={() => updateSettings({ fontFamily: f.id as DyslexiaFontChoice })}
                  style={{
                    padding: '10px',
                    borderRadius: '6px',
                    border: settings.fontFamily === f.id ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                    backgroundColor: settings.fontFamily === f.id ? 'var(--primary-light)' : 'var(--bg-surface)',
                    color: 'var(--text-primary)',
                    cursor: 'pointer',
                    textAlign: 'left',
                  }}
                  className="focus-ring"
                >
                  <div style={{ fontWeight: '700', fontSize: '0.9rem' }}>{f.label}</div>
                  <div style={{ fontSize: '0.72rem', color: 'var(--text-muted)' }}>{f.desc}</div>
                </button>
              ))}
            </div>

            {/* Reading Rhythm sliders: Students ONLY */}
            {!isEducatorOrPeer && (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
                <div>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem', marginBottom: '4px' }}>
                    <span>Text Size Scale</span>
                    <b>{Math.round(settings.fontSizeScale * 100)}%</b>
                  </div>
                  <input
                    type="range"
                    min="1.0"
                    max="1.5"
                    step="0.05"
                    value={settings.fontSizeScale}
                    onChange={(e) => updateSettings({ fontSizeScale: parseFloat(e.target.value) })}
                    style={{ width: '100%', height: '36px', accentColor: 'var(--primary-accent)' }}
                    aria-label="Text size scale slider"
                  />
                </div>

                <div>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem', marginBottom: '4px' }}>
                    <span>Line Spacing</span>
                    <b>{settings.lineHeight.toFixed(1)}x</b>
                  </div>
                  <input
                    type="range"
                    min="1.4"
                    max="2.2"
                    step="0.1"
                    value={settings.lineHeight}
                    onChange={(e) => updateSettings({ lineHeight: parseFloat(e.target.value) })}
                    style={{ width: '100%', height: '36px', accentColor: 'var(--primary-accent)' }}
                    aria-label="Line spacing slider"
                  />
                </div>

                <div>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem', marginBottom: '4px' }}>
                    <span>Letter Spacing</span>
                    <b>+{settings.letterSpacing.toFixed(2)}em</b>
                  </div>
                  <input
                    type="range"
                    min="0.0"
                    max="0.2"
                    step="0.02"
                    value={settings.letterSpacing}
                    onChange={(e) => updateSettings({ letterSpacing: parseFloat(e.target.value) })}
                    style={{ width: '100%', height: '36px', accentColor: 'var(--primary-accent)' }}
                    aria-label="Letter spacing slider"
                  />
                </div>
              </div>
            )}
          </div>

          {/* Section: Contrast Color Theme (Available to all roles) */}
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '12px' }}>
              <Palette size={18} color="var(--primary-accent)" aria-hidden="true" />
              <h3 style={{ fontSize: '0.95rem', fontWeight: '700', margin: 0 }}>Color & Contrast Theme</h3>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '8px' }}>
              {[
                { id: 'default', label: 'Default', bg: '#f8fafc', border: '#cbd5e1' },
                { id: 'cream', label: 'Cream', bg: '#fdfbf7', border: '#e8ddcb' },
                { id: 'peach', label: 'Peach', bg: '#fff5f0', border: '#fed7aa' },
                { id: 'mint', label: 'Mint', bg: '#f2fbf6', border: '#bbf7d0' },
                { id: 'dark-amber', label: 'Dark Amber', bg: '#1c1917', border: '#f59e0b' },
                { id: 'high-contrast', label: 'High Contrast', bg: '#000000', border: '#facc15' },
              ].map((theme) => (
                <button
                  key={theme.id}
                  type="button"
                  onClick={() => updateSettings({ colorTheme: theme.id as IrlenColorTheme })}
                  style={{
                    padding: '8px',
                    borderRadius: '6px',
                    border: settings.colorTheme === theme.id ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                    backgroundColor: theme.bg,
                    color: theme.id === 'dark-amber' || theme.id === 'high-contrast' ? '#ffffff' : '#0f172a',
                    cursor: 'pointer',
                    fontSize: '0.8rem',
                    fontWeight: '600',
                    textAlign: 'center',
                    minHeight: '44px',
                  }}
                  className="focus-ring"
                >
                  {theme.label}
                </button>
              ))}
            </div>
          </div>

          {/* Section: Dyslexia Accommodations: Students ONLY */}
          {!isEducatorOrPeer && (
            <div>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '12px' }}>
                <Sparkles size={18} color="var(--primary-accent)" aria-hidden="true" />
                <h3 style={{ fontSize: '0.95rem', fontWeight: '700', margin: 0 }}>Dyslexia Reading Guides</h3>
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
                <label
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    padding: '12px',
                    borderRadius: '6px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-canvas)',
                    cursor: 'pointer',
                  }}
                >
                  <div>
                    <div style={{ fontWeight: '600', fontSize: '0.9rem' }}>Bionic Reading</div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                      Bolds first letters of words to guide eye fixations
                    </div>
                  </div>
                  <input
                    type="checkbox"
                    checked={settings.bionicReading}
                    onChange={(e) => updateSettings({ bionicReading: e.target.checked })}
                    style={{ width: '20px', height: '20px', accentColor: 'var(--primary-accent)' }}
                  />
                </label>

                <label
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    padding: '12px',
                    borderRadius: '6px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-canvas)',
                    cursor: 'pointer',
                  }}
                >
                  <div>
                    <div style={{ fontWeight: '600', fontSize: '0.9rem' }}>Reading Ruler</div>
                    <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                      Focus overlay tracking your reading position
                    </div>
                  </div>
                  <input
                    type="checkbox"
                    checked={settings.readingRuler}
                    onChange={(e) => updateSettings({ readingRuler: e.target.checked })}
                    style={{ width: '20px', height: '20px', accentColor: 'var(--primary-accent)' }}
                  />
                </label>
              </div>
            </div>
          )}

          {/* Reset to Defaults */}
          <div style={{ marginTop: 'auto', paddingTop: '16px', borderTop: '1px solid var(--border-color)' }}>
            <Button variant="outline" size="sm" fullWidth onClick={resetSettings}>
              <RotateCcw size={16} aria-hidden="true" />
              <span>Reset to Standard Defaults</span>
            </Button>
          </div>
        </div>
      </div>
    </div>
  );
};
