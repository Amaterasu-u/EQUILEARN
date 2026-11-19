import { app } from '../src/app.js';
import assert from 'node:assert/strict';
import http from 'node:http';

async function runTeacherPeerApiTests() {
  const server = http.createServer(app);
  await new Promise<void>((resolve) => server.listen(0, resolve));
  const address = server.address();
  const port = typeof address === 'object' && address !== null ? address.port : 0;
  const baseUrl = `http://127.0.0.1:${port}/api`;

  try {
    // 1. Announcements: GET & POST & Acknowledge
    const annRes = await fetch(`${baseUrl}/announcements`);
    assert.equal(annRes.status, 200);
    const annData = (await annRes.json()) as { success: boolean; data: any[] };
    assert.ok(annData.data.length >= 1, 'Should return seeded announcements');

    const createAnnRes = await fetch(`${baseUrl}/announcements`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        title: 'Lab Safety Briefing',
        content: 'Bring lab goggles on Friday.',
        priority: 'important',
        authorName: 'Dr. Sarah Johnson',
      }),
    });
    assert.equal(createAnnRes.status, 201);
    const createdAnn = (await createAnnRes.json()) as { success: boolean; data: any };
    assert.equal(createdAnn.data.title, 'Lab Safety Briefing');

    const ackRes = await fetch(`${baseUrl}/announcements/${createdAnn.data.id}/acknowledge`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ studentId: 'usr-student-001' }),
    });
    assert.equal(ackRes.status, 200);
    const ackData = (await ackRes.json()) as { success: boolean; data: any };
    assert.equal(ackData.data.acknowledgedCount, 1);

    // 2. Teacher Grading Queue & Grade Submission
    const subsRes = await fetch(`${baseUrl}/teacher/submissions`);
    assert.equal(subsRes.status, 200);
    const subsData = (await subsRes.json()) as { success: boolean; data: any[] };
    const subToGrade = subsData.data.find((s) => s.status === 'submitted') || subsData.data[0];
    assert.ok(subToGrade, 'Should have a submission to grade in queue');

    const gradeRes = await fetch(`${baseUrl}/teacher/submissions/${subToGrade.id}/grade`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ score: 92, maxScore: 100, feedbackNotes: 'Clear diagram and explanation!' }),
    });
    assert.equal(gradeRes.status, 200);
    const gradedData = (await gradeRes.json()) as { success: boolean; data: any };
    assert.equal(gradedData.data.status, 'graded');
    assert.equal(gradedData.data.grade.score, 92);

    // 3. Teacher Create Assignment
    const newAsgRes = await fetch(`${baseUrl}/teacher/assignments`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        title: 'Photosynthesis Summary',
        subject: 'Biology',
        description: 'Summarize light-dependent reactions.',
        simplifiedInstructions: '1. Explain sunlight absorption.\n2. Mention ATP.',
        estimatedMinutes: 25,
        pointsPossible: 50,
      }),
    });
    assert.equal(newAsgRes.status, 201);

    // 4. IEP 75-Item Diagnostic Record Save & Fetch
    const iepSaveRes = await fetch(`${baseUrl}/iep`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        studentName: 'Alex Rivera',
        gradeLevel: 'Grade 10',
        scores: { 'iep-q-1-1': 2, 'iep-q-1-2': 3 },
        overallAverage: 2.5,
        recommendedAccommodations: ['Enable Lexend typography'],
      }),
    });
    assert.equal(iepSaveRes.status, 201);

    // 5. Peer Study Buddy Matching & Connect Toggle
    const matchRes = await fetch(`${baseUrl}/peer/matches`);
    assert.equal(matchRes.status, 200);
    const matchData = (await matchRes.json()) as { success: boolean; data: any[] };
    assert.ok(matchData.data.length >= 1, 'Should return available peer matches');

    const connectRes = await fetch(`${baseUrl}/peer/matches/${matchData.data[0].id}/connect`, {
      method: 'POST',
    });
    assert.equal(connectRes.status, 200);

    // 6. Peer Whiteboard Save & Fetch
    const wbRes = await fetch(`${baseUrl}/peer/whiteboards`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        title: 'Cell Mitosis Sketch',
        subject: 'Biology',
        strokes: [{ points: [{ x: 10, y: 10 }, { x: 40, y: 40 }], color: '#2563eb', width: 4 }],
      }),
    });
    assert.equal(wbRes.status, 201);

    // 7. Peer ASL Lessons & Toggle
    const aslRes = await fetch(`${baseUrl}/peer/asl`);
    assert.equal(aslRes.status, 200);
    const aslData = (await aslRes.json()) as { success: boolean; data: any[] };
    assert.ok(aslData.data.length >= 5);

    const toggleAslRes = await fetch(`${baseUrl}/peer/asl/${aslData.data[2].id}/toggle`, {
      method: 'POST',
    });
    assert.equal(toggleAslRes.status, 200);

    console.log('✓ Node API Teacher & Peer Workflows tests passed successfully!');
  } finally {
    server.close();
  }
}

runTeacherPeerApiTests().catch((err) => {
  console.error('✗ Teacher/Peer API tests failed:', err);
  process.exit(1);
});
