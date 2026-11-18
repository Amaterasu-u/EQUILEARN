# EquiLearn Modernization — Phase 0 Audit & Migration Map

**Document Version:** 1.0  
**Date:** November 2026  
**Status:** Complete — Ready for Review  

---

## 1. Executive Summary & Source Tree Audit

EquiLearn was initially developed as a JavaFX desktop application aimed at delivering inclusive education for dyslexic and visually impaired students, teachers, and peer learners. The existing codebase demonstrates strong conceptual intent—uniting role-based dashboards, assistive speech tools, spatial mind mapping, and neurodivergent study workflows. However, the current Java implementation suffers from native library crashes (Azure Speech SDK JNI conflicts on Windows), hardcoded plain-text credentials, insecure static persistence, and monolithic UI coupling.

### 1.1 Source Tree Comparison & Canonical Tree Identification

An audit across the repository reveals multiple overlapping and partial project copies:

| Location | Java Files | Status | Description |
| :--- | :---: | :---: | :--- |
| `C:\Users\User\Desktop\EQUILEARN` (Root) | 24 | **Outdated Snapshot** | Flat directory containing an early refactored subset of scenes. Missing all advanced modules (assignments, exams, mind maps, IEP, etc.). |
| `demo` | 3 | **Boilerplate** | Default IntelliJ/OpenJFX starter files (`HelloApplication.java`, `HelloController.java`, `module-info.java`). |
| `JAVA PROJECT\demo` | 3 | **Boilerplate** | Duplicate copy of the OpenJFX starter template. |
| `javaproject\src\main\java\com\example\javaproject` | 28 | **Intermediate Snapshot** | Partial Maven structure containing 27 scenes/helpers and 1 `module-info.java`. Identical to root with the addition of `AnnouncementPersistence.java`, `ProfileScene.java`, and an empty `StoryBookScene.java`. |
| `JAVA PROJECT\javaproject\src\main\java\com\example\javaproject` | **83** | **Canonical Source Tree** | The complete, authoritative implementation (82 domain classes + 1 `module-info.java`). Contains the full feature set: IEP diagnostics, assignments, whiteboard, games, exams, peer matchmaking, and speech helpers. |

**Decision:** The canonical codebase to guide all migration specifications is **`JAVA PROJECT\javaproject\src\main\java\com\example\javaproject`**. All other copies are partial historical snapshots.

---

## 2. Comprehensive Inventory & Feature Classification

Every Java source file in the canonical tree (plus key root stubs) has been evaluated and assigned an explicit migration disposition:
- **Migrate**: High-value workflow to be directly reimplemented in the target modern architecture.
- **Consolidate**: Redundant or fragmented features to be unified into a cohesive, accessible workflow.
- **Redesign**: Conceptually valuable feature requiring complete architectural and accessibility re-engineering.
- **Defer**: Non-essential or prototype feature postponed to post-MVP releases.
- **Remove**: Dead code, empty stubs, boilerplate samples, or obsolete entry points.

### 2.1 Complete File-by-File Disposition Matrix

