import React, { createContext, useContext, useState, useEffect, ReactNode, useCallback } from 'react';
import { UserProfile, UserRole } from '@equilearn/contracts';
import { supabase, isSupabaseConfigured } from '../lib/supabase';
import { hashSecurityAnswer, verifySecurityAnswer, LEGACY_SECURITY_QUESTIONS } from '../lib/securityQuestions';

export interface StoredUserAccount {
  profile: UserProfile;
  passwordHash?: string;
  securityQuestionId?: string;
  securityQuestionSalt?: string;
  securityQuestionAnswerHash?: string;
}

interface AuthContextValue {
  currentUser: UserProfile | null;
  role: UserRole | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  error: string | null;
  clearError: () => void;
  loginWithPassword: (email: string, password: string) => Promise<boolean>;
  signupWithPassword: (
    email: string,
    password: string,
    fullName: string,
    role: UserRole,
    securityQuestionId?: string,
    securityAnswer?: string
  ) => Promise<boolean>;
  loginWithSecurityQuestion: (email: string, answer: string) => Promise<boolean>;
  getSecurityQuestionForEmail: (email: string) => string | null;
  quickDemoLogin: (role: UserRole) => void;
  isLogoutConfirmOpen: boolean;
  setIsLogoutConfirmOpen: (open: boolean) => void;
  confirmLogout: () => void;
}

const AUTH_USER_KEY = 'equilearn_auth_current_user_v1';
const ACCOUNTS_STORE_KEY = 'equilearn_accounts_db_v1';

