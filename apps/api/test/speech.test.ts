import { app } from '../src/app.js';
import assert from 'node:assert/strict';
import http from 'node:http';

async function runSpeechGatewayTest() {
  const server = http.createServer(app);
  await new Promise<void>((resolve) => server.listen(0, resolve));
  const address = server.address();
  const port = typeof address === 'object' && address !== null ? address.port : 0;

  try {
    // 1. Health
    const healthRes = await fetch(`http://127.0.0.1:${port}/api/speech/health`);
    assert.equal(healthRes.status, 200);
    const healthData = (await healthRes.json()) as any;
    assert.equal(healthData.status, 'ok');
    assert.equal(healthData.targetRole, 'student_exclusive');
    assert.ok(healthData.capabilities.includes('stt'));

    // 2. Synthesize
    const synthRes = await fetch(`http://127.0.0.1:${port}/api/speech/synthesize`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ text: 'Assistive audio playback test', rate: 1.1 }),
    });
    assert.equal(synthRes.status, 200);
    const synthData = (await synthRes.json()) as any;
    assert.equal(synthData.success, true);
    assert.ok(synthData.audioBase64);

    // 3. Transcribe
    const transRes = await fetch(`http://127.0.0.1:${port}/api/speech/transcribe`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ language: 'en' }),
    });
    assert.equal(transRes.status, 200);
    const transData = (await transRes.json()) as any;
    assert.equal(transData.success, true);
    assert.ok(transData.text);

    // 4. Command
    const cmdRes = await fetch(`http://127.0.0.1:${port}/api/speech/command`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ transcript: 'go to assignments', context: 'student_dashboard' }),
    });
    assert.equal(cmdRes.status, 200);
    const cmdData = (await cmdRes.json()) as any;
    assert.equal(cmdData.success, true);
    assert.equal(cmdData.target, 'assignments');

    console.log('✓ Node API Speech gateway endpoints passed successfully!');
  } finally {
    server.close();
    process.exit(0);
  }
}

runSpeechGatewayTest().catch((err) => {
  console.error('✗ Speech gateway test failed:', err);
  process.exit(1);
});
