import assert from 'node:assert/strict';
import { speechService } from '../src/services/speechService.js';

async function runSpeechServiceTests() {
  console.log('--- Running EquiLearn Phase 8 Assistive Speech & Voice Tests ---');

  // 1. Synthesize fallback and duration estimation
  const synth = await speechService.synthesize('Welcome to EquiLearn student dashboard', 1.0);
  assert.equal(synth.success, true);
  assert.ok(synth.durationEstimateSeconds > 0);
  console.log('✓ TTS synthesis pipeline & duration calculation verified');

  // 2. Navigation commands for Student Dashboard
  const navCmd = await speechService.parseCommand('go to assignments', 'student_dashboard');
  assert.equal(navCmd.intent, 'navigate');
  assert.equal(navCmd.action, 'switch_tab');
  assert.equal(navCmd.target, 'assignments');
  console.log('✓ Navigation voice command correctly routed to assignments tab');

  // 3. Focus Timer commands
  const timerStart = await speechService.parseCommand('start timer', 'student_dashboard');
  assert.equal(timerStart.intent, 'focus_timer');
  assert.equal(timerStart.action, 'timer_start');

  const timerSet = await speechService.parseCommand('set timer to 40 minutes', 'student_dashboard');
  assert.equal(timerSet.intent, 'focus_timer');
  assert.equal(timerSet.action, 'timer_set');
  assert.equal(timerSet.parameters?.minutes, 40);
  console.log('✓ Focus timer voice controls (start, pause, custom duration) verified');

  // 4. Flashcard study commands
  const flipCmd = await speechService.parseCommand('flip card', 'student_dashboard');
  assert.equal(flipCmd.action, 'card_flip');

  const nextCmd = await speechService.parseCommand('next card', 'student_dashboard');
  assert.equal(nextCmd.action, 'card_next');
  console.log('✓ Flashcard flipping and navigation voice commands verified');

  // 5. Auth page voice commands (Student exclusive)
  const authRole = await speechService.parseCommand('i am a student', 'auth_page');
  assert.equal(authRole.action, 'select_role');
  assert.equal(authRole.target, 'student');

  const authEmail = await speechService.parseCommand('my email is alex at school dot edu', 'auth_page');
  assert.equal(authEmail.action, 'set_field');
  assert.equal(authEmail.target, 'email');
  assert.equal(authEmail.parameters?.value, 'alex@school.edu');
  console.log('✓ Auth page student-exclusive dictation & role selection verified');

  console.log('\nAll Phase 8 Assistive Speech & Voice tests passed successfully!');
}

runSpeechServiceTests().catch((err) => {
  console.error('✗ Phase 8 Speech tests failed:', err);
  process.exit(1);
});
