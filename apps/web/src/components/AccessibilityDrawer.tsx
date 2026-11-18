import React, { useEffect, useRef } from 'react';
import { DyslexiaFontChoice, IrlenColorTheme } from '@equilearn/contracts';
import { useAccessibility } from '../context/AccessibilityContext';
import { Button } from './ui/Button';
import { X, Volume2, Square, Type, Sliders, Palette, Sparkles, RotateCcw } from 'lucide-react';

export const AccessibilityDrawer: React.FC = () => {
  const { settings, updateSettings, resetSettings, isDrawerOpen, setIsDrawerOpen, speak, stopSpeaking, isSpeaking } =
    useAccessibility();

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
          boxShadow: '-4px 0 24px rgba(0, 0, 0, 0.15)',
          overflowY: 'auto',
          padding: '24px',
        }}
      >
        {/* Drawer Header */}
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            <Sliders size={22} color="var(--primary-accent)" aria-hidden="true" />
            <h2 id="accessibility-drawer-title" style={{ fontSize: '1.25rem', fontWeight: '700' }}>
              Reading & Accessibility
            </h2>
          </div>
          <button
            ref={closeButtonRef}
            onClick={() => setIsDrawerOpen(false)}
            aria-label="Close accessibility settings (Esc)"
            style={{
              background: 'none',
              border: 'none',
              cursor: 'pointer',
              padding: '8px',
              borderRadius: '6px',
              display: 'flex',
              alignItems: 'center',
              color: 'var(--text-muted)',
            }}
          >
            <X size={20} aria-hidden="true" />
          </button>
        </div>

        <p style={{ color: 'var(--text-muted)', fontSize: '0.875rem', marginBottom: '20px' }}>
          Personalize typography, Irlen contrast tints, bionic reading anchors, and voice speed. Changes apply immediately and are saved locally.
        </p>

        {/* --- SECTION 1: QUICK PROFILES --- */}
        <section aria-labelledby="preset-heading" style={{ marginBottom: '24px' }}>
          <h3 id="preset-heading" style={{ fontSize: '0.95rem', fontWeight: '700', marginBottom: '10px' }}>
            Quick Accessibility Presets
          </h3>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '8px' }}>
            <Button
              variant="outline"
              size="sm"
              onClick={() => {
                updateSettings({
                  fontFamily: 'lexend',
                  colorTheme: 'cream',
                  fontSizeScale: 1.15,
                  lineHeight: 1.9,
                  bionicReading: true,
                  readingRuler: false,
                });
              }}
            >
              📖 Dyslexia Focus
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={() => {
                updateSettings({
                  fontFamily: 'atkinson',
                  colorTheme: 'high-contrast',
                  fontSizeScale: 1.3,
                  lineHeight: 2.0,
                  screenReaderOptimized: true,
                });
              }}
            >
              👁️ Low Vision Contrast
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={() => {
                updateSettings({
                  colorTheme: 'mint',
                  fontFamily: 'lexend',
                  fontSizeScale: 1.0,
                  readingRuler: true,
                  bionicReading: false,
                });
              }}
            >
              🌿 Calm Mint
            </Button>
            <Button variant="ghost" size="sm" onClick={resetSettings}>
              <RotateCcw size={14} style={{ marginRight: '4px' }} /> Reset Default
            </Button>
          </div>
        </section>

        {/* --- SECTION 2: TYPOGRAPHY --- */}
        <section aria-labelledby="typography-heading" style={{ marginBottom: '24px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '12px' }}>
            <Type size={18} color="var(--primary-accent)" aria-hidden="true" />
            <h3 id="typography-heading" style={{ fontSize: '0.95rem', fontWeight: '700' }}>
              Readable Font Family
            </h3>
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '8px', marginBottom: '16px' }}>
            {[
              { id: 'lexend', label: 'Lexend (Empirical)', desc: 'Reading fluency font' },
              { id: 'atkinson', label: 'Atkinson', desc: 'Braille Institute' },
              { id: 'opendyslexic', label: 'OpenDyslexic', desc: 'Weighted gravity base' },
              { id: 'system', label: 'System Clean', desc: 'Standard UI font' },
            ].map((f) => (
              <button
                key={f.id}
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
              >
                <div style={{ fontWeight: '600', fontSize: '0.9rem' }}>{f.label}</div>
                <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>{f.desc}</div>
              </button>
            ))}
          </div>

          {/* Text Size Scale */}
          <label style={{ display: 'block', fontSize: '0.875rem', fontWeight: '600', marginBottom: '6px' }}>
            Text Size Scale: {Math.round(settings.fontSizeScale * 100)}%
          </label>
          <div style={{ display: 'flex', gap: '8px', marginBottom: '16px' }}>
            {[
              { scale: 0.9, label: '90%' },
              { scale: 1.0, label: '100%' },
              { scale: 1.15, label: '115%' },
              { scale: 1.3, label: '130%' },
              { scale: 1.5, label: '150%' },
            ].map((s) => (
              <button
                key={s.scale}
                onClick={() => updateSettings({ fontSizeScale: s.scale })}
                style={{
                  flex: 1,
                  padding: '8px 0',
                  borderRadius: '6px',
                  border: settings.fontSizeScale === s.scale ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                  backgroundColor: settings.fontSizeScale === s.scale ? 'var(--primary-light)' : 'var(--bg-surface)',
                  fontWeight: '600',
                  cursor: 'pointer',
                }}
              >
                {s.label}
              </button>
            ))}
          </div>

          {/* Line Height & Spacing */}
          <label style={{ display: 'block', fontSize: '0.875rem', fontWeight: '600', marginBottom: '6px' }}>
            Line Spacing (Height)
          </label>
          <div style={{ display: 'flex', gap: '8px' }}>
            {[
              { val: 1.5, label: 'Compact' },
              { val: 1.7, label: 'Standard' },
              { val: 1.9, label: 'Generous' },
              { val: 2.2, label: 'Relaxed' },
            ].map((lh) => (
              <button
                key={lh.val}
                onClick={() => updateSettings({ lineHeight: lh.val })}
                style={{
                  flex: 1,
                  padding: '8px 0',
                  borderRadius: '6px',
                  border: settings.lineHeight === lh.val ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                  backgroundColor: settings.lineHeight === lh.val ? 'var(--primary-light)' : 'var(--bg-surface)',
                  fontWeight: '600',
                  cursor: 'pointer',
                  fontSize: '0.825rem',
                }}
              >
                {lh.label}
              </button>
            ))}
          </div>
        </section>

        {/* --- SECTION 3: IRLEN CONTRAST THEMES --- */}
        <section aria-labelledby="themes-heading" style={{ marginBottom: '24px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '12px' }}>
            <Palette size={18} color="var(--primary-accent)" aria-hidden="true" />
            <h3 id="themes-heading" style={{ fontSize: '0.95rem', fontWeight: '700' }}>
              Contrast & Irlen Color Tints
            </h3>
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '8px' }}>
            {[
              { id: 'default', label: 'Default', bg: '#f8fafc', fg: '#1e293b' },
              { id: 'cream', label: 'Warm Cream', bg: '#fdf6e2', fg: '#2c2518' },
              { id: 'peach', label: 'Soft Peach', bg: '#fff1e6', fg: '#3b2314' },
              { id: 'mint', label: 'Soft Mint', bg: '#edf7ee', fg: '#15321a' },
              { id: 'dark-amber', label: 'Dark Amber', bg: '#161514', fg: '#fed7aa' },
              { id: 'high-contrast', label: 'High Contrast', bg: '#000000', fg: '#fef08a' },
            ].map((t) => (
              <button
                key={t.id}
                onClick={() => updateSettings({ colorTheme: t.id as IrlenColorTheme })}
                style={{
                  padding: '12px 8px',
                  borderRadius: '6px',
                  backgroundColor: t.bg,
                  color: t.fg,
                  border: settings.colorTheme === t.id ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                  cursor: 'pointer',
                  fontWeight: '600',
                  fontSize: '0.8rem',
                  display: 'flex',
                  flexDirection: 'column',
                  alignItems: 'center',
                  gap: '4px',
                }}
              >
                <span>{t.label}</span>
                {settings.colorTheme === t.id && <span style={{ fontSize: '0.7rem' }}>✓ Active</span>}
              </button>
            ))}
          </div>
        </section>

        {/* --- SECTION 4: READING AIDS --- */}
        <section aria-labelledby="reading-aids-heading" style={{ marginBottom: '24px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '12px' }}>
            <Sparkles size={18} color="var(--primary-accent)" aria-hidden="true" />
            <h3 id="reading-aids-heading" style={{ fontSize: '0.95rem', fontWeight: '700' }}>
              Neurodivergent Reading Tools
            </h3>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
            {/* Bionic Reading Toggle */}
            <label
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                padding: '12px',
                borderRadius: '6px',
                border: '1px solid var(--border-color)',
                cursor: 'pointer',
              }}
            >
              <div>
                <span style={{ fontWeight: '600', fontSize: '0.9rem', display: 'block' }}>
                  Bionic Saccade Reading
                </span>
                <span style={{ fontSize: '0.775rem', color: 'var(--text-muted)' }}>
                  Bolds initial word anchors (e.g. <b>Bio</b>nic <b>Rea</b>ding) to guide eye tracking.
                </span>
              </div>
              <input
                type="checkbox"
                checked={settings.bionicReading}
                onChange={(e) => updateSettings({ bionicReading: e.target.checked })}
                style={{ width: '20px', height: '20px', cursor: 'pointer' }}
              />
            </label>

            {/* Reading Ruler Toggle */}
            <label
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                padding: '12px',
                borderRadius: '6px',
                border: '1px solid var(--border-color)',
                cursor: 'pointer',
              }}
            >
              <div>
                <span style={{ fontWeight: '600', fontSize: '0.9rem', display: 'block' }}>
                  Reading Ruler (Line Guide)
                </span>
                <span style={{ fontSize: '0.775rem', color: 'var(--text-muted)' }}>
                  Displays an eye-following focus bar to isolate active text lines.
                </span>
              </div>
              <input
                type="checkbox"
                checked={settings.readingRuler}
                onChange={(e) => updateSettings({ readingRuler: e.target.checked })}
                style={{ width: '20px', height: '20px', cursor: 'pointer' }}
              />
            </label>

            {/* Reduced Motion Toggle */}
            <label
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                padding: '12px',
                borderRadius: '6px',
                border: '1px solid var(--border-color)',
                cursor: 'pointer',
              }}
            >
              <div>
                <span style={{ fontWeight: '600', fontSize: '0.9rem', display: 'block' }}>
                  Reduce Animation & Motion
                </span>
                <span style={{ fontSize: '0.775rem', color: 'var(--text-muted)' }}>
                  Disables page transitions and movements for vestibular sensitivity.
                </span>
              </div>
              <input
                type="checkbox"
                checked={settings.reducedMotion}
                onChange={(e) => updateSettings({ reducedMotion: e.target.checked })}
                style={{ width: '20px', height: '20px', cursor: 'pointer' }}
              />
            </label>
          </div>
        </section>

        {/* --- SECTION 5: SPEECH & VOICE CONTROLS --- */}
        <section aria-labelledby="speech-controls-heading" style={{ marginBottom: '16px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '12px' }}>
            <Volume2 size={18} color="var(--primary-accent)" aria-hidden="true" />
            <h3 id="speech-controls-heading" style={{ fontSize: '0.95rem', fontWeight: '700' }}>
              Text-to-Speech & Voice Settings
            </h3>
          </div>

          <label style={{ display: 'block', fontSize: '0.875rem', fontWeight: '600', marginBottom: '6px' }}>
            Spoken Speed Rate: {settings.speechRate}x
          </label>
          <div style={{ display: 'flex', gap: '8px', marginBottom: '16px' }}>
            {[0.8, 1.0, 1.25, 1.5].map((rate) => (
              <button
                key={rate}
                onClick={() => updateSettings({ speechRate: rate })}
                style={{
                  flex: 1,
                  padding: '8px 0',
                  borderRadius: '6px',
                  border: settings.speechRate === rate ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                  backgroundColor: settings.speechRate === rate ? 'var(--primary-light)' : 'var(--bg-surface)',
                  fontWeight: '600',
                  cursor: 'pointer',
                }}
              >
                {rate}x
              </button>
            ))}
          </div>

          <div style={{ display: 'flex', gap: '8px' }}>
            <Button
              variant="primary"
              size="sm"
              onClick={() => speak('EquiLearn accessibility speech assistant is active. Adjust speech speed or volume anytime.')}
              disabled={isSpeaking}
            >
              <Volume2 size={16} /> Test Audio Voice
            </Button>
            {isSpeaking && (
              <Button variant="secondary" size="sm" onClick={stopSpeaking}>
                <Square size={16} /> Stop
              </Button>
            )}
          </div>
        </section>
      </div>
    </div>
  );
};
