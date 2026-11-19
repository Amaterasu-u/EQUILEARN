import React, { useState } from 'react';
import { PeerMatchProfile } from '@equilearn/contracts';
import { Card } from '../ui/Card';
import { Button } from '../ui/Button';
import { Users, CheckCircle2, UserPlus, Clock, BookOpen } from 'lucide-react';
import { useRealtimePresence } from '../../hooks/useRealtimePresence';

interface StudyBuddyViewProps {
  matches: PeerMatchProfile[];
  onToggleConnect: (peerId: string) => Promise<void>;
}

export const StudyBuddyView: React.FC<StudyBuddyViewProps> = ({ matches, onToggleConnect }) => {
  const { isUserOnline } = useRealtimePresence();
  const [subjectFilter, setSubjectFilter] = useState<string>('All');

  const allSubjects = ['All', 'Mathematics', 'Biology', 'Physics', 'History', 'ICT', 'ASL'];
  const filteredMatches =
    subjectFilter === 'All'
      ? matches
      : matches.filter(
          (m) => m.strongSubjects.includes(subjectFilter) || m.seekingHelpIn.includes(subjectFilter)
        );

  const statusBadge = (status: PeerMatchProfile['status']) => {
    if (status === 'online') return { bg: '#d1fae5', color: '#065f46', label: 'Online' };
    if (status === 'in_session') return { bg: '#fef3c7', color: '#92400e', label: 'In Study Session' };
    return { bg: 'var(--bg-surface-hover)', color: 'var(--text-muted)', label: 'Offline' };
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
      {/* Subject Filter Strip */}
      <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px', alignItems: 'center' }}>
        <span style={{ fontWeight: '600', fontSize: '0.9rem', marginRight: '4px' }}>Filter by Subject:</span>
        {allSubjects.map((subj) => {
          const selected = subjectFilter === subj;
          return (
            <button
              key={subj}
              onClick={() => setSubjectFilter(subj)}
              className="focus-ring"
              style={{
                minHeight: '44px',
                padding: '6px 14px',
                borderRadius: '6px',
                border: selected ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                backgroundColor: selected ? 'var(--primary-light)' : 'var(--bg-surface)',
                color: selected ? 'var(--primary-accent)' : 'var(--text-primary)',
                fontWeight: selected ? '700' : '500',
                cursor: 'pointer',
              }}
            >
              {subj}
            </button>
          );
        })}
      </div>

      {/* Matches Grid */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(310px, 1fr))', gap: '20px' }}>
        {filteredMatches.map((peer) => {
          const isLive = isUserOnline(peer.id) || peer.status === 'online';
          const badge = isLive
            ? { bg: '#d1fae5', color: '#065f46', label: 'Online' }
            : statusBadge(peer.status);
          return (
            <Card key={peer.id}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '12px' }}>
                <div>
                  <h3 style={{ fontSize: '1.15rem', fontWeight: '700', margin: 0 }}>{peer.fullName}</h3>
                  <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                    {peer.gradeLevel} • {peer.studyStyle.toUpperCase()} learner
                  </div>
                </div>
                <span
                  style={{
                    fontSize: '0.75rem',
                    fontWeight: '700',
                    padding: '4px 10px',
                    borderRadius: '999px',
                    backgroundColor: badge.bg,
                    color: badge.color,
                  }}
                >
                  {badge.label}
                </span>
              </div>

              <div
                style={{
                  padding: '10px 12px',
                  borderRadius: '8px',
                  backgroundColor: 'var(--bg-surface-hover)',
                  marginBottom: '12px',
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                }}
              >
                <span style={{ fontSize: '0.85rem', fontWeight: '600', display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
                  <Users size={16} color="var(--primary-accent)" aria-hidden="true" />
                  Study Compatibility
                </span>
                <span style={{ fontWeight: '800', color: 'var(--primary-accent)' }}>{peer.compatibilityScore}%</span>
              </div>

              <div style={{ display: 'flex', flexDirection: 'column', gap: '8px', fontSize: '0.875rem', marginBottom: '16px' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
                  <BookOpen size={15} color="#10b981" aria-hidden="true" />
                  <span>
                    <strong>Can tutor:</strong> {peer.strongSubjects.join(', ')}
                  </span>
                </div>
                <div style={{ color: 'var(--text-secondary)' }}>
                  <strong>Seeking help in:</strong> {peer.seekingHelpIn.join(', ')}
                </div>
                <div style={{ display: 'flex', alignItems: 'center', gap: '6px', color: 'var(--text-muted)' }}>
                  <Clock size={14} aria-hidden="true" />
                  <span>{peer.availability}</span>
                </div>
              </div>

              <Button
                variant={peer.isConnected ? 'secondary' : 'primary'}
                size="sm"
                fullWidth
                onClick={() => onToggleConnect(peer.id)}
              >
                {peer.isConnected ? (
                  <>
                    <CheckCircle2 size={16} aria-hidden="true" />
                    <span>Connected Study Buddy</span>
                  </>
                ) : (
                  <>
                    <UserPlus size={16} aria-hidden="true" />
                    <span>Send Study Invite</span>
                  </>
                )}
              </Button>
            </Card>
          );
        })}
      </div>
    </div>
  );
};
