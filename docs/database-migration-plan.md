# EquiLearn 2.0 Database Architecture & Migration Plan

## 1. Executive Summary
EquiLearn modernizes a legacy JavaFX desktop application into a robust, cloud-native web platform. This document outlines the architectural migration from insecure legacy persistence models (hardcoded MongoDB Atlas credentials, unversioned flat files, and static memory stores) to a relational PostgreSQL schema managed via Supabase with comprehensive Row-Level Security (RLS).

---

## 2. Legacy Persistence Audit & Vulnerabilities

| Legacy Java Store | Files / Classes | Legacy Vulnerability / Anti-Pattern | Modern PostgreSQL / Supabase Equivalent |
| :--- | :--- | :--- | :--- |
| **MongoDB Atlas** | `DatabaseConnection.java`, `PeerSignUpScene.java`, `VisuallyImpairedSignUpScene.java` | Hardcoded plaintext connection strings and database credentials in bytecode. No column/field level security. | `public.profiles`, `public.security_question_records` secured with Supabase Auth and RLS. |
| **`announcement.txt`** | `AnnouncementPersistence.java`, `AnnouncementScene.java` | Unversioned flat-file on local disk. Race conditions on concurrent reads/writes; no access controls or student delivery receipts. | `public.announcements` and `public.announcement_acknowledgments` with real-time push. |
| **`whiteboards/` folder** | `WhiteboardScene.java`, `HandWritingHelpScene.java` | Unencrypted image snapshots on local disk. No user isolation or backup strategy. | `public.whiteboard_projects` + Supabase Storage private bucket `whiteboard-snapshots`. |
| **In-Memory Arrays** | `AssignmentScene.java`, `GradeAssignmentScene.java` | Student submissions lost upon JVM restart. No relational constraints or audit timestamps. | `public.assignments` and `public.assignment_submissions` with multi-modal artifacts. |
| **Static IEP Records** | `IndividualizedEducationPlanScene.java` | 75-item diagnostic evaluation stored only in transient memory during scene lifecycle. | `public.iep_records` with strict FERPA/HIPAA-aligned evaluator-and-student RLS. |

---

## 3. Relational Entity-Relationship (ER) Architecture

```mermaid
erDiagram
    PROFILES ||--o{ CLASS_ENROLLMENTS : participates
    CLASSES ||--o{ CLASS_ENROLLMENTS : contains
    CLASSES ||--o{ ASSIGNMENTS : assigns
    PROFILES ||--o{ ASSIGNMENTS : creates
    ASSIGNMENTS ||--o{ ASSIGNMENT_SUBMISSIONS : receives
    PROFILES ||--o{ ASSIGNMENT_SUBMISSIONS : submits
    CLASSES ||--o{ ANNOUNCEMENTS : broadcasts
    ANNOUNCEMENTS ||--o{ ANNOUNCEMENT_ACKNOWLEDGMENTS : acknowledges
    CLASSES ||--o{ CLASS_SCHEDULES : timetables
    PROFILES ||--o{ FLASHCARD_DECKS : authors
    FLASHCARD_DECKS ||--o{ FLASHCARDS : contains
    PROFILES ||--o{ STUDENT_CARD_PROGRESS : tracks
    PROFILES ||--o{ IEP_RECORDS : evaluated
    PROFILES ||--o{ PEER_PROFILES : configures
    PEER_PROFILES ||--o{ PEER_CONNECTIONS : matches
    PROFILES ||--o{ WHITEBOARD_PROJECTS : sketches
    ASL_LESSONS ||--o{ USER_ASL_PROGRESS : practices
```

---

## 4. Versioned Migration Catalog

