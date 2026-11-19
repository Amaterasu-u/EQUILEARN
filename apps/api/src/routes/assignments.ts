import { Router, Request, Response } from 'express';
import { AssignmentSubmission } from '@equilearn/contracts';
import { assignmentsStore as assignments, submissionsStore as submissions } from '../store/memoryStore.js';

export const assignmentsRouter = Router();

// GET /api/assignments
assignmentsRouter.get('/assignments', (_req: Request, res: Response) => {
  res.json({
    success: true,
    count: assignments.length,
    data: assignments,
  });
});

// GET /api/assignments/:id
assignmentsRouter.get('/assignments/:id', (req: Request, res: Response) => {
  const assignment = assignments.find((a) => a.id === req.params.id);
  if (!assignment) {
    res.status(404).json({ success: false, error: 'Assignment not found' });
    return;
  }
  res.json({ success: true, data: assignment });
});

// GET /api/submissions/:studentId
assignmentsRouter.get('/submissions/:studentId', (req: Request, res: Response) => {
  const studentSubs = submissions.filter((s) => s.studentId === req.params.studentId);
  res.json({ success: true, data: studentSubs });
});

// POST /api/submissions
assignmentsRouter.post('/submissions', (req: Request, res: Response) => {
  const { assignmentId, studentId, studentName, submissionType, textContent, fileAttachment, audioTranscript } = req.body;

  if (!assignmentId || !studentId) {
    res.status(400).json({ success: false, error: 'Missing required assignmentId or studentId' });
    return;
  }

  if (!textContent && !fileAttachment && !audioTranscript) {
    res.status(400).json({
      success: false,
      error: 'Please provide at least one submission format (text, file attachment, or audio response)',
    });
    return;
  }

  const newSubmission: AssignmentSubmission = {
    id: `sub-${Date.now()}`,
    assignmentId,
    studentId,
    studentName: studentName || 'Student',
    submittedAt: new Date().toISOString(),
    submissionType: submissionType || 'mixed',
    textContent,
    fileAttachment,
    audioTranscript,
    status: 'submitted',
  };

  submissions.unshift(newSubmission);

  // Update assignment status
  const targetAssignment = assignments.find((a) => a.id === assignmentId);
  if (targetAssignment) {
    targetAssignment.status = 'submitted';
  }

  res.status(201).json({
    success: true,
    message: 'Work successfully submitted!',
    data: newSubmission,
  });
});
