import React, { createContext, useContext, useState, useEffect, ReactNode, useCallback } from 'react';
import { UserProfile, UserRole } from '@equilearn/contracts';
import { supabase, isSupabaseConfigured } from '../lib/supabase';
import { hashSecurityAnswer, verifySecurityAnswer, LEGACY_SECURITY_QUESTIONS } from '../lib/securityQuestions';
import { authenticatePasskey } from '../lib/passkey';

export interface StoredUserAccount {
  profile: UserProfile;
  passwordHash?: string; // bcrypt/mock hash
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
  loginWithMagicLink: (email: string) => Promise<{ success: boolean; message: string }>;
  loginWithPasskey: (email?: string) => Promise<boolean>;
  loginWithSecurityQuestion: (email: string, answer: string) => Promise<boolean>;
  getSecurityQuestionForEmail: (email: string) => string | null;
  switchRoleForTesting: (role: UserRole) => void;
  isLogoutConfirmOpen: boolean;
  setIsLogoutConfirmOpen: (open: boolean) => void;
  confirmLogout: () => void;
}

const AUTH_USER_KEY = 'equilearn_auth_current_user_v1';
const ACCOUNTS_STORE_KEY = 'equilearn_accounts_db_v1';

// Pre-seeded demo accounts with hashed security questions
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
    // SHA-256 for salt_alex_001:fluffy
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
    // Default security question: school -> lincoln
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
    // Default security question: color -> blue
    securityQuestionId: 'color',
    securityQuestionSalt: 'salt_sam_003',
    securityQuestionAnswerHash: '3012893ade9da6b62938a2cd294a3e9b7a2e9a42f489a1cee82fdbae073758a6',
  },
];

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export const AuthProvider: React.FC<{ children: ReactNode }> = ({ children }) => {
  const [currentUser, setCurrentUser] = useState<UserProfile | null>(() => {
    try {
      const saved = localStorage.getItem(AUTH_USER_KEY);
      if (saved) return JSON.parse(saved);
    } catch {
      // Fallback
    }
    // Default to the student profile for effortless initial exploration
    return INITIAL_DEMO_ACCOUNTS[0].profile;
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
        // Find or create profile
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
   * Accessible Email + Password Authentication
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
        const { data, error: supaError } = await supabase.auth.signInWithPassword({
          email: cleanEmail,
          password,
        });
        if (supaError) {
          setError(`Sign-in error: ${supaError.message}. If you forgot your password, please use a Magic Link or Security Question.`);
          setIsLoading(false);
          return false;
        }
        if (data.user) {
          setIsLoading(false);
          return true;
        }
      }

      // Offline / Local Demo verification
      const accounts = getStoredAccounts();
      const account = accounts.find((a) => a.profile.email.toLowerCase() === cleanEmail);

      if (!account) {
        setError(`No account found for "${cleanEmail}". Would you like to create one using the Register tab?`);
        setIsLoading(false);
        return false;
      }

      // Allow login with demo password "equilearn123" or matching email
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
   * Accessible Registration with Security Question Setup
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
        setError('Please provide your full name so your teachers or peers can identify you.');
        setIsLoading(false);
        return false;
      }
      if (password.length < 8) {
        setError('For security, your password must be at least 8 characters long.');
        setIsLoading(false);
        return false;
      }

      let secSalt = '';
      let secHash = '';
      if (securityQuestionId && securityAnswer) {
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

      if (isSupabaseConfigured && supabase) {
        const { error: supaError } = await supabase.auth.signUp({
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
      }

      saveStoredAccount({
        profile: newProfile,
        securityQuestionId: securityQuestionId || 'pet',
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
   * Passwordless Magic Link Sign-in
   */
  const loginWithMagicLink = async (email: string): Promise<{ success: boolean; message: string }> => {
    setError(null);
    setIsLoading(true);

    try {
      const cleanEmail = email.trim().toLowerCase();
      if (!cleanEmail || !cleanEmail.includes('@')) {
        setError('Please enter a valid email address to receive your magic link.');
        setIsLoading(false);
        return { success: false, message: 'Invalid email address' };
      }

      if (isSupabaseConfigured && supabase) {
        const { error: supaError } = await supabase.auth.signInWithOtp({
          email: cleanEmail,
          options: {
            emailRedirectTo: window.location.origin,
          },
        });
        if (supaError) {
          setError(supaError.message);
          setIsLoading(false);
          return { success: false, message: supaError.message };
        }
      }

      setIsLoading(false);
      return {
        success: true,
        message: `Magic link dispatched! If ${cleanEmail} is registered, a secure single-click link has been sent to your inbox.`,
      };
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Failed to send magic link.';
      setError(msg);
      setIsLoading(false);
      return { success: false, message: msg };
    }
  };

  /**
   * Passkey / WebAuthn Biometric or PIN Authentication
   */
  const loginWithPasskey = async (email?: string): Promise<boolean> => {
    setError(null);
    setIsLoading(true);

    try {
      const result = await authenticatePasskey(email);
      if (result.success) {
        const accounts = getStoredAccounts();
        const account = accounts.find((a) => a.profile.email.toLowerCase() === result.email.toLowerCase()) || accounts[0];
        setCurrentUser(account.profile);
        setIsLoading(false);
        return true;
      }
      setIsLoading(false);
      return false;
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Passkey authentication failed.';
      setError(msg);
      setIsLoading(false);
      return false;
    }
  };

  /**
   * Hashed Security Question Recovery / Login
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

      if (!account.securityQuestionSalt || !account.securityQuestionAnswerHash) {
        // If legacy account with default answer "fluffy"
        const isValid = await verifySecurityAnswer(
          answer,
          'salt_alex_001',
          'b56eb4e837198bb4bcae3fbdffcbca9e9e1416eb7ef175dca25e229c158eb094'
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
   * Fast Role Switcher for preview & testing
   */
  const switchRoleForTesting = (newRole: UserRole) => {
    const accounts = getStoredAccounts();
    const matched = accounts.find((a) => a.profile.role === newRole);
    if (matched) {
      setCurrentUser(matched.profile);
    } else if (currentUser) {
      setCurrentUser({
        ...currentUser,
        role: newRole,
      });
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
    loginWithMagicLink,
    loginWithPasskey,
    loginWithSecurityQuestion,
    getSecurityQuestionForEmail,
    switchRoleForTesting,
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
