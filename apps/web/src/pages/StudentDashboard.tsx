import React, { useState, useEffect, useCallback } from 'react';
import { Assignment, AssignmentSubmission, ClassScheduleItem, FlashcardDeck, EducationalResource } from '@equilearn/contracts';
import { studentService } from '../services/studentService';
import { useAuth } from '../context/AuthContext';
import { useAccessibility } from '../context/AccessibilityContext';
import { AssignmentCard } from '../components/student/AssignmentCard';
import { AssignmentDetailModal } from '../components/student/AssignmentDetailModal';
import { ClassScheduleView } from '../components/student/ClassScheduleView';
import { FlashcardsStudyTool } from '../components/student/FlashcardsStudyTool';
import { FocusModeTimer } from '../components/student/FocusModeTimer';
import { EducationalResourcesView } from '../components/student/EducationalResourcesView';
import { useVoiceCommands } from '../hooks/useVoiceCommands';
import { StudentVoiceControlBar } from '../components/StudentVoiceControlBar';
import { BionicText } from '../components/ui/BionicText';
import { Button } from '../components/ui/Button';
import { Card } from '../components/ui/Card';
import {
  BookOpen,
  Calendar,
  Layers,
  Clock,
  Volume2,
  Square,
  CheckCircle2,
  FolderOpen,
} from 'lucide-react';