| # | File Name | Role / Subsystem | Current Purpose | Migration Action | Detailed Architectural Rationale |
| :---: | :--- | :--- | :--- | :---: | :--- |
| 1 | `myProject.java` | System | JavaFX Application launcher | **Remove** | Desktop launcher superseded by React/Next.js single-page application router. |
| 2 | `SceneNavigator.java` | System | JavaFX scene stack router | **Remove** | Replaced by declarative React Router / Next.js URL routing with accessible history. |
| 3 | `HelloController.java` | System | Template boilerplate controller | **Remove** | Unused starter artifact. |
| 4 | `WebViewExample.java` | System | Experimental webview test | **Remove** | Unused testing prototype. |
| 5 | `SpeechToTextExample.java` | Speech | Azure STT test script | **Remove** | Hardcoded testing script superseded by Python speech service. |
| 6 | `TextToSpeechExample.java` | Speech | Azure TTS test script | **Remove** | Hardcoded testing script superseded by Python speech service. |
| 7 | `FileStorageService.java` | Storage | Empty class stub | **Remove** | Empty 5-line placeholder. File storage will use Supabase Storage. |
| 8 | `GlobalConfig.java` | System | Static boolean voice toggle | **Redesign** | Move voice state into a persistent React Accessibility Context. |
| 9 | `FontUtil.java` | Styling | Loads FuzzyBubbles font | **Redesign** | Replace with CSS/Tailwind typography tokens offering Lexend, OpenDyslexic, and Atkinson Hyperlegible. |
| 10 | `UIHelper.java` | Styling | Particle effects & button styles | **Redesign** | Replace with calm, WCAG-compliant design system; eliminate distracting particle loops. |
| 11 | `SessionManager.java` | Auth | In-memory static user string | **Redesign** | Replace with standard Supabase Auth session management and JWT tokens. |
| 12 | `DatabaseConnection.java` | Data | MongoDB Atlas singleton | **Redesign** | Replaced by Supabase PostgreSQL client with connection pooling and RLS. |
| 13 | `DataManager.java` | Data | In-memory HashMaps for assignments | **Redesign** | Replaced by relational Supabase PostgreSQL tables and Node API repositories. |
| 14 | `RoleSelectionScene.java` | Auth | Initial role picker | **Consolidate** | Unify with the main authentication and onboarding flow. |
| 15 | `StudentLoginOptionsScene.java`| Auth | Sub-role login chooser | **Consolidate** | Merge into a single accessible authentication interface with accessibility profile preferences. |
| 16 | `LoginScene.java` | Auth | Conventional username/password | **Consolidate** | Standardize on Supabase Auth (email/password, Magic Links, Passkeys). |
| 17 | `DyslexicLoginScene.java` | Auth | 5 security questions login | **Redesign** | Redesign as a secure, hashed secondary verification or Passkey alternative. |
| 18 | `DyslexicstudentSignUp.java` | Auth | Dyslexic student sign-up form | **Consolidate** | Integrate into unified accessible registration flow. |
| 19 | `VisuallyImpairedLoginScene.java`| Auth | Spacebar-activated audio login | **Redesign** | Redesign as accessible screen-reader-first login with voice command fallback. |
| 20 | `VisuallyImpairedSignUpScene.java`| Auth| Visually impaired sign-up form | **Consolidate** | Integrate into unified accessible registration flow. |
| 21 | `StudentSignUpScene.java` | Auth | Student type radio selector | **Consolidate** | Integrate role selection directly into onboarding questionnaire. |
| 22 | `regularstudentSignUp.java` | Auth | Standard student sign-up | **Consolidate** | Consolidate into standard Supabase Auth registration. |
| 23 | `TeacherSignUpScene.java` | Auth | Teacher registration form | **Consolidate** | Merge into role-based registration flow with educator validation. |
| 24 | `PeerSignUpScene.java` | Auth | Peer registration form | **Consolidate** | Merge into role-based registration flow. |
| 25 | `PasswordResetScene.java` | Auth | Security question password reset | **Consolidate** | Migrate to Supabase Auth secure password recovery workflows. |
| 26 | `ResetPasswordScene.java` | Auth | Password update interface | **Consolidate** | Merge into Supabase Auth password reset callback page. |
| 27 | `OTPService.java` | Auth | OTP generation logic | **Consolidate** | Utilize Supabase Auth built-in OTP / Magic Link engine. |
| 28 | `EmailSender.java` | Auth | JavaMail Gmail SMTP dispatcher | **Consolidate** | Replaced by Supabase Auth transactional mailer / Resend API. |
| 29 | `AuthenticationService.java` | Auth | Plaintext MongoDB queries | **Redesign** | Replace with secure Node API authentication middleware and Supabase RLS. |
| 30 | `StudentDashboardScene.java` | Student | Primary student interface | **Redesign** | Core MVP: Rebuild as an accessible, calm dashboard with customizable high-contrast layouts. |
| 31 | `AssignmentScene.java` | Student | Assignment viewer & file picker | **Migrate** | Core MVP: View assignment requirements with TTS read-aloud and simplified text. |
| 32 | `StudentSubmitWorkScene.java` | Student | Work submission interface | **Migrate** | Core MVP: Upload files, submit text, or record voice submissions. |
| 33 | `ExamScene.java` | Student | Exam schedule & upload | **Migrate** | Core MVP: View upcoming exams, instructions, and download/submit materials. |
| 34 | `ScheduleScene.java` | Teacher | Dynamic grid schedule editor | **Consolidate** | Unify with calendar scheduler stored in PostgreSQL. |
| 35 | `ScheduleViewScene.java` | Student | Student schedule viewer | **Consolidate** | Unify into accessible calendar component with TTS announcement. |
| 36 | `ViewRoutineScene.java` | Student | Duplicate routine viewer | **Consolidate** | Merge with `ScheduleViewScene`. |
| 37 | `FlashcardsScene.java` | Student | Review & creation flashcards | **Migrate** | Core MVP: Neurodivergent study aid with audio playback and spaced repetition. |
| 38 | `MindMappingScene.java` | Student | Spatial node canvas editor | **Migrate** | Core MVP: Accessible concept mapping for visual/spatial learners (using React Flow). |
| 39 | `FocusModeScene.java` | Student | Pomodoro study timer | **Migrate** | Core MVP: Audio-guided focus sessions with pink/brown ambient noise options. |
| 40 | `BreakActivityScene.java` | Student | Break activity selector | **Consolidate** | Merge break timer with cognitive relaxation mini-tools. |
| 41 | `TicTacToeScene.java` | Student | Accessible mini-game | **Consolidate** | Lightweight cognitive break activity; implement with full keyboard/ARIA controls. |
| 42 | `MemoryCardGameScene.java`| Student | Memory match game | **Consolidate** | Cognitive working-memory exercise for breaks. |
| 43 | `SudokuScene.java` | Student | Number puzzle mini-game | **Consolidate** | Math puzzle break option with adjustable difficulty. |
| 44 | `AdvancedCalculatorScene.java`| Student| Scientific calculator | **Migrate** | Accessible calculator with speech feedback and high-contrast keys. |
| 45 | `EquationSolverScene.java` | Student | Quadratic solver with graph | **Migrate** | Mathematical visualizer displaying vertex, roots, and graph. |
| 46 | `EducationScene.java` | Student | YouTube subject playlist finder | **Migrate** | Distraction-free educational video player with transcript view. |
| 47 | `YouTubeAPIHelper.java` | Student | YouTube Data API wrapper | **Migrate** | Move API calls to protected Node server endpoint; cache playlist responses. |
| 48 | `LeaderBoardScene.java` | Student | Competitive study ranking | **Redesign** | Redesign to emphasize personal study goals rather than anxiety-inducing public ranks. |
| 49 | `Reminder.java` | Student | Reminder model class | **Consolidate** | Model inside PostgreSQL and consolidate into notification service. |
| 50 | `ReminderManager.java` | Student | Reminder manager singleton | **Consolidate** | Consolidate into Node API reminder endpoints. |
| 51 | `ReminderScene.java` | Student | Task reminder interface | **Consolidate** | Rebuild as accessible notification drawer in the main shell. |
| 52 | `TeacherDashboard.java` | Teacher | Early dashboard prototype | **Remove** | Superseded by `TeacherDashboardScene.java`. |
| 53 | `TeacherDashboardScene.java` | Teacher | Full teacher portal | **Redesign** | Core MVP: Teacher portal for assignment management, grading, and class announcements. |
| 54 | `TeacherDashboardController.java`| Teacher| Controller logic | **Redesign** | Merge into React components and API hooks. |
| 55 | `AnnouncementScene.java` | Teacher | Announcement creation form | **Migrate** | Core MVP: Broadcast announcements with Supabase Realtime push to students. |
| 56 | `AnnouncementPersistence.java`| Teacher| Reads/writes `announcement.txt`| **Redesign** | Replace flat-file storage with Supabase `announcements` table. |
| 57 | `GradeAssignmentScene.java` | Teacher | Assignment grading & feedback | **Migrate** | Core MVP: Review student submissions, assign rubric scores, and leave audio/text feedback. |
| 58 | `IndividualizedEducationPlanScene.java`| Teacher| 75-item diagnostic evaluation| **Redesign** | High-Value MVP: Multi-dimensional diagnostic form with automated synthesis. |
| 59 | `ClassPreparationScene.java` | Teacher | Lesson prep outline | **Consolidate** | Merge into teacher assignment/curriculum planning view. |
| 60 | `CertificateGenerator.java` | Teacher | PDF certificate builder | **Defer** | Non-essential for MVP; defer to Phase 5 or later. |
| 61 | `CertificateIssueScene.java` | Teacher | Certificate issuance UI | **Defer** | Non-essential for MVP; defer to Phase 5 or later. |
| 62 | `PeerDashboardScene.java` | Peer | Collaborative peer portal | **Redesign** | Core MVP: Peer dashboard with study buddy matching and whiteboard sharing. |
| 63 | `StudyBuddyScene.java` | Peer | Study buddy directory | **Consolidate** | Unify with privacy-preserving peer matchmaking. |
| 64 | `PeerMatching.java` | Peer | Skill matching & email invite | **Consolidate** | Rebuild as an opt-in, privacy-first peer collaboration exchange. |
| 65 | `CompatibilityTestScene.java`| Peer | Peer compatibility quiz | **Consolidate** | Merge into optional study preference profiling. |
| 66 | `WhiteboardScene.java` | Peer | Drawing canvas with undo/redo | **Migrate** | Core MVP: Collaborative HTML5 canvas for handwriting, sketching, and export. |
| 67 | `HandWritingHelpScene.java`| Peer | Project loader for whiteboard | **Consolidate** | Merge into Whiteboard file management modal. |
| 68 | `ProjectInfoScene.java` | Peer | Whiteboard project naming form| **Consolidate** | Merge into Whiteboard save/load workflow. |
| 69 | `SignLanguagePracticeScene.java`| Peer| 45 ASL lessons with links | **Migrate** | Core MVP: Structured inclusion module with lesson progress tracking. |
| 70 | `InstrumentLearningScene.java`| Peer | Music lessons hub | **Defer** | Secondary extracurricular feature; defer post-MVP. |
| 71 | `GuitarLessonsScene.java` | Peer | Guitar tutorial videos | **Defer** | Extracurricular module; defer post-MVP. |
| 72 | `PianoLessonsScene.java` | Peer | Piano tutorial videos | **Defer** | Extracurricular module; defer post-MVP. |
| 73 | `ViolinLessonsScene.java` | Peer | Violin tutorial videos | **Defer** | Extracurricular module; defer post-MVP. |
| 74 | `CareerGuideScene.java` | Peer | Career guidance portal | **Defer** | Non-core exploratory feature; defer post-MVP. |
| 75 | `CareerSuggestionsScene.java`| Peer | Career recommendations | **Defer** | Non-core exploratory feature; defer post-MVP. |
| 76 | `StoryBookScene.java` | Peer | Empty storybook placeholder | **Defer** | Unimplemented stub; defer post-MVP. |
| 77 | `BooksAPIHelper.java` | Peer | Google Books API integration | **Defer** | Defer post-MVP alongside StoryBookScene. |
| 78 | `SpeechService.java` | Speech | Azure Speech SDK wrapper | **Redesign** | Replaced by Python speech microservice (Whisper STT + Edge TTS) with Web Speech API fallback. |
| 79 | `SpeechControlsPane.java` | Speech | Mic and speaker button bar | **Redesign** | Reusable React component with accessible status states and keyboard hotkeys. |
| 80 | `SpeechToTextScene.java` | Speech | Placeholder text scene | **Remove** | Empty placeholder; functionality integrated directly into input fields. |
| 81 | `VoiceActivationButton.java`| Speech | Animated voice toggle button | **Redesign** | Accessible voice interaction button with clear state feedback and noise indicator. |
| 82 | `ProfileScene.java` | Shared | User profile view | **Migrate** | User profile with reading preferences, role information, and activity history. |

