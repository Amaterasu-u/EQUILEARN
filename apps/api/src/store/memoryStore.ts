import {
  Announcement,
  ASLLesson,
  Assignment,
  AssignmentSubmission,
  IEPAssessmentRecord,
  PeerMatchProfile,
  WhiteboardProject,
} from '@equilearn/contracts';

export const assignmentsStore: Assignment[] = [
  {
    id: 'asg-001',
    title: 'Cell Structure & Organelle Functions',
    subject: 'Biology',
    grade: 'Grade 10',
    description:
      'Examine the biological structure of plant and animal cells. Compare the endoplasmic reticulum, mitochondria, and cell membrane. Prepare a 300-word summary or upload a labeled diagram.',
    simplifiedInstructions:
      '1. Pick plant or animal cell.\n2. List 3 key parts (e.g., nucleus, mitochondria, cell wall).\n3. Explain what each part does in 1-2 simple sentences.\n4. Type your answer or attach a PDF.',
    dueDate: new Date(Date.now() + 86400000 * 2).toISOString(),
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
    dueDate: new Date(Date.now() + 86400000 * 4).toISOString(),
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
    dueDate: new Date(Date.now() - 86400000 * 2).toISOString(),
    estimatedMinutes: 30,
    pointsPossible: 100,
    teacherName: 'Dr. Sarah Johnson',
    status: 'graded',
  },
];

