import React, { useEffect, useRef } from 'react';
import { Button } from './ui/Button';
import { BionicText } from './ui/BionicText';
import { HelpCircle, X, Keyboard, Eye, Volume2, Shield } from 'lucide-react';

interface HelpModalProps {
  isOpen: boolean;
  onClose: () => void;
}

export const HelpModal: React.FC<HelpModalProps> = ({ isOpen, onClose }) => {
  const closeBtnRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    if (isOpen) {
      closeBtnRef.current?.focus();
    }
  }, [isOpen]);

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape' && isOpen) {
        onClose();
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [isOpen, onClose]);

  if (!isOpen) return null;

  return (
    <div
      role="presentation"
      style={{
        position: 'fixed',
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        backgroundColor: 'rgba(0, 0, 0, 0.65)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        zIndex: 9999,
        padding: '16px',
      }}
      onClick={onClose}
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-labelledby="help-dialog-title"
        style={{
          backgroundColor: 'var(--bg-surface)',
          color: 'var(--text-primary)',
          borderRadius: '12px',
          border: '2px solid var(--border-color)',
          maxWidth: '560px',
          width: '100%',
          maxHeight: '90vh',
          overflowY: 'auto',
          padding: '24px',
          boxShadow: '0 20px 25px -5px rgba(0, 0, 0, 0.25)',
        }}
        onClick={(e) => e.stopPropagation()}
      >
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            <HelpCircle size={26} color="var(--primary-accent)" aria-hidden="true" />
            <h2 id="help-dialog-title" style={{ fontSize: '1.35rem', fontWeight: '700', margin: 0 }}>
              <BionicText>EquiLearn Accessibility & Help Guide</BionicText>
            </h2>
          </div>
          <button
            ref={closeBtnRef}
            type="button"
            onClick={onClose}
            aria-label="Close help guide"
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

        <div style={{ display: 'flex', flexDirection: 'column', gap: '20px', fontSize: '0.95rem', lineHeight: '1.6' }}>
          {/* Section 1: Keyboard Shortcuts */}
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
              <Keyboard size={20} color="var(--primary-accent)" aria-hidden="true" />
              <h3 style={{ fontSize: '1.1rem', fontWeight: '700', margin: 0 }}>
                <BionicText>Keyboard Navigation</BionicText>
              </h3>
            </div>
            <ul style={{ margin: 0, paddingLeft: '20px', color: 'var(--text-muted)' }}>
              <li>
                <strong>Tab / Shift+Tab</strong>: Move between interactive fields and buttons.
              </li>
              <li>
                <strong>Enter / Space</strong>: Activate buttons, links, or toggle options.
              </li>
              <li>
                <strong>Alt + R</strong>: Play or stop Audio Read Aloud on active educational views.
              </li>
              <li>
                <strong>Alt + A</strong>: Open or close the Accessibility Preferences Drawer.
              </li>
              <li>
                <strong>Escape</strong>: Close preferences drawer, help dialog, or logout prompt.
              </li>
              <li>
                <strong>Skip to Content</strong>: Press Tab when loading any page to jump straight to the main content.
              </li>
            </ul>
          </div>

          {/* Section 2: Reading Accommodations */}
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
              <Eye size={20} color="var(--primary-accent)" aria-hidden="true" />
              <h3 style={{ fontSize: '1.1rem', fontWeight: '700', margin: 0 }}>
                <BionicText>Visual & Dyslexia Supports</BionicText>
              </h3>
            </div>
            <p style={{ color: 'var(--text-muted)', margin: 0 }}>
              Use the <strong>Reading Tools</strong> button in the top navigation to switch color themes (reducing glare
              with Cream or Peach filters), adjust font family to Lexend or Atkinson, or enable the interactive Reading
              Ruler.
            </p>
          </div>

          {/* Section 3: Audio & Speech */}
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
              <Volume2 size={20} color="var(--primary-accent)" aria-hidden="true" />
              <h3 style={{ fontSize: '1.1rem', fontWeight: '700', margin: 0 }}>
                <BionicText>Speech & Audio Assistance</BionicText>
              </h3>
            </div>
            <p style={{ color: 'var(--text-muted)', margin: 0 }}>
              Click <strong>Read Aloud</strong> in the top header or on any educational module to hear the contents read
              with synchronized rate-controlled speech.
            </p>
          </div>

          {/* Section 4: Security & Privacy */}
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
              <Shield size={20} color="var(--primary-accent)" aria-hidden="true" />
              <h3 style={{ fontSize: '1.1rem', fontWeight: '700', margin: 0 }}>
                <BionicText>Account Security</BionicText>
              </h3>
            </div>
            <p style={{ color: 'var(--text-muted)', margin: 0 }}>
              If typing passwords causes fatigue or stress, register a <strong>Passkey</strong> or use your salted{' '}
              <strong>Security Question</strong> for zero-stress authentication.
            </p>
          </div>
        </div>

        <div style={{ marginTop: '24px', display: 'flex', justifyContent: 'flex-end' }}>
          <Button variant="primary" onClick={onClose} aria-label="Close help guide modal">
            Got It
          </Button>
        </div>
      </div>
    </div>
  );
};