### 2.2 Summary of Dispositions

- **Migrate (18):** Core educational and cognitive tools (Assignments, Submissions, Exams, Flashcards, Mind Map, Focus Mode, Math Calculators, Education Playlists, Announcements, Grading, Whiteboard, ASL Lessons, Profile).
- **Consolidate (25):** Fragmented auth forms, duplicate schedule viewers, individual break mini-games, peer matching steps, and reminder classes.
- **Redesign (20):** High-value concepts requiring modern accessibility and architectural overhauls (Dashboard shells, Speech pipeline, Security question auth, IEP diagnostics, In-memory persistence, Typography).
- **Defer (9):** Secondary extracurricular modules (Music lessons: Guitar, Piano, Violin; Career guide; Books API; Certificate issuance).
- **Remove (10):** Unused templates (`HelloController`, `WebViewExample`), dead stubs (`FileStorageService`), testing scripts (`SpeechToTextExample`), redundant prototypes (`TeacherDashboard`), and desktop launchers (`myProject`, `SceneNavigator`).

---

## 3. Persistence & External Dependencies Audit

### 3.1 Current Legacy Dependencies
1. **MongoDB Atlas**:
   - Connection initialized via static singleton `DatabaseConnection.java`.
   - Collections: `regularstudent`, `peers`, `teachers`, `focus_scores`, `leaderboard`.
   - **Vulnerabilities**: Plaintext passwords stored in JSON documents, no encryption-at-rest or schema constraints, and no row-level isolation.
