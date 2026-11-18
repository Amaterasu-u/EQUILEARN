import React, { useEffect, useRef } from 'react';
import { useAuth } from '../../context/AuthContext';
import { Button } from '../ui/Button';
import { AlertCircle, LogOut } from 'lucide-react';
import { BionicText } from '../ui/BionicText';

export const LogoutConfirmDialog: React.FC = () => {
  const { isLogoutConfirmOpen, setIsLogoutConfirmOpen, confirmLogout, isLoading } = useAuth();
  const cancelButtonRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    if (isLogoutConfirmOpen) {
      cancelButtonRef.current?.focus();
    }
  }, [isLogoutConfirmOpen]);

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape' && isLogoutConfirmOpen) {
        setIsLogoutConfirmOpen(false);
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [isLogoutConfirmOpen, setIsLogoutConfirmOpen]);

  if (!isLogoutConfirmOpen) return null;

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
      onClick={() => setIsLogoutConfirmOpen(false)}
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-labelledby="logout-title"
        aria-describedby="logout-desc"
        style={{
          backgroundColor: 'var(--bg-surface)',
          color: 'var(--text-primary)',
          borderRadius: '12px',
          border: '2px solid var(--border-color)',
          maxWidth: '460px',
          width: '100%',
          padding: '24px',
          boxShadow: '0 20px 25px -5px rgba(0, 0, 0, 0.25)',
        }}
        onClick={(e) => e.stopPropagation()}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '16px' }}>
          <div
            style={{
              padding: '10px',
              borderRadius: '50%',
              backgroundColor: 'var(--primary-light)',
              color: 'var(--primary-accent)',
              display: 'flex',
            }}
          >
            <AlertCircle size={28} aria-hidden="true" />
          </div>
          <h2 id="logout-title" style={{ fontSize: '1.3rem', fontWeight: '700', margin: 0 }}>
            <BionicText>Confirm Sign Out</BionicText>
          </h2>
        </div>

        <p id="logout-desc" style={{ color: 'var(--text-muted)', lineHeight: '1.6', marginBottom: '24px' }}>
          <BionicText>
            Are you sure you want to end your current session? Any unsaved responses or reading markers will be safely
            saved to your profile.
          </BionicText>
        </p>

        <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '12px', flexWrap: 'wrap' }}>
          <Button
            ref={cancelButtonRef}
            variant="outline"
            onClick={() => setIsLogoutConfirmOpen(false)}
            aria-label="Cancel and stay signed in"
          >
            Stay Signed In
          </Button>
          <Button
            variant="danger"
            onClick={confirmLogout}
            disabled={isLoading}
            aria-label="Confirm sign out of EquiLearn"
          >
            <LogOut size={18} aria-hidden="true" />
            <span>{isLoading ? 'Signing out...' : 'Sign Out'}</span>
          </Button>
        </div>
      </div>
    </div>
  );
};
