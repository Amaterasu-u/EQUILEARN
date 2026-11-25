import { useEffect, useState } from 'react';
import type { RealtimeChannel } from '@supabase/supabase-js';
import { supabase, isSupabaseConfigured } from '../lib/supabaseClient';
import { useAuth } from '../context/AuthContext';

export interface OnlinePresenceUser {
  userId: string;
  fullName: string;
  role: string;
  onlineAt: string;
}

// supabase.channel() returns the SAME channel object for a topic, and adding listeners to a
// channel that is already subscribed throws. Several components (e.g. AppShell and
// StudyBuddyView on the Peer dashboard) use this hook at once, so they share one channel here
// instead of each creating their own — otherwise the second one crashes the whole page.
let sharedChannel: RealtimeChannel | null = null;
let refCount = 0;
let generation = 0;
let pendingRemoval: Promise<unknown> = Promise.resolve();
let latestUsers: OnlinePresenceUser[] = [];
const listeners = new Set<(users: OnlinePresenceUser[]) => void>();

function publish(users: OnlinePresenceUser[]) {
  latestUsers = users;
  listeners.forEach((listener) => listener(users));
}

function connect(currentUser: { id: string; fullName: string; role: string }) {
  const myGeneration = ++generation;

  // Wait for any previous channel to finish leaving so we get a fresh channel object.
  pendingRemoval.then(() => {
    if (myGeneration !== generation || refCount === 0) return;
    try {
      const channel = supabase.channel('online-learners', {
        config: {
          presence: {
            key: currentUser.id,
          },
        },
      });

      channel
        .on('presence', { event: 'sync' }, () => {
          const state = channel.presenceState();
          const active: OnlinePresenceUser[] = [];
          for (const key of Object.keys(state)) {
            const presences = state[key] as any[];
            if (Array.isArray(presences) && presences[0]) {
              active.push({
                userId: presences[0].userId || key,
                fullName: presences[0].fullName || 'Active Learner',
                role: presences[0].role || 'student',
                onlineAt: presences[0].onlineAt || new Date().toISOString(),
              });
            }
          }
          publish(active);
        })
        .on('presence', { event: 'join' }, ({ newPresences }) => {
          console.log('[RealtimePresence] User connected:', newPresences);
        })
        .on('presence', { event: 'leave' }, ({ leftPresences }) => {
          console.log('[RealtimePresence] User left:', leftPresences);
        });

      channel.subscribe(async (status) => {
        if (status === 'SUBSCRIBED') {
          await channel.track({
            userId: currentUser.id,
            fullName: currentUser.fullName,
            role: currentUser.role,
            onlineAt: new Date().toISOString(),
          });
        }
      });

      sharedChannel = channel;
    } catch (err) {
      // Presence is optional; never let it take down the page.
      console.warn('[RealtimePresence] Could not join presence channel:', err);
    }
  });
}

function disconnect() {
  generation++;
  if (sharedChannel) {
    pendingRemoval = supabase.removeChannel(sharedChannel).catch(() => undefined);
    sharedChannel = null;
  }
  latestUsers = [];
}

export function useRealtimePresence() {
  const { currentUser, isAuthenticated } = useAuth();
  const [onlineUsers, setOnlineUsers] = useState<OnlinePresenceUser[]>([]);

  useEffect(() => {
    if (!isSupabaseConfigured || !isAuthenticated || !currentUser) return;

    listeners.add(setOnlineUsers);
    setOnlineUsers(latestUsers);
    refCount++;
    if (refCount === 1) connect(currentUser);

    return () => {
      listeners.delete(setOnlineUsers);
      refCount--;
      if (refCount === 0) disconnect();
    };
  }, [currentUser, isAuthenticated]);

  const isUserOnline = (userId: string): boolean => {
    return onlineUsers.some((u) => u.userId === userId);
  };

  return {
    onlineUsers,
    isUserOnline,
    onlineCount: onlineUsers.length,
  };
}