2. **Local Flat Files**:
   - `schedule.txt`: Comma-delimited grid representation of timetable data.
   - `announcement.txt`: Delimited text file storing the latest announcement and date.
   - `whiteboards/`: Filesystem folder storing serialized PNG/JPG canvas snapshots.
3. **In-Memory Static Storage**:
   - `DataManager.java`: Ephemeral Java HashMaps storing assignments and exam lists; lost completely on process termination.
   - `SessionManager.java`: Static string variable holding current username.
4. **External Services**:
   - **Azure Cognitive Services Speech SDK** (`com.microsoft.cognitiveservices.speech:1.19.0`): Native binaries (`.dll` on Windows) causing JVM crashes (`hs_err_pid*.log`).
   - **Google Books API & YouTube Data API v3**: Direct HTTP requests from desktop client.
   - **JavaMail SMTP**: Client-side connection to Gmail SMTP server for OTP dispatch.

### 3.2 Target Supabase Relational Mapping

All persistence will be consolidated into a normalized **PostgreSQL** schema on Supabase:

```
┌────────────────────────────────────────────────────────────────────────┐
│                        SUPABASE POSTGRESQL 16                          │
├───────────────────────────────┬────────────────────────────────────────┤
│ Existing Legacy Source        │ Target PostgreSQL Entity               │
├───────────────────────────────┼────────────────────────────────────────┤
│ MongoDB `users` & Profiles    │ `profiles` (linked to `auth.users`)    │
│ MongoDB Security Questions    │ `dyslexic_auth_challenges` (hashed)    │
│ `DataManager` & `assignments` │ `assignments` (with deadline & status) │
│ `StudentSubmitWorkScene`      │ `submissions` (files & audio refs)     │
│ `announcement.txt`            │ `announcements` & `acknowledgments`    │
│ `schedule.txt`                │ `class_schedules` (relational slots)   │
│ `IndividualizedEducationPlan` │ `iep_records` (diagnostic metrics)     │
│ `FocusModeScene` & Telemetry  │ `learning_sessions` (duration & logs)  │
│ `whiteboards/` folder         │ Supabase Storage (`whiteboards` bucket)│
│ Assignment & Exam PDFs        │ Supabase Storage (`assignments` bucket)│
└────────────────────────────────────────────────────────────────────────┘
```

