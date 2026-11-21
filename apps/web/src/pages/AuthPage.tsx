import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { useAccessibility } from '../context/AccessibilityContext';
import { UserRole, LEGACY_SECURITY_QUESTIONS } from '@equilearn/contracts';
import { Button } from '../components/ui/Button';
import { Input } from '../components/ui/Input';
import { PasswordInput } from '../components/ui/PasswordInput';
import { Card } from '../components/ui/Card';
import { BionicText } from '../components/ui/BionicText';
import { useVoiceCommands } from '../hooks/useVoiceCommands';
import { StudentVoiceControlBar } from '../components/StudentVoiceControlBar';
import {
  KeyRound,
  ShieldCheck,
  UserPlus,
  Volume2,
  Square,
  AlertCircle,
  GraduationCap,
  Briefcase,
  Users,
  Sparkles,
} from 'lucide-react';

type AuthRoleTab = 'student' | 'educator' | 'signup';
type StudentAuthMode = 'security_question' | 'password';

export const AuthPage: React.FC = () => {
  const {
    loginWithPassword,
    signupWithPassword,
    loginWithSecurityQuestion,
    getSecurityQuestionForEmail,
    quickDemoLogin,
    error: authError,
    clearError,
    isLoading,
  } = useAuth();

  const { speak, stopSpeaking, isSpeaking, setPageSpeechContent } = useAccessibility();

  const [activeTab, setActiveTab] = useState<AuthRoleTab>('student');
  const [studentMode, setStudentMode] = useState<StudentAuthMode>('security_question');

  // Form states
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [fullName, setFullName] = useState('');
  const [signupRole, setSignupRole] = useState<UserRole>('student');
  const [securityQuestionId, setSecurityQuestionId] = useState('pet');
  const [securityAnswer, setSecurityAnswer] = useState('');

  // Field validation error states
  const [emailError, setEmailError] = useState('');
  const [passwordError, setPasswordError] = useState('');
  const [answerError, setAnswerError] = useState('');

  // Update speech text dynamically based on active tab
  useEffect(() => {
    let text = '';
    if (activeTab === 'student') {
      text =
        studentMode === 'security_question'
          ? 'Student sign in with security question. Enter your registered email and answer your security question. You do not need to worry about capital letters. Double-tap Alt within 2 seconds to listen again.'
          : 'Student sign in with password. Enter your student email and password. Double-tap Alt within 2 seconds to listen again.';
    } else if (activeTab === 'educator') {
      text = 'Teacher and peer portal sign in. Enter your email and password. Double-tap Alt within 2 seconds to listen again.';
    } else {
      text = 'Create a new EquiLearn account. Enter your full name, email, select your role, and choose your password. Double-tap Alt within 2 seconds to listen again.';
    }
    setPageSpeechContent(text);
  }, [activeTab, studentMode, setPageSpeechContent]);

  const readInstructionsAloud = () => {
    let msg = '';
    if (activeTab === 'student') {
      msg =
        studentMode === 'security_question'
          ? 'Student sign in using your secret security question. Enter your registered email and type your secret answer. Capitalization does not matter.'
          : 'Student sign in with password. Enter your registered student email and password.';
    } else if (activeTab === 'educator') {
      msg = 'Educator and Peer sign in. Enter your email address and password to open your dashboard.';
    } else {
      msg = 'Create an EquiLearn account. Enter your full name, email, choose your role, and set your password.';
    }
    speak(msg);
  };

  const validateFields = (): boolean => {
    let valid = true;
    setEmailError('');
    setPasswordError('');
    setAnswerError('');
    clearError();

    const cleanEmail = email.trim();
    if (!cleanEmail) {
      setEmailError('Please enter your email address.');
      valid = false;
    } else if (!cleanEmail.includes('@') || !cleanEmail.includes('.')) {
      setEmailError('Please enter a valid email format (e.g., user@school.edu).');
      valid = false;
    }

    if (activeTab === 'educator' || (activeTab === 'student' && studentMode === 'password') || activeTab === 'signup') {
      if (!password) {
        setPasswordError('Please enter your password.');
        valid = false;
      } else if (password.length < 6) {
        setPasswordError('Password must be at least 6 characters long.');
        valid = false;
      }
    }

    if (activeTab === 'student' && studentMode === 'security_question' && !securityAnswer.trim()) {
      setAnswerError('Please type your answer to the security question.');
      valid = false;
    }

    return valid;
  };

  const handleStudentSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateFields()) return;

    if (studentMode === 'security_question') {
      await loginWithSecurityQuestion(email, securityAnswer);
    } else {
      await loginWithPassword(email, password);
    }
  };

  const handleEducatorSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateFields()) return;
    await loginWithPassword(email, password);
  };

  const handleSignupSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateFields()) return;
    await signupWithPassword(email, password, fullName, signupRole, securityQuestionId, securityAnswer);
  };

  // Assistive Speech Services: STRICTLY ACTIVE FOR STUDENTS ONLY
  const isStudentVoiceActive = activeTab === 'student' || (activeTab === 'signup' && signupRole === 'student');

  const voice = useVoiceCommands({
    enabled: isStudentVoiceActive,
    context: 'auth_page',
    onCommand: (cmd) => {
      if (cmd.action === 'select_role') {
        if (cmd.target === 'student') {
          setActiveTab('student');
        }
      } else if (cmd.action === 'select_tab') {
        if (cmd.target === 'login') {
          setActiveTab('student');
        } else if (cmd.target === 'signup') {
          setActiveTab('signup');
          setSignupRole('student');
        }
      } else if (cmd.action === 'select_student_mode') {
        if (cmd.target === 'question') {
          setStudentMode('security_question');
        } else if (cmd.target === 'password') {
          setStudentMode('password');
        }
      } else if (cmd.action === 'set_field') {
        if (cmd.target === 'fullName' && cmd.parameters?.value) {
          setFullName(cmd.parameters.value);
        } else if (cmd.target === 'email' && cmd.parameters?.value) {
          setEmail(cmd.parameters.value);
        } else if (cmd.target === 'securityAnswer' && cmd.parameters?.value) {
          setSecurityAnswer(cmd.parameters.value);
        }
      } else if (cmd.action === 'submit_form') {
        if (activeTab === 'student') {
          if (studentMode === 'security_question') {
            loginWithSecurityQuestion(email, securityAnswer);
          } else {
            loginWithPassword(email, password);
          }
        } else if (activeTab === 'signup') {
          signupWithPassword(email, password, fullName, signupRole, securityQuestionId, securityAnswer);
        }
      }
    },
    onDictate: (text) => {
      if (activeTab === 'student' && studentMode === 'security_question') {
        setSecurityAnswer(text);
      }
    },
  });

  const currentSecurityQuestionText = email
    ? getSecurityQuestionForEmail(email) || 'What is the name of your first pet?'
    : 'What is the name of your first pet?';

  return (
    <div
      style={{
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'flex-start',
        minHeight: '80vh',
        padding: '24px 16px 48px 16px',
        boxSizing: 'border-box',
      }}
    >
      <div style={{ maxWidth: '580px', width: '100%' }}>
        {/* Top Header Card */}
        <div
          style={{
            textAlign: 'center',
            marginBottom: '20px',
            padding: '20px',
            backgroundColor: 'var(--bg-surface)',
            border: '1px solid var(--border-color)',
            borderRadius: '12px',
          }}
        >
          <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
            <Sparkles size={26} color="var(--primary-accent)" aria-hidden="true" />
            <h1 style={{ fontSize: '1.7rem', fontWeight: '800', margin: 0 }}>
              <BionicText>EquiLearn Portal Sign In</BionicText>
            </h1>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.92rem', margin: '0 0 16px 0', lineHeight: '1.5' }}>
            <BionicText>
              Please sign in to access your designated student, educator, or peer learning workspace.
            </BionicText>
          </p>

          {/* Audio Instructions Button with Alt + Windows shortcut */}
          <div style={{ display: 'flex', justifyContent: 'center', gap: '8px' }}>
            {!isSpeaking ? (
              <Button
                variant="outline"
                size="sm"
                onClick={readInstructionsAloud}
                aria-label="Read sign in instructions aloud (Keyboard shortcut: Alt + Windows)"
                title="Keyboard shortcut: Alt + Windows"
                style={{ minWidth: '260px', justifyContent: 'center' }}
              >
                <Volume2 size={18} aria-hidden="true" />
                <span>Hear Instructions (Alt + Windows)</span>
              </Button>
            ) : (
              <Button
                variant="secondary"
                size="sm"
                onClick={stopSpeaking}
                aria-label="Stop reading aloud (Keyboard shortcut: Alt + Windows)"
                style={{ minWidth: '260px', justifyContent: 'center' }}
              >
                <Square size={16} aria-hidden="true" />
                <span>Stop Audio (Alt + Windows)</span>
              </Button>
            )}
          </div>
        </div>

        {/* Quick Demo Access Bar */}
        <div
          style={{
            marginBottom: '20px',
            padding: '14px 18px',
            backgroundColor: 'var(--primary-light)',
            border: '1px solid var(--primary-accent)',
            borderRadius: '10px',
          }}
        >
          <span
            style={{
              display: 'block',
              fontSize: '0.82rem',
              fontWeight: '700',
              color: 'var(--text-primary)',
              marginBottom: '8px',
              textTransform: 'uppercase',
              letterSpacing: '0.05em',
            }}
          >
            Quick 1-Click Evaluation Logins:
          </span>
          <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
            <Button
              variant="primary"
              size="sm"
              onClick={() => quickDemoLogin('student')}
              aria-label="Instant login as Student Alex Rivera"
            >
              <GraduationCap size={16} aria-hidden="true" />
              <span>Student (Alex)</span>
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={() => quickDemoLogin('teacher')}
              aria-label="Instant login as Teacher Dr. Sarah Johnson"
            >
              <Briefcase size={16} aria-hidden="true" />
              <span>Teacher (Dr. Sarah)</span>
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={() => quickDemoLogin('peer')}
              aria-label="Instant login as Peer Sam Taylor"
            >
              <Users size={16} aria-hidden="true" />
              <span>Peer (Sam)</span>
            </Button>
          </div>
        </div>

        {/* Stable Auth Role Tabs */}
        <nav
          aria-label="Portal sign-in categories"
          style={{
            display: 'flex',
            gap: '6px',
            marginBottom: '16px',
          }}
        >
          {[
            { id: 'student', label: 'Student Sign In', icon: GraduationCap },
            { id: 'educator', label: 'Teacher / Peer Sign In', icon: Briefcase },
            { id: 'signup', label: 'Register', icon: UserPlus },
          ].map((tab) => {
            const Icon = tab.icon;
            const isCurrent = activeTab === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => {
                  setActiveTab(tab.id as AuthRoleTab);
                  clearError();
                }}
                aria-pressed={isCurrent}
                style={{
                  flex: 1,
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  gap: '6px',
                  padding: '10px 8px',
                  minHeight: '44px',
                  borderRadius: '8px',
                  border: isCurrent ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                  backgroundColor: isCurrent ? 'var(--primary-light)' : 'var(--bg-surface)',
                  color: isCurrent ? 'var(--text-primary)' : 'var(--text-muted)',
                  fontWeight: isCurrent ? '700' : '500',
                  fontSize: '0.88rem',
                  cursor: 'pointer',
                  textAlign: 'center',
                }}
                className="focus-ring"
              >
                <Icon size={18} aria-hidden="true" />
                <span>{tab.label}</span>
              </button>
            );
          })}
        </nav>

        {/* Main Fixed Card Container with stable min-height to prevent vertical layout jitter */}
        <Card style={{ minHeight: '440px', display: 'flex', flexDirection: 'column' }}>
          {/* Live Alert Banner */}
          {authError && (
            <div
              role="alert"
              aria-live="polite"
              style={{
                display: 'flex',
                alignItems: 'flex-start',
                gap: '10px',
                padding: '12px 16px',
                borderRadius: '8px',
                backgroundColor: 'rgba(239, 68, 68, 0.12)',
                border: '1px solid var(--danger-color, #dc2626)',
                color: 'var(--danger-color, #dc2626)',
                marginBottom: '16px',
                fontSize: '0.9rem',
                lineHeight: '1.5',
              }}
            >
              <AlertCircle size={20} style={{ flexShrink: 0, marginTop: '2px' }} aria-hidden="true" />
              <span>{authError}</span>
            </div>
          )}

          {/* TAB 1: Student Sign In (Security Question OR Password) */}
          {activeTab === 'student' && (
            <form onSubmit={handleStudentSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '16px', flex: 1 }}>
              <div>
                <h2 style={{ fontSize: '1.2rem', fontWeight: '700', margin: '0 0 4px 0' }}>
                  <BionicText>Student Portal Sign In</BionicText>
                </h2>
                <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem', margin: 0 }}>
                  <BionicText>
                    Sign in with your secret security question answer or your password.
                  </BionicText>
                </p>
              </div>

              {/* Sub-mode selector for student: Security Question vs Password */}
              <div
                style={{
                  display: 'flex',
                  gap: '8px',
                  backgroundColor: 'var(--bg-canvas)',
                  padding: '4px',
                  borderRadius: '6px',
                  border: '1px solid var(--border-color)',
                }}
              >
                <button
                  type="button"
                  onClick={() => setStudentMode('security_question')}
                  aria-pressed={studentMode === 'security_question'}
                  style={{
                    flex: 1,
                    minHeight: '38px',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    gap: '6px',
                    borderRadius: '4px',
                    border: 'none',
                    backgroundColor: studentMode === 'security_question' ? 'var(--bg-surface)' : 'transparent',
                    color: studentMode === 'security_question' ? 'var(--primary-accent)' : 'var(--text-muted)',
                    fontWeight: studentMode === 'security_question' ? '700' : '500',
                    cursor: 'pointer',
                    fontSize: '0.85rem',
                    boxShadow: studentMode === 'security_question' ? '0 1px 3px rgba(0,0,0,0.1)' : 'none',
                  }}
                  className="focus-ring"
                >
                  <ShieldCheck size={16} aria-hidden="true" />
                  <span>Security Question</span>
                </button>
                <button
                  type="button"
                  onClick={() => setStudentMode('password')}
                  aria-pressed={studentMode === 'password'}
                  style={{
                    flex: 1,
                    minHeight: '38px',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    gap: '6px',
                    borderRadius: '4px',
                    border: 'none',
                    backgroundColor: studentMode === 'password' ? 'var(--bg-surface)' : 'transparent',
                    color: studentMode === 'password' ? 'var(--primary-accent)' : 'var(--text-muted)',
                    fontWeight: studentMode === 'password' ? '700' : '500',
                    cursor: 'pointer',
                    fontSize: '0.85rem',
                    boxShadow: studentMode === 'password' ? '0 1px 3px rgba(0,0,0,0.1)' : 'none',
                  }}
                  className="focus-ring"
                >
                  <KeyRound size={16} aria-hidden="true" />
                  <span>Password</span>
                </button>
              </div>

              <Input
                id="student-email"
                label="Student Email Address"
                type="email"
                placeholder="student@equilearn.edu"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                error={emailError}
                required
              />

              {studentMode === 'security_question' ? (
                <>
                  <div
                    style={{
                      padding: '12px 14px',
                      backgroundColor: 'var(--bg-canvas)',
                      border: '1px solid var(--border-color)',
                      borderRadius: '6px',
                    }}
                  >
                    <span
                      style={{
                        display: 'block',
                        fontSize: '0.8rem',
                        textTransform: 'uppercase',
                        color: 'var(--text-muted)',
                        fontWeight: '700',
                        marginBottom: '4px',
                      }}
                    >
                      Your Security Question
                    </span>
                    <span style={{ fontSize: '0.95rem', fontWeight: '600', color: 'var(--text-primary)' }}>
                      {currentSecurityQuestionText}
                    </span>
                  </div>

                  <Input
                    id="student-sec-answer"
                    label="Secret Answer"
                    type="text"
                    autoComplete="off"
                    placeholder="Type your answer (e.g., fluffy)"
                    value={securityAnswer}
                    onChange={(e) => setSecurityAnswer(e.target.value)}
                    error={answerError}
                    helperText="Case-insensitive: you do not need to worry about capital letters."
                    required
                  />

                  <Button type="submit" variant="primary" disabled={isLoading} style={{ width: '100%', marginTop: 'auto' }}>
                    <ShieldCheck size={18} aria-hidden="true" />
                    <span>{isLoading ? 'Verifying...' : 'Sign In as Student'}</span>
                  </Button>
                </>
              ) : (
                <>
                  <PasswordInput
                    id="student-password"
                    label="Student Password"
                    placeholder="Enter your password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    error={passwordError}
                    helperText="Demo password is 'equilearn123'."
                    required
                  />

                  <Button type="submit" variant="primary" disabled={isLoading} style={{ width: '100%', marginTop: 'auto' }}>
                    <KeyRound size={18} aria-hidden="true" />
                    <span>{isLoading ? 'Signing In...' : 'Sign In with Password'}</span>
                  </Button>
                </>
              )}
            </form>
          )}

          {/* TAB 2: Teacher & Peer Sign In (Simple Password) */}
          {activeTab === 'educator' && (
            <form onSubmit={handleEducatorSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '16px', flex: 1 }}>
              <div>
                <h2 style={{ fontSize: '1.2rem', fontWeight: '700', margin: '0 0 4px 0' }}>
                  Teacher & Peer Portal Sign In
                </h2>
                <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem', margin: 0 }}>
                  Educators and peer learners sign in securely with their email and password.
                </p>
              </div>

              <Input
                id="staff-email"
                label="Email Address"
                type="email"
                placeholder="teacher@equilearn.edu or peer@equilearn.edu"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                error={emailError}
                required
              />

              <PasswordInput
                id="staff-password"
                label="Password"
                placeholder="Enter your password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                error={passwordError}
                helperText="Tip: You can use 'equilearn123' for demo accounts."
                required
              />

              <Button type="submit" variant="primary" disabled={isLoading} style={{ width: '100%', marginTop: 'auto' }}>
                <KeyRound size={18} aria-hidden="true" />
                <span>{isLoading ? 'Signing In...' : 'Sign In to Workspace'}</span>
              </Button>
            </form>
          )}

          {/* TAB 3: Create Account */}
          {activeTab === 'signup' && (
            <form onSubmit={handleSignupSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '14px', flex: 1 }}>
              <h2 style={{ fontSize: '1.2rem', fontWeight: '700', margin: '0 0 4px 0' }}>
                Create an EquiLearn Account
              </h2>

              <Input
                id="reg-name"
                label="Full Name"
                type="text"
                placeholder="e.g. Jordan Miller"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                required
              />

              <Input
                id="reg-email"
                label="Email Address"
                type="email"
                placeholder="jordan@school.edu"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                error={emailError}
                required
              />

              {/* Role Picker */}
              <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
                <label htmlFor="reg-role" style={{ fontSize: '0.92rem', fontWeight: '600', color: 'var(--text-primary)' }}>
                  Your Educational Role
                </label>
                <select
                  id="reg-role"
                  value={signupRole}
                  onChange={(e) => setSignupRole(e.target.value as UserRole)}
                  style={{
                    minHeight: '44px',
                    padding: '10px 14px',
                    fontSize: '0.95rem',
                    fontFamily: 'inherit',
                    borderRadius: '6px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-surface)',
                    color: 'var(--text-primary)',
                  }}
                  className="focus-ring"
                >
                  <option value="student">Student (Dyslexic / Visually Impaired)</option>
                  <option value="teacher">Teacher / Educator</option>
                  <option value="peer">Peer Learning Partner</option>
                </select>
              </div>

              <PasswordInput
                id="reg-password"
                label="Create Password"
                placeholder="At least 6 characters"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                error={passwordError}
                required
              />

              {/* Security Question for Students only */}
              {signupRole === 'student' && (
                <>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
                    <label
                      htmlFor="reg-sec-select"
                      style={{ fontSize: '0.92rem', fontWeight: '600', color: 'var(--text-primary)' }}
                    >
                      Choose a Security Question
                    </label>
                    <select
                      id="reg-sec-select"
                      value={securityQuestionId}
                      onChange={(e) => setSecurityQuestionId(e.target.value)}
                      style={{
                        minHeight: '44px',
                        padding: '10px 14px',
                        fontSize: '0.92rem',
                        fontFamily: 'inherit',
                        borderRadius: '6px',
                        border: '1px solid var(--border-color)',
                        backgroundColor: 'var(--bg-surface)',
                        color: 'var(--text-primary)',
                      }}
                      className="focus-ring"
                    >
                      {LEGACY_SECURITY_QUESTIONS.map((q) => (
                        <option key={q.id} value={q.id}>
                          {q.question}
                        </option>
                      ))}
                    </select>
                  </div>

                  <Input
                    id="reg-sec-answer"
                    label="Your Secret Answer"
                    type="text"
                    placeholder="e.g. fluffy"
                    value={securityAnswer}
                    onChange={(e) => setSecurityAnswer(e.target.value)}
                    helperText="Salted and hashed before saving. Case-insensitive."
                    required
                  />
                </>
              )}

              <Button type="submit" variant="primary" disabled={isLoading} style={{ width: '100%', marginTop: 'auto' }}>
                <UserPlus size={18} aria-hidden="true" />
                <span>{isLoading ? 'Creating Account...' : 'Complete Registration'}</span>
              </Button>
            </form>
          )}
        </Card>
      </div>

      {/* Student Voice Control Bar - Strictly rendered for Students only */}
      {isStudentVoiceActive && (
        <StudentVoiceControlBar
          isListening={voice.isListening}
          transcript={voice.transcript}
          interimTranscript={voice.interimTranscript}
          feedbackMessage={voice.feedbackMessage}
          toggleListening={voice.toggleListening}
          onSimulateCommand={voice.simulateCommand}
        />
      )}
    </div>
  );
};
