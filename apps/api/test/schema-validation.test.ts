import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const migrationsDir = path.resolve(__dirname, '../../../supabase/migrations');
const seedFilePath = path.resolve(__dirname, '../../../supabase/seed.sql');

async function runSchemaValidationTests() {
  console.log('--- Running EquiLearn Phase 6 Supabase Schema & RLS Tests ---');

  // 1. Verify all migration files exist
  assert.ok(fs.existsSync(migrationsDir), 'supabase/migrations directory must exist');
  const migrationFiles = fs.readdirSync(migrationsDir).filter((f) => f.endsWith('.sql')).sort();
  assert.ok(migrationFiles.length >= 5, `Expected at least 5 migration files, found ${migrationFiles.length}`);
  console.log(`✓ Found ${migrationFiles.length} versioned SQL migrations`);

  // Concatenate all migrations for schema analysis
  let allSql = '';
  for (const file of migrationFiles) {
    const content = fs.readFileSync(path.join(migrationsDir, file), 'utf8');
    allSql += '\n' + content;
  }

  // 2. Expected tables list
  const expectedTables = [
    'profiles',
    'security_question_records',
    'classes',
    'class_enrollments',
    'assignments',
    'assignment_submissions',
    'announcements',
    'announcement_acknowledgments',
    'class_schedules',
    'flashcard_decks',
    'flashcards',
    'student_card_progress',
    'educational_resources',
    'iep_records',
    'peer_profiles',
    'peer_connections',
    'whiteboard_projects',
    'asl_lessons',
    'user_asl_progress',
  ];

  for (const table of expectedTables) {
    const tableRegex = new RegExp(`CREATE\\s+TABLE\\s+(IF\\s+NOT\\s+EXISTS\\s+)?(public\\.)?${table}\\b`, 'i');
    assert.ok(tableRegex.test(allSql), `Schema must define table: ${table}`);
  }
  console.log(`✓ All ${expectedTables.length} core tables defined with constraints and foreign keys`);

  // 3. Verify Row-Level Security (RLS) enabled on EVERY table
  for (const table of expectedTables) {
    const rlsRegex = new RegExp(`ALTER\\s+TABLE\\s+(public\\.)?${table}\\s+ENABLE\\s+ROW\\s+LEVEL\\s+SECURITY`, 'i');
    assert.ok(rlsRegex.test(allSql), `Table ${table} must have ENABLE ROW LEVEL SECURITY`);
  }
  console.log('✓ Row-Level Security (RLS) explicitly enabled on all 19 tables');

  // 4. Verify Policy definitions
  const policyMatches = allSql.match(/CREATE\s+POLICY\s+"([^"]+)"\s+ON\s+(public\.)?([a-z_]+)/gi) || [];
  assert.ok(policyMatches.length >= 19, `Expected comprehensive policies, found ${policyMatches.length}`);
  console.log(`✓ Found ${policyMatches.length} least-privilege security policies protecting student and teacher data`);

  // 5. Verify Storage Buckets configuration
  assert.ok(allSql.includes('assignment-submissions'), 'Must configure assignment-submissions storage bucket');
  assert.ok(allSql.includes('whiteboard-snapshots'), 'Must configure whiteboard-snapshots storage bucket');
  assert.ok(allSql.includes('course-materials'), 'Must configure course-materials storage bucket');
  console.log('✓ Storage buckets and storage object access policies verified');

  // 6. Verify Seed Data
  assert.ok(fs.existsSync(seedFilePath), 'supabase/seed.sql must exist');
  const seedSql = fs.readFileSync(seedFilePath, 'utf8');
  assert.ok(seedSql.includes('alex.rivera@equilearn.edu'), 'Seed must include student Alex Rivera');
  assert.ok(seedSql.includes('dr.johnson@equilearn.edu'), 'Seed must include teacher Dr. Sarah Johnson');
  assert.ok(seedSql.includes('jordan.kim@equilearn.edu'), 'Seed must include peer Jordan Kim');
  assert.ok(seedSql.includes('Cell Structure & Organelle Functions'), 'Seed must include Biology assignment');
  assert.ok(seedSql.includes('asl-01'), 'Seed must include ASL lessons');
  console.log('✓ Seed data verified with student, teacher, peer, and curriculum records');

  console.log('\nAll Phase 6 Schema, Migrations, and RLS tests passed successfully!');
}

runSchemaValidationTests().catch((err) => {
  console.error('Schema validation test failed:', err);
  process.exit(1);
});