| Migration File | Purpose | Key Entities & DDL |
| :--- | :--- | :--- |
| [`20261118000000_baseline_schema.sql`](file:///c:/Users/User/Desktop/EQUILEARN/supabase/migrations/20261118000000_baseline_schema.sql) | Baseline extension initialization | `uuid-ossp`, baseline version check function |
| [`20261119000001_core_profiles_and_classes.sql`](file:///c:/Users/User/Desktop/EQUILEARN/supabase/migrations/20261119000001_core_profiles_and_classes.sql) | Identity, accessibility preferences, security questions, classes | `profiles`, `security_question_records`, `classes`, `class_enrollments` |
| [`20261119000002_student_and_teacher_workflows.sql`](file:///c:/Users/User/Desktop/EQUILEARN/supabase/migrations/20261119000002_student_and_teacher_workflows.sql) | Core educational workflows, assignments, routine, 75-item IEP | `assignments`, `assignment_submissions`, `announcements`, `announcement_acknowledgments`, `class_schedules`, `flashcard_decks`, `flashcards`, `student_card_progress`, `educational_resources`, `iep_records` |
| [`20261119000003_peer_and_collaboration_workflows.sql`](file:///c:/Users/User/Desktop/EQUILEARN/supabase/migrations/20261119000003_peer_and_collaboration_workflows.sql) | Peer matchmaking, collaborative whiteboard, and ASL curriculum | `peer_profiles`, `peer_connections`, `whiteboard_projects`, `asl_lessons`, `user_asl_progress` |
| [`20261119000004_row_level_security.sql`](file:///c:/Users/User/Desktop/EQUILEARN/supabase/migrations/20261119000004_row_level_security.sql) | Defense-in-depth authorization | 100% RLS activation and least-privilege policies across all 19 tables |
| [`20261119000005_storage_and_buckets.sql`](file:///c:/Users/User/Desktop/EQUILEARN/supabase/migrations/20261119000005_storage_and_buckets.sql) | Private bucket setup and object permissions | Buckets: `assignment-submissions`, `whiteboard-snapshots`, `course-materials` |
| [`seed.sql`](file:///c:/Users/User/Desktop/EQUILEARN/supabase/seed.sql) | Safe mock/development dataset | Pre-seeded student, educator, peer, enrollments, assignments, and ASL lessons |

---

## 5. Row-Level Security (RLS) Policy Matrix

| Table | SELECT Policy | INSERT / UPDATE Policy | DELETE Policy |
| :--- | :--- | :--- | :--- |
| `profiles` | Authenticated users | Self only (`id = auth.uid()`) | Admin only |
| `security_question_records` | Self only (`user_id = auth.uid()`) | Self only (`user_id = auth.uid()`) | Self only |
| `assignments` | Enrolled class members | Teacher author only | Teacher author only |
| `assignment_submissions` | Student owner OR Assignment teacher | Student owner (`student_id = auth.uid()`) before grading; Teacher updates grade | None (audit trail preserved) |
| `iep_records` | Evaluated student OR Evaluator educator | Evaluator only (`evaluator_id = auth.uid()`) | Admin only |
| `peer_profiles` | Matchable peers (`is_matchable = true`) | Self owner only | Self owner only |
| `peer_connections` | Involved requester or receiver | Requester initiates; Involved users manage | Involved users |
| `whiteboard_projects` | Self owner only (`owner_id = auth.uid()`) | Self owner only | Self owner only |
| `student_card_progress` | Self student only | Self student only | Self student only |

---

## 6. Migration & Safe Deployment Protocol

1. **Local Pre-Flight Validation:** All SQL files are strictly validated against Postgres 15+ syntax without executing against production.
2. **Zero Plaintext Secret Exposure:** Database secrets and API keys are strictly configured through environment variables (`SUPABASE_URL`, `SUPABASE_ANON_KEY`, `SUPABASE_SERVICE_ROLE_KEY`) and are never checked into Git.
3. **No Migration of Unverified Student Records:** In accordance with institutional research and privacy standards, legacy flat files and MongoDB records are permanently quarantined; no legacy plain-text user passwords or unverified student records are copied into the production schema. Development and unit tests utilize deterministic, safe dummy data defined in `supabase/seed.sql`.
