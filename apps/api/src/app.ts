import express from 'express';
import cors from 'cors';
import dotenv from 'dotenv';
import { healthRouter } from './routes/health.js';
import { assignmentsRouter } from './routes/assignments.js';
import { scheduleRouter } from './routes/schedule.js';
import { teacherRouter } from './routes/teacher.js';
import { peerRouter } from './routes/peer.js';
import { speechRouter } from './routes/speech.js';

dotenv.config();

export const app = express();

app.use(cors());
app.use(express.json());

// Prevent browser favicon 404 console noise
app.get('/favicon.ico', (_req, res) => {
  res.status(204).end();
});

// Root welcome endpoint for API
app.get('/', (_req, res) => {
  res.status(200).json({
    service: 'equilearn-api',
    status: 'ok',
    message: 'EquiLearn API Server Operational. Browse to http://localhost:3000 for the Web UI.',
    endpoints: {
      health: '/health',
      assignments: '/api/assignments',
      schedule: '/api/schedule',
      flashcards: '/api/flashcards',
      resources: '/api/resources',
      announcements: '/api/announcements',
      teacherSubmissions: '/api/teacher/submissions',
      iep: '/api/iep',
      peerMatches: '/api/peer/matches',
      whiteboards: '/api/peer/whiteboards',
      asl: '/api/peer/asl',
      speech: '/api/speech/health',
    },
  });
});

// Register API Routes
app.use('/api', healthRouter);
app.use('/api', assignmentsRouter);
app.use('/api', scheduleRouter);
app.use('/api', teacherRouter);
app.use('/api', peerRouter);
app.use('/api', speechRouter);
app.use('/', healthRouter); // convenient top-level /health

// 404 Handler for undefined routes
app.use((_req, res) => {
  res.status(404).json({ error: 'Endpoint not found' });
});
