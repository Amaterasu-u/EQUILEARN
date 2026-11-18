import React, { useState } from 'react';
import { useAccessibility } from '../../context/AccessibilityContext';
import { UserRole } from '@equilearn/contracts';
import { AccessibilityDrawer } from '../AccessibilityDrawer';
import { StudentPlaceholder } from '../../pages/StudentPlaceholder';
import { TeacherPlaceholder } from '../../pages/TeacherPlaceholder';
import { PeerPlaceholder } from '../../pages/PeerPlaceholder';
import { Sliders, Volume2, Square, GraduationCap, Briefcase, Users, HelpCircle, Keyboard } from 'lucide-react';

export const AppShell: React.FC = () => {
  const { setIsDrawerOpen, speak, stopSpeaking, isSpeaking, announceToScreenReader } = useAccessibility();
  const [activeRole, setActiveRole] = useState<UserRole>('student');

  const handleRoleChange = (role: UserRole) => {
    setActiveRole(role);
    const roleNames: Record<UserRole, string> = {
      student: 'Student Learning Dashboard',
      teacher: 'Teacher and Educator Command Center',
      peer: 'Peer Collaborative Hub',
      admin: 'Administrator Portal',
    };
    announceToScreenReader(`Switched to ${roleNames[role]}`);
    speak(`Navigating to ${roleNames[role]}`);
  };

  return (
    <div style={{ minHeight: '100vh', display: 'flex', flexDirection: 'column' }}>
      {/* Skip Link for Keyboard / Screen Reader Navigation */}
      <a href="#main-content" className="skip-link">
        Skip to main content
      </a>

      {/* Top Application Header */}
      <header
        role="banner"
        style={{
          backgroundColor: 'var(--bg-surface)',
          borderBottom: '1px solid var(--border-color)',
          padding: '12px 24px',
          position: 'sticky',
          top: 0,
          zIndex: 100,
        }}
      >
        <div
          style={{
            maxWidth: '1200px',
            margin: '0 auto',
            display: 'flex',
            flexWrap: 'wrap',
            justifyContent: 'space-between',
            alignItems: 'center',
            gap: '16px',
          }}
        >
          {/* Logo & Platform Title */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
            <div
              style={{
                width: '40px',
                height: '40px',
                borderRadius: '10px',
                background: 'linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                color: '#ffffff',
                fontWeight: '800',
                fontSize: '1.25rem',
              }}
              aria-hidden="true"
            >
              E
            </div>
            <div>
              <h1 style={{ fontSize: '1.35rem', fontWeight: '700', lineHeight: 1.2 }}>
                EquiLearn
              </h1>
              <p style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                Universal Inclusive Learning Platform
              </p>
            </div>
          </div>

          {/* Role Navigation Switcher */}
          <nav aria-label="Portal Role Switcher">
            <div
              role="tablist"
              aria-label="Select portal view"
              style={{
                display: 'flex',
                gap: '4px',
                backgroundColor: 'var(--bg-primary)',
                padding: '4px',
                borderRadius: '8px',
                border: '1px solid var(--border-color)',
              }}
            >
              {[
                { id: 'student', label: 'Student', icon: GraduationCap },
                { id: 'teacher', label: 'Teacher', icon: Briefcase },
                { id: 'peer', label: 'Peer', icon: Users },
              ].map((tab) => {
                const Icon = tab.icon;
                const isActive = activeRole === tab.id;
                return (
                  <button
                    key={tab.id}
                    role="tab"
                    aria-selected={isActive}
                    onClick={() => handleRoleChange(tab.id as UserRole)}
                    style={{
                      display: 'inline-flex',
                      alignItems: 'center',
                      gap: '6px',
                      padding: '8px 16px',
                      borderRadius: '6px',
                      border: 'none',
                      backgroundColor: isActive ? 'var(--bg-surface)' : 'transparent',
                      color: isActive ? 'var(--primary-accent)' : 'var(--text-muted)',
                      fontWeight: isActive ? '700' : '500',
                      boxShadow: isActive ? '0 1px 3px rgba(0,0,0,0.08)' : 'none',
                      cursor: 'pointer',
                      fontSize: '0.9rem',
                    }}
                  >
                    <Icon size={16} aria-hidden="true" />
                    <span>{tab.label}</span>
                  </button>
                );
              })}
            </div>
          </nav>

          {/* Accessibility & Read-Aloud Toolbar Controls */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            {/* Quick Audio Toggle */}
            {!isSpeaking ? (
              <button
                onClick={() => speak('EquiLearn accessibility voice active. Press Alt plus A for reading options.')}
                title="Read instructions aloud"
                aria-label="Read instructions aloud"
                style={{
                  display: 'inline-flex',
                  alignItems: 'center',
                  gap: '6px',
                  padding: '8px 12px',
                  borderRadius: '6px',
                  border: '1px solid var(--border-color)',
                  backgroundColor: 'var(--bg-surface)',
                  color: 'var(--text-primary)',
                  cursor: 'pointer',
                  fontWeight: '600',
                  fontSize: '0.85rem',
                  minHeight: '44px',
                }}
              >
                <Volume2 size={16} color="var(--primary-accent)" aria-hidden="true" />
                <span>Audio</span>
              </button>
            ) : (
              <button
                onClick={stopSpeaking}
                title="Stop reading aloud"
                aria-label="Stop reading aloud"
                style={{
                  display: 'inline-flex',
                  alignItems: 'center',
                  gap: '6px',
                  padding: '8px 12px',
                  borderRadius: '6px',
                  border: '1px solid #ef4444',
                  backgroundColor: '#fee2e2',
                  color: '#b91c1c',
                  cursor: 'pointer',
                  fontWeight: '600',
                  fontSize: '0.85rem',
                  minHeight: '44px',
                }}
              >
                <Square size={16} aria-hidden="true" />
                <span>Stop</span>
              </button>
            )}

            {/* Accessibility Drawer Toggle */}
            <button
              onClick={() => setIsDrawerOpen(true)}
              aria-label="Open reading and accessibility preferences panel (Press Alt+A)"
              title="Reading & Accessibility Preferences (Alt + A)"
              style={{
                display: 'inline-flex',
                alignItems: 'center',
                gap: '8px',
                padding: '8px 16px',
                borderRadius: '6px',
                border: '2px solid var(--primary-accent)',
                backgroundColor: 'var(--primary-light)',
                color: 'var(--primary-accent)',
                cursor: 'pointer',
                fontWeight: '700',
                fontSize: '0.9rem',
                minHeight: '44px',
              }}
            >
              <Sliders size={18} aria-hidden="true" />
              <span>Accessibility</span>
            </button>
          </div>
        </div>
      </header>

      {/* Main Content Area */}
      <main
        id="main-content"
        tabIndex={-1}
        role="main"
        style={{
          maxWidth: '1200px',
          width: '100%',
          margin: '28px auto',
          padding: '0 24px',
          flex: 1,
        }}
      >
        {activeRole === 'student' && <StudentPlaceholder />}
        {activeRole === 'teacher' && <TeacherPlaceholder />}
        {activeRole === 'peer' && <PeerPlaceholder />}
      </main>

      {/* Accessible Footer */}
      <footer
        role="contentinfo"
        style={{
          backgroundColor: 'var(--bg-surface)',
          borderTop: '1px solid var(--border-color)',
          padding: '20px 24px',
          marginTop: '40px',
        }}
      >
        <div
          style={{
            maxWidth: '1200px',
            margin: '0 auto',
            display: 'flex',
            flexWrap: 'wrap',
            justifyContent: 'space-between',
            alignItems: 'center',
            gap: '16px',
            fontSize: '0.85rem',
            color: 'var(--text-muted)',
          }}
        >
          <div>
            EquiLearn 2.0 • Designed for W3C WCAG 2.2 AAA accessibility compliance.
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
            <span style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
              <Keyboard size={14} aria-hidden="true" />
              <span>Shortcut: <b>Alt + A</b> for Accessibility</span>
            </span>
            <span style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
              <HelpCircle size={14} aria-hidden="true" />
              <span>Full Keyboard & Screen-Reader Ready</span>
            </span>
          </div>
        </div>
      </footer>

      {/* Floating Quick Accessibility Button (Always accessible) */}
      <button
        onClick={() => setIsDrawerOpen(true)}
        aria-label="Open Accessibility Preferences (Alt + A)"
        style={{
          position: 'fixed',
          bottom: '24px',
          right: '24px',
          width: '54px',
          height: '54px',
          borderRadius: '50%',
          backgroundColor: 'var(--primary-accent)',
          color: '#ffffff',
          border: 'none',
          boxShadow: '0 4px 12px rgba(0, 0, 0, 0.2)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          cursor: 'pointer',
          zIndex: 999,
        }}
      >
        <Sliders size={24} aria-hidden="true" />
      </button>

      {/* Central Accessibility Drawer */}
      <AccessibilityDrawer />
    </div>
  );
};