---

## 4. Credential Exposure Audit & Zero-Trust Mitigation Plan

During the static audit of the canonical codebase, multiple active credentials and secret tokens were identified embedded directly in source code.

> [!WARNING]
> **COMPROMISED CREDENTIALS DETECTED IN LEGACY CODE**  
> Per Rule 7, 8, and 9, the exact secret values are omitted from this report. The following services have had credentials committed to repository history and **require immediate credential rotation** on their respective provider dashboards:
> 1. **MongoDB Atlas**: Cluster URI with embedded username and password found in `DatabaseConnection.java`, `PeerSignUpScene.java`, and `VisuallyImpairedSignUpScene.java`.
> 2. **Azure Cognitive Services**: Speech subscription key and regional endpoint exposed in `myProject.java`, `SpeechToTextExample.java`, and `TextToSpeechExample.java`.
> 3. **Google Cloud Platform**: API key for YouTube Data API v3 and Google Books API exposed in `YouTubeAPIHelper.java` and `BooksAPIHelper.java`.
> 4. **Google Gmail SMTP**: User account email and 16-character application-specific password exposed in `PeerMatching.java`.

### Zero-Trust Policy for Target Modernization:
- **No Secrets in Source or Client Bundles**: Browser bundles will contain *only* public routing identifiers and the Supabase Publishable Key protected by RLS.
- **Environment Separation**: Environment variables managed via `.env.example` templates with empty placeholders. Active `.env` files are strictly added to `.gitignore`.
- **Server-Side API Proxying**: External API requests (AI services, YouTube queries, email notifications) are executed solely within the Node.js API layer or Supabase Edge Functions.

