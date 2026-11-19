import { createClient, SupabaseClient } from '@supabase/supabase-js';

declare const __SUPABASE_URL__: string;
declare const __SUPABASE_ANON_KEY__: string;

const urlFromDefine = typeof __SUPABASE_URL__ !== 'undefined' ? __SUPABASE_URL__ : '';
const keyFromDefine = typeof __SUPABASE_ANON_KEY__ !== 'undefined' ? __SUPABASE_ANON_KEY__ : '';

const rawUrl = urlFromDefine || (import.meta.env?.VITE_SUPABASE_URL as string) || '';
const cleanUrl = rawUrl.replace(/\/rest\/v1\/?$/, '').replace(/\/$/, '');
const supabaseAnonKey = keyFromDefine || (import.meta.env?.VITE_SUPABASE_ANON_KEY as string) || '';

export const isSupabaseConfigured =
  Boolean(cleanUrl) &&
  Boolean(supabaseAnonKey) &&
  !cleanUrl.includes('your-project') &&
  !supabaseAnonKey.includes('your-anon');

export const supabase: SupabaseClient | null = isSupabaseConfigured
  ? createClient(cleanUrl, supabaseAnonKey, {
      auth: {
        persistSession: true,
        autoRefreshToken: true,
        detectSessionInUrl: true,
      },
      realtime: {
        params: {
          eventsPerSecond: 10,
        },
      },
    })
  : null;
