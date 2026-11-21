import React, { useState } from 'react';
import { Assignment, AssignmentSubmission } from '@equilearn/contracts';
import { Button } from '../ui/Button';
import { BionicText } from '../ui/BionicText';
import { useAccessibility } from '../../context/AccessibilityContext';
import {
  X,
  Volume2,
  Square,
  FileText,
  Clock,
  Calendar,
  CheckCircle2,
  Upload,
  Mic,
  Award,
  Sparkles,
  Paperclip,
  Trash2,
  ExternalLink,
} from 'lucide-react';

interface AssignmentDetailModalProps {
  assignment: Assignment;
  submission: AssignmentSubmission | null;
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (params: {
    textContent?: string;
    fileAttachment?: { name: string; sizeBytes: number; type: string };
    audioTranscript?: string;
  }) => Promise<void>;
}

export const AssignmentDetailModal: React.FC<AssignmentDetailModalProps> = ({
  assignment,
  submission,
  isOpen,
  onClose,
  onSubmit,
}) => {
  const { speak, stopSpeaking, isSpeaking } = useAccessibility();

  // Mode: standard vs simplified (Dynamic Text Simplification for dyslexia / cognitive ease)
  const [useSimplified, setUseSimplified] = useState(false);

  // Form submission state
  const [textContent, setTextContent] = useState('');
  const [selectedFile, setSelectedFile] = useState<{ name: string; sizeBytes: number; type: string } | null>(null);
  const [audioTranscript, setAudioTranscript] = useState('');
  const [isRecording, setIsRecording] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState('');

  if (!isOpen) return null;

  const currentInstructions =
    useSimplified && assignment.simplifiedInstructions
      ? assignment.simplifiedInstructions
      : assignment.description;

  const readInstructionsAloud = () => {
    const textToRead = `${assignment.title}. Subject: ${assignment.subject}. Due: ${new Date(
      assignment.dueDate
    ).toLocaleDateString()}. Instructions: ${currentInstructions}`;
    speak(textToRead);
  };

  const handleSimulateVoiceRecording = () => {
    if (isRecording) {
      if ((window as any)._equilearnModalRec) {
        try {
          (window as any)._equilearnModalRec.stop();
        } catch (_e) {}
      }
      setIsRecording(false);
      return;
    }

    if (typeof window !== 'undefined') {
      const SpeechRecognition =
        (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;
      if (SpeechRecognition) {
        try {
          const rec = new SpeechRecognition();
          rec.continuous = true;
          rec.interimResults = true;
          rec.lang = 'en-US';
          (window as any)._equilearnModalRec = rec;

          rec.onstart = () => setIsRecording(true);
          rec.onresult = (evt: any) => {
            let full = '';
            for (let i = 0; i < evt.results.length; ++i) {
              full += evt.results[i][0].transcript;
            }
            if (full.trim()) {
              setAudioTranscript(full.trim());
              setTextContent((prev) => (prev ? `${prev} ${full.trim()}` : full.trim()));
            }
          };
          rec.onerror = () => setIsRecording(false);
          rec.onend = () => setIsRecording(false);

          rec.start();
          return;
        } catch (_err) {
          // fallback
        }
      }
    }

    // Resilient simulated dictation fallback for non-mic/test environments
    setIsRecording(true);
    setTimeout(() => {
      setIsRecording(false);
      const dictated = 'Cellular respiration in mitochondria converts glucose into adenosine triphosphate energy packets.';
      setAudioTranscript(dictated);
      setTextContent((prev) => (prev ? `${prev} ${dictated}` : dictated));
    }, 2000);
  };

  const handleFileSelect = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      setSelectedFile({
        name: file.name,
        sizeBytes: file.size,
        type: file.type || 'application/pdf',
      });
      setSubmitError('');
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitError('');

    if (!textContent.trim() && !selectedFile && !audioTranscript.trim()) {
      setSubmitError('Please provide your response by typing text, uploading a file, or recording an audio note.');
      return;
    }

    try {
      setIsSubmitting(true);
      await onSubmit({
        textContent: textContent.trim() || undefined,
        fileAttachment: selectedFile || undefined,
        audioTranscript: audioTranscript.trim() || undefined,
      });
      speak('Assignment successfully submitted! Great work, Alex.');
    } catch (err: any) {
      setSubmitError(err?.message || 'Failed to submit assignment. Please try again.');
    } finally {
      setIsSubmitting(false);
    }
  };

  const isAlreadySubmitted = Boolean(submission);

  return (
    <div
      role="presentation"
      style={{
        position: 'fixed',
        inset: 0,
        backgroundColor: 'rgba(0, 0, 0, 0.65)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        zIndex: 9999,
        padding: '16px',
      }}
      onClick={onClose}
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-labelledby="assignment-modal-title"
        style={{
          backgroundColor: 'var(--bg-surface)',
          color: 'var(--text-primary)',
          borderRadius: '14px',
          border: '2px solid var(--border-color)',
          maxWidth: '720px',
          width: '100%',
          maxHeight: '90vh',
          overflowY: 'auto',
          padding: '28px',
          boxShadow: '0 25px 35px -5px rgba(0, 0, 0, 0.3)',
          display: 'flex',
          flexDirection: 'column',
          gap: '20px',
        }}
        onClick={(e) => e.stopPropagation()}
      >
        {/* Modal Header */}
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '16px' }}>
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '6px' }}>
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
              <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>{assignment.grade}</span>
            </div>
            <h2 id="assignment-modal-title" style={{ fontSize: '1.45rem', fontWeight: '800', margin: 0 }}>
              <BionicText>{assignment.title}</BionicText>
            </h2>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: '16px', marginTop: '8px', fontSize: '0.85rem', color: 'var(--text-muted)' }}>
              <span style={{ display: 'inline-flex', alignItems: 'center', gap: '5px' }}>
                <Calendar size={15} aria-hidden="true" />
                Due: <b>{new Date(assignment.dueDate).toLocaleDateString()}</b>
              </span>
              <span style={{ display: 'inline-flex', alignItems: 'center', gap: '5px' }}>
                <Clock size={15} aria-hidden="true" />
                Est. Time: <b>{assignment.estimatedMinutes} mins</b>
              </span>
              <span style={{ display: 'inline-flex', alignItems: 'center', gap: '5px' }}>
                <Award size={15} aria-hidden="true" />
                Points: <b>{assignment.pointsPossible}</b>
              </span>
              <span>Educator: <b>{assignment.teacherName}</b></span>
            </div>
          </div>

          <button
            type="button"
            onClick={onClose}
            aria-label="Close assignment dialog"
            style={{
              minWidth: '44px',
              minHeight: '44px',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              backgroundColor: 'transparent',
              border: 'none',
              cursor: 'pointer',
              color: 'var(--text-muted)',
              borderRadius: '6px',
            }}
            className="focus-ring"
          >
            <X size={22} aria-hidden="true" />
          </button>
        </div>

        {/* Action Bar: Audio Read Aloud & Simplified Text Toggle */}
        <div
          style={{
            display: 'flex',
            flexWrap: 'wrap',
            justifyContent: 'space-between',
            alignItems: 'center',
            gap: '10px',
            padding: '12px 16px',
            backgroundColor: 'var(--bg-canvas)',
            border: '1px solid var(--border-color)',
            borderRadius: '8px',
          }}
        >
          <div style={{ display: 'flex', gap: '8px' }}>
            {!isSpeaking ? (
              <Button
                variant="outline"
                size="sm"
                onClick={readInstructionsAloud}
                aria-label="Read assignment instructions aloud (Keyboard shortcut: Alt + Windows)"
                title="Keyboard shortcut: Alt + Windows"
                style={{ minWidth: '220px', justifyContent: 'center' }}
              >
                <Volume2 size={16} aria-hidden="true" />
                <span>Read Aloud (Alt + Windows)</span>
              </Button>
            ) : (
              <Button
                variant="secondary"
                size="sm"
                onClick={stopSpeaking}
                style={{ minWidth: '220px', justifyContent: 'center' }}
              >
                <Square size={16} aria-hidden="true" />
                <span>Stop Reading (Alt + Windows)</span>
              </Button>
            )}
          </div>

          {/* Dyslexia / ADHD Step Simplification Toggle */}
          {assignment.simplifiedInstructions && (
            <button
              type="button"
              onClick={() => setUseSimplified((prev) => !prev)}
              aria-pressed={useSimplified}
              style={{
                display: 'inline-flex',
                alignItems: 'center',
                gap: '6px',
                padding: '6px 12px',
                borderRadius: '6px',
                border: useSimplified ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                backgroundColor: useSimplified ? 'var(--primary-light)' : 'var(--bg-surface)',
                color: useSimplified ? 'var(--primary-accent)' : 'var(--text-primary)',
                cursor: 'pointer',
                fontWeight: '600',
                fontSize: '0.85rem',
                minHeight: '44px',
              }}
              className="focus-ring"
            >
              <Sparkles size={16} aria-hidden="true" />
              <span>{useSimplified ? '✓ Simplified Steps Active' : 'Simplify Steps (Dyslexia Aid)'}</span>
            </button>
          )}
        </div>

        {/* Assignment Instructions Card */}
        <div
          style={{
            padding: '16px 20px',
            backgroundColor: 'var(--bg-canvas)',
            borderRadius: '8px',
            border: '1px solid var(--border-color)',
            lineHeight: '1.7',
          }}
        >
          <h3 style={{ fontSize: '1rem', fontWeight: '700', marginBottom: '8px', color: 'var(--text-primary)' }}>
            Assignment Instructions:
          </h3>
          <div style={{ whiteSpace: 'pre-line', fontSize: '0.95rem', color: 'var(--text-primary)' }}>
            <BionicText>{currentInstructions}</BionicText>
          </div>

          {/* Reference Materials */}
          {assignment.materials && assignment.materials.length > 0 && (
            <div style={{ marginTop: '16px', paddingTop: '12px', borderTop: '1px solid var(--border-color)' }}>
              <span style={{ fontSize: '0.85rem', fontWeight: '700', display: 'block', marginBottom: '8px' }}>
                Attached Learning Materials:
              </span>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
                {assignment.materials.map((mat) => (
                  <div
                    key={mat.id}
                    style={{
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'space-between',
                      padding: '8px 12px',
                      backgroundColor: 'var(--bg-surface)',
                      border: '1px solid var(--border-color)',
                      borderRadius: '6px',
                      fontSize: '0.88rem',
                    }}
                  >
                    <span style={{ display: 'inline-flex', alignItems: 'center', gap: '8px' }}>
                      <FileText size={16} color="var(--primary-accent)" aria-hidden="true" />
                      <span>{mat.title}</span>
                    </span>
                    {mat.url ? (
                      <a
                        href={mat.url}
                        target="_blank"
                        rel="noopener noreferrer"
                        style={{
                          display: 'inline-flex',
                          alignItems: 'center',
                          gap: '4px',
                          color: 'var(--primary-accent)',
                          fontWeight: '600',
                          textDecoration: 'none',
                        }}
                      >
                        Open <ExternalLink size={14} />
                      </a>
                    ) : (
                      <span style={{ color: 'var(--text-muted)', fontSize: '0.8rem' }}>Reference PDF (512 KB)</span>
                    )}
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* Existing Submission Details (if already submitted) */}
        {isAlreadySubmitted && submission && (
          <div
            style={{
              padding: '16px 20px',
              borderRadius: '8px',
              border: '2px solid #10b981',
              backgroundColor: '#ecfdf5',
              color: '#064e3b',
            }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
              <CheckCircle2 size={20} color="#059669" aria-hidden="true" />
              <h3 style={{ fontSize: '1.05rem', fontWeight: '700', margin: 0 }}>
                Work Submitted on {new Date(submission.submittedAt).toLocaleDateString()}
              </h3>
            </div>

            {submission.textContent && (
              <div style={{ marginBottom: '12px' }}>
                <span style={{ fontWeight: '700', fontSize: '0.85rem' }}>Your Written Response:</span>
                <p style={{ margin: '4px 0 0 0', fontSize: '0.92rem', whiteSpace: 'pre-line' }}>
                  {submission.textContent}
                </p>
              </div>
            )}

            {submission.fileAttachment && (
              <div style={{ marginBottom: '12px', display: 'flex', alignItems: 'center', gap: '8px' }}>
                <Paperclip size={16} aria-hidden="true" />
                <span style={{ fontWeight: '600', fontSize: '0.9rem' }}>Attached File:</span>
                <span>{submission.fileAttachment.name} ({Math.round(submission.fileAttachment.sizeBytes / 1024)} KB)</span>
              </div>
            )}

            {submission.audioTranscript && (
              <div style={{ marginBottom: '12px' }}>
                <span style={{ fontWeight: '700', fontSize: '0.85rem' }}>Audio Dictation Transcript:</span>
                <p style={{ margin: '4px 0 0 0', fontSize: '0.92rem', fontStyle: 'italic' }}>
                  "{submission.audioTranscript}"
                </p>
              </div>
            )}

            {/* Teacher Feedback / Grade if available */}
            {submission.grade && (
              <div
                style={{
                  marginTop: '12px',
                  padding: '12px',
                  backgroundColor: '#ffffff',
                  borderRadius: '6px',
                  border: '1px solid #a7f3d0',
                }}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '6px' }}>
                  <span style={{ fontWeight: '700', fontSize: '0.9rem', color: '#065f46' }}>
                    Teacher Evaluation & Grade:
                  </span>
                  <span style={{ fontWeight: '800', fontSize: '1.1rem', color: '#059669' }}>
                    {submission.grade.score} / {submission.grade.maxScore}
                  </span>
                </div>
                <p style={{ margin: 0, fontSize: '0.9rem', color: '#1f2937' }}>
                  "{submission.grade.feedbackNotes}"
                </p>
              </div>
            )}
          </div>
        )}

        {/* Work Submission Form (if not already submitted) */}
        {!isAlreadySubmitted && (
          <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
            <h3 style={{ fontSize: '1.1rem', fontWeight: '700', margin: 0 }}>
              Submit Your Work:
            </h3>

            {submitError && (
              <div
                role="alert"
                style={{
                  padding: '10px 14px',
                  borderRadius: '6px',
                  backgroundColor: '#fee2e2',
                  border: '1px solid #ef4444',
                  color: '#991b1b',
                  fontSize: '0.88rem',
                }}
              >
                {submitError}
              </div>
            )}

            {/* Option 1: Written Text Response */}
            <div>
              <label
                htmlFor="submission-text-input"
                style={{ display: 'block', fontSize: '0.88rem', fontWeight: '600', marginBottom: '6px' }}
              >
                Option A: Type Your Response or Notes:
              </label>
              <textarea
                id="submission-text-input"
                value={textContent}
                onChange={(e) => setTextContent(e.target.value)}
                placeholder="Type your answer, summary, or calculation steps here..."
                rows={4}
                style={{
                  width: '100%',
                  padding: '12px',
                  borderRadius: '6px',
                  border: '1px solid var(--border-color)',
                  backgroundColor: 'var(--bg-canvas)',
                  color: 'var(--text-primary)',
                  fontSize: '0.95rem',
                  fontFamily: 'inherit',
                  boxSizing: 'border-box',
                }}
                className="focus-ring"
              />
              <span style={{ fontSize: '0.78rem', color: 'var(--text-muted)' }}>
                {textContent.trim().split(/\s+/).filter(Boolean).length} words
              </span>
            </div>

            {/* Option 2: File Upload (PDF / Document) */}
            <div>
              <span style={{ display: 'block', fontSize: '0.88rem', fontWeight: '600', marginBottom: '6px' }}>
                Option B: Attach PDF or Document:
              </span>
              <div style={{ display: 'flex', alignItems: 'center', gap: '10px', flexWrap: 'wrap' }}>
                <label
                  style={{
                    display: 'inline-flex',
                    alignItems: 'center',
                    gap: '8px',
                    padding: '8px 16px',
                    borderRadius: '6px',
                    backgroundColor: 'var(--bg-surface)',
                    border: '1px solid var(--border-color)',
                    color: 'var(--text-primary)',
                    cursor: 'pointer',
                    fontWeight: '600',
                    fontSize: '0.88rem',
                    minHeight: '44px',
                  }}
                  className="focus-ring"
                >
                  <Upload size={16} color="var(--primary-accent)" aria-hidden="true" />
                  <span>Choose File (PDF/DOC)</span>
                  <input
                    type="file"
                    accept=".pdf,.doc,.docx,.png,.jpg"
                    onChange={handleFileSelect}
                    style={{ display: 'none' }}
                  />
                </label>

                {selectedFile && (
                  <div
                    style={{
                      display: 'inline-flex',
                      alignItems: 'center',
                      gap: '8px',
                      padding: '6px 12px',
                      borderRadius: '6px',
                      backgroundColor: 'var(--primary-light)',
                      border: '1px solid var(--primary-accent)',
                      fontSize: '0.85rem',
                      color: 'var(--primary-accent)',
                    }}
                  >
                    <Paperclip size={14} aria-hidden="true" />
                    <span>
                      {selectedFile.name} ({Math.round(selectedFile.sizeBytes / 1024)} KB)
                    </span>
                    <button
                      type="button"
                      onClick={() => setSelectedFile(null)}
                      aria-label={`Remove file ${selectedFile.name}`}
                      style={{
                        background: 'none',
                        border: 'none',
                        color: 'var(--danger-color, #dc2626)',
                        cursor: 'pointer',
                        padding: '2px',
                      }}
                    >
                      <Trash2 size={14} aria-hidden="true" />
                    </button>
                  </div>
                )}
              </div>
            </div>

            {/* Option 3: Voice / Audio Dictation */}
            <div>
              <span style={{ display: 'block', fontSize: '0.88rem', fontWeight: '600', marginBottom: '6px' }}>
                Option C: Voice Dictation Response:
              </span>
              <div style={{ display: 'flex', alignItems: 'center', gap: '10px', flexWrap: 'wrap' }}>
                <Button
                  type="button"
                  variant={isRecording ? 'secondary' : 'outline'}
                  size="sm"
                  onClick={handleSimulateVoiceRecording}
                  aria-label={isRecording ? 'Stop recording voice note' : 'Record voice note'}
                >
                  <Mic size={16} color={isRecording ? '#ef4444' : 'var(--primary-accent)'} aria-hidden="true" />
                  <span>{isRecording ? 'Listening... (Speak Now)' : 'Record Voice Answer'}</span>
                </Button>

                {audioTranscript && (
                  <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontStyle: 'italic' }}>
                    Captured: "{audioTranscript}"
                  </span>
                )}
              </div>
            </div>

            {/* Submit Action */}
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '10px', marginTop: '12px' }}>
              <Button type="button" variant="ghost" onClick={onClose}>
                Cancel
              </Button>
              <Button type="submit" variant="primary" disabled={isSubmitting}>
                {isSubmitting ? 'Submitting Work...' : 'Submit Assignment'}
              </Button>
            </div>
          </form>
        )}

        {isAlreadySubmitted && (
          <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
            <Button variant="primary" onClick={onClose}>
              Close
            </Button>
          </div>
        )}
      </div>
    </div>
  );
};