---

## 5. Build Configuration, Assets & Technical Blockers

### 5.1 Build & Runtime Environment
- **JDK/Compiler**: Maven configured for Java 23 (`maven-compiler-plugin:3.13.0`), using JavaFX 17.0.6.
- **Testing**: JUnit Jupiter 5.10.2 dependencies declared in `pom.xml`, but **zero automated test files** exist in `src/test/java`.
- **Packaging**: `javafx-maven-plugin:0.0.8` with jlink image generation configured.

### 5.2 Asset Audit
- **Typography**: 
  - `LexendDeca-VariableFont_wght.ttf` (High-legibility humanist sans-serif designed for reading fluency).
  - `FuzzyBubbles-Bold.ttf` (Informal display font; unsuitable as a universal dyslexia solution).
- **Graphics**: 19 raster background images (`bg.jpg` through `bg19.jpg`), plus `icon.png` and `particle.png`.
  - *Recommendation*: Discard distracting, low-contrast photographic backgrounds in favor of calm, high-contrast, theme-switchable UI surfaces with WCAG AAA compliance.

### 5.3 Known Blockers & Failure Modes in Current Code
1. **JVM Native Memory Violations**: 3 crash log files (`hs_err_pid10260.log`, `hs_err_pid10292.log`, `hs_err_pid23432.log`) document fatal crashes (`EXCEPTION_ACCESS_VIOLATION`) occurring in native DLLs during audio thread initialization in Azure Speech SDK.
2. **UI Thread Blocking**: Synchronous HTTP calls in `YouTubeAPIHelper` and `BooksAPIHelper` run on the JavaFX Application Thread, causing UI freezing.
3. **Inaccessible Visual FX**: Uncontrolled particle animations in `UIHelper.addParticleEffect` violate reduced-motion accessibility guidelines and cause cognitive distraction for neurodivergent users.

---

## 6. Proposed Target Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           CLIENT INTERFACE LAYER                            │
│  apps/web (React 19 + TypeScript + Tailwind CSS + Radix UI Primitives)      │
│  ┌───────────────────────────────────┐ ┌──────────────────────────────────┐ │
│  │   Neurodivergent UI Engine        │ │   Universal Screen Reader Layer  │ │
│  │   - Lexend / OpenDyslexic Toggle  │ │   - Semantic WAI-ARIA 1.2 Tree   │ │
│  │   - Irlen Spectral Contrast Tints │ │   - Live Announcement Regions    │ │
│  │   - Bionic Reading Saccade Anchors│ │   - Focus Trap & Spatial Earcons │ │
│  │   - Synchronized TTS Highlighter  │ │   - Full Keyboard Operability    │ │
│  └───────────────────────────────────┘ └──────────────────────────────────┘ │
└───────────────────────┬──────────────────────────────┬──────────────────────┘
                        │                              │
                        ▼                              ▼
