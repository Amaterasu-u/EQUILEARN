import { Router, Request, Response } from 'express';
import { Assignment, AssignmentSubmission } from '@equilearn/contracts';

export const assignmentsRouter = Router();

// In-memory initial seed data
let assignments: Assignment[] = [
  {
    id: 'asg-001',
    title: 'Cell Structure & Organelle Functions',
    subject: 'Biology',
    grade: 'Grade 10',
    description:
      'Examine the biological structure of plant and animal cells. Compare the endoplasmic reticulum, mitochondria, and cell membrane. Prepare a 300-word summary or upload a labeled diagram.',
    simplifiedInstructions:
      '1. Pick plant or animal cell.\n2. List 3 key parts (e.g., nucleus, mitochondria, cell wall).\n3. Explain what each part does in 1-2 simple sentences.\n4. Type your answer or attach a PDF.',
    dueDate: new Date(Date.now() + 86400000 * 2).toISOString(), // 2 days from now
    estimatedMinutes: 45,
    pointsPossible: 100,
    teacherName: 'Dr. Sarah Johnson',
    materials: [
      {
        id: 'mat-001',
        title: 'Cell_Structure_Diagram_Reference.pdf',
        type: 'pdf',
        sizeBytes: 1024 * 512,
      },
      {
        id: 'mat-002',
        title: 'Organelle Function Guide (Interactive Link)',
        type: 'link',
        url: 'https://en.wikipedia.org/wiki/Organelle',
      },
    ],
    status: 'in_progress',
  },
  {
    id: 'asg-002',
    title: 'World War II: The Home Front & Economic Impact',
    subject: 'History',
    grade: 'Grade 10',
    description:
      'Analyze how civilian industry, rationing, and societal roles transformed during World War II between 1939 and 1945. Address how women joined the workforce and how propaganda was utilized.',
    simplifiedInstructions:
      '1. Focus on civilian life during World War II.\n2. Describe rationing (how food/fuel was limited).\n3. Mention how women entered factories and offices.\n4. Write at least 2 paragraphs or record a short audio explanation.',
    dueDate: new Date(Date.now() + 86400000 * 4).toISOString(), // 4 days from now
    estimatedMinutes: 60,
    pointsPossible: 50,
    teacherName: 'Prof. Marcus Vance',
    materials: [
      {
        id: 'mat-003',
        title: 'WWII_Homefront_Primary_Sources.pdf',
        type: 'pdf',
        sizeBytes: 1024 * 1024,
      },
    ],
    status: 'not_started',
  },
  {
    id: 'asg-003',
    title: 'Quadratic Functions & Parabolic Trajectories',
    subject: 'Mathematics',
    grade: 'Grade 10',
    description:
      'Solve the given quadratic equations using factoring, completing the square, and the quadratic formula. Plot the vertex and roots for equation f(x) = x^2 - 4x + 3.',
    simplifiedInstructions:
      '1. Look at equation f(x) = x^2 - 4x + 3.\n2. Find the roots: (x - 1)(x - 3) = 0, so x = 1 and x = 3.\n3. Find the vertex point: (2, -1).\n4. Submit your step-by-step calculation.',
    dueDate: new Date(Date.now() - 86400000 * 2).toISOString(), // 2 days ago (submitted)
    estimatedMinutes: 30,
    pointsPossible: 100,
    teacherName: 'Dr. Sarah Johnson',
    status: 'graded',
  },
];

let submissions: AssignmentSubmission[] = [
  {
    id: 'sub-001',
    assignmentId: 'asg-003',
    studentId: 'usr-student-001',
    studentName: 'Alex Rivera',
    submittedAt: new Date(Date.now() - 86400000 * 3).toISOString(),
    submissionType: 'text',
    textContent:
      'Quadratic equation solved: f(x) = x^2 - 4x + 3. Factoring gives (x - 1)(x - 3) = 0. Therefore roots are x = 1 and x = 3. Vertex formula x = -b/(2a) = 4/2 = 2. f(2) = 4 - 8 + 3 = -1. Vertex is at (2, -1). Parabola opens upwards.',
    status: 'graded',
    grade: {
      score: 96,
      maxScore: 100,
      feedbackNotes:
        'Excellent mathematical reasoning and clear stepwise solution, Alex! Both roots and vertex are perfectly computed.',
      gradedAt: new Date(Date.now() - 86400000 * 1).toISOString(),
    },
  },
];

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
