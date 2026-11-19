import { Router, Request, Response } from 'express';
import { WhiteboardProject } from '@equilearn/contracts';
import { peerRepo } from '../db/peerRepo.js';

export const peerRouter = Router();

// GET /api/peer/matches
peerRouter.get('/peer/matches', async (_req: Request, res: Response) => {
  const matches = await peerRepo.getMatches();
  res.json({ success: true, count: matches.length, data: matches });
});

// POST /api/peer/matches/:id/connect
peerRouter.post('/peer/matches/:id/connect', async (req: Request, res: Response) => {
  const peer = await peerRepo.toggleConnection(req.params.id);
  if (!peer) {
    res.status(404).json({ success: false, error: 'Peer profile not found' });
    return;
  }
  res.json({ success: true, data: peer });
});

// GET /api/peer/whiteboards
peerRouter.get('/peer/whiteboards', async (_req: Request, res: Response) => {
  const whiteboards = await peerRepo.getWhiteboards();
  res.json({ success: true, count: whiteboards.length, data: whiteboards });
});

// POST /api/peer/whiteboards
peerRouter.post('/peer/whiteboards', async (req: Request, res: Response) => {
  const { id, title, subject, strokes, ownerId } = req.body;
  if (!title) {
    res.status(400).json({ success: false, error: 'Project title is required' });
    return;
  }

  const project: WhiteboardProject & { ownerId?: string } = {
    id: id || `wb-${Date.now()}`,
    title: String(title).trim(),
    subject: subject || 'General',
    updatedAt: new Date().toISOString(),
    strokes: Array.isArray(strokes) ? strokes : [],
    ownerId,
  };

  const saved = await peerRepo.saveWhiteboard(project);
  res.status(201).json({ success: true, data: saved });
});

// GET /api/peer/asl
peerRouter.get('/peer/asl', async (_req: Request, res: Response) => {
  const lessons = await peerRepo.getASLLessons();
  res.json({ success: true, count: lessons.length, data: lessons });
});

// POST /api/peer/asl/:id/toggle
peerRouter.post('/peer/asl/:id/toggle', async (req: Request, res: Response) => {
  const lesson = await peerRepo.toggleASLLesson(req.params.id);
  if (!lesson) {
    res.status(404).json({ success: false, error: 'ASL lesson not found' });
    return;
  }
  res.json({ success: true, data: lesson });
});