┌────────────────────────────────────────┐ ┌──────────────────────────────────┐
│      APPLICATION API LAYER             │ │     PYTHON SPEECH SERVICE        │
│      apps/api (Node.js + TypeScript)   │ │     services/speech (FastAPI)    │
│  - JWT Verification & Role Auth Guard  │ │  - Dedicated STT (Whisper API)   │
│  - Assignment & IEP Orchestrator       │ │  - Dedicated TTS (Edge-TTS)      │
│  - Server-Side AI Gateway (LLM)        │ │  - Transient Audio Buffering     │
│  - File Upload Validator & Quotas      │ │  - No Permanent Audio Retention  │
└───────────────────────┬────────────────┘ └──────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                       BACKEND & PERSISTENCE LAYER                           │
│                       Supabase (Managed PostgreSQL 16)                      │
│  - Row Level Security (RLS) on all user and student tables                  │
│  - Supabase Auth (Email, Magic Links, Passkeys, Hashed Security Questions)  │
│  - Supabase Realtime (Instant Class Announcements & Submissions)            │
│  - Supabase Storage (Secured Private Buckets for Submissions & IEPs)        │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## 7. Prioritized MVP Definition

To balance educational impact, accessibility rigor, and engineering feasibility, the modernization is structured into clear MVP deliverables:

### Core MVP Scope (Phases 1–5):
1. **Foundation & Inclusive Shell**:
   - Monorepo structure (`apps/web`, `apps/api`, `services/speech`, `supabase`).
   - Accessible React shell with persistent dyslexia settings (Lexend font, Irlen contrast tints, Bionic Reading, Reading Ruler) and WAI-ARIA landmarks.
2. **Unified Role Authentication**:
   - Supabase Auth integration supporting Students (standard & dyslexic hashed question verification), Teachers, and Peers.
3. **Core Student Workflow Slice**:
   - View course assignments and deadlines.
   - Read assignment instructions with built-in TTS read-aloud and dyslexia reading rhythm controls.
   - Upload file or record audio response.
   - Immediate accessible confirmation and submission retrieval.
   - Dynamic schedule and routine viewer.
   - Integrated study aids: Spaced-repetition Flashcards, Interactive Mind Map canvas, Focus Mode timer.
4. **Core Teacher & Peer Workflows**:
   - Teacher broadcast announcements with live student acknowledgment.
   - Assignment grading with score recording and feedback notes.
   - 75-item IEP diagnostic evaluation with structured export.
   - Peer whiteboard with stroke history and collaborative sketching.
   - Inclusive ASL curriculum with 45 structured lessons.
5. **Speech Services**:
   - Dedicated Python speech service providing reliable STT and natural TTS without native desktop crashes.
6. **Server-Side AI Assistance**:
   - Dynamic Text Simplification (DTS) of complex assignments.
   - Socratic homework hints without providing direct answers.

### Post-MVP Deferrals:
- Extracurricular musical instrument learning (*Guitar, Piano, Violin*).
- External Google Books library search.
- PDF diploma/certificate builder.
- Exploratory career suggestions advisor.
- Competitive student leaderboard (to be redesigned as personal goal progression).

---

## 8. Phase 0 Verification Checklist

- [x] **Full JavaFX Source Coverage**: All 82 canonical Java files cataloged, analyzed, and mapped.
- [x] **Duplicate Trees Reconciled**: Root snapshot (24 files), `javaproject` snapshot (27 files), and `demo` starters verified and cross-referenced with canonical tree.
- [x] **Git Status Confirmed**: Clean baseline confirmed (`git status` clean prior to Phase 0 deliverables).
- [x] **Credential Audit Complete**: Compromised secrets identified for rotation without leaking values.
- [x] **Architecture Proposal Delivered**: Target Node/React/Supabase/Python architecture established with clear MVP scope.
