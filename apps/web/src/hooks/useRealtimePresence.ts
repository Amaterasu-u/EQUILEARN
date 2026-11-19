import { useEffect, useState } from 'react';
import { supabase, isSupabaseConfigured } from '../lib/supabaseClient';
import { useAuth } from '../context/AuthContext';

export interface OnlinePresenceUser {
  userId: string;
  fullName: string;
  role: string;
  onlineAt: string;
}

export function useRealtimePresence() {
  const { currentUser, isAuthenticated } = useAuth();
  const [onlineUsers, setOnlineUsers] = useState<OnlinePresenceUser[]>([]);

  useEffect(() => {
    if (!isSupabaseConfigured || !isAuthenticated || !currentUser) return;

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
        setOnlineUsers(active);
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

    return () => {
      channel.unsubscribe();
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