export const StudentDashboard: React.FC = () => {
  const { currentUser } = useAuth();
  const { speak, stopSpeaking, isSpeaking, setPageSpeechContent } = useAccessibility();

  // Active Tab: assignments | schedule | flashcards | focus | resources
  const [activeTab, setActiveTab] = useState<'assignments' | 'schedule' | 'flashcards' | 'focus' | 'resources'>('assignments');

  // Data states
  const [assignments, setAssignments] = useState<Assignment[]>([]);
  const [submissions, setSubmissions] = useState<AssignmentSubmission[]>([]);
  const [schedule, setSchedule] = useState<ClassScheduleItem[]>([]);
  const [flashcardDecks, setFlashcardDecks] = useState<FlashcardDeck[]>([]);
  const [resources, setResources] = useState<EducationalResource[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [assignmentFilter, setAssignmentFilter] = useState<'all' | 'due' | 'submitted' | 'graded'>('all');

  // Selected assignment for detail modal
  const [selectedAssignment, setSelectedAssignment] = useState<Assignment | null>(null);
  const [isModalOpen, setIsModalOpen] = useState(false);

  const studentId = currentUser?.id || 'usr-student-001';
  const studentName = currentUser?.fullName || 'Alex Rivera';

  // Load all student data
  const loadData = useCallback(async () => {
    setIsLoading(true);
    try {
      const [asgs, subs, sched, decks, res] = await Promise.all([
        studentService.getAssignments(),
        studentService.getSubmissions(studentId),
        studentService.getClassSchedule(),
        studentService.getFlashcardDecks(),
        studentService.getEducationalResources(),
      ]);
      setAssignments(asgs);
      setSubmissions(subs);
      setSchedule(sched);
      setFlashcardDecks(decks);
      setResources(res);
    } catch (err) {
      console.error('Failed to load student data:', err);
    } finally {
      setIsLoading(false);
    }
  }, [studentId]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  // Register audio read-aloud summary whenever activeTab changes
  useEffect(() => {
    const dueCount = assignments.filter((a) => a.status !== 'submitted' && a.status !== 'graded').length;
    const summaryText = `Student Learning Workspace. Welcome back ${studentName}. You have ${dueCount} active assignments pending, and your next class is Biology at 9:00 AM. Press Alt plus Windows to hear this summary at any time, or press Alt plus A for accessibility options.`;
    setPageSpeechContent(summaryText);
  }, [assignments, studentName, setPageSpeechContent]);

  const handleOpenAssignment = (assignment: Assignment) => {
    setSelectedAssignment(assignment);
    setIsModalOpen(true);
  };

  // Assistive Speech Services (Phase 8): Strictly for Student Learning Workspace
  const voice = useVoiceCommands({
    enabled: true,
    context: 'student_dashboard',
    onCommand: (cmd) => {
      if (cmd.intent === 'navigate' && cmd.target) {
        if (['assignments', 'schedule', 'flashcards', 'focus', 'resources'].includes(cmd.target)) {
          setActiveTab(cmd.target as any);
        }
      } else if (cmd.intent === 'focus_timer') {
        setActiveTab('focus');
        window.dispatchEvent(new CustomEvent('equilearn:timer-command', { detail: cmd }));
      } else if (cmd.intent === 'flashcards') {
        setActiveTab('flashcards');
        window.dispatchEvent(new CustomEvent('equilearn:flashcard-command', { detail: cmd }));
      } else if (cmd.intent === 'assignments') {
        if (cmd.action === 'filter_subject') {
          setActiveTab('assignments');
          const subj = cmd.parameters?.subject;
          if (subj === 'all') {
            setAssignmentFilter('all');
          }
        } else if (cmd.action === 'open_assignment') {
          if (filteredAssignments.length > 0) {
            handleOpenAssignment(filteredAssignments[0]);
          }
        }
      } else if (cmd.action === 'read_page') {
        const dueCount = assignments.filter((a) => a.status !== 'submitted' && a.status !== 'graded').length;
        speak(
          `Student Learning Workspace. You have ${dueCount} assignments due this week. Currently viewing ${activeTab}.`
        );
      } else if (cmd.action === 'stop_speech') {
        stopSpeaking();
      }
    },
  });

  const handleSubmitWork = async (params: {
    textContent?: string;
    fileAttachment?: { name: string; sizeBytes: number; type: string };
    audioTranscript?: string;
  }) => {
    if (!selectedAssignment) return;

    await studentService.submitAssignment({
      assignmentId: selectedAssignment.id,
      studentId,
      studentName,
      submissionType:
        params.fileAttachment && params.textContent
          ? 'mixed'
          : params.fileAttachment
          ? 'file'
          : params.textContent
          ? 'text'
          : 'audio_transcript',
      textContent: params.textContent,
      fileAttachment: params.fileAttachment,
      audioTranscript: params.audioTranscript,
    });

    // Reload data to reflect submission status
    await loadData();
    setIsModalOpen(false);
  };

  const handleToggleMastery = async (deckId: string, cardId: string) => {
    await studentService.toggleCardMastery(deckId, cardId);
    const updated = await studentService.getFlashcardDecks();
    setFlashcardDecks(updated);
  };

  const handleAddCustomCard = async (
    deckId: string,
    card: { front: string; back: string; hint?: string; subject: string }
  ) => {
    await studentService.addCustomFlashcard(deckId, card);
    const updated = await studentService.getFlashcardDecks();
    setFlashcardDecks(updated);
  };

  const currentSubmission = selectedAssignment
    ? submissions.find((s) => s.assignmentId === selectedAssignment.id) || null
    : null;

  // Filtered assignments
  const filteredAssignments = assignments.filter((a) => {
    if (assignmentFilter === 'due') return a.status === 'not_started' || a.status === 'in_progress';
    if (assignmentFilter === 'submitted') return a.status === 'submitted';
    if (assignmentFilter === 'graded') return a.status === 'graded';
    return true;
  });

  const dueSoonCount = assignments.filter((a) => a.status === 'not_started' || a.status === 'in_progress').length;
  const gradedCount = assignments.filter((a) => a.status === 'graded').length;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      {/* Top Welcome Banner */}
      <div
        style={{
          display: 'flex',
          flexWrap: 'wrap',
          justifyContent: 'space-between',
          alignItems: 'center',
          gap: '16px',
          padding: '20px 24px',
          backgroundColor: 'var(--bg-surface)',
          border: '1px solid var(--border-color)',
          borderRadius: '12px',
        }}
      >
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '4px' }}>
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
              Dyslexic & Visually Impaired Accommodations Active
            </span>
          </div>
          <h2 style={{ fontSize: '1.6rem', fontWeight: '800', margin: 0, color: 'var(--text-primary)' }}>
            <BionicText>Student Learning Workspace</BionicText>
          </h2>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.92rem', margin: '4px 0 0 0' }}>
            <BionicText>
              Welcome back, {studentName}. You have {dueSoonCount} assignments due this week.
            </BionicText>
          </p>
        </div>

        {/* Global Read Aloud Audio Button */}
        <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
          {!isSpeaking ? (
            <Button
              variant="outline"
              size="sm"
              onClick={() =>
                speak(
                  `Student Learning Workspace. You have ${dueSoonCount} assignments due this week, and ${gradedCount} graded assignments. Press Alt plus Windows anytime to toggle speech, or press Alt plus A for reading preferences.`
                )
              }
              aria-label="Read dashboard summary aloud (Alt + Windows)"
              title="Keyboard shortcut: Alt + Windows"
              style={{ minWidth: '220px', justifyContent: 'center' }}
            >
              <Volume2 size={16} color="var(--primary-accent)" aria-hidden="true" />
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
              <span>Stop Audio (Alt + Windows)</span>
            </Button>
          )}
        </div>
      </div>

      {/* Navigation Tabs Bar */}
      <div
        role="tablist"
        aria-label="Student workspace sections"
        style={{
          display: 'flex',
          flexWrap: 'wrap',
          gap: '8px',
          borderBottom: '1px solid var(--border-color)',
          paddingBottom: '12px',
        }}
      >
        {[
          { id: 'assignments', label: 'Assignments & Work', count: dueSoonCount, icon: <BookOpen size={16} /> },
          { id: 'schedule', label: 'Class Routine & Schedule', icon: <Calendar size={16} /> },
          { id: 'flashcards', label: 'Study Flashcards', icon: <Layers size={16} /> },
          { id: 'focus', label: 'Focus Mode Timer', icon: <Clock size={16} /> },
          { id: 'resources', label: 'Learning Hub', icon: <FolderOpen size={16} /> },
        ].map((tab) => {
          const isSelected = activeTab === tab.id;
          return (
            <button
              key={tab.id}
              role="tab"
              aria-selected={isSelected}
              onClick={() => setActiveTab(tab.id as typeof activeTab)}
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
              className="focus-ring"
            >
              {tab.icon}
              <span>{tab.label}</span>
              {typeof tab.count === 'number' && tab.count > 0 && (
                <span
                  style={{
                    backgroundColor: isSelected ? 'var(--primary-accent)' : 'var(--border-color)',
                    color: isSelected ? '#ffffff' : 'var(--text-primary)',
                    borderRadius: '10px',
                    padding: '1px 7px',
                    fontSize: '0.75rem',
                    fontWeight: '700',
                  }}
                >
                  {tab.count}
                </span>
              )}
            </button>
          );
        })}
      </div>

      {/* Tab 1: Assignments & Work (Core Vertical Slice) */}
      {activeTab === 'assignments' && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
          {/* Sub-Filter Chips */}
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '10px' }}>
            <div style={{ display: 'flex', gap: '6px' }}>
              {(
                [
                  { id: 'all', label: 'All Assignments' },
                  { id: 'due', label: 'Due / Active' },
                  { id: 'submitted', label: 'Submitted' },
                  { id: 'graded', label: 'Graded & Evaluated' },
                ] as const
              ).map((chip) => {
                const isSelected = assignmentFilter === chip.id;
                return (
                  <button
                    key={chip.id}
                    onClick={() => setAssignmentFilter(chip.id)}
                    style={{
                      minHeight: '38px',
                      padding: '6px 14px',
                      borderRadius: '6px',
                      border: isSelected ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                      backgroundColor: isSelected ? 'var(--primary-light)' : 'var(--bg-surface)',
                      color: isSelected ? 'var(--primary-accent)' : 'var(--text-primary)',
                      fontWeight: isSelected ? '700' : '500',
                      fontSize: '0.82rem',
                      cursor: 'pointer',
                    }}
                    className="focus-ring"
                  >
                    {chip.label}
                  </button>
                );
              })}
            </div>

            <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
              Showing {filteredAssignments.length} assignment{filteredAssignments.length !== 1 ? 's' : ''}
            </span>
          </div>

          {/* Assignments Grid */}
          {isLoading ? (
            <Card>
              <div style={{ textAlign: 'center', padding: '36px', color: 'var(--text-muted)' }}>
                Loading your assignments and learning tasks...
              </div>
            </Card>
          ) : filteredAssignments.length === 0 ? (
            <Card>
              <div style={{ textAlign: 'center', padding: '40px 16px', color: 'var(--text-muted)' }}>
                <CheckCircle2 size={40} color="#10b981" style={{ margin: '0 auto 12px auto' }} />
                <h4 style={{ fontSize: '1.15rem', fontWeight: '700', margin: '0 0 6px 0' }}>
                  No Assignments in This View
                </h4>
                <p style={{ margin: 0, fontSize: '0.9rem' }}>
                  You have no pending assignments matching this category. Great job staying on track!
                </p>
              </div>
            </Card>
          ) : (
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))', gap: '20px' }}>
              {filteredAssignments.map((assignment) => (
                <AssignmentCard
                  key={assignment.id}
                  assignment={assignment}
                  onOpen={handleOpenAssignment}
                />
              ))}
            </div>
          )}
        </div>
      )}

      {/* Tab 2: Class Routine & Schedule */}
      {activeTab === 'schedule' && <ClassScheduleView schedule={schedule} />}

      {/* Tab 3: Spaced Repetition Flashcards */}
      {activeTab === 'flashcards' && (
        <FlashcardsStudyTool
          decks={flashcardDecks}
          onToggleMastery={handleToggleMastery}
          onAddCard={handleAddCustomCard}
        />
      )}

      {/* Tab 4: Focus Mode & Pomodoro Timer */}
      {activeTab === 'focus' && <FocusModeTimer />}

      {/* Tab 5: Curated Educational Learning Hub */}
      {activeTab === 'resources' && <EducationalResourcesView resources={resources} />}

      {/* Vertical Slice: Assignment Detail & Work Submission Modal */}
      {selectedAssignment && (
        <AssignmentDetailModal
          assignment={selectedAssignment}
          submission={currentSubmission}
          isOpen={isModalOpen}
          onClose={() => setIsModalOpen(false)}
          onSubmit={handleSubmitWork}
        />
      )}

      {/* Assistive Student Voice Control Floating Bar */}
      <StudentVoiceControlBar
        isListening={voice.isListening}
        transcript={voice.transcript}
        interimTranscript={voice.interimTranscript}
        feedbackMessage={voice.feedbackMessage}
        toggleListening={voice.toggleListening}
        onSimulateCommand={voice.simulateCommand}
      />
    </div>
  );
};
