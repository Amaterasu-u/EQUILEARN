/**
 * Passkey / WebAuthn Utility for EquiLearn
 * Designed to provide friction-free, passwordless authentication for dyslexic learners
 */

export function isPasskeySupported(): boolean {
  return typeof window !== 'undefined' && window.PublicKeyCredential !== undefined;
}

export interface StoredPasskeyCredential {
  id: string;
  rawIdBase64: string;
  userEmail: string;
  createdAt: string;
}

const PASSKEY_STORAGE_KEY = 'equilearn_passkeys_registry_v1';

export function getStoredPasskeys(): StoredPasskeyCredential[] {
  try {
    const raw = localStorage.getItem(PASSKEY_STORAGE_KEY);
    return raw ? JSON.parse(raw) : [];
  } catch {
    return [];
  }
}

export function saveStoredPasskey(cred: StoredPasskeyCredential): void {
  const current = getStoredPasskeys().filter((p) => p.userEmail !== cred.userEmail);
  current.push(cred);
  localStorage.setItem(PASSKEY_STORAGE_KEY, JSON.stringify(current));
}

function bufferToBase64(buffer: ArrayBuffer): string {
  const bytes = new Uint8Array(buffer);
  let binary = '';
  for (let i = 0; i < bytes.byteLength; i++) {
    binary += String.fromCharCode(bytes[i]);
  }
  return window.btoa(binary);
}

/**
 * Creates a new Passkey credential on the local device
 */
export async function createPasskeyCredential(user: {
  id: string;
  email: string;
  fullName: string;
}): Promise<StoredPasskeyCredential> {
  if (!isPasskeySupported()) {
    throw new Error('Passkeys are not supported on this browser or device.');
  }

  const challenge = new Uint8Array(32);
  window.crypto.getRandomValues(challenge);

  const userIdBuffer = new TextEncoder().encode(user.id);

  const creationOptions: CredentialCreationOptions = {
    publicKey: {
      challenge,
      rp: {
        name: 'EquiLearn Inclusive Platform',
        id: window.location.hostname || 'localhost',
      },
      user: {
        id: userIdBuffer,
        name: user.email,
        displayName: user.fullName,
      },
      pubKeyCredParams: [
        { alg: -7, type: 'public-key' }, // ES256
        { alg: -257, type: 'public-key' }, // RS256
      ],
      authenticatorSelection: {
        authenticatorAttachment: 'platform',
        userVerification: 'preferred',
        residentKey: 'preferred',
      },
      timeout: 60000,
    },
  };

  const credential = (await navigator.credentials.create(creationOptions)) as PublicKeyCredential;
  if (!credential) {
    throw new Error('Passkey creation was canceled or timed out.');
  }

  const stored: StoredPasskeyCredential = {
    id: credential.id,
    rawIdBase64: bufferToBase64(credential.rawId),
    userEmail: user.email,
    createdAt: new Date().toISOString(),
  };

  saveStoredPasskey(stored);
  return stored;
}

/**
 * Authenticates with an existing Passkey credential
 */
export async function authenticatePasskey(userEmail?: string): Promise<{ success: boolean; email: string }> {
  if (!isPasskeySupported()) {
    throw new Error('Passkeys are not supported on this device.');
  }

  const storedKeys = getStoredPasskeys();
  if (storedKeys.length === 0) {
    throw new Error('No Passkey registered on this device yet. Please sign in with email first.');
  }

  const targetKey = userEmail ? storedKeys.find((k) => k.userEmail.toLowerCase() === userEmail.toLowerCase()) : storedKeys[0];

  if (userEmail && !targetKey) {
    throw new Error(`No Passkey found for ${userEmail}. Please sign in with password to set one up.`);
  }

  const challenge = new Uint8Array(32);
  window.crypto.getRandomValues(challenge);

  const requestOptions: CredentialRequestOptions = {
    publicKey: {
      challenge,
      timeout: 60000,
      userVerification: 'preferred',
    },
  };

  const assertion = (await navigator.credentials.get(requestOptions)) as PublicKeyCredential;
  if (!assertion) {
    throw new Error('Passkey verification was canceled.');
  }

  const matched = storedKeys.find((k) => k.id === assertion.id) || targetKey;
  return {
    success: true,
    email: matched ? matched.userEmail : userEmail || 'student@equilearn.edu',
  };
}
