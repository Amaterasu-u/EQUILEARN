import React, { useState, useMemo } from 'react';
import { IEPAssessmentRecord, IEPDomainId } from '@equilearn/contracts';
import {
  IEP_75_QUESTIONS,
  IEP_DOMAIN_LABELS,
  computeIEPSynthesis,
} from '../../data/iepDiagnostic75';
import { Card } from '../ui/Card';
import { Button } from '../ui/Button';
import { ClipboardList, Download, CheckCircle2, Info } from 'lucide-react';

interface IEPDiagnosticViewProps {
  records: IEPAssessmentRecord[];
  evaluatorName: string;
  onSaveRecord: (record: Omit<IEPAssessmentRecord, 'id' | 'evaluatedAt'>) => Promise<void>;
}

const DOMAIN_IDS = Object.keys(IEP_DOMAIN_LABELS) as IEPDomainId[];

const RATING_LABELS: Record<number, string> = {
  1: '1 - Intensive Support',
  2: '2 - Guided Support',
  3: '3 - Developing',
  4: '4 - Proficient',
  5: '5 - Independent',
};

export const IEPDiagnosticView: React.FC<IEPDiagnosticViewProps> = ({
  records,
  evaluatorName,
  onSaveRecord,
}) => {
  const [studentName, setStudentName] = useState('Alex Rivera');
  const [gradeLevel, setGradeLevel] = useState('Grade 10');
  const [activeDomain, setActiveDomain] = useState<IEPDomainId>('reading_phonological');
  const [educatorNotes, setEducatorNotes] = useState('');
  const [isSaving, setIsSaving] = useState(false);
  const [saveMessage, setSaveMessage] = useState('');

  // Initialize all 75 items to neutral score 3
  const [scores, setScores] = useState<Record<string, number>>(() => {
    const init: Record<string, number> = {};
    for (const q of IEP_75_QUESTIONS) {
      init[q.id] = 3;
    }
    return init;
  });

  const synthesis = useMemo(() => computeIEPSynthesis(scores), [scores]);
  const domainQuestions = useMemo(
    () => IEP_75_QUESTIONS.filter((q) => q.domain === activeDomain),
    [activeDomain]
  );

  const handleScoreChange = (questionId: string, value: number) => {
    setScores((prev) => ({ ...prev, [questionId]: value }));
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!studentName.trim()) return;
    setIsSaving(true);
    setSaveMessage('');
    try {
      await onSaveRecord({
        studentId: 'usr-student-001',
        studentName: studentName.trim(),
        gradeLevel: gradeLevel.trim() || 'Grade 10',
        evaluatorName,
        scores,
        domainSummaries: synthesis.domainSummaries,
        overallAverage: synthesis.overallAverage,
        recommendedAccommodations: synthesis.recommendedAccommodations,
        educatorNotes: educatorNotes.trim(),
      });
      setSaveMessage(`Saved 75-item IEP Support Profile for ${studentName}.`);
    } finally {
      setIsSaving(false);
    }
  };

  const handleExportJSON = () => {
    const payload = {
      studentName,
      gradeLevel,
      evaluatorName,
      evaluatedAt: new Date().toISOString(),
      totalItemsEvaluated: IEP_75_QUESTIONS.length,
      ...synthesis,
      educatorNotes,
      scores,
    };
    const blob = new Blob([JSON.stringify(payload, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `IEP_Support_Profile_${studentName.replace(/\s+/g, '_')}.json`;
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      {/* Ethics / Non-Medical Disclaimer */}
      <div
        role="note"
        style={{
          padding: '14px 18px',
          borderRadius: '8px',
          border: '1px solid var(--border-color)',
          backgroundColor: 'var(--bg-surface-hover)',
          display: 'flex',
          alignItems: 'flex-start',
          gap: '12px',
          fontSize: '0.875rem',
        }}
      >
        <Info size={20} color="var(--primary-accent)" style={{ flexShrink: 0, marginTop: '2px' }} aria-hidden="true" />
        <div>
          <strong>Educator Support Planning Tool (75-Item Matrix):</strong> This evaluation synthesizes classroom
          observations across 5 functional domains (15 items each) to recommend UDL/accessibility accommodations. It is
          for instructional planning only and does not constitute a clinical or medical diagnosis.
        </div>
      </div>

      <form onSubmit={handleSave} style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
        {/* Student Metadata Card */}
        <Card>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: '16px', alignItems: 'end' }}>
            <div>
              <label htmlFor="iep-student" style={{ display: 'block', fontWeight: '600', marginBottom: '6px' }}>
                Student Full Name
              </label>
              <input
                id="iep-student"
                type="text"
                required
                value={studentName}
                onChange={(e) => setStudentName(e.target.value)}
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
              <label htmlFor="iep-grade" style={{ display: 'block', fontWeight: '600', marginBottom: '6px' }}>
                Grade Level
              </label>
              <input
                id="iep-grade"
                type="text"
                value={gradeLevel}
                onChange={(e) => setGradeLevel(e.target.value)}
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

            <div style={{ display: 'flex', gap: '10px', flexWrap: 'wrap' }}>
              <Button type="button" variant="outline" size="sm" onClick={handleExportJSON}>
                <Download size={16} aria-hidden="true" />
                <span>Export JSON Report</span>
              </Button>
              <Button type="submit" variant="primary" size="sm" disabled={isSaving}>
                <ClipboardList size={16} aria-hidden="true" />
                <span>{isSaving ? 'Saving...' : 'Save 75-Item IEP Profile'}</span>
              </Button>
            </div>
          </div>

          {saveMessage && (
            <div
              role="status"
              style={{
                marginTop: '14px',
                padding: '10px 14px',
                borderRadius: '6px',
                backgroundColor: '#d1fae5',
                color: '#065f46',
                fontWeight: '600',
                display: 'flex',
                alignItems: 'center',
                gap: '8px',
              }}
            >
              <CheckCircle2 size={16} aria-hidden="true" />
              <span>{saveMessage}</span>
            </div>
          )}
        </Card>

        {/* Live 5-Domain Synthesis Bar */}
        <Card>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '14px' }}>
            <h3 style={{ fontSize: '1.15rem', fontWeight: '700', margin: 0 }}>
              Live Domain Synthesis ({IEP_75_QUESTIONS.length} Items Total)
            </h3>
            <span style={{ fontWeight: '700', color: 'var(--primary-accent)' }}>
              Overall Average: {synthesis.overallAverage} / 5.0
            </span>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '12px', marginBottom: '16px' }}>
            {synthesis.domainSummaries.map((d) => {
              const isSelected = activeDomain === d.domain;
              const pct = Math.round((d.averageScore / 5) * 100);
              return (
                <button
                  type="button"
                  key={d.domain}
                  onClick={() => setActiveDomain(d.domain)}
                  className="focus-ring"
                  style={{
                    textAlign: 'left',
                    minHeight: '44px',
                    padding: '12px',
                    borderRadius: '8px',
                    border: isSelected ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                    backgroundColor: isSelected ? 'var(--primary-light)' : 'var(--bg-surface-hover)',
                    color: 'var(--text-primary)',
                    cursor: 'pointer',
                  }}
                >
                  <div style={{ fontSize: '0.82rem', fontWeight: '700', marginBottom: '6px' }}>{d.label}</div>
                  <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginBottom: '6px' }}>
                    Avg: <strong>{d.averageScore}</strong> / 5 ({d.itemCount} items)
                  </div>
                  <div style={{ height: '6px', borderRadius: '999px', backgroundColor: 'var(--border-color)', overflow: 'hidden' }}>
                    <div
                      style={{
                        width: `${pct}%`,
                        height: '100%',
                        backgroundColor: d.averageScore < 3.0 ? '#f59e0b' : '#10b981',
                      }}
                    />
                  </div>
                </button>
              );
            })}
          </div>

          {/* Recommended Accommodations */}
          <div
            style={{
              padding: '14px',
              borderRadius: '8px',
              backgroundColor: 'var(--bg-primary)',
              border: '1px solid var(--border-color)',
            }}
          >
            <div style={{ fontWeight: '700', fontSize: '0.9rem', marginBottom: '8px' }}>
              Recommended Classroom Accommodations:
            </div>
            <ul style={{ margin: 0, paddingLeft: '20px', fontSize: '0.875rem', display: 'flex', flexDirection: 'column', gap: '4px' }}>
              {synthesis.recommendedAccommodations.map((rec, idx) => (
                <li key={idx}>{rec}</li>
              ))}
            </ul>
          </div>
        </Card>

        {/* Active Domain 15-Item Checklist */}
        <Card>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px', flexWrap: 'wrap', gap: '10px' }}>
            <h3 style={{ fontSize: '1.15rem', fontWeight: '700', margin: 0 }}>
              {IEP_DOMAIN_LABELS[activeDomain]} (15 Items)
            </h3>
            <div style={{ display: 'flex', gap: '8px' }}>
              {DOMAIN_IDS.map((id, idx) => (
                <button
                  type="button"
                  key={id}
                  onClick={() => setActiveDomain(id)}
                  className="focus-ring"
                  style={{
                    minHeight: '44px',
                    minWidth: '44px',
                    padding: '6px 12px',
                    borderRadius: '6px',
                    border: activeDomain === id ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                    backgroundColor: activeDomain === id ? 'var(--primary-light)' : 'var(--bg-surface)',
                    color: 'var(--text-primary)',
                    fontWeight: '700',
                    cursor: 'pointer',
                  }}
                >
                  D{idx + 1}
                </button>
              ))}
            </div>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
            {domainQuestions.map((q, index) => {
              const currentVal = scores[q.id] ?? 3;
              return (
                <div
                  key={q.id}
                  style={{
                    padding: '14px',
                    borderRadius: '8px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-surface-hover)',
                    display: 'flex',
                    flexDirection: 'column',
                    gap: '10px',
                  }}
                >
                  <div style={{ fontWeight: '600', fontSize: '0.95rem' }}>
                    {index + 1}. {q.prompt}
                  </div>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px' }} role="radiogroup" aria-label={q.prompt}>
                    {[1, 2, 3, 4, 5].map((val) => {
                      const selected = currentVal === val;
                      return (
                        <button
                          type="button"
                          key={val}
                          role="radio"
                          aria-checked={selected}
                          onClick={() => handleScoreChange(q.id, val)}
                          className="focus-ring"
                          style={{
                            minHeight: '44px',
                            padding: '6px 12px',
                            borderRadius: '6px',
                            border: selected ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                            backgroundColor: selected ? 'var(--primary-accent)' : 'var(--bg-surface)',
                            color: selected ? '#ffffff' : 'var(--text-primary)',
                            fontWeight: selected ? '700' : '500',
                            fontSize: '0.82rem',
                            cursor: 'pointer',
                          }}
                        >
                          {RATING_LABELS[val]}
                        </button>
                      );
                    })}
                  </div>
                </div>
              );
            })}
          </div>

          {/* Educator Notes */}
          <div style={{ marginTop: '20px' }}>
            <label htmlFor="iep-notes" style={{ display: 'block', fontWeight: '600', marginBottom: '6px' }}>
              Additional Educator Observations
            </label>
            <textarea
              id="iep-notes"
              rows={3}
              value={educatorNotes}
              onChange={(e) => setEducatorNotes(e.target.value)}
              placeholder="Optional classroom notes, assistive preferences, or parent conference points..."
              className="focus-ring"
              style={{
                width: '100%',
                padding: '10px 12px',
                borderRadius: '6px',
                border: '1px solid var(--border-color)',
                backgroundColor: 'var(--bg-primary)',
                color: 'var(--text-primary)',
              }}
            />
          </div>
        </Card>
      </form>

      {/* Saved IEP Records History */}
      {records.length > 0 && (
        <Card>
          <h3 style={{ fontSize: '1.15rem', fontWeight: '700', margin: '0 0 12px 0' }}>
            Saved IEP Support Records ({records.length})
          </h3>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
            {records.map((rec) => (
              <div
                key={rec.id}
                style={{
                  padding: '12px 14px',
                  borderRadius: '8px',
                  border: '1px solid var(--border-color)',
                  backgroundColor: 'var(--bg-surface-hover)',
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  flexWrap: 'wrap',
                  gap: '10px',
                }}
              >
                <div>
                  <div style={{ fontWeight: '700' }}>
                    {rec.studentName} ({rec.gradeLevel})
                  </div>
                  <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                    Evaluated by {rec.evaluatorName} on {new Date(rec.evaluatedAt).toLocaleString()}
                  </div>
                </div>
                <div style={{ fontWeight: '700', color: 'var(--primary-accent)' }}>
                  Overall: {rec.overallAverage} / 5.0
                </div>
              </div>
            ))}
          </div>
        </Card>
      )}
    </div>
  );
};
