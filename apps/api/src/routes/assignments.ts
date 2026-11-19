import { Router, Request, Response } from 'express';
import { AssignmentSubmission } from '@equilearn/contracts';
import { assignmentsRepo } from '../db/assignmentsRepo.js';

export const assignmentsRouter = Router();

// GET /api/assignments
assignmentsRouter.get('/assignments', async (_req: Request, res: Response) => {
  const assignments = await assignmentsRepo.getAssignments();
  res.json({
    success: true,
    count: assignments.length,
    data: assignments,
  });
});

// GET /api/assignments/:id
assignmentsRouter.get('/assignments/:id', async (req: Request, res: Response) => {
  const assignment = await assignmentsRepo.getAssignmentById(req.params.id);
  if (!assignment) {
    res.status(404).json({ success: false, error: 'Assignment not found' });
    return;
  }
  res.json({ success: true, data: assignment });
});

// GET /api/submissions/:studentId
assignmentsRouter.get('/submissions/:studentId', async (req: Request, res: Response) => {
  const studentSubs = await assignmentsRepo.getSubmissionsByStudent(req.params.studentId);
  res.json({ success: true, data: studentSubs });
});

// POST /api/submissions
assignmentsRouter.post('/submissions', async (req: Request, res: Response) => {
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

  const created = await assignmentsRepo.createSubmission(newSubmission);

  res.status(201).json({
    success: true,
    message: 'Work successfully submitted!',
    data: created,
  });
});
