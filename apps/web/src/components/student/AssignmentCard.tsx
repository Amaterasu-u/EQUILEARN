import React from 'react';
import { Assignment } from '@equilearn/contracts';
import { Card } from '../ui/Card';
import { Button } from '../ui/Button';
import { BionicText } from '../ui/BionicText';
import { useAccessibility } from '../../context/AccessibilityContext';
import { Calendar, Clock, Award, Volume2, ArrowRight, CheckCircle2 } from 'lucide-react';

interface AssignmentCardProps {
  assignment: Assignment;
  onOpen: (assignment: Assignment) => void;
}

export const AssignmentCard: React.FC<AssignmentCardProps> = ({ assignment, onOpen }) => {
  const { speak } = useAccessibility();

  const isDueSoon = new Date(assignment.dueDate).getTime() - Date.now() < 86400000 * 3;

  const statusConfig = {
    not_started: { label: 'Not Started', bg: '#f3f4f6', color: '#4b5563', border: '#e5e7eb' },
    in_progress: { label: 'In Progress', bg: '#fef3c7', color: '#b45309', border: '#fde68a' },
    submitted: { label: 'Submitted', bg: '#d1fae5', color: '#047857', border: '#a7f3d0' },
    graded: { label: 'Graded', bg: '#ede9fe', color: '#6d28d9', border: '#ddd6fe' },
  };

  const status = statusConfig[assignment.status] || statusConfig.not_started;

  const readCardSummary = (e: React.MouseEvent) => {
    e.stopPropagation();
    speak(
      `${assignment.title}. Subject: ${assignment.subject}. Due: ${new Date(
        assignment.dueDate
      ).toLocaleDateString()}. Status: ${status.label}. Estimated completion time: ${assignment.estimatedMinutes} minutes.`
    );
  };

  return (
    <Card>
      <div style={{ display: 'flex', flexDirection: 'column', height: '100%', gap: '14px' }}>
        {/* Top Badges */}
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <span
            style={{
              padding: '3px 10px',
              borderRadius: '12px',
              fontSize: '0.75rem',
              fontWeight: '700',
              backgroundColor: 'var(--primary-light)',
              color: 'var(--primary-accent)',
              textTransform: 'uppercase',
            }}
          >
            {assignment.subject}
          </span>

          <span
            style={{
              padding: '3px 10px',
              borderRadius: '12px',
              fontSize: '0.75rem',
              fontWeight: '700',
              backgroundColor: status.bg,
              color: status.color,
              border: `1px solid ${status.border}`,
              display: 'inline-flex',
              alignItems: 'center',
              gap: '4px',
            }}
          >
            {assignment.status === 'submitted' && <CheckCircle2 size={12} />}
            {status.label}
          </span>
        </div>

        {/* Title */}
        <h3 style={{ fontSize: '1.15rem', fontWeight: '700', margin: 0, lineHeight: 1.35 }}>
          <BionicText>{assignment.title}</BionicText>
        </h3>

        {/* Description snippet */}
        <p
          style={{
            fontSize: '0.88rem',
            color: 'var(--text-muted)',
            margin: 0,
            lineHeight: 1.5,
            display: '-webkit-box',
            WebkitLineClamp: 2,
            WebkitBoxOrient: 'vertical',
            overflow: 'hidden',
          }}
        >
          <BionicText>{assignment.description}</BionicText>
        </p>

        {/* Metadata stats */}
        <div
          style={{
            display: 'flex',
            flexWrap: 'wrap',
            gap: '12px',
            fontSize: '0.82rem',
            color: 'var(--text-muted)',
            marginTop: 'auto',
            paddingTop: '10px',
            borderTop: '1px solid var(--border-color)',
          }}
        >
          <span
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: '4px',
              color: isDueSoon && assignment.status !== 'graded' && assignment.status !== 'submitted' ? '#b45309' : 'inherit',
              fontWeight: isDueSoon ? '700' : 'normal',
            }}
          >
            <Calendar size={14} aria-hidden="true" />
            <span>Due {new Date(assignment.dueDate).toLocaleDateString()}</span>
          </span>

          <span style={{ display: 'inline-flex', alignItems: 'center', gap: '4px' }}>
            <Clock size={14} aria-hidden="true" />
            <span>{assignment.estimatedMinutes}m</span>
          </span>

          <span style={{ display: 'inline-flex', alignItems: 'center', gap: '4px' }}>
            <Award size={14} aria-hidden="true" />
            <span>{assignment.pointsPossible} pts</span>
          </span>
        </div>

        {/* Action Row */}
        <div style={{ display: 'flex', gap: '8px', alignItems: 'center', marginTop: '6px' }}>
          <button
            type="button"
            onClick={readCardSummary}
            aria-label={`Read summary for ${assignment.title} (Alt + Windows)`}
            title="Listen to assignment summary (Alt + Windows)"
            style={{
              width: '44px',
              height: '44px',
              minWidth: '44px',
              minHeight: '44px',
              borderRadius: '6px',
              border: '1px solid var(--border-color)',
              backgroundColor: 'var(--bg-canvas)',
              color: 'var(--primary-accent)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              cursor: 'pointer',
            }}
            className="focus-ring"
          >
            <Volume2 size={16} aria-hidden="true" />
          </button>

          <Button
            variant={assignment.status === 'submitted' || assignment.status === 'graded' ? 'secondary' : 'primary'}
            size="sm"
            fullWidth
            onClick={() => onOpen(assignment)}
            aria-label={`Open assignment ${assignment.title}`}
          >
            <span>{assignment.status === 'submitted' || assignment.status === 'graded' ? 'View Submission' : 'View & Submit'}</span>
            <ArrowRight size={15} aria-hidden="true" />
          </Button>
        </div>
      </div>
    </Card>
  );
};
