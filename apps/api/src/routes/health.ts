import { Router, Request, Response } from 'express';
import { ServiceHealthStatus } from '@equilearn/contracts';

export const healthRouter = Router();

const startTime = Date.now();

healthRouter.get('/health', (_req: Request, res: Response) => {
  const uptimeSeconds = Math.floor((Date.now() - startTime) / 1000);

  const healthData: ServiceHealthStatus = {
    service: 'equilearn-api',
    status: 'ok',
    version: '1.0.0',
    uptimeSeconds,
    timestamp: new Date().toISOString(),
  };

  res.status(200).json(healthData);
});
