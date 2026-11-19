import fs from 'fs';
import path from 'path';

const files = [
  'supabase/migrations/20261118000000_baseline_schema.sql',
  'supabase/migrations/20261119000001_core_profiles_and_classes.sql',
  'supabase/migrations/20261119000002_student_and_teacher_workflows.sql',
  'supabase/migrations/20261119000003_peer_and_collaboration_workflows.sql',
  'supabase/migrations/20261119000004_row_level_security.sql',
  'supabase/migrations/20261119000005_storage_and_buckets.sql',
  'supabase/seed.sql'
];

let consolidated = '-- =============================================================================\n';
consolidated += '-- EquiLearn 2.0 Consolidated Migration & Seed Script\n';
consolidated += '-- Run this once in Supabase Dashboard -> SQL Editor -> New Query -> Run\n';
consolidated += '-- =============================================================================\n\n';

for (const f of files) {
  consolidated += `-- >>> START OF ${f} <<<\n`;
  consolidated += fs.readFileSync(f, 'utf8') + '\n\n';
}

fs.writeFileSync('supabase/consolidated_migration.sql', consolidated, 'utf8');
console.log('Successfully generated supabase/consolidated_migration.sql! Size:', consolidated.length, 'bytes');
