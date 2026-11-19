import React, { useRef, useState, useEffect, useCallback } from 'react';
import { WhiteboardProject, WhiteboardStroke } from '@equilearn/contracts';
import { Card } from '../ui/Card';
import { Button } from '../ui/Button';
import { Undo2, Redo2, Trash2, Download, Save, Eraser, PenTool, Plus } from 'lucide-react';

interface WhiteboardCanvasProps {
  projects: WhiteboardProject[];
  onSaveProject: (project: {
    id?: string;
    title: string;
    subject: string;
    strokes: WhiteboardStroke[];
  }) => Promise<WhiteboardProject>;
}

const PEN_COLORS = ['#1e293b', '#2563eb', '#dc2626', '#16a34a', '#9333ea', '#ea580c'];

export const WhiteboardCanvas: React.FC<WhiteboardCanvasProps> = ({ projects, onSaveProject }) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const [strokes, setStrokes] = useState<WhiteboardStroke[]>([]);
  const [redoStack, setRedoStack] = useState<WhiteboardStroke[]>([]);
  const [activeStroke, setActiveStroke] = useState<WhiteboardStroke | null>(null);

  const [penColor, setPenColor] = useState('#1e293b');
  const [penWidth, setPenWidth] = useState(4);
  const [isEraser, setIsEraser] = useState(false);

  const [projectTitle, setProjectTitle] = useState('Collaborative Study Sketch');
  const [projectSubject, setProjectSubject] = useState('Mathematics');
  const [activeProjectId, setActiveProjectId] = useState<string | undefined>(undefined);
  const [saveFeedback, setSaveFeedback] = useState('');

  const redrawCanvas = useCallback(
    (allStrokes: WhiteboardStroke[], current?: WhiteboardStroke | null) => {
      const canvas = canvasRef.current;
      if (!canvas) return;
      const ctx = canvas.getContext('2d');
      if (!ctx) return;

      ctx.fillStyle = '#ffffff';
      ctx.fillRect(0, 0, canvas.width, canvas.height);

      const drawStroke = (stroke: WhiteboardStroke) => {
        if (stroke.points.length < 2) return;
        ctx.save();
        ctx.lineCap = 'round';
        ctx.lineJoin = 'round';
        ctx.strokeStyle = stroke.isEraser ? '#ffffff' : stroke.color;
        ctx.lineWidth = stroke.isEraser ? stroke.width * 3 : stroke.width;
        ctx.beginPath();
        ctx.moveTo(stroke.points[0].x, stroke.points[0].y);
        for (let i = 1; i < stroke.points.length; i++) {
          ctx.lineTo(stroke.points[i].x, stroke.points[i].y);
        }
        ctx.stroke();
        ctx.restore();
      };

      allStrokes.forEach(drawStroke);
      if (current) drawStroke(current);
    },
    []
  );

  useEffect(() => {
    redrawCanvas(strokes, activeStroke);
  }, [strokes, activeStroke, redrawCanvas]);

  const getCoords = (e: React.PointerEvent<HTMLCanvasElement>) => {
    const canvas = canvasRef.current;
    if (!canvas) return { x: 0, y: 0 };
    const rect = canvas.getBoundingClientRect();
    const scaleX = canvas.width / rect.width;
    const scaleY = canvas.height / rect.height;
    return {
      x: (e.clientX - rect.left) * scaleX,
      y: (e.clientY - rect.top) * scaleY,
    };
  };

  const handlePointerDown = (e: React.PointerEvent<HTMLCanvasElement>) => {
    e.currentTarget.setPointerCapture(e.pointerId);
    const pt = getCoords(e);
    setActiveStroke({
      points: [pt],
      color: penColor,
      width: penWidth,
      isEraser,
    });
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLCanvasElement>) => {
    if (!activeStroke) return;
    const pt = getCoords(e);
    setActiveStroke((prev) => (prev ? { ...prev, points: [...prev.points, pt] } : null));
  };

  const handlePointerUp = () => {
    if (!activeStroke) return;
    if (activeStroke.points.length >= 2) {
      setStrokes((prev) => [...prev, activeStroke]);
      setRedoStack([]);
    }
    setActiveStroke(null);
  };

  const handleUndo = () => {
    if (strokes.length === 0) return;
    const last = strokes[strokes.length - 1];
    setStrokes((prev) => prev.slice(0, -1));
    setRedoStack((prev) => [...prev, last]);
  };

  const handleRedo = () => {
    if (redoStack.length === 0) return;
    const restored = redoStack[redoStack.length - 1];
    setRedoStack((prev) => prev.slice(0, -1));
    setStrokes((prev) => [...prev, restored]);
  };

  const handleClear = () => {
    setStrokes([]);
    setRedoStack([]);
    setSaveFeedback('');
  };

  const handleExportPNG = () => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const link = document.createElement('a');
    link.download = `${projectTitle.replace(/\s+/g, '_')}.png`;
    link.href = canvas.toDataURL('image/png');
    link.click();
  };

  const handleNewWhiteboard = () => {
    setActiveProjectId(undefined);
    setProjectTitle('New Study Whiteboard');
    setProjectSubject('Mathematics');
    setStrokes([]);
    setRedoStack([]);
    setSaveFeedback('Opened fresh whiteboard. You can now draw and save with a new title.');
  };

  const handleSave = async () => {
    if (!projectTitle.trim()) return;
    const saved = await onSaveProject({
      id: activeProjectId,
      title: projectTitle.trim(),
      subject: projectSubject,
      strokes,
    });
    setActiveProjectId(saved.id);
    setSaveFeedback(`Saved "${saved.title}"`);
  };

  const handleLoadProject = (proj: WhiteboardProject) => {
    setActiveProjectId(proj.id);
    setProjectTitle(proj.title);
    setProjectSubject(proj.subject);
    setStrokes(proj.strokes || []);
    setRedoStack([]);
    setSaveFeedback(`Loaded "${proj.title}"`);
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
      {/* Project Header & Save Bar */}
      <Card>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '12px', alignItems: 'flex-end', justifyContent: 'space-between' }}>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '12px', flex: 1 }}>
            <div style={{ minWidth: '220px', flex: 1 }}>
              <label htmlFor="wb-title" style={{ display: 'block', fontWeight: '600', marginBottom: '4px', fontSize: '0.85rem' }}>
                Whiteboard Project Title
              </label>
              <input
                id="wb-title"
                type="text"
                value={projectTitle}
                onChange={(e) => setProjectTitle(e.target.value)}
                className="focus-ring"
                style={{
                  width: '100%',
                  minHeight: '44px',
                  padding: '8px 12px',
                  borderRadius: '6px',
                  border: '1px solid var(--border-color)',
                  backgroundColor: 'var(--bg-primary)',
                  color: 'var(--text-primary)',
                }}
              />
            </div>

            <div style={{ minWidth: '150px' }}>
              <label htmlFor="wb-subject" style={{ display: 'block', fontWeight: '600', marginBottom: '4px', fontSize: '0.85rem' }}>
                Subject
              </label>
              <select
                id="wb-subject"
                value={projectSubject}
                onChange={(e) => setProjectSubject(e.target.value)}
                className="focus-ring"
                style={{
                  width: '100%',
                  minHeight: '44px',
                  padding: '8px 12px',
                  borderRadius: '6px',
                  border: '1px solid var(--border-color)',
                  backgroundColor: 'var(--bg-primary)',
                  color: 'var(--text-primary)',
                }}
              >
                <option value="Mathematics">Mathematics</option>
                <option value="Biology">Biology</option>
                <option value="Physics">Physics</option>
                <option value="History">History</option>
                <option value="General">General</option>
              </select>
            </div>
          </div>

          <div style={{ display: 'flex', gap: '10px', flexWrap: 'wrap' }}>
            <Button variant="outline" size="sm" onClick={handleNewWhiteboard}>
              <Plus size={16} aria-hidden="true" />
              <span>New Whiteboard</span>
            </Button>
            <Button variant="outline" size="sm" onClick={handleExportPNG}>
              <Download size={16} aria-hidden="true" />
              <span>Export PNG</span>
            </Button>
            <Button variant="primary" size="sm" onClick={handleSave}>
              <Save size={16} aria-hidden="true" />
              <span>{activeProjectId ? 'Save Changes' : 'Save Project'}</span>
            </Button>
          </div>
        </div>

        {saveFeedback && (
          <div role="status" style={{ marginTop: '10px', fontSize: '0.85rem', fontWeight: '600', color: '#10b981' }}>
            {saveFeedback}
          </div>
        )}
      </Card>

      {/* Toolbar + Canvas */}
      <Card>
        <div
          style={{
            display: 'flex',
            flexWrap: 'wrap',
            gap: '12px',
            alignItems: 'center',
            justifyContent: 'space-between',
            marginBottom: '14px',
            paddingBottom: '12px',
            borderBottom: '1px solid var(--border-color)',
          }}
        >
          {/* Tools & Colors */}
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px', alignItems: 'center' }}>
            <Button
              variant={!isEraser ? 'primary' : 'outline'}
              size="sm"
              onClick={() => setIsEraser(false)}
              aria-pressed={!isEraser}
            >
              <PenTool size={16} aria-hidden="true" />
              <span>Pen</span>
            </Button>
            <Button
              variant={isEraser ? 'primary' : 'outline'}
              size="sm"
              onClick={() => setIsEraser(true)}
              aria-pressed={isEraser}
            >
              <Eraser size={16} aria-hidden="true" />
              <span>Eraser</span>
            </Button>

            <div style={{ display: 'flex', gap: '6px', marginLeft: '6px' }}>
              {PEN_COLORS.map((c) => (
                <button
                  key={c}
                  type="button"
                  aria-label={`Select color ${c}`}
                  onClick={() => {
                    setPenColor(c);
                    setIsEraser(false);
                  }}
                  className="focus-ring"
                  style={{
                    width: '44px',
                    height: '44px',
                    borderRadius: '8px',
                    backgroundColor: c,
                    border: penColor === c && !isEraser ? '3px solid var(--primary-accent)' : '2px solid var(--border-color)',
                    cursor: 'pointer',
                  }}
                />
              ))}
            </div>

            <div style={{ display: 'flex', alignItems: 'center', gap: '6px', marginLeft: '8px' }}>
              <label htmlFor="pen-width" style={{ fontSize: '0.85rem', fontWeight: '600' }}>
                Size: {penWidth}px
              </label>
              <input
                id="pen-width"
                type="range"
                min={2}
                max={14}
                value={penWidth}
                onChange={(e) => setPenWidth(Number(e.target.value))}
              />
            </div>
          </div>

          {/* Undo / Redo / Clear */}
          <div style={{ display: 'flex', gap: '8px' }}>
            <Button variant="outline" size="sm" onClick={handleUndo} disabled={strokes.length === 0}>
              <Undo2 size={16} aria-hidden="true" />
              <span>Undo</span>
            </Button>
            <Button variant="outline" size="sm" onClick={handleRedo} disabled={redoStack.length === 0}>
              <Redo2 size={16} aria-hidden="true" />
              <span>Redo</span>
            </Button>
            <Button variant="secondary" size="sm" onClick={handleClear}>
              <Trash2 size={16} aria-hidden="true" />
              <span>Clear</span>
            </Button>
          </div>
        </div>

        <canvas
          ref={canvasRef}
          width={960}
          height={460}
          onPointerDown={handlePointerDown}
          onPointerMove={handlePointerMove}
          onPointerUp={handlePointerUp}
          aria-label="Collaborative Whiteboard Drawing Canvas"
          style={{
            width: '100%',
            height: '420px',
            backgroundColor: '#ffffff',
            border: '2px solid var(--border-color)',
            borderRadius: '8px',
            cursor: isEraser ? 'cell' : 'crosshair',
            touchAction: 'none',
          }}
        />
      </Card>

      {/* Saved Projects List */}
      {projects.length > 0 && (
        <Card>
          <h3 style={{ fontSize: '1.1rem', fontWeight: '700', margin: '0 0 12px 0' }}>
            Saved Whiteboard Projects ({projects.length})
          </h3>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '10px' }}>
            {projects.map((proj) => (
              <button
                key={proj.id}
                onClick={() => handleLoadProject(proj)}
                className="focus-ring"
                style={{
                  minHeight: '44px',
                  padding: '8px 14px',
                  borderRadius: '8px',
                  border: activeProjectId === proj.id ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                  backgroundColor: 'var(--bg-surface-hover)',
                  color: 'var(--text-primary)',
                  textAlign: 'left',
                  cursor: 'pointer',
                }}
              >
                <div style={{ fontWeight: '700', fontSize: '0.9rem' }}>{proj.title}</div>
                <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                  {proj.subject} • {proj.strokes.length} strokes
                </div>
              </button>
            ))}
          </div>
        </Card>
      )}
    </div>
  );
};
