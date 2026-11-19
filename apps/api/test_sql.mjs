let url = process.env.SUPABASE_URL || '';
url = url.replace(/\/rest\/v1\/?$/, '').replace(/\/$/, '');
const key = process.env.SUPABASE_SERVICE_ROLE_KEY || process.env.SUPABASE_ANON_KEY;

async function testSql() {
  // Try calling /pg/query endpoint
  const res = await fetch(`${url}/pg/query`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'apikey': key,
      'Authorization': `Bearer ${key}`
    },
    body: JSON.stringify({ query: 'SELECT 1;' })
  });
  console.log('Response /pg/query status:', res.status);
  const text = await res.text();
  console.log('Response text:', text.substring(0, 200));
}

testSql();
