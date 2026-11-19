import { createClient } from '@supabase/supabase-js';

let url = process.env.SUPABASE_URL || '';
url = url.replace(/\/rest\/v1\/?$/, '').replace(/\/$/, '');
const serviceKey = process.env.SUPABASE_SERVICE_ROLE_KEY;

const supabase = createClient(url, serviceKey);

async function testAuth() {
  console.log('Testing Supabase Auth with service role key...');
  const { data, error } = await supabase.auth.admin.listUsers();
  if (error) {
    console.log('listUsers error:', error.message);
  } else {
    console.log('listUsers success! Found users count:', data.users.length);
  }
}

testAuth();
