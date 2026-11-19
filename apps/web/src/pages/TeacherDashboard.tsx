import React, { useState, useEffect, useCallback } from 'react';
import {
  Announcement,
  AnnouncementPriority,
  IEPAssessmentRecord,
} from '@equilearn/contracts';
import { teacherService, TeacherSubmissionItem } from '../services/teacherService';
import { useAuth } from '../context/AuthContext';
import { AnnouncementsManager } from '../components/teacher/AnnouncementsManager';
import { GradingQueueView } from '../components/teacher/GradingQueueView';
import { IEPDiagnosticView } from '../components/teacher/IEPDiagnosticView';
import { Card } from '../components/ui/Card';
import { Megaphone, CheckCircle2, ClipboardList } from 'lucide-react';

export const TeacherDashboard: React.FC = () => {
  const { currentUser } = useAuth();
  const teacherName = currentUser?.fullName || 'Dr. Sarah Johnson';

  const [activeTab, setActiveTab] = useState<'announcements' | 'grading' | 'iep'>('announcements');
  const [announcements, setAnnouncements] = useState<Announcement[]>([]);
  const [submissions, setSubmissions] = useState<TeacherSubmissionItem[]>([]);
  const [iepRecords, setIepRecords] = useState<IEPAssessmentRecord[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  const loadTeacherData = useCallback(async () => {
    setIsLoading(true);
    try {
      const [annData, subData, iepData] = await Promise.all([
        teacherService.getAnnouncements(),
        teacherService.getSubmissionsForGrading(),
        teacherService.getIEPRecords(),
      ]);
      setAnnouncements(annData);
      setSubmissions(subData);
      setIepRecords(iepData);
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    loadTeacherData();
  }, [loadTeacherData]);

  const handleCreateAnnouncement = async (payload: {
    title: string;
    content: string;
    priority: AnnouncementPriority;
    authorName: string;
    authorId?: string;
  }) => {
    const created = await teacherService.createAnnouncement({
      ...payload,
      authorId: currentUser?.id,
    });
    setAnnouncements((prev) => [created, ...prev]);
  };

  const handleGradeSubmission = async (
    submissionId: string,
    payload: { score: number; maxScore: number; feedbackNotes: string }
  ) => {
    const updated = await teacherService.gradeSubmission(submissionId, payload);
    if (updated) {
      setSubmissions((prev) =>
        prev.map((s) => (s.id === submissionId ? { ...s, status: 'graded', grade: updated.grade } : s))
      );
    }
  };

  const handleCreateAssignment = async (payload: {
    title: string;
    subject: string;
    grade: string;
    description: string;
    simplifiedInstructions?: string;
    estimatedMinutes: number;
    pointsPossible: number;
    teacherName: string;
    teacherId?: string;
  }) => {
    await teacherService.createAssignment({
      ...payload,
      teacherId: currentUser?.id,
    });
  };

  const handleSaveIEP = async (record: Omit<IEPAssessmentRecord, 'id' | 'evaluatedAt'>) => {
    const saved = await teacherService.saveIEPRecord({
      ...record,
      evaluatorId: currentUser?.id,
    } as any);
    setIepRecords((prev) => [saved, ...prev]);
  };

  const pendingGradingCount = submissions.filter((s) => s.status !== 'graded').length;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      {/* Top Educator Banner */}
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
            Welcome, {teacherName}
          </h2>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', margin: '4px 0 0 0' }}>
            Educator Command Center — Broadcast announcements, evaluate submissions, and manage 75-item IEP support plans.
          </p>
        </div>

        <div style={{ display: 'flex', gap: '16px', flexWrap: 'wrap' }}>
          <div style={{ textAlign: 'center', padding: '6px 14px', borderRadius: '8px', backgroundColor: 'var(--bg-surface-hover)' }}>
            <div style={{ fontSize: '1.25rem', fontWeight: '700', color: 'var(--primary-accent)' }}>{pendingGradingCount}</div>
            <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>To Grade</div>
          </div>
          <div style={{ textAlign: 'center', padding: '6px 14px', borderRadius: '8px', backgroundColor: 'var(--bg-surface-hover)' }}>
            <div style={{ fontSize: '1.25rem', fontWeight: '700', color: '#10b981' }}>{announcements.length}</div>
            <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Announcements</div>
          </div>
        </div>
      </div>

      {/* Navigation Tabs */}
      <div
        role="tablist"
        aria-label="Teacher workspace sections"
        style={{
          display: 'flex',
          flexWrap: 'wrap',
          gap: '8px',
          borderBottom: '1px solid var(--border-color)',
          paddingBottom: '12px',
        }}
      >
        {[
          { id: 'announcements', label: 'Class Announcements', icon: <Megaphone size={16} aria-hidden="true" /> },
          {
            id: 'grading',
            label: 'Grading & Assignments',
            count: pendingGradingCount,
            icon: <CheckCircle2 size={16} aria-hidden="true" />,
          },
          { id: 'iep', label: '75-Item IEP Diagnostic', icon: <ClipboardList size={16} aria-hidden="true" /> },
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
              {typeof tab.count === 'number' && tab.count > 0 && (
                <span
                  style={{
                    backgroundColor: isSelected ? 'var(--primary-accent)' : 'var(--border-color)',
                    color: isSelected ? '#ffffff' : 'var(--text-primary)',
                    borderRadius: '999px',
                    padding: '2px 8px',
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

      {/* Tab Content */}
      {isLoading ? (
        <Card>
          <div style={{ textAlign: 'center', padding: '36px', color: 'var(--text-muted)' }}>
            Loading educator workspace...
          </div>
        </Card>
      ) : (
        <>
          {activeTab === 'announcements' && (
            <AnnouncementsManager
              announcements={announcements}
              teacherName={teacherName}
              onCreateAnnouncement={handleCreateAnnouncement}
            />
          )}

          {activeTab === 'grading' && (
            <GradingQueueView
              submissions={submissions}
              teacherName={teacherName}
              onGradeSubmission={handleGradeSubmission}
              onCreateAssignment={handleCreateAssignment}
            />
          )}

          {activeTab === 'iep' && (
            <IEPDiagnosticView
              records={iepRecords}
              evaluatorName={teacherName}
              onSaveRecord={handleSaveIEP}
            />
          )}
        </>
      )}
    </div>
  );
};
