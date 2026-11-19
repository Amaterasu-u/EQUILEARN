import { Router, Request, Response } from 'express';
import { Announcement, Assignment, IEPAssessmentRecord } from '@equilearn/contracts';
import {
  announcementsStore,
  assignmentsStore,
  iepRecordsStore,
  submissionsStore,
} from '../store/memoryStore.js';

export const teacherRouter = Router();

// GET /api/announcements
teacherRouter.get('/announcements', (_req: Request, res: Response) => {
  res.json({
    success: true,
    count: announcementsStore.length,
    data: announcementsStore,
  });
});

// POST /api/announcements
teacherRouter.post('/announcements', (req: Request, res: Response) => {
  const { title, content, priority, authorId, authorName } = req.body;

  if (!title || !content) {
    res.status(400).json({ success: false, error: 'Title and content are required' });
    return;
  }

  const newAnnouncement: Announcement = {
    id: `ann-${Date.now()}`,
    title: String(title).trim(),
    content: String(content).trim(),
    authorId: authorId || 'usr-teacher-001',
    authorName: authorName || 'Dr. Sarah Johnson',
    priority: priority || 'normal',
    createdAt: new Date().toISOString(),
    acknowledgedCount: 0,
    totalStudents: 28,
    acknowledgedByStudentIds: [],
  };

  announcementsStore.unshift(newAnnouncement);
  res.status(201).json({ success: true, data: newAnnouncement });
});

// POST /api/announcements/:id/acknowledge
teacherRouter.post('/announcements/:id/acknowledge', (req: Request, res: Response) => {
  const { studentId } = req.body;
  const ann = announcementsStore.find((a) => a.id === req.params.id);
  if (!ann) {
    res.status(404).json({ success: false, error: 'Announcement not found' });
    return;
  }

  const list = ann.acknowledgedByStudentIds || [];
  const sid = studentId || 'usr-student-001';
  if (!list.includes(sid)) {
    list.push(sid);
    ann.acknowledgedByStudentIds = list;
    ann.acknowledgedCount += 1;
  }

  res.json({ success: true, data: ann });
});

// GET /api/teacher/submissions
teacherRouter.get('/teacher/submissions', (_req: Request, res: Response) => {
  const enriched = submissionsStore.map((sub) => {
    const asg = assignmentsStore.find((a) => a.id === sub.assignmentId);
    return {
      ...sub,
      assignmentTitle: asg?.title || 'Assignment',
      subject: asg?.subject || 'General',
      pointsPossible: asg?.pointsPossible || 100,
    };
  });
  res.json({ success: true, count: enriched.length, data: enriched });
});

// POST /api/teacher/submissions/:id/grade
teacherRouter.post('/teacher/submissions/:id/grade', (req: Request, res: Response) => {
  const { score, maxScore, feedbackNotes } = req.body;
  const submission = submissionsStore.find((s) => s.id === req.params.id);

  if (!submission) {
    res.status(404).json({ success: false, error: 'Submission not found' });
    return;
  }

  const numericScore = Number(score);
  const numericMax = Number(maxScore || 100);
  if (Number.isNaN(numericScore) || numericScore < 0 || numericScore > numericMax) {
    res.status(400).json({ success: false, error: `Score must be between 0 and ${numericMax}` });
    return;
  }

  submission.status = 'graded';
  submission.grade = {
    score: numericScore,
    maxScore: numericMax,
    feedbackNotes: String(feedbackNotes || '').trim() || 'Well done.',
    gradedAt: new Date().toISOString(),
  };

  const assignment = assignmentsStore.find((a) => a.id === submission.assignmentId);
  if (assignment) {
    assignment.status = 'graded';
  }

  res.json({ success: true, data: submission });
});

// POST /api/teacher/assignments
teacherRouter.post('/teacher/assignments', (req: Request, res: Response) => {
  const { title, subject, grade, description, simplifiedInstructions, estimatedMinutes, pointsPossible, teacherName } =
    req.body;

  if (!title || !subject || !description) {
    res.status(400).json({ success: false, error: 'Title, subject, and description are required' });
    return;
  }

  const newAssignment: Assignment = {
    id: `asg-${Date.now()}`,
    title: String(title).trim(),
    subject: String(subject).trim(),
    grade: grade || 'Grade 10',
    description: String(description).trim(),
    simplifiedInstructions: simplifiedInstructions ? String(simplifiedInstructions).trim() : undefined,
    dueDate: new Date(Date.now() + 86400000 * 5).toISOString(),
    estimatedMinutes: Number(estimatedMinutes) || 30,
    pointsPossible: Number(pointsPossible) || 100,
    teacherName: teacherName || 'Dr. Sarah Johnson',
    status: 'not_started',
  };

  assignmentsStore.unshift(newAssignment);
  res.status(201).json({ success: true, data: newAssignment });
});

// GET /api/iep
teacherRouter.get('/iep', (_req: Request, res: Response) => {
  res.json({ success: true, count: iepRecordsStore.length, data: iepRecordsStore });
});

// POST /api/iep
teacherRouter.post('/iep', (req: Request, res: Response) => {
  const record = req.body as Partial<IEPAssessmentRecord>;
  if (!record.studentName || !record.scores || Object.keys(record.scores).length === 0) {
    res.status(400).json({ success: false, error: 'Student name and diagnostic scores are required' });
    return;
  }

  const saved: IEPAssessmentRecord = {
    id: `iep-${Date.now()}`,
    studentId: record.studentId || 'usr-student-001',
    studentName: record.studentName,
    gradeLevel: record.gradeLevel || 'Grade 10',
    evaluatorName: record.evaluatorName || 'Dr. Sarah Johnson',
    evaluatedAt: new Date().toISOString(),
    scores: record.scores,
    domainSummaries: record.domainSummaries || [],
    overallAverage: record.overallAverage || 0,
    recommendedAccommodations: record.recommendedAccommodations || [],
    educatorNotes: record.educatorNotes || '',
  };

  iepRecordsStore.unshift(saved);
  res.status(201).json({ success: true, data: saved });
});
