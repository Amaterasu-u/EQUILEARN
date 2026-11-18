import React, { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { useAccessibility } from '../context/AccessibilityContext';
import { UserRole, LEGACY_SECURITY_QUESTIONS } from '@equilearn/contracts';
import { Button } from '../components/ui/Button';
import { Input } from '../components/ui/Input';
import { PasswordInput } from '../components/ui/PasswordInput';
import { Card } from '../components/ui/Card';
import { BionicText } from '../components/ui/BionicText';
import {
  KeyRound,
  Fingerprint,
  Mail,
  ShieldCheck,
  UserPlus,
  Volume2,
  Square,
  AlertCircle,
  CheckCircle2,
  Sparkles,
} from 'lucide-react';

type AuthTab = 'password' | 'passkey' | 'magic_link' | 'security_question' | 'signup';

export const AuthPage: React.FC = () => {
  const {
    loginWithPassword,
    signupWithPassword,
    loginWithMagicLink,
    loginWithPasskey,
    loginWithSecurityQuestion,
    getSecurityQuestionForEmail,
    switchRoleForTesting,
    error: authError,
    clearError,
    isLoading,
  } = useAuth();

  const { speak, stopSpeaking, isSpeaking } = useAccessibility();

  const [activeTab, setActiveTab] = useState<AuthTab>('password');

  // Form states
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [fullName, setFullName] = useState('');
  const [selectedRole, setSelectedRole] = useState<UserRole>('student');
  const [securityQuestionId, setSecurityQuestionId] = useState('pet');
  const [securityAnswer, setSecurityAnswer] = useState('');
  const [magicLinkSentMessage, setMagicLinkSentMessage] = useState<string | null>(null);

  // Field-specific validation errors
  const [emailError, setEmailError] = useState('');
  const [passwordError, setPasswordError] = useState('');
  const [answerError, setAnswerError] = useState('');

  const readInstructionsAloud = () => {
    let msg = 'EquiLearn Sign In. You can sign in using your email and password, a one-touch passkey, a magic link sent to your email, or your security question answer.';
    if (activeTab === 'passkey') {
      msg = 'Passkey sign-in. Press the Continue with Passkey button to verify with your fingerprint, face recognition, or device PIN.';
    } else if (activeTab === 'magic_link') {
      msg = 'Magic link sign-in. Enter your email address and press Send Magic Link to receive a password-free sign-in email.';
    } else if (activeTab === 'security_question') {
      msg = 'Security question sign-in. Enter your email address and answer your registered security question to sign in.';
    } else if (activeTab === 'signup') {
      msg = 'Register a new account. Enter your full name, email address, choose your password, and pick a security question for account recovery.';
    }
    speak(msg);
  };

  const validateFields = (): boolean => {
    let valid = true;
    setEmailError('');
    setPasswordError('');
    setAnswerError('');
    clearError();

    if (!email.trim()) {
      setEmailError('Please enter your email address in the field above.');
      valid = false;
    } else if (!email.includes('@') || !email.includes('.')) {
      setEmailError('Please check your email address format (example: student@school.edu).');
      valid = false;
    }

    if (activeTab === 'password' || activeTab === 'signup') {
      if (!password) {
        setPasswordError('Please enter your password.');
        valid = false;
      } else if (password.length < (activeTab === 'signup' ? 8 : 6)) {
        setPasswordError(`Password must be at least ${activeTab === 'signup' ? 8 : 6} characters long.`);
        valid = false;
      }
    }

    if (activeTab === 'security_question' && !securityAnswer.trim()) {
      setAnswerError('Please provide your answer to the security question.');
      valid = false;
    }

    return valid;
  };

  const handlePasswordSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateFields()) return;
    await loginWithPassword(email, password);
  };

  const handleMagicLinkSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateFields()) return;
    const res = await loginWithMagicLink(email);
    if (res.success) {
      setMagicLinkSentMessage(res.message);
      speak(res.message);
    }
  };

  const handlePasskeySubmit = async () => {
    clearError();
    await loginWithPasskey(email.trim() || undefined);
  };

  const handleSecurityQuestionSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateFields()) return;
    await loginWithSecurityQuestion(email, securityAnswer);
  };

  const handleSignupSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateFields()) return;
    await signupWithPassword(email, password, fullName, selectedRole, securityQuestionId, securityAnswer);
  };

  // Determine active security question text if email is entered
  const currentSecurityQuestionText = email
    ? getSecurityQuestionForEmail(email) || 'What is the name of your first pet?'
    : 'What is the name of your first pet?';

  return (
    <div
      style={{
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        minHeight: '75vh',
        padding: '24px 16px',
      }}
    >
      <div style={{ maxWidth: '580px', width: '100%' }}>
        {/* Top Header Card */}
        <div
          style={{
            textAlign: 'center',
            marginBottom: '24px',
            padding: '20px',
            backgroundColor: 'var(--bg-surface)',
            border: '1px solid var(--border-color)',
            borderRadius: '12px',
          }}
        >
          <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
            <Sparkles size={28} color="var(--primary-accent)" aria-hidden="true" />
            <h1 style={{ fontSize: '1.75rem', fontWeight: '800', margin: 0 }}>
              <BionicText>Sign In to EquiLearn</BionicText>
            </h1>
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.95rem', margin: '0 0 16px 0' }}>
            <BionicText>
              Empowering dyslexic, visually impaired, and neurodivergent learners through multimodal access.
            </BionicText>
          </p>

          {/* Audio Instructions Button */}
          <div style={{ display: 'flex', justifyContent: 'center', gap: '8px' }}>
            {!isSpeaking ? (
              <Button
                variant="outline"
                size="sm"
                onClick={readInstructionsAloud}
                aria-label="Read sign-in instructions aloud"
              >
                <Volume2 size={18} aria-hidden="true" />
                <span>Hear Instructions</span>
              </Button>
            ) : (
              <Button variant="secondary" size="sm" onClick={stopSpeaking}>
                <Square size={16} aria-hidden="true" />
                <span>Stop Audio</span>
              </Button>
            )}
          </div>
        </div>

        {/* Instant Demo Accounts Bar */}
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
              fontSize: '0.85rem',
              fontWeight: '700',
              color: 'var(--text-primary)',
              marginBottom: '8px',
              textTransform: 'uppercase',
              letterSpacing: '0.05em',
            }}
          >
            Quick Demo Access (One-Click Testing)
          </span>
          <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
            <Button
              variant="primary"
              size="sm"
              onClick={() => switchRoleForTesting('student')}
              aria-label="Sign in as Student Alex Rivera"
            >
              Student (Alex)
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={() => switchRoleForTesting('teacher')}
              aria-label="Sign in as Teacher Dr. Sarah Johnson"
            >
              Teacher (Dr. Sarah)
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={() => switchRoleForTesting('peer')}
              aria-label="Sign in as Peer Sam Taylor"
            >
              Peer (Sam)
            </Button>
          </div>
        </div>

        {/* Accessible Auth Method Selection Tabs */}
        <nav
          aria-label="Sign-in methods"
          style={{
            display: 'flex',
            gap: '6px',
            marginBottom: '16px',
            overflowX: 'auto',
            paddingBottom: '4px',
          }}
        >
          {[
            { id: 'password', label: 'Password', icon: KeyRound },
            { id: 'passkey', label: 'Passkey', icon: Fingerprint },
            { id: 'magic_link', label: 'Magic Link', icon: Mail },
            { id: 'security_question', label: 'Security Q', icon: ShieldCheck },
            { id: 'signup', label: 'Register', icon: UserPlus },
          ].map((tab) => {
            const Icon = tab.icon;
            const isCurrent = activeTab === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => {
                  setActiveTab(tab.id as AuthTab);
                  clearError();
                  setMagicLinkSentMessage(null);
                }}
                aria-pressed={isCurrent}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: '6px',
                  padding: '10px 14px',
                  minHeight: '44px',
                  borderRadius: '8px',
                  border: isCurrent ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                  backgroundColor: isCurrent ? 'var(--primary-light)' : 'var(--bg-surface)',
                  color: isCurrent ? 'var(--text-primary)' : 'var(--text-muted)',
                  fontWeight: isCurrent ? '700' : '500',
                  fontSize: '0.9rem',
                  cursor: 'pointer',
                  whiteSpace: 'nowrap',
                }}
                className="focus-ring"
              >
                <Icon size={18} aria-hidden="true" />
                <span>{tab.label}</span>
              </button>
            );
          })}
        </nav>

        {/* Main Auth Form Container */}
        <Card>
          {/* General Live Error Banner */}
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
                marginBottom: '18px',
                fontSize: '0.92rem',
                lineHeight: '1.5',
              }}
            >
              <AlertCircle size={20} style={{ flexShrink: 0, marginTop: '2px' }} aria-hidden="true" />
              <span>{authError}</span>
            </div>
          )}

          {/* TAB 1: Password Sign In */}
          {activeTab === 'password' && (
            <form onSubmit={handlePasswordSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
              <h2 style={{ fontSize: '1.2rem', fontWeight: '700', margin: '0 0 4px 0' }}>
                <BionicText>Sign In with Password</BionicText>
              </h2>

              <Input
                id="auth-email-input"
                label="Email Address"
                type="email"
                autoComplete="email"
                placeholder="student@equilearn.edu"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                error={emailError}
                required
              />

              <PasswordInput
                id="auth-password-input"
                label="Password"
                autoComplete="current-password"
                placeholder="Enter your password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                error={passwordError}
                helperText="Tip: You can use 'equilearn123' for test accounts."
                required
              />

              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '4px' }}>
                <button
                  type="button"
                  onClick={() => setActiveTab('security_question')}
                  style={{
                    backgroundColor: 'transparent',
                    border: 'none',
                    color: 'var(--primary-accent)',
                    textDecoration: 'underline',
                    cursor: 'pointer',
                    fontSize: '0.88rem',
                    padding: '6px 0',
                    minHeight: '44px',
                    display: 'flex',
                    alignItems: 'center',
                  }}
                  className="focus-ring"
                >
                  Forgot password? Answer security question
                </button>
              </div>

              <Button type="submit" variant="primary" disabled={isLoading} style={{ width: '100%', marginTop: '8px' }}>
                <KeyRound size={18} aria-hidden="true" />
                <span>{isLoading ? 'Signing In...' : 'Sign In'}</span>
              </Button>
            </form>
          )}

          {/* TAB 2: Passkey Sign In */}
          {activeTab === 'passkey' && (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '18px', textAlign: 'center' }}>
              <div
                style={{
                  width: '64px',
                  height: '64px',
                  borderRadius: '50%',
                  backgroundColor: 'var(--primary-light)',
                  color: 'var(--primary-accent)',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  margin: '0 auto',
                }}
              >
                <Fingerprint size={36} aria-hidden="true" />
              </div>

              <div>
                <h2 style={{ fontSize: '1.25rem', fontWeight: '700', marginBottom: '8px' }}>
                  <BionicText>One-Touch Passkey Sign In</BionicText>
                </h2>
                <p style={{ color: 'var(--text-muted)', fontSize: '0.92rem', lineHeight: '1.6' }}>
                  <BionicText>
                    No password to memorize or spell. Use your fingerprint, face scan (Windows Hello / Touch ID), or
                    device PIN to sign in instantly.
                  </BionicText>
                </p>
              </div>

              <Input
                id="passkey-email-input"
                label="Your Email (Optional)"
                type="email"
                placeholder="student@equilearn.edu"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                helperText="Leave empty to use the active passkey registered on this device."
              />

              <Button
                variant="primary"
                onClick={handlePasskeySubmit}
                disabled={isLoading}
                style={{ width: '100%', minHeight: '48px' }}
              >
                <Fingerprint size={20} aria-hidden="true" />
                <span>{isLoading ? 'Verifying Device...' : 'Continue with Passkey'}</span>
              </Button>
            </div>
          )}

          {/* TAB 3: Magic Link Sign In */}
          {activeTab === 'magic_link' && (
            <form onSubmit={handleMagicLinkSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
              <h2 style={{ fontSize: '1.2rem', fontWeight: '700', margin: '0 0 4px 0' }}>
                <BionicText>Password-Free Magic Link</BionicText>
              </h2>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', margin: 0 }}>
                <BionicText>
                  Receive a secure single-click sign in link delivered directly to your email inbox.
                </BionicText>
              </p>

              {magicLinkSentMessage && (
                <div
                  role="status"
                  aria-live="polite"
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: '10px',
                    padding: '12px 16px',
                    borderRadius: '8px',
                    backgroundColor: 'rgba(34, 197, 94, 0.12)',
                    border: '1px solid #16a34a',
                    color: '#15803d',
                    fontSize: '0.92rem',
                  }}
                >
                  <CheckCircle2 size={20} aria-hidden="true" />
                  <span>{magicLinkSentMessage}</span>
                </div>
              )}

              <Input
                id="magic-email-input"
                label="Email Address"
                type="email"
                placeholder="student@equilearn.edu"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                error={emailError}
                required
              />

              <Button type="submit" variant="primary" disabled={isLoading} style={{ width: '100%', marginTop: '8px' }}>
                <Mail size={18} aria-hidden="true" />
                <span>{isLoading ? 'Sending Link...' : 'Send Magic Sign-In Link'}</span>
              </Button>
            </form>
          )}

          {/* TAB 4: Hashed Security Question Recovery / Login */}
          {activeTab === 'security_question' && (
            <form
              onSubmit={handleSecurityQuestionSubmit}
              style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}
            >
              <h2 style={{ fontSize: '1.2rem', fontWeight: '700', margin: '0 0 4px 0' }}>
                <BionicText>Security Question Sign In</BionicText>
              </h2>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', margin: 0 }}>
                <BionicText>
                  Migrated from legacy EquiLearn: Answer your registered security question to access your account.
                </BionicText>
              </p>

              <Input
                id="sec-email-input"
                label="Your Registered Email"
                type="email"
                placeholder="student@equilearn.edu"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                error={emailError}
                required
              />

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
                    fontSize: '0.82rem',
                    textTransform: 'uppercase',
                    color: 'var(--text-muted)',
                    fontWeight: '700',
                    marginBottom: '4px',
                  }}
                >
                  Security Question
                </span>
                <span style={{ fontSize: '1rem', fontWeight: '600', color: 'var(--text-primary)' }}>
                  {currentSecurityQuestionText}
                </span>
              </div>

              <Input
                id="sec-answer-input"
                label="Your Answer"
                type="text"
                autoComplete="off"
                placeholder="Type your answer (e.g., fluffy)"
                value={securityAnswer}
                onChange={(e) => setSecurityAnswer(e.target.value)}
                error={answerError}
                helperText="Tip: Answers are case-insensitive so you do not need to worry about capital letters."
                required
              />

              <Button type="submit" variant="primary" disabled={isLoading} style={{ width: '100%', marginTop: '8px' }}>
                <ShieldCheck size={18} aria-hidden="true" />
                <span>{isLoading ? 'Verifying Answer...' : 'Verify Answer & Sign In'}</span>
              </Button>
            </form>
          )}

          {/* TAB 5: Registration Form */}
          {activeTab === 'signup' && (
            <form onSubmit={handleSignupSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
              <h2 style={{ fontSize: '1.2rem', fontWeight: '700', margin: '0 0 4px 0' }}>
                <BionicText>Create an EquiLearn Account</BionicText>
              </h2>

              <Input
                id="signup-name-input"
                label="Full Name"
                type="text"
                placeholder="e.g. Jordan Miller"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                required
              />

              <Input
                id="signup-email-input"
                label="Email Address"
                type="email"
                placeholder="jordan@school.edu"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                error={emailError}
                required
              />

              {/* Accessible Role Picker */}
              <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
                <label
                  htmlFor="signup-role-select"
                  style={{ fontSize: '0.95rem', fontWeight: '600', color: 'var(--text-primary)' }}
                >
                  Your Educational Role
                </label>
                <select
                  id="signup-role-select"
                  value={selectedRole}
                  onChange={(e) => setSelectedRole(e.target.value as UserRole)}
                  style={{
                    minHeight: '44px',
                    padding: '10px 14px',
                    fontSize: '1rem',
                    fontFamily: 'inherit',
                    borderRadius: '6px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-surface)',
                    color: 'var(--text-primary)',
                  }}
                  className="focus-ring"
                >
                  <option value="student">Student (Dyslexic / Visually Impaired)</option>
                  <option value="teacher">Teacher / Special Educator</option>
                  <option value="peer">Peer Learning Partner</option>
                </select>
              </div>

              <PasswordInput
                id="signup-password-input"
                label="Create Password"
                placeholder="At least 8 characters"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                error={passwordError}
                helperText="Must be at least 8 characters long."
                required
              />

              {/* Security Question Selector */}
              <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
                <label
                  htmlFor="signup-security-select"
                  style={{ fontSize: '0.95rem', fontWeight: '600', color: 'var(--text-primary)' }}
                >
                  Choose a Security Question (For Password Recovery)
                </label>
                <select
                  id="signup-security-select"
                  value={securityQuestionId}
                  onChange={(e) => setSecurityQuestionId(e.target.value)}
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
                  {LEGACY_SECURITY_QUESTIONS.map((q) => (
                    <option key={q.id} value={q.id}>
                      {q.question}
                    </option>
                  ))}
                </select>
              </div>

              <Input
                id="signup-sec-answer"
                label="Security Question Answer"
                type="text"
                placeholder="Your secret answer"
                value={securityAnswer}
                onChange={(e) => setSecurityAnswer(e.target.value)}
                helperText="Your answer is cryptographically salted and hashed before saving."
                required
              />

              <Button type="submit" variant="primary" disabled={isLoading} style={{ width: '100%', marginTop: '8px' }}>
                <UserPlus size={18} aria-hidden="true" />
                <span>{isLoading ? 'Creating Account...' : 'Complete Registration'}</span>
              </Button>
            </form>
          )}
        </Card>
      </div>
    </div>
  );
};
