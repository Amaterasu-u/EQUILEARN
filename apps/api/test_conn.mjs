import { createClient } from '@supabase/supabase-js';

let url = process.env.SUPABASE_URL || '';
url = url.replace(/\/rest\/v1\/?$/, '').replace(/\/$/, '');
const key = process.env.SUPABASE_SERVICE_ROLE_KEY || process.env.SUPABASE_ANON_KEY;

console.log('Cleaned Supabase URL:', url);

const supabase = createClient(url, key);

async function check() {
  try {
    const { data, error } = await supabase.from('profiles').select('*').limit(1);
    if (error) {
      console.log('Query profiles returned error code:', error.code, 'message:', error.message);
    } else {
      console.log('Successfully queried profiles table! Found rows:', data);
    }
  } catch (err) {
    console.error('Exception querying Supabase:', err);
  }
}

check();
