import assert from 'node:assert';
import { LEGACY_SECURITY_QUESTIONS } from '@equilearn/contracts';

// In Node.js environment, ensure window.crypto maps to globalThis.crypto
if (typeof window === 'undefined') {
  (globalThis as unknown as { window: { crypto: Crypto } }).window = {
    crypto: globalThis.crypto,
  };
}

import { normalizeAnswer, hashSecurityAnswer, verifySecurityAnswer } from '../src/lib/securityQuestions.js';

async function runTests() {
  console.log('--- Running EquiLearn Phase 3 Authentication & Security Questions Tests ---');

  // Test 1: Security questions list
  assert.strictEqual(LEGACY_SECURITY_QUESTIONS.length, 5, 'Should have 5 legacy security questions');
  assert.ok(
    LEGACY_SECURITY_QUESTIONS.some((q) => q.id === 'pet'),
    'Should include pet question'
  );
  console.log('✓ Legacy security questions correctly loaded and structured');

  // Test 2: Answer normalization for dyslexic learners
  assert.strictEqual(normalizeAnswer('  Fluffy  '), 'fluffy', 'Trims and lowercases');
  assert.strictEqual(normalizeAnswer('Golden   Retriever'), 'golden retriever', 'Collapses whitespace');
  console.log('✓ Answer normalization handles casing and irregular spacing');

  // Test 3: Salting & Hashing with Web Crypto
  const answer = 'Fluffy';
  const { salt, answerHash } = await hashSecurityAnswer(answer);
  assert.ok(salt.length >= 32, 'Salt should be at least 32 hex chars');
  assert.ok(answerHash.length === 64, 'SHA-256 hash should be 64 hex chars');

  // Test 4: Verification matches irrespective of case
  const matchUpper = await verifySecurityAnswer('FLUFFY', salt, answerHash);
  assert.strictEqual(matchUpper, true, 'Verification should match uppercase');

  const matchLower = await verifySecurityAnswer('fluffy', salt, answerHash);
  assert.strictEqual(matchLower, true, 'Verification should match lowercase');

  const matchWrong = await verifySecurityAnswer('spot', salt, answerHash);
  assert.strictEqual(matchWrong, false, 'Verification should fail for incorrect answer');
  console.log('✓ Cryptographic salted hash verification succeeded for dyslexic answers');

  // Test 5: Verify pre-seeded demo student security question
  const demoSalt = 'salt_alex_001';
  const demoExpectedHash = '29980028a8bef6094a5136a5108b98aaa5f73a2940518c9e4422583ff2de630c';
  const demoVerified = await verifySecurityAnswer('fluffy', demoSalt, demoExpectedHash);
  assert.strictEqual(demoVerified, true, 'Pre-seeded demo security answer for Alex verified');
  console.log('✓ Pre-seeded demo account security question verified');

  console.log('\nAll Phase 3 Authentication & Security Question tests passed!');
}

runTests().catch((err) => {
  console.error('Test failure:', err);
  process.exit(1);
});
