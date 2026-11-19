import assert from 'node:assert/strict';
import { IEP_75_QUESTIONS, computeIEPSynthesis } from '../src/data/iepDiagnostic75.js';
import { teacherService } from '../src/services/teacherService.js';
import { peerService } from '../src/services/peerService.js';

async function runTeacherPeerWebTests() {
  console.log('--- Running EquiLearn Phase 5 Teacher & Peer Workflows Tests ---');

  // 1. Verify 75-item IEP diagnostic bank structure
  assert.equal(IEP_75_QUESTIONS.length, 75, 'IEP diagnostic matrix must contain exactly 75 items');

  // 2. Verify IEP synthesis calculation & accommodations
  const lowReadingScores: Record<string, number> = {};
  for (const q of IEP_75_QUESTIONS) {
    lowReadingScores[q.id] = q.domain === 'reading_phonological' ? 2 : 4;
  }
  const synthesis = computeIEPSynthesis(lowReadingScores);
  assert.equal(synthesis.domainSummaries.length, 5);
  const readingSummary = synthesis.domainSummaries.find((d) => d.domain === 'reading_phonological');
  assert.equal(readingSummary?.averageScore, 2);
  assert.ok(
    synthesis.recommendedAccommodations.some((r) => r.includes('Lexend/OpenDyslexic')),
    'Should recommend dyslexia typography & TTS when reading_phonological < 3.4'
  );
  console.log('✓ 75-item IEP diagnostic bank and synthesis verified');

  // 3. Teacher Service offline fallback tests
  const announcements = await teacherService.getAnnouncements();
  assert.ok(announcements.length >= 1, 'Should load announcements');

  const createdAnn = await teacherService.createAnnouncement({
    title: 'Phase 5 Test Announcement',
    content: 'Testing broadcast flow.',
    priority: 'normal',
    authorName: 'Dr. Sarah Johnson',
  });
  assert.equal(createdAnn.title, 'Phase 5 Test Announcement');
  console.log('✓ Teacher announcements service verified');

  // 4. Peer Service offline fallback tests
  const matches = await peerService.getMatches();
  assert.ok(matches.length >= 1, 'Should load peer matches');

  const wb = await peerService.saveWhiteboard({
    title: 'Geometry Proof Diagram',
    subject: 'Mathematics',
    strokes: [{ points: [{ x: 0, y: 0 }, { x: 50, y: 50 }], color: '#1e293b', width: 4 }],
  });
  assert.equal(wb.title, 'Geometry Proof Diagram');

  const asl = await peerService.getASLLessons();
  assert.ok(asl.length >= 1, 'Should load ASL lessons');
  console.log('✓ Peer matchmaking, whiteboard, and ASL services verified');

  console.log('\nAll Phase 5 Teacher & Peer Workflows tests passed!');
}

runTeacherPeerWebTests().catch((err) => {
  console.error('Phase 5 tests failed:', err);
  process.exit(1);
});
