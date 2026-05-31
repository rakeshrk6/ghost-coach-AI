# Ghost Coach — AI Cricket Coaching Assistant

> Playmotech Engineering Assignment | Backend Engineer Role

Ghost Coach lets a cricket player upload a photo of their batting or bowling stance and get structured, AI-powered coaching feedback in seconds. Think of it as having a former international coach in your pocket — one who actually looks at your photo and tells you exactly what to fix. After reading the report, the player can ask the coach follow-up questions in a context-aware chat that remembers everything from that session.

---

## Quick Start

Everything runs with Docker Compose. You need three things before starting: a Gemini API key (free), a Cloudinary account (free), and Docker.

### 1. Get a free Gemini API key

Go to [aistudio.google.com](https://aistudio.google.com), sign in with any Google account, click **Get API Key → Create API key**. Takes under two minutes.

### 2. Get free Cloudinary credentials

Go to [cloudinary.com](https://cloudinary.com) and create a free account. From your dashboard, copy the **Cloud name**, **API Key**, and **API Secret**.

### 3. Configure environment

```bash
git clone <repo-url>
cd playmotech

# Fill in your keys
cp .env.example backend/.env
```

Open `backend/.env` and fill in your values:

```env
DB_URL=jdbc:postgresql://localhost:5433/ghostcoach
DB_USERNAME=ghostcoach
DB_PASSWORD=ghostcoach
JWT_SECRET=change-me-to-a-long-random-secret-string-in-prod

GEMINI_API_KEY=your_gemini_api_key_here

CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_API_KEY=your_api_key
CLOUDINARY_API_SECRET=your_api_secret
```

### 4. Run everything

```bash
docker compose up --build
```

That's it. Docker starts Postgres, builds and runs the Spring Boot backend, and builds and runs the Next.js frontend all at once.

- Frontend: [http://localhost:3000](http://localhost:3000)
- Backend API: [http://localhost:8080](http://localhost:8080)

Register an account and you're ready to go.

> **Running without Docker (dev mode)**
>
> ```bash
> # Terminal 1 — database only
> docker compose up postgres -d
>
> # Terminal 2 — backend
> cd backend && mvn spring-boot:run
>
> # Terminal 3 — frontend
> cd frontend && npm install && npm run dev
> ```

---

## What's Built

| Feature | Status |
|---|---|
| Player registration & JWT authentication | ✅ |
| Stance photo upload + Gemini Vision AI analysis | ✅ |
| Structured coaching report (score, strengths, fixes, drill) | ✅ |
| Session history with expandable cards | ✅ |
| AI Improvement Chat — context-aware follow-up questions | ✅ optional |
| Score progression chart | ✅ bonus +3 |
| Mobile-responsive design | ✅ bonus +3 |

---

## Architecture

```
Browser (Next.js 16 — localhost:3000)
        │  HTTP/REST
        ▼
Spring Boot 3.2 (localhost:8080)
        │                    │
        ▼                    ▼
PostgreSQL 16          Gemini Vision API
(localhost:5433)       (generativelanguage.googleapis.com)
                             │
                        Cloudinary
                    (image storage — res.cloudinary.com)
```

**Stance analysis flow:**

1. Frontend POSTs the image to `/api/sessions/upload`
2. Spring Boot validates the file (MIME type, size limit)
3. Image bytes go to Gemini Vision API for analysis
4. Gemini returns structured JSON — score, strengths, flaws, drill
5. The image is uploaded to Cloudinary and a permanent URL is stored in Postgres
6. The full coaching report is returned to the frontend

**Chat flow:**

1. Player reads their feedback and clicks "Chat with coach"
2. Frontend POSTs a message to `/api/sessions/{id}/chat`
3. Spring Boot loads the session feedback + player profile + full message history from Postgres
4. All of this is injected into a Gemini system prompt — the AI sees exactly what it told the player
5. Gemini replies as a context-aware coaching assistant
6. Both the player message and AI reply are saved to Postgres and returned to the frontend

Images live on Cloudinary, not on the server, so they survive restarts and work correctly when the backend is deployed remotely.

### Backend package structure

I organised the backend by feature, not by layer. Each feature owns its controller, service, repository, and DTOs together. Shared infrastructure lives in dedicated packages.

```
com.playmotech.ghostcoach
├── auth/           AuthController, AuthService, dto/{LoginRequest, RegisterRequest, AuthResponse}
├── session/        SessionController, SessionService, SessionRepository, Session, dto/SessionResponse
├── user/           UserController, UserService, UserRepository, User, dto/UserResponse
├── chat/           ChatController, ChatService, ChatMessageRepository, ChatMessage, dto/*
├── common/         ApiResponse, ExperienceLevel, ConfidenceLevel, exception/*
└── infra/
    ├── security/   JwtTokenProvider, JwtAuthenticationFilter, UserDetailsServiceImpl, SecurityConfig
    ├── storage/    StorageService (Cloudinary)
    └── ai/         GeminiService
```

The reason for this structure: when I need to change how sessions work, I open the `session/` folder and everything I need is there. I don't have to jump between `controller/`, `service/`, and `repository/` folders for every change. It also makes it obvious what each feature owns and where the boundaries are.

### REST API

| Method | Path | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Create account, returns JWT |
| POST | `/api/auth/login` | Public | Login, returns JWT |
| GET | `/api/users/me` | JWT | Current player profile |
| POST | `/api/sessions/upload` | JWT | Upload image → AI analysis |
| GET | `/api/sessions` | JWT | Paginated session history |
| GET | `/api/sessions/{id}` | JWT | Single session detail |
| GET | `/api/sessions/progress` | JWT | Score array for chart |
| GET | `/api/sessions/{id}/chat` | JWT | Load message history for a session |
| POST | `/api/sessions/{id}/chat` | JWT | Send a message, get AI coaching reply |

### Database schema

```sql
users
  id               UUID PRIMARY KEY
  full_name        VARCHAR(100)
  email            VARCHAR(255) UNIQUE
  password_hash    VARCHAR(255)
  sport            VARCHAR(50)
  position         VARCHAR(100)
  experience_level VARCHAR(20)   -- BEGINNER | INTERMEDIATE | ADVANCED
  created_at       TIMESTAMP

sessions
  id               UUID PRIMARY KEY
  user_id          UUID → users(id)
  image_url        VARCHAR(500)  -- Cloudinary HTTPS URL
  overall_score    NUMERIC(3,1)
  strengths        JSONB
  areas_to_improve JSONB
  priority_fix     TEXT
  drill_suggestion TEXT
  confidence_level VARCHAR(10)   -- LOW | MEDIUM | HIGH
  created_at       TIMESTAMP

chat_messages
  id               UUID PRIMARY KEY
  session_id       UUID → sessions(id) ON DELETE CASCADE
  user_id          UUID → users(id)
  role             VARCHAR(10)   -- USER | ASSISTANT
  content          TEXT
  created_at       TIMESTAMP
```

To inspect the database directly while the stack is running:

```bash
docker exec -it ghostcoach-postgres psql -U ghostcoach -d ghostcoach
```

Then run `\dt` to list tables or query any table directly.

I used JSONB for `strengths` and `areas_to_improve` instead of a separate table. They're always read together with the session, never queried independently, and JSONB handles that cleanly without the join overhead.

Chat messages are stored per-session. On every chat request the full history is loaded and reconstructed as Gemini conversation turns — no server-side state, no WebSocket, just plain REST.

Flyway handles migrations automatically on startup, so the schema is always in sync with the codebase.

---

## AI Prompt Design

There are two prompts in this product. The stance analysis prompt and the chat system prompt. Both required careful design.

### Stance analysis prompt

The prompt does five things:

**1. Establishes a specific persona**

Rather than saying "you are a cricket coach", the prompt says: *"You are Ghost Coach — a former international cricket coach with 20+ years of experience working with national academies across India, Australia, and England."*

The specificity matters. A vague persona gives vague feedback. Grounding the AI in real-world coaching contexts (Test match preparation, biomechanics terminology, named elite players like Kohli and Bumrah) makes the output feel like it came from someone who actually knows cricket.

**2. Injects the player's full profile**

Every request includes the player's name, sport, position, and experience level. The AI knows who it's talking to before it looks at the image. A beginner fast bowler gets different advice than an advanced one — simpler language, no jargon, one thing to fix at a time.

**3. Calibrates tone and depth by experience level**

- **BEGINNER**: plain English only, lead with encouragement, one correction at a time, drills require nothing but a bat
- **INTERMEDIATE**: introduce technical terms with plain-English brackets, reference match scenarios
- **ADVANCED**: biomechanics and kinetic chain language, micro-flaws, reference to elite benchmarks

**4. Gives the AI a structured analysis framework**

Rather than asking "analyze this stance", the prompt walks through nine specific things to look at for batting (grip, stance, backlift, head position, front arm, bottom hand, footwork, hip rotation, balance) and eight for bowling. This is the difference between a general observation and a coaching note.

**5. Forces structured JSON output and handles uncertainty honestly**

The output schema is strict. If the image is unclear, blurry, or not showing a cricket action, the AI is instructed to set `confidence_level: LOW` and note that feedback is limited — not to hallucinate details it cannot see. This is important for trust. A player should know when the AI is guessing.

Temperature is set to `0.3`. Low enough for consistent, parseable JSON output. High enough that the feedback text doesn't sound robotic across repeated sessions.

### Chat system prompt

Every chat request injects a system prompt that includes:

- The player's profile (name, sport, position, experience level)
- The full session feedback from that session — score, strengths, areas to improve, priority fix, drill
- An instruction to stay focused on what was actually seen in that session, not to re-analyse the image

Then the full conversation history is passed as alternating `user`/`model` turns, and the new message is appended. Gemini replies with continuity — it remembers what it said earlier in the chat and stays anchored to the specific session feedback. The AI is explicitly told not to hallucinate new observations about the image since it no longer has access to it.

Temperature is set to `0.5` for chat — slightly higher than analysis, so responses feel more conversational without losing coaching specificity.

---

## Stack Choices

| Layer | Choice | Reasoning |
|---|---|---|
| Backend | Spring Boot 3.2 + Java 17 | Role requirement, and honestly a good fit — the layered architecture Spring enforces keeps things clean at this scale |
| Frontend | Next.js 16 + TypeScript | App Router makes routing dead simple. TypeScript catches the silly mistakes that cost time in a 4-day sprint |
| Database | PostgreSQL | JSONB support was the deciding factor — strengths and areas_to_improve are arrays that belong on the session, not in a separate table |
| AI | Gemini 2.5 Flash | Free tier, vision-capable, fast. 1M token context means I don't have to worry about prompt length |
| Auth | JWT via jjwt 0.12 | Stateless — no session store, scales horizontally, works fine for this scope |
| Image storage | Cloudinary | Free tier is generous, images survive server restarts, and the CDN means images load fast without my backend serving them |
| Migrations | Flyway | Schema changes are version-controlled and run automatically on startup. No manual SQL needed |
| Container | Docker Compose | One command to run the entire stack — Postgres, backend, and frontend together |

---

## Known Limitations

**No rate limiting per user**
Right now a user could upload images in a loop and burn through Gemini's free tier quota quickly. The fix would be a Spring rate limiter that allows, say, 10 uploads per user per hour.

**No email verification**
Registration accepts any email string without confirming it's real. For a real product you'd want verification before the account is fully active.

**Gemini analysis before upload confirmation**
Currently, the image goes to Gemini before it's uploaded to Cloudinary. If the Cloudinary upload fails after a successful AI analysis, the analysis result is lost and the user sees an error. The right fix is to decouple these — upload first, analyze second, or save a "pending" session and update it.

**No retry logic on Gemini errors**
The free tier occasionally hits rate limits (15 req/min). There's basic rate limit handling that returns a 429, but no exponential backoff or queue. For production you'd want a job queue with retry.

**Session images not deletable**
There's no way to delete a session right now. The Cloudinary image would stay even if we deleted the DB record. A proper delete endpoint needs to call Cloudinary's API to clean up the asset.

---

## What I'd Build Next

**Visual body-part annotations**
The feedback says "your front knee is collapsing" but the image just sits there. Overlaying bounding boxes or callout markers on the uploaded photo, pointing at the specific body parts the AI mentioned, would make the feedback dramatically more useful and is the +4 bonus feature I'd tackle first.

**Coach dashboard**
A separate role for actual coaches — they see all their players' sessions, can add human notes alongside the AI feedback, and track players over time. The AI feedback is a starting point; a real coach's annotation on top makes it authoritative.

**Drill video library**
Every `drill_suggestion` in the feedback is just text right now. Linking each one to a curated short video clip (YouTube or hosted) would turn a written instruction into something a player can actually follow along with.

**Push notifications**
A simple reminder after practice: "You haven't uploaded a session in 3 days — how did training go?" Keeps engagement up and builds the habit.

---

## Security

- JWT secrets and all API keys are loaded from environment variables — nothing hardcoded in the repo
- Passwords are hashed with BCrypt (cost factor 10)
- Every session query checks `user_id = current_user` — a player can only see their own sessions, no IDOR possible
- Chat messages are scoped the same way — `GET /api/sessions/{id}/chat` verifies session ownership before returning any messages
- File uploads are validated for MIME type (`image/jpeg`, `image/png`) and size (5MB limit) before anything touches Gemini or Cloudinary
- Uploaded filenames are UUID-generated on the Cloudinary side — no path traversal risk
- CORS is restricted to `localhost:3000` in development
