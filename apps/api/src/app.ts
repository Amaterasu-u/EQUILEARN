import express from 'express';
import cors from 'cors';
import dotenv from 'dotenv';
import { healthRouter } from './routes/health.js';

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
      apiHealth: '/api/health',
    },
  });
});

// Register API Routes
app.use('/api', healthRouter);
app.use('/', healthRouter); // convenient top-level /health

// 404 Handler for undefined routes
app.use((_req, res) => {
  res.status(404).json({ error: 'Endpoint not found' });
});
