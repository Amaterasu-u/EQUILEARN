import { app } from '../src/app.js';
import assert from 'node:assert/strict';
import http from 'node:http';

async function runHealthCheckTest() {
  const server = http.createServer(app);
  // Listen on ephemeral port (port 0)
  await new Promise<void>((resolve) => server.listen(0, resolve));
  const address = server.address();
  const port = typeof address === 'object' && address !== null ? address.port : 0;

  try {
    const res = await fetch(`http://127.0.0.1:${port}/health`);
    assert.equal(res.status, 200, 'Health endpoint should return HTTP 200');
    const data = (await res.json()) as { status: string; service: string };
    assert.equal(data.status, 'ok', 'Status property should be "ok"');
    assert.equal(data.service, 'equilearn-api', 'Service should match equilearn-api');

    // Also test root endpoint
    const rootRes = await fetch(`http://127.0.0.1:${port}/`);
    assert.equal(rootRes.status, 200, 'Root endpoint should return HTTP 200');

    // Also test favicon 204 handler
    const favRes = await fetch(`http://127.0.0.1:${port}/favicon.ico`);
    assert.equal(favRes.status, 204, 'Favicon should return HTTP 204');

    console.log('✓ Node API Health check & root endpoints passed successfully!');
  } finally {
    server.close();
    process.exit(0);
  }
}

runHealthCheckTest().catch((err) => {
  console.error('✗ Health check test failed:', err);
  process.exit(1);
});
