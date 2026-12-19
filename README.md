# Lingua Space

A small personal language-learning workspace built with Spring Boot and Thymeleaf.
Save words, memos and expressions, practise them as flashcards, and study English words whose
pronunciation changes their meaning. The UI is Korean.

The confusing-words packs are plain JSON on the classpath, and pronunciation is spoken by the
browser's built-in Web Speech API, so the whole feature runs without a paid API or any extra
hosting cost.

![Confusing words card](docs/screenshots/confusing-words-card.png)

---

## 1. What it does

| | |
| --- | --- |
| For whom | A single learner who wants one place to keep English and Korean vocabulary and expressions |
| Core flow | Language home → English Study Box → save a word → flashcard / spelling practice → confusing-words pack for pronunciation contrast and a quiz |
| What makes it different | Confusing words are shown two readings at a time on one card, with instant browser speech. No paid TTS or pronunciation API |
| Current state | Working personal app. No login (built for one user); data is stored in a server database |

## 2. Screens

| Screen | Description |
| --- | --- |
| ![English Study Box](docs/screenshots/english-study-box.png) | **English Study Box** — words, memos and expressions, practice, and a banner to the new word packs |
| ![Quiz](docs/screenshots/confusing-words-quiz.png) | **Quiz** — pick the right reading for each blank; correct answers come with an explanation |
| ![Mobile](docs/screenshots/confusing-words-mobile.png) | **Mobile** — swipeable cards and a speak button |

## 3. Features (what actually works)

### Confusing words packs (`/word-packs`) — added December 2026
- **8 pairs, 16 readings**: résumé/resume, record, present, object, contract, content, desert/dessert, affect/effect
- One card shows both readings with **spelling, IPA, part of speech, meaning, example and a Korean translation**
- **Pronounce it**: browser `SpeechSynthesis` (en-US voice). No server cost, no API key. Reads the word and the example separately, with a speed toggle (normal / slow)
- **Got it / Still hard** marks are kept in `localStorage`, so no login or database is involved
- **Five-question quiz** with right/wrong feedback, an explanation per question and a final score
- Keyboard ←/→ and mobile swipe to move between cards
- Data lives in `src/main/resources/data/word-packs.json`; adding a pack means editing JSON

### English Study Box (`/english`)
- Word CRUD (word, pronunciation, meaning, core meaning, category, example, translation, note, learned flag)
- **Pronounce it**: a 🔊 button beside every word and example — the browser reads them aloud, and a speed setting (normal / slow) is chosen once and applies to every screen (free, no API key)
- **Core meaning**: a word's meanings often grow from one central idea — `apply` covers "apply for a job", "apply the rules" and "apply the cream" because it means "to put against". Write that idea in one line and the card shows it as a short core-meaning line above the meaning (only for words that have one)
- Quick memo CRUD and expression CRUD with tag filters
- **Flashcard practice** (unlearned words first) and **spelling practice** with a running score
- Search, status (learned/unlearned) and category filters

### Smaller pieces
- **Language directory** (`/#languages`): 12 languages, searchable, remembers the last choice (only English opens a study screen)
- **Korean space** (`/korean`), **My Vocabulary** (`/vocabulary`), **study requests** (`/study-requests`, a form saved to the database)
- **PWA basics**: `manifest.json`, `sw.js`, home-screen icons
- **UI language switcher** (`/js/i18n.js`) for the interface strings

> Planned but not built: accounts, pronunciation scoring (STT), Japanese and Chinese study screens,
> automatic pack generation. See section 8.

## 4. Stack and structure

| Layer | Technology |
| --- | --- |
| Language / runtime | Java 21 (Gradle toolchain) |
| Framework | Spring Boot 4.1.1 (Web MVC, Thymeleaf, Spring Data JPA) |
| Database | PostgreSQL 16 in production, H2 file database locally, separated by the `application-prod` profile |
| JSON | Jackson 3 (`tools.jackson`) |
| Frontend | Server-rendered Thymeleaf, vanilla JS, hand-written CSS (no UI framework), Web Speech API |
| Deployment | Multi-stage Docker image plus `docker compose` (app + PostgreSQL) |
| Tests | JUnit 5, AssertJ, MockMvc |

