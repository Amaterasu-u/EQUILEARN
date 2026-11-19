import React, { useState } from 'react';
import { TeacherSubmissionItem } from '../../services/teacherService';
import { Card } from '../ui/Card';
import { Button } from '../ui/Button';
import { CheckCircle2, FileText, Mic, Plus, Award } from 'lucide-react';

interface GradingQueueViewProps {
  submissions: TeacherSubmissionItem[];
  teacherName: string;
  onGradeSubmission: (
    submissionId: string,
    payload: { score: number; maxScore: number; feedbackNotes: string }
  ) => Promise<void>;
  onCreateAssignment: (payload: {
    title: string;
    subject: string;
    grade: string;
    description: string;
    simplifiedInstructions?: string;
    estimatedMinutes: number;
    pointsPossible: number;
    teacherName: string;
  }) => Promise<void>;
}

export const GradingQueueView: React.FC<GradingQueueViewProps> = ({
  submissions,
  teacherName,
  onGradeSubmission,
  onCreateAssignment,
}) => {
  const [selectedId, setSelectedId] = useState<string>(submissions[0]?.id || '');
  const [scoreInput, setScoreInput] = useState<string>('90');
  const [feedbackInput, setFeedbackInput] = useState<string>('');
  const [gradingStatus, setGradingStatus] = useState<string>('');
  const [isSavingGrade, setIsSavingGrade] = useState(false);

  // New Assignment Form State
  const [showCreateForm, setShowCreateForm] = useState(false);
  const [asgTitle, setAsgTitle] = useState('');
  const [asgSubject, setAsgSubject] = useState('Biology');
  const [asgDescription, setAsgDescription] = useState('');
  const [asgSimplified, setAsgSimplified] = useState('');
  const [asgMinutes, setAsgMinutes] = useState(30);
  const [asgPoints, setAsgPoints] = useState(100);
  const [asgCreatedMsg, setAsgCreatedMsg] = useState('');

  const selectedSub = submissions.find((s) => s.id === selectedId) || submissions[0];

  const handleSelectSubmission = (sub: TeacherSubmissionItem) => {
    setSelectedId(sub.id);
    setScoreInput(sub.grade ? String(sub.grade.score) : '90');
    setFeedbackInput(sub.grade ? sub.grade.feedbackNotes : '');
    setGradingStatus('');
  };

  const handleGradeSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedSub) return;
    setIsSavingGrade(true);
    setGradingStatus('');
    try {
      const maxScore = selectedSub.pointsPossible || 100;
      const numericScore = Math.max(0, Math.min(maxScore, Number(scoreInput) || 0));
      await onGradeSubmission(selectedSub.id, {
        score: numericScore,
        maxScore,
        feedbackNotes: feedbackInput.trim() || 'Great effort and clear structure.',
      });
      setGradingStatus(`Saved grade (${numericScore}/${maxScore}) for ${selectedSub.studentName}.`);
    } finally {
      setIsSavingGrade(false);
    }
  };

  const handleAssignmentSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!asgTitle.trim() || !asgDescription.trim()) return;
    await onCreateAssignment({
      title: asgTitle.trim(),
      subject: asgSubject,
      grade: 'Grade 10',
      description: asgDescription.trim(),
      simplifiedInstructions: asgSimplified.trim() || undefined,
      estimatedMinutes: Number(asgMinutes) || 30,
      pointsPossible: Number(asgPoints) || 100,
      teacherName,
    });
    setAsgTitle('');
    setAsgDescription('');
    setAsgSimplified('');
    setShowCreateForm(false);
    setAsgCreatedMsg('New assignment published to Student Dashboard.');
  };

  const pendingCount = submissions.filter((s) => s.status !== 'graded').length;
  const gradedCount = submissions.filter((s) => s.status === 'graded').length;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      {/* Top Action & Summary Bar */}
      <div
        style={{
          display: 'flex',
          flexWrap: 'wrap',
          justifyContent: 'space-between',
          alignItems: 'center',
          gap: '16px',
        }}
      >
        <div style={{ display: 'flex', gap: '16px', alignItems: 'center' }}>
          <span style={{ fontWeight: '700', color: 'var(--primary-accent)' }}>
            Pending Review: {pendingCount}
          </span>
          <span style={{ fontWeight: '700', color: '#10b981' }}>
            Graded: {gradedCount}
          </span>
        </div>

        <Button variant="primary" size="sm" onClick={() => setShowCreateForm((prev) => !prev)}>
          <Plus size={16} aria-hidden="true" />
          <span>{showCreateForm ? 'Close Assignment Builder' : 'Create New Assignment'}</span>
        </Button>
      </div>

      {asgCreatedMsg && (
        <div
          role="status"
          style={{
            padding: '12px 16px',
            borderRadius: '8px',
            backgroundColor: '#d1fae5',
            color: '#065f46',
            fontWeight: '600',
          }}
        >
          {asgCreatedMsg}
        </div>
      )}

      {/* Optional Assignment Builder */}
      {showCreateForm && (
        <Card>
          <h3 style={{ fontSize: '1.15rem', fontWeight: '700', margin: '0 0 16px 0' }}>
            Publish Assignment (with Dyslexia-Friendly Simplified Steps)
          </h3>
          <form onSubmit={handleAssignmentSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: '12px' }}>
              <div>
                <label htmlFor="asg-title" style={{ display: 'block', fontWeight: '600', marginBottom: '6px' }}>
                  Assignment Title
                </label>
                <input
                  id="asg-title"
                  type="text"
                  required
                  value={asgTitle}
                  onChange={(e) => setAsgTitle(e.target.value)}
                  placeholder="e.g., Photosynthesis Lab Summary"
                  className="focus-ring"
                  style={{
                    width: '100%',
                    minHeight: '44px',
                    padding: '10px',
                    borderRadius: '6px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-primary)',
                    color: 'var(--text-primary)',
                  }}
                />
              </div>
              <div>
                <label htmlFor="asg-subject" style={{ display: 'block', fontWeight: '600', marginBottom: '6px' }}>
                  Subject
                </label>
                <select
                  id="asg-subject"
                  value={asgSubject}
                  onChange={(e) => setAsgSubject(e.target.value)}
                  className="focus-ring"
                  style={{
                    width: '100%',
                    minHeight: '44px',
                    padding: '10px',
                    borderRadius: '6px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-primary)',
                    color: 'var(--text-primary)',
                  }}
                >
                  <option value="Biology">Biology</option>
                  <option value="Mathematics">Mathematics</option>
                  <option value="History">History</option>
                  <option value="English">English</option>
                  <option value="ICT">ICT</option>
                </select>
              </div>
              <div>
                <label htmlFor="asg-minutes" style={{ display: 'block', fontWeight: '600', marginBottom: '6px' }}>
                  Est. Minutes
                </label>
                <input
                  id="asg-minutes"
                  type="number"
                  min={5}
                  max={180}
                  value={asgMinutes}
                  onChange={(e) => setAsgMinutes(Number(e.target.value))}
                  className="focus-ring"
                  style={{
                    width: '100%',
                    minHeight: '44px',
                    padding: '10px',
                    borderRadius: '6px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-primary)',
                    color: 'var(--text-primary)',
                  }}
                />
              </div>
              <div>
                <label htmlFor="asg-points" style={{ display: 'block', fontWeight: '600', marginBottom: '6px' }}>
                  Points Possible
                </label>
                <input
                  id="asg-points"
                  type="number"
                  min={10}
                  max={500}
                  value={asgPoints}
                  onChange={(e) => setAsgPoints(Number(e.target.value))}
                  className="focus-ring"
                  style={{
                    width: '100%',
                    minHeight: '44px',
                    padding: '10px',
                    borderRadius: '6px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-primary)',
                    color: 'var(--text-primary)',
                  }}
                />
              </div>
            </div>

            <div>
              <label htmlFor="asg-desc" style={{ display: 'block', fontWeight: '600', marginBottom: '6px' }}>
                Standard Instructions
              </label>
              <textarea
                id="asg-desc"
                required
                rows={3}
                value={asgDescription}
                onChange={(e) => setAsgDescription(e.target.value)}
                placeholder="Full assignment instructions..."
                className="focus-ring"
                style={{
                  width: '100%',
                  padding: '10px',
                  borderRadius: '6px',
                  border: '1px solid var(--border-color)',
                  backgroundColor: 'var(--bg-primary)',
                  color: 'var(--text-primary)',
                }}
              />
            </div>

            <div>
              <label htmlFor="asg-dts" style={{ display: 'block', fontWeight: '600', marginBottom: '6px' }}>
                Simplified Step-by-Step Checklist (Optional DTS for Students)
              </label>
              <textarea
                id="asg-dts"
                rows={3}
                value={asgSimplified}
                onChange={(e) => setAsgSimplified(e.target.value)}
                placeholder={'1. Read the short diagram.\n2. Write 3 bullet points.\n3. Submit text or audio.'}
                className="focus-ring"
                style={{
                  width: '100%',
                  padding: '10px',
                  borderRadius: '6px',
                  border: '1px solid var(--border-color)',
                  backgroundColor: 'var(--bg-primary)',
                  color: 'var(--text-primary)',
                }}
              />
            </div>

            <div>
              <Button type="submit" variant="primary">
                <span>Publish Assignment</span>
              </Button>
            </div>
          </form>
        </Card>
      )}

      {/* Grading Split View */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', gap: '24px' }}>
        {/* Left: Queue List */}
        <Card>
          <h3 style={{ fontSize: '1.15rem', fontWeight: '700', margin: '0 0 14px 0' }}>
            Student Submissions ({submissions.length})
          </h3>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
            {submissions.map((sub) => {
              const isSelected = selectedSub?.id === sub.id;
              const isGraded = sub.status === 'graded';
              return (
                <button
                  key={sub.id}
                  onClick={() => handleSelectSubmission(sub)}
                  className="focus-ring"
                  style={{
                    textAlign: 'left',
                    width: '100%',
                    minHeight: '44px',
                    padding: '14px',
                    borderRadius: '8px',
                    border: isSelected ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                    backgroundColor: isSelected ? 'var(--primary-light)' : 'var(--bg-surface-hover)',
                    color: 'var(--text-primary)',
                    cursor: 'pointer',
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '4px' }}>
                    <span style={{ fontWeight: '700' }}>{sub.studentName}</span>
                    <span
                      style={{
                        fontSize: '0.75rem',
                        fontWeight: '700',
                        padding: '3px 8px',
                        borderRadius: '999px',
                        backgroundColor: isGraded ? '#d1fae5' : '#fef3c7',
                        color: isGraded ? '#065f46' : '#92400e',
                      }}
                    >
                      {isGraded ? `Graded: ${sub.grade?.score}/${sub.grade?.maxScore}` : 'Needs Review'}
                    </span>
                  </div>
                  <div style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
                    {sub.assignmentTitle || sub.assignmentId}
                  </div>
                  <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: '4px' }}>
                    Submitted {new Date(sub.submittedAt).toLocaleString()}
                  </div>
                </button>
              );
            })}
          </div>
        </Card>

        {/* Right: Submission Inspector & Rubric Form */}
        <Card>
          {!selectedSub ? (
            <div style={{ padding: '32px', textAlign: 'center', color: 'var(--text-muted)' }}>
              Select a student submission to inspect and grade.
            </div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                <div>
                  <h3 style={{ fontSize: '1.2rem', fontWeight: '700', margin: 0 }}>
                    {selectedSub.studentName}
                  </h3>
                  <div style={{ fontSize: '0.875rem', color: 'var(--text-muted)' }}>
                    {selectedSub.assignmentTitle || selectedSub.assignmentId} • {selectedSub.subject || 'Coursework'}
                  </div>
                </div>
                <Award size={24} color="var(--primary-accent)" aria-hidden="true" />
              </div>

              {/* Multi-modal artifacts */}
              {selectedSub.textContent && (
                <div
                  style={{
                    padding: '14px',
                    borderRadius: '8px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-primary)',
                  }}
                >
                  <div style={{ fontSize: '0.8rem', fontWeight: '700', color: 'var(--text-muted)', marginBottom: '6px' }}>
                    Written Response
                  </div>
                  <p style={{ margin: 0, fontSize: '0.92rem' }}>{selectedSub.textContent}</p>
                </div>
              )}

              {selectedSub.audioTranscript && (
                <div
                  style={{
                    padding: '14px',
                    borderRadius: '8px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-primary)',
                  }}
                >
                  <div
                    style={{
                      fontSize: '0.8rem',
                      fontWeight: '700',
                      color: 'var(--primary-accent)',
                      marginBottom: '6px',
                      display: 'flex',
                      alignItems: 'center',
                      gap: '6px',
                    }}
                  >
                    <Mic size={14} aria-hidden="true" />
                    Voice Recording Transcript
                  </div>
                  <p style={{ margin: 0, fontSize: '0.92rem' }}>{selectedSub.audioTranscript}</p>
                </div>
              )}

              {selectedSub.fileAttachment && (
                <div
                  style={{
                    padding: '12px 14px',
                    borderRadius: '8px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-surface-hover)',
                    display: 'flex',
                    alignItems: 'center',
                    gap: '10px',
                    fontSize: '0.875rem',
                  }}
                >
                  <FileText size={18} color="var(--primary-accent)" aria-hidden="true" />
                  <span style={{ fontWeight: '600' }}>{selectedSub.fileAttachment.name}</span>
                  <span style={{ color: 'var(--text-muted)' }}>
                    ({Math.round(selectedSub.fileAttachment.sizeBytes / 1024)} KB)
                  </span>
                </div>
              )}

              {/* Grading Form */}
              <form onSubmit={handleGradeSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '12px', borderTop: '1px solid var(--border-color)', paddingTop: '16px' }}>
                <div style={{ display: 'flex', gap: '12px', alignItems: 'flex-end' }}>
                  <div style={{ flex: 1 }}>
                    <label htmlFor="grade-score" style={{ display: 'block', fontWeight: '600', marginBottom: '6px' }}>
                      Score (out of {selectedSub.pointsPossible || 100})
                    </label>
                    <input
                      id="grade-score"
                      type="number"
                      min={0}
                      max={selectedSub.pointsPossible || 100}
                      required
                      value={scoreInput}
                      onChange={(e) => setScoreInput(e.target.value)}
                      className="focus-ring"
                      style={{
                        width: '100%',
                        minHeight: '44px',
                        padding: '10px',
                        borderRadius: '6px',
                        border: '1px solid var(--border-color)',
                        backgroundColor: 'var(--bg-primary)',
                        color: 'var(--text-primary)',
                      }}
                    />
                  </div>
                </div>

                <div>
                  <label htmlFor="grade-feedback" style={{ display: 'block', fontWeight: '600', marginBottom: '6px' }}>
                    Constructive Feedback
                  </label>
                  <textarea
                    id="grade-feedback"
                    rows={3}
                    value={feedbackInput}
                    onChange={(e) => setFeedbackInput(e.target.value)}
                    placeholder="Provide clear, encouraging feedback..."
                    className="focus-ring"
                    style={{
                      width: '100%',
                      padding: '10px',
                      borderRadius: '6px',
                      border: '1px solid var(--border-color)',
                      backgroundColor: 'var(--bg-primary)',
                      color: 'var(--text-primary)',
                    }}
                  />
                </div>

                {gradingStatus && (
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
                    <span>{gradingStatus}</span>
                  </div>
                )}

                <Button type="submit" variant="primary" disabled={isSavingGrade}>
                  <CheckCircle2 size={18} aria-hidden="true" />
                  <span>{isSavingGrade ? 'Saving Grade...' : 'Submit Grade & Feedback'}</span>
                </Button>
              </form>
            </div>
          )}
        </Card>
      </div>
    </div>
  );
};
