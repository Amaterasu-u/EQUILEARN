import React, { useState, useEffect, useCallback } from 'react';
import { ASLLesson, PeerMatchProfile, WhiteboardProject, WhiteboardStroke } from '@equilearn/contracts';
import { peerService } from '../services/peerService';
import { useAuth } from '../context/AuthContext';
import { StudyBuddyView } from '../components/peer/StudyBuddyView';
import { WhiteboardCanvas } from '../components/peer/WhiteboardCanvas';
import { SignLanguagePracticeView } from '../components/peer/SignLanguagePracticeView';
import { Card } from '../components/ui/Card';
import { Users, Edit3, Hand } from 'lucide-react';

export const PeerDashboard: React.FC = () => {
  const { currentUser } = useAuth();
  const peerName = currentUser?.fullName || 'Maya Lin';

  const [activeTab, setActiveTab] = useState<'buddies' | 'whiteboard' | 'asl'>('buddies');
  const [matches, setMatches] = useState<PeerMatchProfile[]>([]);
  const [whiteboards, setWhiteboards] = useState<WhiteboardProject[]>([]);
  const [aslLessons, setAslLessons] = useState<ASLLesson[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  const loadPeerData = useCallback(async () => {
    setIsLoading(true);
    try {
      const [matchData, wbData, aslData] = await Promise.all([
        peerService.getMatches(),
        peerService.getWhiteboards(),
        peerService.getASLLessons(),
      ]);
      setMatches(matchData);
      setWhiteboards(wbData);
      setAslLessons(aslData);
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    loadPeerData();
  }, [loadPeerData]);

  const handleToggleConnect = async (peerId: string) => {
    const updated = await peerService.toggleConnection(peerId);
    if (updated) {
      setMatches((prev) => prev.map((p) => (p.id === peerId ? updated : p)));
    }
  };

  const handleSaveWhiteboard = async (project: {
    id?: string;
    title: string;
    subject: string;
    strokes: WhiteboardStroke[];
  }) => {
    const saved = await peerService.saveWhiteboard({
      ...project,
      ownerId: currentUser?.id,
    });
    setWhiteboards((prev) => [saved, ...prev.filter((w) => w.id !== saved.id)]);
    return saved;
  };

  const handleToggleASL = async (lessonId: string) => {
    const updated = await peerService.toggleASLLesson(lessonId);
    if (updated) {
      setAslLessons((prev) => prev.map((l) => (l.id === lessonId ? updated : l)));
    }
  };

  const connectedCount = matches.filter((m) => m.isConnected).length;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      {/* Top Peer Banner */}
      <div
        style={{
          display: 'flex',
          flexWrap: 'wrap',
          justifyContent: 'space-between',
          alignItems: 'center',
          gap: '16px',
          padding: '16px 20px',
          backgroundColor: 'var(--bg-surface)',
          border: '1px solid var(--border-color)',
          borderRadius: '8px',
        }}
      >
        <div>
          <h2 style={{ fontSize: '1.45rem', fontWeight: '700', margin: 0 }}>
            Welcome, {peerName}
          </h2>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', margin: '4px 0 0 0' }}>
            Peer Collaborative Learning Hub — Study partner matching, interactive whiteboard, and ASL practice.
          </p>
        </div>

        <div style={{ display: 'flex', gap: '16px', flexWrap: 'wrap' }}>
          <div style={{ textAlign: 'center', padding: '6px 14px', borderRadius: '8px', backgroundColor: 'var(--bg-surface-hover)' }}>
            <div style={{ fontSize: '1.25rem', fontWeight: '700', color: 'var(--primary-accent)' }}>{connectedCount}</div>
            <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Study Buddies</div>
          </div>
          <div style={{ textAlign: 'center', padding: '6px 14px', borderRadius: '8px', backgroundColor: 'var(--bg-surface-hover)' }}>
            <div style={{ fontSize: '1.25rem', fontWeight: '700', color: '#10b981' }}>{whiteboards.length}</div>
            <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Whiteboards</div>
          </div>
        </div>
      </div>

      {/* Navigation Tabs */}
      <div
        role="tablist"
        aria-label="Peer workspace sections"
        style={{
          display: 'flex',
          flexWrap: 'wrap',
          gap: '8px',
          borderBottom: '1px solid var(--border-color)',
          paddingBottom: '12px',
        }}
      >
        {[
          { id: 'buddies', label: 'Study Buddy Matchmaking', icon: <Users size={16} aria-hidden="true" /> },
          { id: 'whiteboard', label: 'Collaborative Whiteboard', icon: <Edit3 size={16} aria-hidden="true" /> },
          { id: 'asl', label: 'Sign Language Practice', icon: <Hand size={16} aria-hidden="true" /> },
        ].map((tab) => {
          const isSelected = activeTab === tab.id;
          return (
            <button
              key={tab.id}
              role="tab"
              aria-selected={isSelected}
              onClick={() => setActiveTab(tab.id as typeof activeTab)}
              className="focus-ring"
              style={{
                display: 'inline-flex',
                alignItems: 'center',
                gap: '8px',
                minHeight: '44px',
                padding: '8px 18px',
                borderRadius: '8px',
                border: isSelected ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                backgroundColor: isSelected ? 'var(--primary-light)' : 'var(--bg-surface)',
                color: isSelected ? 'var(--primary-accent)' : 'var(--text-primary)',
                fontWeight: isSelected ? '700' : '600',
                fontSize: '0.9rem',
                cursor: 'pointer',
              }}
            >
              {tab.icon}
              <span>{tab.label}</span>
            </button>
          );
        })}
      </div>

      {/* Tab Content */}
      {isLoading ? (
        <Card>
          <div style={{ textAlign: 'center', padding: '36px', color: 'var(--text-muted)' }}>
            Loading peer collaboration workspace...
          </div>
        </Card>
      ) : (
        <>
          {activeTab === 'buddies' && (
            <StudyBuddyView matches={matches} onToggleConnect={handleToggleConnect} />
          )}

          {activeTab === 'whiteboard' && (
            <WhiteboardCanvas projects={whiteboards} onSaveProject={handleSaveWhiteboard} />
          )}

          {activeTab === 'asl' && (
            <SignLanguagePracticeView lessons={aslLessons} onToggleComplete={handleToggleASL} />
          )}
        </>
      )}
    </div>
  );
};
