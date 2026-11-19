import { Router, Request, Response } from 'express';
import { Announcement, Assignment, IEPAssessmentRecord } from '@equilearn/contracts';
import { teacherRepo } from '../db/teacherRepo.js';
import { assignmentsRepo } from '../db/assignmentsRepo.js';

export const teacherRouter = Router();

// GET /api/announcements
teacherRouter.get('/announcements', async (_req: Request, res: Response) => {
  const announcements = await teacherRepo.getAnnouncements();
  res.json({
    success: true,
    count: announcements.length,
    data: announcements,
  });
});

// POST /api/announcements
teacherRouter.post('/announcements', async (req: Request, res: Response) => {
  const { title, content, priority, authorId, authorName } = req.body;

  if (!title || !content) {
    res.status(400).json({ success: false, error: 'Title and content are required' });
    return;
  }

  const newAnnouncement: Announcement & { authorId?: string } = {
    id: `ann-${Date.now()}`,
    title: String(title).trim(),
    content: String(content).trim(),
    authorId: authorId,
    authorName: authorName || 'Dr. Sarah Johnson',
    priority: priority || 'normal',
    createdAt: new Date().toISOString(),
    acknowledgedCount: 0,
    totalStudents: 28,
    acknowledgedByStudentIds: [],
  };

  const created = await teacherRepo.createAnnouncement(newAnnouncement);
  res.status(201).json({ success: true, data: created });
});

// POST /api/announcements/:id/acknowledge
teacherRouter.post('/announcements/:id/acknowledge', async (req: Request, res: Response) => {
  const { studentId } = req.body;
  const sid = studentId || 'usr-student-001';
  const ann = await teacherRepo.acknowledgeAnnouncement(req.params.id, sid);
  if (!ann) {
    res.status(404).json({ success: false, error: 'Announcement not found' });
    return;
  }
  res.json({ success: true, data: ann });
});

// GET /api/teacher/submissions
teacherRouter.get('/teacher/submissions', async (_req: Request, res: Response) => {
  const submissions = await assignmentsRepo.getAllSubmissionsForGrading();
  const assignments = await assignmentsRepo.getAssignments();
  const enriched = submissions.map((sub) => {
    const asg = assignments.find((a) => a.id === sub.assignmentId);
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
teacherRouter.post('/teacher/submissions/:id/grade', async (req: Request, res: Response) => {
  const { score, maxScore, feedbackNotes } = req.body;
  const numericScore = Number(score);
  const numericMax = Number(maxScore || 100);
  if (Number.isNaN(numericScore) || numericScore < 0 || numericScore > numericMax) {
    res.status(400).json({ success: false, error: `Score must be between 0 and ${numericMax}` });
    return;
  }

  const updated = await assignmentsRepo.gradeSubmission(
    req.params.id,
    numericScore,
    numericMax,
    String(feedbackNotes || '').trim() || 'Well done.'
  );

  if (!updated) {
    res.status(404).json({ success: false, error: 'Submission not found' });
    return;
  }

  res.json({ success: true, data: updated });
});

// POST /api/teacher/assignments
teacherRouter.post('/teacher/assignments', async (req: Request, res: Response) => {
  const {
    title,
    subject,
    grade,
    description,
    simplifiedInstructions,
    estimatedMinutes,
    pointsPossible,
    teacherName,
    teacherId,
    classId,
  } = req.body;

  if (!title || !subject || !description) {
    res.status(400).json({ success: false, error: 'Title, subject, and description are required' });
    return;
  }

  const newAssignment: Assignment & { teacherId?: string; classId?: string } = {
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
    teacherId: teacherId,
    classId: classId,
    status: 'not_started',
  };

  const created = await assignmentsRepo.createAssignment(newAssignment);
  res.status(201).json({ success: true, data: created });
});

// GET /api/iep
teacherRouter.get('/iep', async (_req: Request, res: Response) => {
  const records = await teacherRepo.getIEPRecords();
  res.json({ success: true, count: records.length, data: records });
});

// POST /api/iep
teacherRouter.post('/iep', async (req: Request, res: Response) => {
  const record = req.body as Partial<IEPAssessmentRecord>;
  if (!record.studentName || !record.scores || Object.keys(record.scores).length === 0) {
    res.status(400).json({ success: false, error: 'Student name and diagnostic scores are required' });
    return;
  }

  const newRecord: IEPAssessmentRecord & { evaluatorId?: string } = {
    id: `iep-${Date.now()}`,
    studentId: record.studentId || 'usr-student-001',
    evaluatorId: (record as any).evaluatorId,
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

  const saved = await teacherRepo.saveIEPRecord(newRecord);
  res.status(201).json({ success: true, data: saved });
});
