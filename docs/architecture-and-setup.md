# EquiLearn 2.0 — Architecture & Local Setup Guide

## 1. Monorepo Structure

EquiLearn uses a modern, lightweight workspace architecture designed for reliability, accessibility, and high performance:

```
EQUILEARN/
├── apps/
│   ├── web/                    # React 19 + TypeScript + Vite accessible frontend (Port 3000)
│   └── api/                    # Node.js + TypeScript (Express) application API (Port 4000)
├── services/
│   └── speech/                 # Python 3.14 (FastAPI) speech microservice (Port 8000)
├── packages/
│   └── contracts/              # Shared TypeScript data models, roles, and accessibility schemas
├── supabase/
│   └── migrations/             # Version-controlled PostgreSQL migrations
└── docs/                       # Architecture documents, migration maps, and research protocols
```

---

## 2. Running the Application

### Option A: Run the Entire System from the Root Directory (Recommended)
Open a terminal in the root project folder:
```bash
# Path: c:\Users\User\Desktop\EQUILEARN
npm run dev
```
This simultaneously starts:
- **Node Application API** on `http://localhost:4000`
- **React Frontend Application** on `http://localhost:3000`
- API calls to `/api/*` are automatically proxied from the web frontend to the Node API.

### Option B: Run Frontend Only
You can navigate into the web frontend directory:
```bash
cd apps/web
npm run dev
```
The React frontend will be live on `http://localhost:3000`.

### Option C: Run Python Speech Microservice
In a separate terminal:
```bash
cd services/speech
python main.py
```
Or from root:
```bash
python -m uvicorn services.speech.main:app --port 8000 --reload
```
The speech service documentation will be available at `http://localhost:8000/docs`.

---

## 3. Health Verification Endpoints

- **Node API Health:** `http://localhost:4000/health` or `http://localhost:4000/api/health`
- **Speech Service Health:** `http://localhost:8000/health`
- **Web App Interface:** `http://localhost:3000/`

---

## 4. Quality Checks & Verification Suite

- **Build packages & apps:** `npm run build`
- **Type-check all workspaces:** `npm run lint`
- **Run Node API Health Tests:** `npm run test`
- **Run Python Speech Tests:** `npm run test:python`