```
src/main/java/com/example/linguaspace/
├── LinguaSpaceApplication.java
├── HomeController.java              # /, /vocabulary, /korean, /english
├── english/                         # word / memo / expression entities, repositories, REST controller
├── korean/                          # Korean entries
├── study/                           # study request form
└── words/                           # confusing words packs (added December 2026)
    ├── WordPack.java                # records: pack, card, quiz item, summary
    ├── WordPackService.java         # loads the classpath JSON once at startup
    └── WordPackController.java      # /word-packs page, /api/word-packs API

src/main/resources/
├── data/word-packs.json             # pack data (not a database table)
├── templates/                       # home, english, korean, vocabulary, word-packs, study-requests
└── static/                          # js/net.js, js/i18n.js, icons/sprite.svg, manifest, sw.js
```

## 5. Run locally

### Option A — H2 file database (no environment variables)
```bash
./gradlew bootRun
# http://localhost:8080  ·  data in ./data/lingua-local.mv.db
```
To use another port: `PORT=8081 ./gradlew bootRun`
(Windows PowerShell: `$env:PORT='8081'; .\gradlew.bat bootRun`)

### Option B — Docker, same as production
```bash
cp .env.example .env      # fill in POSTGRES_PASSWORD
docker compose up -d --build
# http://localhost  (container 8080 → host 80)
```
To build the image only: `docker build -t lingua-space .`

## 6. Tests

```bash
./gradlew test
```
**12 tests, all passing** (in-memory H2 from the test profile, so no environment variables are needed):

| Test | Count | What it checks |
| --- | --- | --- |
| `LinguaSpaceApplicationTests` | 1 | the application context starts |
| `WordPackServiceTest` | 5 | pack loads, summary counts (8 cards / 5 quiz items), every card has at least two readings, quiz answers point at real options, a missing file fails loudly |
| `WordPackControllerTest` | 4 | `/word-packs` returns 200, `/api/word-packs` summaries, one pack's detail, 404 for an unknown pack |
| `EnglishWordCoreTest` | 2 | a word saved with a core meaning comes back with it; a word without a core meaning still saves |

## 7. Deployment

Production runs PostgreSQL and Docker. The repository ships a `Dockerfile`, a `docker-compose.yml`
and an `.env.example`; secrets are passed only as environment variables and never committed.

| Variable | Value |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DATABASE_URL` | `jdbc:postgresql://HOST:5432/DBNAME` |
| `DATABASE_USERNAME` | database user |
| `DATABASE_PASSWORD` | database password (only in `.env`) |
| `PORT` | injected by the host, defaults to 8080 |

Two free hosting paths were evaluated:

1. **Oracle Cloud Always Free (home region: Japan East/Tokyo), recommended** — one VM running `docker compose` with the app and PostgreSQL. Always Free resources must be created in the tenancy home region; the instance runs continuously and there is no cold start.
2. **Google Cloud Run + Neon free Postgres** — simpler deployment, but needs a billing account with a card, the database is a separate service in another region, and scale-to-zero delays the first request.

> The earlier Render deployment (`liguaspace.onrender.com`) was retired: the free tier's sleep put
> requests past the 30-second timeout.

## 8. Roadmap and known limits

- **No accounts**: built for one user. A public service would need sign-up and per-user data first.
- **No pronunciation scoring**: the app plays a reference pronunciation; recording and STT scoring are not built.
- **One word pack**: more packs are a JSON edit, but there is no authoring screen.
- **Only English and Korean have study screens**: other languages in the directory are list-only.
- **No migration tool**: the schema follows `ddl-auto=update`. Flyway becomes worthwhile with real users.
- **Partial internationalisation**: `i18n.js` does not cover every new string; the word pack screen is Korean only.
