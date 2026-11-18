import { app } from '../src/app.js';
import assert from 'node:assert/strict';
import http from 'node:http';

async function runStudentApiTests() {
  const server = http.createServer(app);
  await new Promise<void>((resolve) => server.listen(0, resolve));
  const address = server.address();
  const port = typeof address === 'object' && address !== null ? address.port : 0;
  const baseUrl = `http://127.0.0.1:${port}/api`;

  try {
    // 1. GET /api/assignments
    const asgRes = await fetch(`${baseUrl}/assignments`);
    assert.equal(asgRes.status, 200, 'Assignments endpoint should return HTTP 200');
    const asgData = (await asgRes.json()) as { success: boolean; data: any[] };
    assert.equal(asgData.success, true);
    assert.ok(asgData.data.length >= 2, 'Should return at least 2 seeded assignments');

    // 2. GET /api/assignments/:id
    const singleRes = await fetch(`${baseUrl}/assignments/asg-001`);
    assert.equal(singleRes.status, 200);
    const singleData = (await singleRes.json()) as { success: boolean; data: any };
    assert.equal(singleData.data.id, 'asg-001');
    assert.equal(singleData.data.subject, 'Biology');

    // 3. POST /api/submissions (valid work submission)
    const subRes = await fetch(`${baseUrl}/submissions`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        assignmentId: 'asg-001',
        studentId: 'usr-student-001',
        studentName: 'Alex Rivera',
        submissionType: 'mixed',
        textContent: 'Plant cells contain chloroplasts and cell walls which animal cells lack.',
        fileAttachment: {
          name: 'Cell_Diagram_Submission.pdf',
          sizeBytes: 245000,
          type: 'application/pdf',
        },
      }),
    });
    assert.equal(subRes.status, 201, 'Submission should return HTTP 201 Created');
    const subData = (await subRes.json()) as { success: boolean; data: any };
    assert.equal(subData.success, true);
    assert.equal(subData.data.assignmentId, 'asg-001');
    assert.equal(subData.data.status, 'submitted');

    // 4. GET /api/submissions/usr-student-001
    const getSubsRes = await fetch(`${baseUrl}/submissions/usr-student-001`);
    assert.equal(getSubsRes.status, 200);
    const getSubsData = (await getSubsRes.json()) as { success: boolean; data: any[] };
    assert.ok(getSubsData.data.length >= 2, 'Student should have at least 2 submissions now');

    // 5. GET /api/schedule
    const schedRes = await fetch(`${baseUrl}/schedule`);
    assert.equal(schedRes.status, 200);
    const schedData = (await schedRes.json()) as { success: boolean; data: any[] };
    assert.ok(schedData.data.length >= 4, 'Schedule should have classes across the week');

    // 6. GET /api/flashcards
    const flashRes = await fetch(`${baseUrl}/flashcards`);
    assert.equal(flashRes.status, 200);
    const flashData = (await flashRes.json()) as { success: boolean; data: any[] };
    assert.ok(flashData.data.length >= 2, 'Should provide at least 2 flashcard decks');

    // 7. GET /api/resources
    const resRes = await fetch(`${baseUrl}/resources`);
    assert.equal(resRes.status, 200);
    const resData = (await resRes.json()) as { success: boolean; data: any[] };
    assert.ok(resData.data.length >= 3, 'Should provide educational resources');

    console.log('✓ Node API Student Workflows & Assignments tests passed successfully!');
  } finally {
    server.close();
  }
}

runStudentApiTests().catch((err) => {
  console.error('✗ Student API tests failed:', err);
  process.exit(1);
});