export const submissionsStore: AssignmentSubmission[] = [
  {
    id: 'sub-002',
    assignmentId: 'asg-001',
    studentId: 'usr-student-002',
    studentName: 'Maya Chen',
    submittedAt: new Date(Date.now() - 3600000 * 5).toISOString(),
    submissionType: 'mixed',
    textContent:
      'Plant cells have a rigid cell wall made of cellulose and chloroplasts for photosynthesis. Mitochondria generate ATP energy in both plant and animal cells, while the nucleus stores DNA instructions.',
    fileAttachment: {
      name: 'Maya_Plant_Cell_Diagram.pdf',
      sizeBytes: 340200,
      type: 'application/pdf',
    },
    status: 'submitted',
  },
  {
    id: 'sub-003',
    assignmentId: 'asg-002',
    studentId: 'usr-student-003',
    studentName: 'Liam Patel',
    submittedAt: new Date(Date.now() - 3600000 * 2).toISOString(),
    submissionType: 'audio_transcript',
    audioTranscript:
      'During World War II, families used ration books to limit sugar, meat, and gasoline so supplies could reach troops overseas. Millions of women stepped into manufacturing roles to build ships and aircraft.',
    status: 'submitted',
  },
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

export const announcementsStore: Announcement[] = [
  {
    id: 'ann-001',
    title: 'Midterm Review Session & Extended Time Options',
    content:
      'Our Biology and Mathematics midterm review session is scheduled for Thursday at 2:00 PM in Room 204. Students using DTS simplified instructions or audio narration may bring headphones.',
    authorId: 'usr-teacher-001',
    authorName: 'Dr. Sarah Johnson',
    priority: 'important',
    createdAt: new Date(Date.now() - 3600000 * 3).toISOString(),
    acknowledgedCount: 24,
    totalStudents: 28,
    acknowledgedByStudentIds: [],
  },
  {
    id: 'ann-002',
    title: 'New Curated Flashcards Added to Learning Hub',
    content:
      'I have published the Cellular Biology & Organelles flashcard deck. Practice 10 minutes a day using Focus Mode.',
    authorId: 'usr-teacher-001',
    authorName: 'Dr. Sarah Johnson',
    priority: 'normal',
    createdAt: new Date(Date.now() - 86400000).toISOString(),
    acknowledgedCount: 27,
    totalStudents: 28,
    acknowledgedByStudentIds: [],
  },
];

export const iepRecordsStore: IEPAssessmentRecord[] = [];

export const peerMatchesStore: PeerMatchProfile[] = [
  {
    id: 'peer-001',
    fullName: 'Jordan Kim',
    gradeLevel: 'Grade 10',
    strongSubjects: ['Mathematics', 'Physics'],
    seekingHelpIn: ['History', 'Literature'],
    studyStyle: 'visual',
    availability: 'Weekdays 4:00 PM - 6:00 PM',
    compatibilityScore: 94,
    status: 'online',
    isConnected: false,
  },
  {
    id: 'peer-002',
    fullName: 'Priya Nair',
    gradeLevel: 'Grade 10',
    strongSubjects: ['Biology', 'Chemistry'],
    seekingHelpIn: ['Mathematics'],
    studyStyle: 'structured',
    availability: 'Tue / Thu 3:30 PM - 5:30 PM',
    compatibilityScore: 89,
    status: 'online',
    isConnected: true,
  },
  {
    id: 'peer-003',
    fullName: 'Samira Al-Mansoor',
    gradeLevel: 'Grade 11',
    strongSubjects: ['History', 'English', 'ASL'],
    seekingHelpIn: ['Biology'],
    studyStyle: 'collaborative',
    availability: 'Weekends 10:00 AM - 1:00 PM',
    compatibilityScore: 85,
    status: 'in_session',
    isConnected: false,
  },
  {
    id: 'peer-004',
    fullName: 'Daniel Okafor',
    gradeLevel: 'Grade 10',
    strongSubjects: ['ICT', 'Mathematics'],
    seekingHelpIn: ['Biology', 'History'],
    studyStyle: 'auditory',
    availability: 'Mon / Wed 5:00 PM - 7:00 PM',
    compatibilityScore: 81,
    status: 'offline',
    isConnected: false,
  },
];

export const whiteboardProjectsStore: WhiteboardProject[] = [
  {
    id: 'wb-001',
    title: 'Quadratic Parabola Sketch',
    subject: 'Mathematics',
    updatedAt: new Date(Date.now() - 86400000).toISOString(),
    strokes: [],
  },
];

export const aslLessonsStore: ASLLesson[] = [
  {
    id: 'asl-01',
    lessonNumber: 1,
    title: 'Greetings: Hello, Good Morning, Thank You',
    category: 'Basics & Greetings',
    difficulty: 'Beginner',
    description: 'Essential everyday greetings for welcoming peers and teachers in inclusive classrooms.',
    handshapeTip: 'Flat B-hand starting at the forehead and moving outward in a small salute for "Hello".',
    completed: true,
    lessonUrl: 'https://www.signlanguage101.com/free-lessons/asl-level-1/everyday-phrases',
  },
  {
    id: 'asl-02',
    lessonNumber: 2,
    title: 'Fingerspelling A–M',
    category: 'Alphabet & Numbers',
    difficulty: 'Beginner',
    description: 'Clear handshape articulation for the first half of the manual alphabet.',
    handshapeTip: 'Keep your elbow relaxed at your side and palm facing forward without bouncing.',
    completed: true,
    lessonUrl: 'https://www.signlanguage101.com/free-lessons/asl-level-1/the-abcs',
  },
  {
    id: 'asl-03',
    lessonNumber: 3,
    title: 'Fingerspelling N–Z',
    category: 'Alphabet & Numbers',
    difficulty: 'Beginner',
    description: 'Distinguishing M, N, T, and S handshapes with crisp thumb placement.',
    handshapeTip: 'Tuck the thumb cleanly between fingers (3 over for M, 2 over for N, 1 over for T).',
    completed: false,
    lessonUrl: 'https://www.signlanguage101.com/free-lessons/asl-level-1/how-to-improve-fingerspelling',
  },
  {
    id: 'asl-04',
    lessonNumber: 4,
    title: 'Classroom Actions: Read, Write, Study, Help',
    category: 'Classroom & Study',
    difficulty: 'Beginner',
    description: 'Directional verbs for collaborating with a study buddy.',
    handshapeTip: '"Help" moves toward the person receiving help (directional verb inflection).',
    completed: false,
    lessonUrl: 'https://www.signlanguage101.com/free-lessons/asl-level-1/verbs',
  },
  {
    id: 'asl-05',
    lessonNumber: 5,
    title: 'Questions: Who, What, Where, When, Why',
    category: 'Classroom & Study',
    difficulty: 'Intermediate',
    description: 'WH-question signs paired with furrowed-eyebrow non-manual markers.',
    handshapeTip: 'Always furrow eyebrows slightly downward when asking WH-questions in ASL.',
    completed: false,
    lessonUrl: 'https://www.signlanguage101.com/free-lessons/asl-level-1/common-phrases',
  },
  {
    id: 'asl-06',
    lessonNumber: 6,
    title: 'STEM Vocabulary: Science, Math, Equation, Cell',
    category: 'STEM & Concepts',
    difficulty: 'Intermediate',
    description: 'Core academic signs for Biology and Algebra peer tutoring sessions.',
    handshapeTip: '"Science" alternates A-hands pouring test tubes downward in smooth circular arcs.',
    completed: false,
    lessonUrl: 'https://www.lifeprint.com/asl101/pages-signs/s/science.htm',
  },
];
