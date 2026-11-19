import { Router, Request, Response } from 'express';
import { WhiteboardProject } from '@equilearn/contracts';
import {
  aslLessonsStore,
  peerMatchesStore,
  whiteboardProjectsStore,
} from '../store/memoryStore.js';

export const peerRouter = Router();

// GET /api/peer/matches
peerRouter.get('/peer/matches', (_req: Request, res: Response) => {
  res.json({ success: true, count: peerMatchesStore.length, data: peerMatchesStore });
});

// POST /api/peer/matches/:id/connect
peerRouter.post('/peer/matches/:id/connect', (req: Request, res: Response) => {
  const peer = peerMatchesStore.find((p) => p.id === req.params.id);
  if (!peer) {
    res.status(404).json({ success: false, error: 'Peer profile not found' });
    return;
  }

  peer.isConnected = !peer.isConnected;
  res.json({ success: true, data: peer });
});

// GET /api/peer/whiteboards
peerRouter.get('/peer/whiteboards', (_req: Request, res: Response) => {
  res.json({ success: true, count: whiteboardProjectsStore.length, data: whiteboardProjectsStore });
});

// POST /api/peer/whiteboards
peerRouter.post('/peer/whiteboards', (req: Request, res: Response) => {
  const { id, title, subject, strokes } = req.body;
  if (!title) {
    res.status(400).json({ success: false, error: 'Project title is required' });
    return;
  }

  if (id) {
    const existing = whiteboardProjectsStore.find((w) => w.id === id);
    if (existing) {
      existing.title = String(title).trim();
      existing.subject = subject || existing.subject;
      existing.strokes = Array.isArray(strokes) ? strokes : existing.strokes;
      existing.updatedAt = new Date().toISOString();
      res.json({ success: true, data: existing });
      return;
    }
  }

  const created: WhiteboardProject = {
    id: `wb-${Date.now()}`,
    title: String(title).trim(),
    subject: subject || 'General',
    updatedAt: new Date().toISOString(),
    strokes: Array.isArray(strokes) ? strokes : [],
  };

  whiteboardProjectsStore.unshift(created);
  res.status(201).json({ success: true, data: created });
});

// GET /api/peer/asl
peerRouter.get('/peer/asl', (_req: Request, res: Response) => {
  res.json({ success: true, count: aslLessonsStore.length, data: aslLessonsStore });
});

// POST /api/peer/asl/:id/toggle
peerRouter.post('/peer/asl/:id/toggle', (req: Request, res: Response) => {
  const lesson = aslLessonsStore.find((l) => l.id === req.params.id);
  if (!lesson) {
    res.status(404).json({ success: false, error: 'ASL lesson not found' });
    return;
  }
  lesson.completed = !lesson.completed;
  res.json({ success: true, data: lesson });
});
