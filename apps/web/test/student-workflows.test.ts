import assert from 'node:assert/strict';
import { studentService } from '../src/services/studentService.js';

// Polyfill minimal localStorage for Node test runner
const memoryStore: Record<string, string> = {};
(globalThis as any).localStorage = {
  getItem: (k: string) => memoryStore[k] || null,
  setItem: (k: string, v: string) => {
    memoryStore[k] = v;
  },
  removeItem: (k: string) => {
    delete memoryStore[k];
  },
  clear: () => {
    for (const key of Object.keys(memoryStore)) delete memoryStore[key];
  },
};

async function runStudentWorkflowTests() {
  console.log('--- Running EquiLearn Phase 4 Student Workflows Tests ---');

  // Test 1: Fetch assignments
  const assignments = await studentService.getAssignments();
  assert.ok(Array.isArray(assignments), 'Assignments should be an array');
  assert.ok(assignments.length >= 3, 'Should contain at least 3 assignments');
  console.log('✓ Initial assignments loaded successfully');

  // Test 2: Check assignment properties (instructions, simplified steps, materials)
  const bio =
    assignments.find((a) => a.title.includes('Cell Structure')) ||
    assignments.find((a) => a.subject === 'Biology');
  assert.ok(bio, 'Biology assignment must exist');
  assert.ok(bio.simplifiedInstructions, 'Must have simplified instructions for dyslexia support');
  assert.ok(bio.materials, 'Must have attached materials array');
  console.log('✓ Assignment structure and dyslexia step simplification verified');

  // Test 3: Vertical Slice - Submit work for Biology assignment
  const submission = await studentService.submitAssignment({
    assignmentId: bio.id,
    studentId: 'usr-student-001',
    studentName: 'Alex Rivera',
    submissionType: 'mixed',
    textContent: 'Mitochondria produce ATP, while ribosomes synthesize proteins from amino acids.',
    fileAttachment: {
      name: 'Biology_Cell_Diagram.pdf',
      sizeBytes: 1024 * 350,
      type: 'application/pdf',
    },
    audioTranscript: 'Voice note: I have also drawn the chloroplasts for plant cells.',
  });

  assert.equal(submission.assignmentId, bio.id);
  assert.equal(submission.studentId, 'usr-student-001');
  assert.equal(submission.status, 'submitted');
  assert.ok(submission.fileAttachment?.name.includes('Cell_Diagram'));
  console.log('✓ Multi-modal work submission (text + PDF + audio note) succeeded');

  // Test 4: Retrieve saved submission
  const retrievedSub = await studentService.getSubmissionForAssignment(bio.id, 'usr-student-001');
  assert.ok(retrievedSub, 'Should be able to retrieve submitted work');
  assert.equal(retrievedSub.assignmentId, bio.id);
  assert.equal(retrievedSub.fileAttachment?.name, 'Biology_Cell_Diagram.pdf');
  console.log('✓ Submitted work retrieval and persistence verified');

  // Test 5: Verify assignment status updated to 'submitted'
  const updatedAssignments = await studentService.getAssignments();
  const updatedBio = updatedAssignments.find((a) => a.id === bio.id);
  assert.equal(updatedBio?.status, 'submitted', 'Assignment status must reflect submitted');
  console.log('✓ Assignment status lifecycle update verified');

  // Test 6: Class Routine & Schedule
  const schedule = await studentService.getClassSchedule();
  assert.ok(Array.isArray(schedule), 'Schedule must be an array');
  assert.ok(schedule.length >= 5, 'Should have classes throughout the week');
  assert.ok(schedule.some((s) => s.dayOfWeek === 'Monday'), 'Monday classes must exist');
  console.log('✓ Class routine schedule loaded with room and time slots');

  // Test 7: Spaced-repetition Flashcards & Mastery Tracking
  const decks = await studentService.getFlashcardDecks();
  assert.ok(decks.length >= 2, 'Should have at least 2 decks');
  const firstDeck = decks[0];
  const firstCard = firstDeck.cards[0];
  const initialMastery = firstCard.mastered;

  await studentService.toggleCardMastery(firstDeck.id, firstCard.id);
  const updatedDecks = await studentService.getFlashcardDecks();
  const updatedCard = updatedDecks[0].cards.find((c) => c.id === firstCard.id);
  assert.equal(updatedCard?.mastered, !initialMastery, 'Mastery state should toggle');
  console.log('✓ Spaced repetition flashcards and mastery toggle verified');

  // Test 8: Educational Resources
  const resources = await studentService.getEducationalResources();
  assert.ok(resources.length >= 3, 'Educational resources hub must be populated');
  assert.ok(resources.some((r) => r.category === 'interactive'), 'Interactive 3D resource exists');
  console.log('✓ Curated educational learning resources verified');

  console.log('\nAll Phase 4 Student Workflows tests passed successfully!');
}

runStudentWorkflowTests().catch((err) => {
  console.error('✗ Student Workflow tests failed:', err);
  process.exit(1);
});
