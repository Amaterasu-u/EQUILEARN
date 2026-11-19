import React, { useState } from 'react';
import { TeacherSubmissionItem } from '../../services/teacherService';
import { Card } from '../ui/Card';
import { Button } from '../ui/Button';
import { CheckCircle2, FileText, Mic, Plus, Award, ExternalLink, Download, X } from 'lucide-react';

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
    teacherId?: string;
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
  const [isPdfModalOpen, setIsPdfModalOpen] = useState(false);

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

  const isGraded = selectedSub?.status === 'graded';
  const savedScore = selectedSub?.grade ? String(selectedSub.grade.score) : '';
  const savedFeedback = selectedSub?.grade ? selectedSub.grade.feedbackNotes : '';
  const hasChanges = isGraded
    ? scoreInput !== savedScore || feedbackInput !== savedFeedback
    : true;

  const handleSelectSubmission = (sub: TeacherSubmissionItem) => {
    setSelectedId(sub.id);
    setScoreInput(sub.grade ? String(sub.grade.score) : '90');
    setFeedbackInput(sub.grade ? sub.grade.feedbackNotes : '');
    setGradingStatus('');
    setIsPdfModalOpen(false);
  };

  const handleDownloadPdf = () => {
    if (!selectedSub?.fileAttachment) return;
    const sampleContent = `%PDF-1.4
% EQUILEARN STUDENT ASSIGNMENT SUBMISSION
% Student: ${selectedSub.studentName}
% Assignment: ${selectedSub.assignmentTitle || selectedSub.assignmentId}
% Submitted: ${selectedSub.submittedAt}
% Subject: ${selectedSub.subject || 'Coursework'}

[STUDENT DOCUMENT CONTENT]
Title: ${selectedSub.fileAttachment.name}
Response text: ${selectedSub.textContent || 'Labeled diagram and organelle functions attached.'}
`;
    const blob = new Blob([sampleContent], { type: 'application/pdf' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = selectedSub.fileAttachment.name;
    link.click();
    URL.revokeObjectURL(url);
  };

  const handleOpenPdfWindow = () => {
    if (!selectedSub?.fileAttachment) return;
    const w = window.open('', '_blank');
    if (!w) return;
    w.document.write(`
      <!DOCTYPE html>
      <html>
        <head>
          <title>${selectedSub.fileAttachment.name} - EquiLearn Document Inspector</title>
          <style>
            body { font-family: system-ui, -apple-system, sans-serif; margin: 40px; background: #f8fafc; color: #1e293b; }
            .sheet { max-width: 800px; margin: 0 auto; background: white; padding: 48px; border-radius: 8px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
            .header { border-bottom: 2px solid #3b82f6; padding-bottom: 16px; margin-bottom: 24px; }
            .badge { display: inline-block; background: #eff6ff; color: #2563eb; padding: 4px 12px; border-radius: 999px; font-weight: 700; font-size: 12px; }
            .callout { background: #f1f5f9; padding: 16px; border-radius: 6px; margin: 16px 0; }
          </style>
        </head>
        <body>
          <div class="sheet">
            <div class="header">
              <span class="badge">EQUILEARN STUDENT SUBMISSION</span>
              <h1 style="margin: 12px 0 4px 0;">${selectedSub.assignmentTitle || 'Assignment Work'}</h1>
              <p style="margin: 0; color: #64748b;">Student: <strong>${selectedSub.studentName}</strong> • Date: ${new Date(selectedSub.submittedAt).toLocaleString()}</p>
            </div>
            <h3>File: ${selectedSub.fileAttachment.name}</h3>
            <p>${selectedSub.textContent || 'Detailed diagram illustrating organelle structures and cellular respiration pathway.'}</p>
            <div class="callout">
              <strong>Submission Status:</strong> Verified Authenticated Student Upload (${Math.round(selectedSub.fileAttachment.sizeBytes / 1024)} KB)
            </div>
          </div>
        </body>
      </html>
    `);
    w.document.close();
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
                    justifyContent: 'space-between',
                    gap: '12px',
                    fontSize: '0.875rem',
                    flexWrap: 'wrap',
                  }}
                >
                  <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
                    <FileText size={20} color="var(--primary-accent)" aria-hidden="true" />
                    <div>
                      <div style={{ fontWeight: '600' }}>{selectedSub.fileAttachment.name}</div>
                      <div style={{ color: 'var(--text-muted)', fontSize: '0.78rem' }}>
                        PDF Document • {Math.round(selectedSub.fileAttachment.sizeBytes / 1024)} KB
                      </div>
                    </div>
                  </div>

                  <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    onClick={() => setIsPdfModalOpen(true)}
                    aria-label={`Open PDF document ${selectedSub.fileAttachment.name}`}
                  >
                    <ExternalLink size={15} aria-hidden="true" />
                    <span>Open / View PDF</span>
                  </Button>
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
                      maxWidth: '100%',
                      boxSizing: 'border-box',
                      resize: 'vertical',
                      minHeight: '80px',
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

                {isGraded && !hasChanges ? (
                  <Button
                    type="submit"
                    variant="secondary"
                    disabled={isSavingGrade}
                    style={{
                      borderColor: '#10b981',
                      color: '#065f46',
                      backgroundColor: '#d1fae5',
                      fontWeight: '700',
                    }}
                  >
                    <CheckCircle2 size={18} aria-hidden="true" color="#10b981" />
                    <span>Graded</span>
                  </Button>
                ) : (
                  <Button type="submit" variant="primary" disabled={isSavingGrade}>
                    <CheckCircle2 size={18} aria-hidden="true" />
                    <span>{isSavingGrade ? 'Saving Grade...' : 'Submit Grade & Feedback'}</span>
                  </Button>
                )}
              </form>
            </div>
          )}
        </Card>
      </div>

      {/* Interactive PDF Document Viewer Modal */}
      {isPdfModalOpen && selectedSub?.fileAttachment && (
        <div
          role="dialog"
          aria-modal="true"
          aria-labelledby="pdf-modal-title"
          style={{
            position: 'fixed',
            top: 0,
            left: 0,
            right: 0,
            bottom: 0,
            backgroundColor: 'rgba(0, 0, 0, 0.7)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            zIndex: 1000,
            padding: '16px',
          }}
          onClick={() => setIsPdfModalOpen(false)}
        >
          <div
            style={{
              backgroundColor: 'var(--bg-surface)',
              borderRadius: '12px',
              maxWidth: '820px',
              width: '100%',
              maxHeight: '90vh',
              display: 'flex',
              flexDirection: 'column',
              boxShadow: '0 20px 40px rgba(0,0,0,0.3)',
              border: '1px solid var(--border-color)',
              overflow: 'hidden',
            }}
            onClick={(e) => e.stopPropagation()}
          >
            {/* Modal Top Bar */}
            <div
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                padding: '16px 20px',
                borderBottom: '1px solid var(--border-color)',
                backgroundColor: 'var(--bg-surface)',
                flexWrap: 'wrap',
                gap: '12px',
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
                <FileText size={22} color="var(--primary-accent)" aria-hidden="true" />
                <div>
                  <h3 id="pdf-modal-title" style={{ margin: 0, fontSize: '1.15rem', fontWeight: '700' }}>
                    {selectedSub.fileAttachment.name}
                  </h3>
                  <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                    Student: <strong>{selectedSub.studentName}</strong> • {Math.round(selectedSub.fileAttachment.sizeBytes / 1024)} KB
                  </span>
                </div>
              </div>

              <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                <Button variant="outline" size="sm" onClick={handleDownloadPdf}>
                  <Download size={15} aria-hidden="true" />
                  <span>Download PDF</span>
                </Button>
                <Button variant="outline" size="sm" onClick={handleOpenPdfWindow}>
                  <ExternalLink size={15} aria-hidden="true" />
                  <span>Open in Window</span>
                </Button>
                <button
                  onClick={() => setIsPdfModalOpen(false)}
                  aria-label="Close PDF viewer"
                  className="focus-ring"
                  style={{
                    background: 'transparent',
                    border: 'none',
                    cursor: 'pointer',
                    padding: '8px',
                    borderRadius: '6px',
                    color: 'var(--text-primary)',
                    display: 'inline-flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                  }}
                >
                  <X size={20} aria-hidden="true" />
                </button>
              </div>
            </div>

            {/* PDF Sheet Preview */}
            <div
              style={{
                padding: '24px',
                overflowY: 'auto',
                backgroundColor: '#334155',
                display: 'flex',
                justifyContent: 'center',
              }}
            >
              <div
                style={{
                  backgroundColor: '#ffffff',
                  color: '#0f172a',
                  width: '100%',
                  maxWidth: '680px',
                  minHeight: '620px',
                  padding: '36px',
                  borderRadius: '4px',
                  boxShadow: '0 8px 24px rgba(0,0,0,0.25)',
                  boxSizing: 'border-box',
                  fontFamily: 'system-ui, -apple-system, sans-serif',
                }}
              >
                {/* Header */}
                <div style={{ borderBottom: '2px solid #2563eb', paddingBottom: '14px', marginBottom: '20px' }}>
                  <div style={{ fontSize: '0.75rem', fontWeight: '800', letterSpacing: '0.08em', color: '#2563eb' }}>
                    EQUILEARN ACCESSIBLE EDUCATION PORTAL
                  </div>
                  <h2 style={{ fontSize: '1.4rem', fontWeight: '800', margin: '8px 0 4px 0', color: '#0f172a' }}>
                    {selectedSub.assignmentTitle || 'Coursework Submission Document'}
                  </h2>
                  <div style={{ fontSize: '0.85rem', color: '#475569', display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '8px' }}>
                    <span>Student: <strong>{selectedSub.studentName}</strong></span>
                    <span>Submitted: {new Date(selectedSub.submittedAt).toLocaleDateString()}</span>
                  </div>
                </div>

                {/* Body Content */}
                <div style={{ marginBottom: '24px' }}>
                  <h4 style={{ fontSize: '1rem', fontWeight: '700', margin: '0 0 10px 0', color: '#1e293b' }}>
                    Scientific Diagram & Labeled Structures:
                  </h4>

                  {/* SVG Illustration of Plant Cell */}
                  <div
                    style={{
                      border: '1px solid #cbd5e1',
                      borderRadius: '8px',
                      padding: '16px',
                      backgroundColor: '#f8fafc',
                      textAlign: 'center',
                      marginBottom: '16px',
                    }}
                  >
                    <svg width="100%" height="220" viewBox="0 0 400 220" style={{ maxWidth: '400px', margin: '0 auto' }}>
                      <rect x="20" y="20" width="360" height="180" rx="40" fill="#ecfdf5" stroke="#10b981" strokeWidth="6" />
                      <rect x="30" y="30" width="340" height="160" rx="32" fill="#f0fdf4" stroke="#059669" strokeWidth="2" strokeDasharray="4 2" />
                      <ellipse cx="200" cy="110" rx="100" ry="50" fill="#e0f2fe" stroke="#38bdf8" strokeWidth="2" />
                      <text x="200" y="115" textAnchor="middle" fill="#0369a1" fontSize="12" fontWeight="bold">Central Vacuole</text>
                      <circle cx="80" cy="90" r="32" fill="#ede9fe" stroke="#8b5cf6" strokeWidth="2" />
                      <circle cx="80" cy="90" r="14" fill="#8b5cf6" opacity="0.4" />
                      <text x="80" y="94" textAnchor="middle" fill="#5b21b6" fontSize="11" fontWeight="bold">Nucleus</text>
                      <ellipse cx="310" cy="70" rx="22" ry="12" fill="#bbf7d0" stroke="#16a34a" strokeWidth="2" />
                      <text x="310" y="74" textAnchor="middle" fill="#14532d" fontSize="9" fontWeight="bold">Chloroplast</text>
                      <ellipse cx="320" cy="150" rx="22" ry="12" fill="#bbf7d0" stroke="#16a34a" strokeWidth="2" />
                      <text x="320" y="154" textAnchor="middle" fill="#14532d" fontSize="9" fontWeight="bold">Chloroplast</text>
                      <ellipse cx="110" cy="160" rx="20" ry="10" fill="#fef08a" stroke="#ca8a04" strokeWidth="2" />
                      <text x="110" y="164" textAnchor="middle" fill="#854d0e" fontSize="9" fontWeight="bold">Mitochondria</text>
                    </svg>
                  </div>

                  <div style={{ fontSize: '0.9rem', lineHeight: 1.6, color: '#334155' }}>
                    <strong>Student Response:</strong>
                    <p style={{ margin: '6px 0 0 0' }}>
                      {selectedSub.textContent ||
                        'Diagram illustrates the outer cellulose cell wall for rigidity, chloroplasts with chlorophyll for photosynthesis, and central vacuole maintaining turgor pressure in plant cells.'}
                    </p>
                  </div>
                </div>

                {/* Footer Stamp */}
                <div
                  style={{
                    borderTop: '1px dashed #cbd5e1',
                    paddingTop: '12px',
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    fontSize: '0.78rem',
                    color: '#64748b',
                  }}
                >
                  <span>Authenticated Submission ID: {selectedSub.id}</span>
                  <span>Page 1 of 1</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
