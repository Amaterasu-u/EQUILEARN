import React, { useState } from 'react';
import { Announcement, AnnouncementPriority } from '@equilearn/contracts';
import { Card } from '../ui/Card';
import { Button } from '../ui/Button';
import { Megaphone, Plus, CheckCircle2, AlertTriangle, Clock } from 'lucide-react';

interface AnnouncementsManagerProps {
  announcements: Announcement[];
  teacherName: string;
  onCreateAnnouncement: (payload: {
    title: string;
    content: string;
    priority: AnnouncementPriority;
    authorName: string;
  }) => Promise<void>;
}

export const AnnouncementsManager: React.FC<AnnouncementsManagerProps> = ({
  announcements,
  teacherName,
  onCreateAnnouncement,
}) => {
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [priority, setPriority] = useState<AnnouncementPriority>('normal');
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [statusMessage, setStatusMessage] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim() || !content.trim()) return;
    setIsSubmitting(true);
    setStatusMessage('');
    try {
      await onCreateAnnouncement({
        title: title.trim(),
        content: content.trim(),
        priority,
        authorName: teacherName,
      });
      setTitle('');
      setContent('');
      setPriority('normal');
      setStatusMessage('Announcement broadcast to class.');
    } finally {
      setIsSubmitting(false);
    }
  };

  const priorityBadge = (p: AnnouncementPriority) => {
    if (p === 'urgent') {
      return { bg: '#fee2e2', color: '#991b1b', label: 'Urgent' };
    }
    if (p === 'important') {
      return { bg: '#fef3c7', color: '#92400e', label: 'Important' };
    }
    return { bg: 'var(--primary-light)', color: 'var(--primary-accent)', label: 'Normal' };
  };

  return (
    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(340px, 1fr))', gap: '24px' }}>
      {/* Broadcast Form */}
      <Card>
        <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '16px' }}>
          <Megaphone size={22} color="var(--primary-accent)" aria-hidden="true" />
          <h3 style={{ fontSize: '1.2rem', fontWeight: '700', margin: 0 }}>Broadcast Class Announcement</h3>
        </div>
        <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
          <div>
            <label htmlFor="ann-title" style={{ display: 'block', fontWeight: '600', marginBottom: '6px' }}>
              Announcement Title
            </label>
            <input
              id="ann-title"
              type="text"
              required
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="e.g., Midterm Lab Review & Extra Time Options"
              className="focus-ring"
              style={{
                width: '100%',
                minHeight: '44px',
                padding: '10px 12px',
                borderRadius: '6px',
                border: '1px solid var(--border-color)',
                backgroundColor: 'var(--bg-primary)',
                color: 'var(--text-primary)',
              }}
            />
          </div>

          <div>
            <label htmlFor="ann-priority" style={{ display: 'block', fontWeight: '600', marginBottom: '6px' }}>
              Priority Level
            </label>
            <select
              id="ann-priority"
              value={priority}
              onChange={(e) => setPriority(e.target.value as AnnouncementPriority)}
              className="focus-ring"
              style={{
                width: '100%',
                minHeight: '44px',
                padding: '10px 12px',
                borderRadius: '6px',
                border: '1px solid var(--border-color)',
                backgroundColor: 'var(--bg-primary)',
                color: 'var(--text-primary)',
              }}
            >
              <option value="normal">Normal Update</option>
              <option value="important">Important Reminder</option>
              <option value="urgent">Urgent Notice</option>
            </select>
          </div>

          <div>
            <label htmlFor="ann-content" style={{ display: 'block', fontWeight: '600', marginBottom: '6px' }}>
              Message Body
            </label>
            <textarea
              id="ann-content"
              required
              rows={4}
              value={content}
              onChange={(e) => setContent(e.target.value)}
              placeholder="Write clear, concise instructions for students..."
              className="focus-ring"
              style={{
                width: '100%',
                padding: '10px 12px',
                borderRadius: '6px',
                border: '1px solid var(--border-color)',
                backgroundColor: 'var(--bg-primary)',
                color: 'var(--text-primary)',
                resize: 'vertical',
              }}
            />
          </div>

          {statusMessage && (
            <div
              role="status"
              style={{
                padding: '10px 12px',
                borderRadius: '6px',
                backgroundColor: '#d1fae5',
                color: '#065f46',
                fontSize: '0.875rem',
                fontWeight: '600',
                display: 'flex',
                alignItems: 'center',
                gap: '8px',
              }}
            >
              <CheckCircle2 size={16} aria-hidden="true" />
              <span>{statusMessage}</span>
            </div>
          )}

          <Button type="submit" variant="primary" disabled={isSubmitting}>
            <Plus size={18} aria-hidden="true" />
            <span>{isSubmitting ? 'Publishing...' : 'Publish Announcement'}</span>
          </Button>
        </form>
      </Card>

      {/* Announcement History & Acknowledgments */}
      <Card>
        <h3 style={{ fontSize: '1.2rem', fontWeight: '700', margin: '0 0 16px 0' }}>
          Published Announcements ({announcements.length})
        </h3>
        <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
          {announcements.map((ann) => {
            const badge = priorityBadge(ann.priority);
            const pct = ann.totalStudents > 0 ? Math.round((ann.acknowledgedCount / ann.totalStudents) * 100) : 0;
            return (
              <div
                key={ann.id}
                style={{
                  padding: '16px',
                  borderRadius: '8px',
                  border: '1px solid var(--border-color)',
                  backgroundColor: 'var(--bg-surface-hover)',
                }}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
                  <span style={{ fontWeight: '700', fontSize: '1rem' }}>{ann.title}</span>
                  <span
                    style={{
                      fontSize: '0.75rem',
                      fontWeight: '700',
                      padding: '4px 10px',
                      borderRadius: '999px',
                      backgroundColor: badge.bg,
                      color: badge.color,
                      display: 'inline-flex',
                      alignItems: 'center',
                      gap: '4px',
                    }}
                  >
                    {ann.priority === 'urgent' && <AlertTriangle size={12} aria-hidden="true" />}
                    {badge.label}
                  </span>
                </div>
                <p style={{ margin: '0 0 12px 0', fontSize: '0.9rem', color: 'var(--text-secondary)' }}>
                  {ann.content}
                </p>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                  <span style={{ display: 'inline-flex', alignItems: 'center', gap: '4px' }}>
                    <Clock size={14} aria-hidden="true" />
                    {new Date(ann.createdAt).toLocaleString()}
                  </span>
                  <span style={{ fontWeight: '600', color: 'var(--primary-accent)' }}>
                    {ann.acknowledgedCount}/{ann.totalStudents} Students Acknowledged ({pct}%)
                  </span>
                </div>
              </div>
            );
          })}
        </div>
      </Card>
    </div>
  );
};
