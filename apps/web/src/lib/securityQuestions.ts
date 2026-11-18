import { LEGACY_SECURITY_QUESTIONS, SecurityQuestionRecord } from '@equilearn/contracts';

/**
 * Normalizes an answer string for robust comparison:
 * Trims whitespace, collapses internal spaces, and converts to lowercase.
 * This is crucial for dyslexic learners to avoid false rejection due to capitalization.
 */
export function normalizeAnswer(answer: string): string {
  return answer.trim().toLowerCase().replace(/\s+/g, ' ');
}

/**
 * Generates a random cryptographic salt hex string
 */
export function generateSalt(): string {
  const bytes = new Uint8Array(16);
  window.crypto.getRandomValues(bytes);
  return Array.from(bytes)
    .map((b) => b.toString(16).padStart(2, '0'))
    .join('');
}

/**
 * Computes a salted SHA-256 hash using the native Web Crypto API
 */
export async function hashSecurityAnswer(
  answer: string,
  existingSalt?: string
): Promise<{ salt: string; answerHash: string }> {
  const salt = existingSalt || generateSalt();
  const normalized = normalizeAnswer(answer);
  const data = new TextEncoder().encode(`${salt}:${normalized}`);
  const hashBuffer = await window.crypto.subtle.digest('SHA-256', data);
  const hashArray = Array.from(new Uint8Array(hashBuffer));
  const answerHash = hashArray.map((b) => b.toString(16).padStart(2, '0')).join('');

  return { salt, answerHash };
}

/**
 * Verifies a student's answer against a stored salted hash
 */
export async function verifySecurityAnswer(
  providedAnswer: string,
  salt: string,
  expectedHash: string
): Promise<boolean> {
  const { answerHash } = await hashSecurityAnswer(providedAnswer, salt);
  return answerHash === expectedHash;
}

export { LEGACY_SECURITY_QUESTIONS };
export type { SecurityQuestionRecord };
