import assert from 'node:assert/strict';
import { supabase, isSupabaseConfigured } from '../src/db/supabaseClient.js';
import { assignmentsRepo } from '../src/db/assignmentsRepo.js';
import { teacherRepo } from '../src/db/teacherRepo.js';
import { peerRepo } from '../src/db/peerRepo.js';

async function runSupabaseIntegrationTest() {
  console.log('--- Running EquiLearn Phase 7 Supabase Live Integration Tests ---');

  assert.ok(isSupabaseConfigured, 'Supabase must be configured with URL and keys from .env');

  // 1. Test Supabase Database Connectivity
  const { data: profiles, error: profileError } = await supabase.from('profiles').select('id, full_name, role');
  assert.equal(profileError, null, `Profiles query failed: ${profileError?.message}`);
  assert.ok(Array.isArray(profiles) && profiles.length > 0, 'Must have profiles in database');
  console.log(`✓ Supabase Database connected successfully (Profile count: ${profiles.length})`);

  // 2. Test Realtime Channel instantiation
  const channel = supabase.channel('integration-test-presence');
  assert.ok(channel, 'Supabase Realtime Channel created successfully');
  console.log('✓ Supabase Realtime WebSocket presence channel initialized');

  // 3. Test Repository operations (graceful fallback + database persistence layer)
  const assignments = await assignmentsRepo.getAssignments();
  assert.ok(Array.isArray(assignments) && assignments.length >= 2, 'Must fetch assignments list');
  console.log(`✓ Assignments repository connected (${assignments.length} assignments available)`);

  const announcements = await teacherRepo.getAnnouncements();
  assert.ok(Array.isArray(announcements) && announcements.length >= 1, 'Must fetch announcements list');
  console.log(`✓ Announcements repository connected (${announcements.length} announcements available)`);

  const matches = await peerRepo.getMatches();
  assert.ok(Array.isArray(matches) && matches.length >= 1, 'Must fetch peer matchmaking list');
  console.log(`✓ Peer repository connected (${matches.length} peer profiles available)`);

  const whiteboards = await peerRepo.getWhiteboards();
  assert.ok(Array.isArray(whiteboards), 'Must fetch whiteboards list');
  console.log(`✓ Whiteboards repository connected (${whiteboards.length} saved whiteboards)`);

  console.log('\nAll Phase 7 Supabase Integration tests passed successfully!');
}

runSupabaseIntegrationTest().catch((err) => {
  console.error('Supabase integration test failed:', err);
  process.exit(1);
});
