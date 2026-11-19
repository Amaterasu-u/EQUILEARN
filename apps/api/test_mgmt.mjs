const key = process.env.SUPABASE_SERVICE_ROLE_KEY;
const projectRef = 'awphjtwxjqjkglzrqkjk';

async function testManagement() {
  const endpoints = [
    `https://api.supabase.com/v1/projects/${projectRef}/database/query`,
    `https://api.supabase.com/v1/projects/${projectRef}/sql`,
    `https://${projectRef}.supabase.co/database/query`,
    `https://${projectRef}.supabase.co/rest/v1/rpc`
  ];
  for (const ep of endpoints) {
    try {
      const res = await fetch(ep, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${key}`,
          'apikey': key
        },
        body: JSON.stringify({ query: 'SELECT 1;' })
      });
      console.log(ep, 'status:', res.status);
      const txt = await res.text();
      console.log('body:', txt.substring(0, 150));
    } catch (e) {
      console.log(ep, 'failed:', e.message);
    }
  }
}

testManagement();
