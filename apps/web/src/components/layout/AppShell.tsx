import React, { useState, useEffect } from 'react';
import { useAccessibility } from '../../context/AccessibilityContext';
import { useAuth } from '../../context/AuthContext';
import { UserRole } from '@equilearn/contracts';
import { AccessibilityDrawer } from '../AccessibilityDrawer';
import { LogoutConfirmDialog } from '../auth/LogoutConfirmDialog';
import { HelpModal } from '../HelpModal';
import { AuthPage } from '../../pages/AuthPage';
import { ProtectedRoute } from '../auth/ProtectedRoute';
import { StudentDashboard } from '../../pages/StudentDashboard';
import { TeacherDashboard } from '../../pages/TeacherDashboard';
import { PeerDashboard } from '../../pages/PeerDashboard';
import {
  Sliders,
  Volume2,
  Square,
  HelpCircle,
  Keyboard,
  LogOut,
  UserCheck,
  ChevronRight,
  Palette,
} from 'lucide-react';
import { BionicText } from '../ui/BionicText';
import { useRealtimePresence } from '../../hooks/useRealtimePresence';

export const AppShell: React.FC = () => {
  const {
    setIsDrawerOpen,
    speak,
    stopSpeaking,
    isSpeaking,
    setPageSpeechContent,
  } = useAccessibility();
  const { currentUser, role, isAuthenticated, setIsLogoutConfirmOpen } = useAuth();
  const { onlineCount } = useRealtimePresence();
  const [isHelpOpen, setIsHelpOpen] = useState(false);

  const activeRole: UserRole = role || 'student';

  const roleLabels: Record<UserRole, { label: string; title: string; color: string; bg: string }> = {
    student: {
      label: 'Student',
      title: 'Student Learning Workspace',
      color: '#1d4ed8',
      bg: '#dbeafe',
    },
    teacher: {
      label: 'Educator',
      title: 'Educator Command Center',
      color: '#7c3aed',
      bg: '#ede9fe',
    },
    peer: {
      label: 'Peer Partner',
      title: 'Peer Collaborative Learning Hub',
      color: '#047857',
      bg: '#d1fae5',
    },
    admin: {
      label: 'Administrator',
      title: 'System Administration',
      color: '#b91c1c',
      bg: '#fee2e2',
    },
  };

  // Register audio read-aloud summary for student workspace
  useEffect(() => {
    if (isAuthenticated && activeRole === 'student') {
      setPageSpeechContent(
        'Student Learning Workspace. You have two active assignments: History Chapter 4 due tomorrow, and Biology Cell Structure due Friday. Reading Accommodations and Bionic reading are active. Press Alt plus Windows to listen again, or press Alt plus A for reading options.'
      );
    }
  }, [isAuthenticated, activeRole, setPageSpeechContent]);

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
          minHeight: '68px',
          boxSizing: 'border-box',
        }}
      >
        <div
          style={{
            maxWidth: '1200px',
            margin: '0 auto',
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            gap: '16px',
            minHeight: '44px',
          }}
        >
          {/* Logo & Platform Title */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '14px', flexShrink: 0 }}>
            <div
              style={{
                width: '42px',
                height: '42px',
                borderRadius: '10px',
                background: 'linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                color: '#ffffff',
                fontWeight: '800',
                fontSize: '1.3rem',
                boxShadow: '0 2px 6px rgba(59, 130, 246, 0.35)',
              }}
              aria-hidden="true"
            >
              E
            </div>
            <div>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                <h1 style={{ fontSize: '1.35rem', fontWeight: '800', lineHeight: 1.2, margin: 0 }}>
                  {activeRole === 'student' ? <BionicText>EquiLearn</BionicText> : 'EquiLearn'}
                </h1>
                {/* Active Role Badge */}
                {isAuthenticated && (
                  <span
                    role="status"
                    aria-label={`Current active role: ${roleLabels[activeRole].label}`}
                    style={{
                      padding: '3px 8px',
                      borderRadius: '12px',
                      fontSize: '0.75rem',
                      fontWeight: '700',
                      textTransform: 'uppercase',
                      letterSpacing: '0.04em',
                      backgroundColor: roleLabels[activeRole].bg,
                      color: roleLabels[activeRole].color,
                    }}
                  >
                    {roleLabels[activeRole].label}
                  </span>
                )}
              </div>
              <p style={{ fontSize: '0.78rem', color: 'var(--text-muted)', margin: 0 }}>
                Inclusive Multimodal Educational Platform
              </p>
            </div>
          </div>

          {/* Toolbar Controls & User Session */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', flexShrink: 0 }}>
            {/* Display Preferences for Teacher & Peer (Limited strictly to Font & Color) */}
            {(activeRole === 'teacher' || activeRole === 'peer') && (
              <button
                onClick={() => setIsDrawerOpen(true)}
                aria-label="Display font and color theme preferences"
                title="Display Preferences (Font & Color)"
                style={{
                  display: 'inline-flex',
                  alignItems: 'center',
                  gap: '6px',
                  padding: '8px 14px',
                  borderRadius: '6px',
                  border: '1px solid var(--border-color)',
                  backgroundColor: 'var(--bg-surface)',
                  color: 'var(--text-primary)',
                  cursor: 'pointer',
                  fontWeight: '600',
                  fontSize: '0.88rem',
                  minHeight: '44px',
                }}
                className="focus-ring"
              >
                <Palette size={17} color="var(--primary-accent)" aria-hidden="true" />
                <span>Display</span>
              </button>
            )}

            {/* Screen Reader & Audio Controls: SPECIFIC TO STUDENTS ONLY */}
            {activeRole === 'student' && (
              <>
                {/* Quick Audio Read-Aloud Toggle (Alt + Windows) */}
                {!isSpeaking ? (
                  <button
                    onClick={() =>
                      speak(
                        'Student Learning Workspace. Two assignments active. Press Alt plus Windows to listen again, or press Alt plus A for accessibility options.'
                      )
                    }
                    title="Read workspace summary aloud (Keyboard shortcut: Alt + Windows)"
                    aria-label="Read workspace summary aloud (Keyboard shortcut: Alt + Windows)"
                    style={{
                      display: 'inline-flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      gap: '6px',
                      padding: '8px 14px',
                      borderRadius: '6px',
                      border: '1px solid var(--border-color)',
                      backgroundColor: 'var(--bg-surface)',
                      color: 'var(--text-primary)',
                      cursor: 'pointer',
                      fontWeight: '600',
                      fontSize: '0.85rem',
                      minHeight: '44px',
                      minWidth: '185px',
                      boxSizing: 'border-box',
                    }}
                    className="focus-ring"
                  >
                    <Volume2 size={16} color="var(--primary-accent)" aria-hidden="true" />
                    <span>Audio (Alt + Windows)</span>
                  </button>
                ) : (
                  <button
                    onClick={stopSpeaking}
                    title="Stop reading aloud (Keyboard shortcut: Alt + Windows)"
                    aria-label="Stop reading aloud (Keyboard shortcut: Alt + Windows)"
                    style={{
                      display: 'inline-flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      gap: '6px',
                      padding: '8px 14px',
                      borderRadius: '6px',
                      border: '1px solid #ef4444',
                      backgroundColor: '#fee2e2',
                      color: '#b91c1c',
                      cursor: 'pointer',
                      fontWeight: '600',
                      fontSize: '0.85rem',
                      minHeight: '44px',
                      minWidth: '185px',
                      boxSizing: 'border-box',
                    }}
                    className="focus-ring"
                  >
                    <Square size={16} aria-hidden="true" />
                    <span>Stop (Alt + Windows)</span>
                  </button>
                )}

                {/* Accessibility Drawer Toggle (Alt + A) */}
                <button
                  onClick={() => setIsDrawerOpen(true)}
                  aria-label="Open reading and accessibility preferences panel (Press Alt+A)"
                  title="Reading & Accessibility Preferences (Alt + A)"
                  style={{
                    display: 'inline-flex',
                    alignItems: 'center',
                    gap: '6px',
                    padding: '8px 14px',
                    borderRadius: '6px',
                    border: '2px solid var(--primary-accent)',
                    backgroundColor: 'var(--primary-light)',
                    color: 'var(--primary-accent)',
                    cursor: 'pointer',
                    fontWeight: '700',
                    fontSize: '0.88rem',
                    minHeight: '44px',
                  }}
                  className="focus-ring"
                >
                  <Sliders size={17} aria-hidden="true" />
                  <span>Accessibility (Alt + A)</span>
                </button>
              </>
            )}

            {/* Help & Guide Dialog Trigger (Students only) */}
            {activeRole === 'student' && (
              <button
                onClick={() => setIsHelpOpen(true)}
                aria-label="Open keyboard shortcuts and accessibility help"
                title="Help & Shortcuts"
                style={{
                  display: 'inline-flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  width: '44px',
                  height: '44px',
                  minWidth: '44px',
                  minHeight: '44px',
                  borderRadius: '6px',
                  border: '1px solid var(--border-color)',
                  backgroundColor: 'var(--bg-surface)',
                  color: 'var(--text-muted)',
                  cursor: 'pointer',
                }}
                className="focus-ring"
              >
                <HelpCircle size={20} aria-hidden="true" />
              </button>
            )}

            {/* User Session Pill & Sign Out Button */}
            {isAuthenticated && currentUser && (
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginLeft: '4px' }}>
                {/* Real-time active status across devices */}
                <div
                  title={
                    onlineCount <= 1
                      ? `You are connected and online`
                      : `${onlineCount} users active across devices (${onlineCount - 1} peer/student)`
                  }
                  style={{
                    display: 'inline-flex',
                    alignItems: 'center',
                    gap: '6px',
                    padding: '6px 12px',
                    borderRadius: '999px',
                    backgroundColor: '#ecfdf5',
                    color: '#065f46',
                    border: '1px solid #a7f3d0',
                    fontSize: '0.82rem',
                    fontWeight: '700',
                    minHeight: '38px',
                    whiteSpace: 'nowrap',
                  }}
                >
                  <span
                    style={{
                      width: '8px',
                      height: '8px',
                      borderRadius: '50%',
                      backgroundColor: '#10b981',
                      boxShadow: '0 0 0 2px rgba(16, 185, 129, 0.3)',
                    }}
                  />
                  <span>
                    {onlineCount > 1
                      ? `${onlineCount} Online (${onlineCount - 1} other)`
                      : onlineCount === 1
                      ? '1 Online (You)'
                      : 'Connected'}
                  </span>
                </div>

                <div
                  title={`Signed in as ${currentUser.fullName} (${currentUser.email})`}
                  style={{
                    display: 'inline-flex',
                    alignItems: 'center',
                    gap: '8px',
                    padding: '8px 14px',
                    borderRadius: '6px',
                    backgroundColor: 'var(--bg-canvas)',
                    border: '1px solid var(--border-color)',
                    fontSize: '0.88rem',
                    fontWeight: '600',
                    color: 'var(--text-primary)',
                    minHeight: '44px',
                    whiteSpace: 'nowrap',
                  }}
                >
                  <UserCheck size={18} color="var(--primary-accent)" aria-hidden="true" />
                  <span>{currentUser.fullName}</span>
                </div>

                <button
                  onClick={() => setIsLogoutConfirmOpen(true)}
                  aria-label="Sign out of EquiLearn session"
                  title="Sign out of account"
                  style={{
                    display: 'inline-flex',
                    alignItems: 'center',
                    gap: '6px',
                    padding: '8px 12px',
                    borderRadius: '6px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-surface)',
                    color: 'var(--danger-color, #dc2626)',
                    cursor: 'pointer',
                    fontWeight: '600',
                    fontSize: '0.85rem',
                    minHeight: '44px',
                  }}
                  className="focus-ring"
                >
                  <LogOut size={16} aria-hidden="true" />
                  <span>Sign Out</span>
                </button>
              </div>
            )}
          </div>
        </div>
      </header>

      {/* Screen-Reader Friendly Breadcrumb Navigation (Shown when authenticated) */}
      {isAuthenticated && (
        <div
          style={{
            backgroundColor: 'var(--bg-surface)',
            borderBottom: '1px solid var(--border-color)',
            padding: '8px 24px',
          }}
        >
          <div style={{ maxWidth: '1200px', margin: '0 auto' }}>
            <nav aria-label="Breadcrumbs">
              <ol
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: '8px',
                  listStyle: 'none',
                  margin: 0,
                  padding: 0,
                  fontSize: '0.85rem',
                  color: 'var(--text-muted)',
                }}
              >
                <li>
                  <a
                    href="#main-content"
                    style={{ color: 'var(--primary-accent)', textDecoration: 'none', fontWeight: '500' }}
                  >
                    EquiLearn
                  </a>
                </li>
                <li aria-hidden="true">
                  <ChevronRight size={14} />
                </li>
                <li>
                  <span>{roleLabels[activeRole].label} Portal</span>
                </li>
                <li aria-hidden="true">
                  <ChevronRight size={14} />
                </li>
                <li aria-current="page" style={{ fontWeight: '700', color: 'var(--text-primary)' }}>
                  {roleLabels[activeRole].title}
                </li>
              </ol>
            </nav>
          </div>
        </div>
      )}

      {/* Main Content Area */}
      <main
        id="main-content"
        tabIndex={-1}
        role="main"
        style={{
          maxWidth: '1200px',
          width: '100%',
          margin: '24px auto',
          padding: '0 24px',
          flex: 1,
        }}
      >
        {!isAuthenticated ? (
          <AuthPage />
        ) : (
          <ProtectedRoute allowedRoles={[activeRole]}>
            {activeRole === 'student' && <StudentDashboard />}
            {activeRole === 'teacher' && <TeacherDashboard />}
            {activeRole === 'peer' && <PeerDashboard />}
          </ProtectedRoute>
        )}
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
            EquiLearn 2.0 • Universal Inclusive Learning Platform
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
            {activeRole === 'student' && (
              <>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
                  <Keyboard size={14} aria-hidden="true" />
                  <span>Shortcuts: <b>Alt + A</b> (Tools) • <b>Alt + Windows</b> (Audio)</span>
                </span>
                <button
                  onClick={() => setIsHelpOpen(true)}
                  style={{
                    display: 'inline-flex',
                    alignItems: 'center',
                    gap: '6px',
                    background: 'none',
                    border: 'none',
                    color: 'var(--text-muted)',
                    cursor: 'pointer',
                    fontSize: '0.85rem',
                  }}
                  className="focus-ring"
                >
                  <HelpCircle size={14} aria-hidden="true" />
                  <span>Help & Shortcuts</span>
                </button>
              </>
            )}
          </div>
        </div>
      </footer>

      {/* Floating Quick Accessibility Button: SPECIFIC TO STUDENTS ONLY */}
      {activeRole === 'student' && (
        <button
          onClick={() => setIsDrawerOpen(true)}
          aria-label="Open Accessibility Preferences (Alt + A)"
          title="Open Accessibility Preferences (Alt + A)"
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
          className="focus-ring"
        >
          <Sliders size={24} aria-hidden="true" />
        </button>
      )}

      {/* Central Accessibility Drawer (Students) */}
      <AccessibilityDrawer />

      {/* Accessible Logout Confirmation Dialog */}
      <LogoutConfirmDialog />

      {/* Accessible Help & Shortcuts Modal */}
      <HelpModal isOpen={isHelpOpen} onClose={() => setIsHelpOpen(false)} />
    </div>
  );
};