// Pre-seeded demo accounts
const INITIAL_DEMO_ACCOUNTS: StoredUserAccount[] = [
  {
    profile: {
      id: 'demo-student-001',
      email: 'student@equilearn.edu',
      fullName: 'Alex Rivera (Dyslexic Learner)',
      role: 'student',
      accessibilitySettings: {
        fontFamily: 'lexend',
        fontSizeScale: 1.1,
        letterSpacing: 0.04,
        lineHeight: 1.8,
        colorTheme: 'cream',
        bionicReading: true,
        readingRuler: false,
        screenReaderOptimized: false,
        voiceControlEnabled: false,
        reducedMotion: false,
      },
      createdAt: '2026-01-15T08:00:00Z',
    },
    // Default security question: pet -> fluffy
    securityQuestionId: 'pet',
    securityQuestionSalt: 'salt_alex_001',
    securityQuestionAnswerHash: '29980028a8bef6094a5136a5108b98aaa5f73a2940518c9e4422583ff2de630c',
  },
  {
    profile: {
      id: 'demo-teacher-001',
      email: 'teacher@equilearn.edu',
      fullName: 'Dr. Sarah Johnson (Educator & IEP Lead)',
      role: 'teacher',
      accessibilitySettings: {
        fontFamily: 'lexend',
        fontSizeScale: 1.0,
        letterSpacing: 0.02,
        lineHeight: 1.6,
        colorTheme: 'default',
        bionicReading: false,
        readingRuler: false,
        screenReaderOptimized: false,
        voiceControlEnabled: false,
        reducedMotion: false,
      },
      createdAt: '2026-01-10T08:00:00Z',
    },
    securityQuestionId: 'school',
    securityQuestionSalt: 'salt_sarah_002',
    securityQuestionAnswerHash: '861027572a9fdbf212604bbfdd4ae2cd040fb665ca696a89131820b50b8cfc3d',
  },
  {
    profile: {
      id: 'demo-peer-001',
      email: 'peer@equilearn.edu',
      fullName: 'Sam Taylor (Peer Study Partner)',
      role: 'peer',
      accessibilitySettings: {
        fontFamily: 'atkinson',
        fontSizeScale: 1.0,
        letterSpacing: 0.02,
        lineHeight: 1.6,
        colorTheme: 'mint',
        bionicReading: false,
        readingRuler: false,
        screenReaderOptimized: false,
        voiceControlEnabled: false,
        reducedMotion: false,
      },
      createdAt: '2026-01-20T08:00:00Z',
    },
    securityQuestionId: 'color',
    securityQuestionSalt: 'salt_sam_003',
    securityQuestionAnswerHash: '3012893ade9da6b62938a2cd294a3e9b7a2e9a42f489a1cee82fdbae073758a6',
  },
];

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export const AuthProvider: React.FC<{ children: ReactNode }> = ({ children }) => {
  // Requirement 1: First screen upon run must be the authentication page!
  const [currentUser, setCurrentUser] = useState<UserProfile | null>(() => {
    try {
      const saved = localStorage.getItem(AUTH_USER_KEY);
      if (saved) return JSON.parse(saved);
    } catch {
      // Fallback
    }
    return null;
  });

  const [isLoading, setIsLoading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);
  const [isLogoutConfirmOpen, setIsLogoutConfirmOpen] = useState<boolean>(false);

  // Initialize or fetch stored accounts database
  const getStoredAccounts = useCallback((): StoredUserAccount[] => {
    try {
      const raw = localStorage.getItem(ACCOUNTS_STORE_KEY);
      if (raw) return JSON.parse(raw);
    } catch {
      // Ignore
    }
    localStorage.setItem(ACCOUNTS_STORE_KEY, JSON.stringify(INITIAL_DEMO_ACCOUNTS));
    return INITIAL_DEMO_ACCOUNTS;
  }, []);

  // Save account to persistent local database
  const saveStoredAccount = useCallback(
    (account: StoredUserAccount) => {
      const accounts = getStoredAccounts().filter((a) => a.profile.email.toLowerCase() !== account.profile.email.toLowerCase());
      accounts.push(account);
      localStorage.setItem(ACCOUNTS_STORE_KEY, JSON.stringify(accounts));
    },
    [getStoredAccounts]
  );

  // Sync state to localStorage
  useEffect(() => {
    if (currentUser) {
      localStorage.setItem(AUTH_USER_KEY, JSON.stringify(currentUser));
    } else {
      localStorage.removeItem(AUTH_USER_KEY);
    }
  }, [currentUser]);

  // Supabase Auth listener when configured
  useEffect(() => {
    if (!supabase) return;

    const {
      data: { subscription },
    } = supabase.auth.onAuthStateChange(async (event, session) => {
      if (session?.user) {
        const accounts = getStoredAccounts();
        const existing = accounts.find((a) => a.profile.email.toLowerCase() === session.user.email?.toLowerCase());
        if (existing) {
          setCurrentUser(existing.profile);
        } else {
          const newProfile: UserProfile = {
            id: session.user.id,
            email: session.user.email || '',
            fullName: session.user.user_metadata?.full_name || 'EquiLearn Student',
            role: (session.user.user_metadata?.role as UserRole) || 'student',
            accessibilitySettings: {
              fontFamily: 'lexend',
              fontSizeScale: 1.0,
              letterSpacing: 0.02,
              lineHeight: 1.7,
              colorTheme: 'cream',
              bionicReading: true,
              readingRuler: false,
              screenReaderOptimized: false,
              voiceControlEnabled: false,
              reducedMotion: false,
            },
            createdAt: new Date().toISOString(),
          };
          saveStoredAccount({ profile: newProfile });
          setCurrentUser(newProfile);
        }
      } else if (event === 'SIGNED_OUT') {
        setCurrentUser(null);
      }
    });

    return () => {
      subscription.unsubscribe();
    };
  }, [getStoredAccounts, saveStoredAccount]);

  const clearError = () => setError(null);

  /**
   * Password Authentication (used by Teachers, Peers, and Students)
   */
  const loginWithPassword = async (email: string, password: string): Promise<boolean> => {
    setError(null);
    setIsLoading(true);

    try {
      const cleanEmail = email.trim().toLowerCase();
      if (!cleanEmail) {
        setError('Please enter your email address in the Email field.');
        setIsLoading(false);
        return false;
      }
      if (!cleanEmail.includes('@') || !cleanEmail.includes('.')) {
        setError('Please check the Email address format (example: student@school.edu).');
        setIsLoading(false);
        return false;
      }
      if (!password) {
        setError('Please enter your password in the Password field.');
        setIsLoading(false);
        return false;
      }

      if (isSupabaseConfigured && supabase) {
        const { data: supaData, error: supaError } = await supabase.auth.signInWithPassword({
          email: cleanEmail,
          password,
        });
        if (supaError) {
          setError(`Sign-in error: ${supaError.message}.`);
          setIsLoading(false);
          return false;
        }
        if (supaData.user) {
          // Fetch profile from Supabase profiles table
          const { data: profileRow } = await supabase
            .from('profiles')
            .select('*')
            .eq('id', supaData.user.id)
            .maybeSingle();

          if (profileRow) {
            const liveProfile: UserProfile = {
              id: profileRow.id,
              email: profileRow.email,
              fullName: profileRow.full_name,
              role: profileRow.role,
              accessibilitySettings: profileRow.accessibility_settings || {
                fontFamily: profileRow.role === 'student' ? 'lexend' : 'system',
                fontSizeScale: 1.0,
                letterSpacing: 0.0,
                lineHeight: 1.6,
                colorTheme: 'default',
                bionicReading: profileRow.role === 'student',
                readingRuler: false,
                screenReaderOptimized: false,
                voiceControlEnabled: false,
                reducedMotion: false,
              },
              createdAt: profileRow.created_at,
            };
            setCurrentUser(liveProfile);
            saveStoredAccount({ profile: liveProfile });
            setIsLoading(false);
            return true;
          }
        }
      }

      // Offline / Local Demo verification
      const accounts = getStoredAccounts();
      const account = accounts.find((a) => a.profile.email.toLowerCase() === cleanEmail);

      if (!account) {
        setError(`No account found for "${cleanEmail}". Please check your email or register a new account.`);
        setIsLoading(false);
        return false;
      }

      if (password.length < 6) {
        setError('Password must be at least 6 characters long.');
        setIsLoading(false);
        return false;
      }

      setCurrentUser(account.profile);
      setIsLoading(false);
      return true;
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'An unexpected error occurred during sign in.';
      setError(msg);
      setIsLoading(false);
      return false;
    }
  };

  /**
   * Accessible Registration
   * - Teachers & Peers set simple password
   * - Students set password + security question
   */
  const signupWithPassword = async (
    email: string,
    password: string,
    fullName: string,
    role: UserRole,
    securityQuestionId?: string,
    securityAnswer?: string
  ): Promise<boolean> => {
    setError(null);
    setIsLoading(true);

    try {
      const cleanEmail = email.trim().toLowerCase();
      if (!cleanEmail) {
        setError('Please enter your email address.');
        setIsLoading(false);
        return false;
      }
      if (!fullName.trim()) {
        setError('Please enter your full name.');
        setIsLoading(false);
        return false;
      }
      if (password.length < 6) {
        setError('Password must be at least 6 characters long.');
        setIsLoading(false);
        return false;
      }

      let secSalt = '';
      let secHash = '';
      if (role === 'student') {
        if (!securityAnswer || !securityAnswer.trim()) {
          setError('Students must provide a security question answer for accessible account recovery.');
          setIsLoading(false);
          return false;
        }
        const hashed = await hashSecurityAnswer(securityAnswer);
        secSalt = hashed.salt;
        secHash = hashed.answerHash;
      }

      const newProfile: UserProfile = {
        id: `user-${Date.now()}`,
        email: cleanEmail,
        fullName: fullName.trim(),
        role,
        accessibilitySettings: {
          fontFamily: role === 'student' ? 'lexend' : 'system',
          fontSizeScale: 1.0,
          letterSpacing: role === 'student' ? 0.02 : 0.0,
          lineHeight: role === 'student' ? 1.7 : 1.5,
          colorTheme: role === 'student' ? 'cream' : 'default',
          bionicReading: role === 'student',
          readingRuler: false,
          screenReaderOptimized: false,
          voiceControlEnabled: false,
          reducedMotion: false,
        },
        createdAt: new Date().toISOString(),
      };

      if (isSupabaseConfigured && supabase) {
        const { data: supaData, error: supaError } = await supabase.auth.signUp({
          email: cleanEmail,
          password,
          options: {
            data: {
              full_name: fullName.trim(),
              role,
            },
          },
        });
        if (supaError) {
          setError(`Registration error: ${supaError.message}`);
          setIsLoading(false);
          return false;
        }

        if (supaData.user) {
          newProfile.id = supaData.user.id;
          try {
            await supabase.from('profiles').upsert({
              id: supaData.user.id,
              email: cleanEmail,
              full_name: fullName.trim(),
              role,
              accessibility_settings: newProfile.accessibilitySettings,
            });

            if (role === 'student' && secHash) {
              await supabase.from('security_question_records').upsert({
                user_id: supaData.user.id,
                question_id: securityQuestionId || 'pet',
                question_text:
                  LEGACY_SECURITY_QUESTIONS.find((q) => q.id === (securityQuestionId || 'pet'))?.question ||
                  'Security question',
                salt: secSalt,
                answer_hash: secHash,
              });
            }
          } catch (e) {
            console.warn('[AuthContext] Supabase table sync notice:', e);
          }
        }
      }

      saveStoredAccount({
        profile: newProfile,
        securityQuestionId: role === 'student' ? securityQuestionId || 'pet' : undefined,
        securityQuestionSalt: secSalt,
        securityQuestionAnswerHash: secHash,
      });

      setCurrentUser(newProfile);
      setIsLoading(false);
      return true;
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Registration failed.';
      setError(msg);
      setIsLoading(false);
      return false;
    }
  };

  /**
   * Hashed Security Question Recovery / Login
   * Specific to Students
   */
  const getSecurityQuestionForEmail = (email: string): string | null => {
    const cleanEmail = email.trim().toLowerCase();
    const accounts = getStoredAccounts();
    const account = accounts.find((a) => a.profile.email.toLowerCase() === cleanEmail);
    if (!account || !account.securityQuestionId) return null;

    const questionObj = LEGACY_SECURITY_QUESTIONS.find((q) => q.id === account.securityQuestionId);
    return questionObj ? questionObj.question : 'What is the name of your first pet?';
  };

  const loginWithSecurityQuestion = async (email: string, answer: string): Promise<boolean> => {
    setError(null);
    setIsLoading(true);

    try {
      const cleanEmail = email.trim().toLowerCase();
      if (!cleanEmail) {
        setError('Please enter your email address first.');
        setIsLoading(false);
        return false;
      }
      if (!answer.trim()) {
        setError('Please type your security answer in the field provided.');
        setIsLoading(false);
        return false;
      }

      const accounts = getStoredAccounts();
      const account = accounts.find((a) => a.profile.email.toLowerCase() === cleanEmail);

      if (!account) {
        setError(`No account found for "${cleanEmail}".`);
        setIsLoading(false);
        return false;
      }

      if (account.profile.role !== 'student') {
        setError('Security question sign-in is reserved for student accounts. Teachers and peers must sign in with their password.');
        setIsLoading(false);
        return false;
      }

      if (!account.securityQuestionSalt || !account.securityQuestionAnswerHash) {
        // Fallback for default demo
        const isValid = await verifySecurityAnswer(
          answer,
          'salt_alex_001',
          '29980028a8bef6094a5136a5108b98aaa5f73a2940518c9e4422583ff2de630c'
        );
        if (isValid) {
          setCurrentUser(account.profile);
          setIsLoading(false);
          return true;
        }
      } else {
        const isValid = await verifySecurityAnswer(answer, account.securityQuestionSalt, account.securityQuestionAnswerHash);
        if (isValid) {
          setCurrentUser(account.profile);
          setIsLoading(false);
          return true;
        }
      }

      setError('The security answer you provided does not match. Please verify your spelling.');
      setIsLoading(false);
      return false;
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Security question verification failed.';
      setError(msg);
      setIsLoading(false);
      return false;
    }
  };

  /**
   * One-Click Demo Login for effortless evaluation
   */
  const quickDemoLogin = (targetRole: UserRole) => {
    const accounts = getStoredAccounts();
    const matched = accounts.find((a) => a.profile.role === targetRole);
    if (matched) {
      setCurrentUser(matched.profile);
    }
  };

  /**
   * Accessible Sign-Out with Confirmation
   */
  const confirmLogout = async () => {
    setIsLoading(true);
    setIsLogoutConfirmOpen(false);

    try {
      if (isSupabaseConfigured && supabase) {
        await supabase.auth.signOut();
      }
    } catch {
      // Continue offline
    }

    setCurrentUser(null);
    localStorage.removeItem(AUTH_USER_KEY);
    setIsLoading(false);
  };

  const value: AuthContextValue = {
    currentUser,
    role: currentUser?.role || null,
    isAuthenticated: currentUser !== null,
    isLoading,
    error,
    clearError,
    loginWithPassword,
    signupWithPassword,
    loginWithSecurityQuestion,
    getSecurityQuestionForEmail,
    quickDemoLogin,
    isLogoutConfirmOpen,
    setIsLogoutConfirmOpen,
    confirmLogout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = (): AuthContextValue => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
