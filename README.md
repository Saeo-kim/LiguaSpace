# Lingua Space

**English** · A small personal language-learning workspace built with Spring Boot and Thymeleaf.
Save words, memos and expressions, practise them as flashcards, and study English words whose
pronunciation changes their meaning. The UI is Korean; the data lives in PostgreSQL (H2 locally).
Confusing-words packs are plain JSON on the classpath, and pronunciation is spoken by the
browser's built-in Web Speech API, so running it costs nothing.

**한국어** · Spring Boot + Thymeleaf로 만든 개인 언어 학습 공간입니다. 영어 단어·메모·표현을
저장하고 플래시카드로 복습하며, **강세에 따라 뜻이 달라지는 단어**를 카드로 비교해 듣고
퀴즈로 확인합니다. 데이터는 PostgreSQL(로컬은 H2 파일 DB)에 저장하고, 단어 팩은 서버 리소스
JSON, 발음은 브라우저 내장 Web Speech API를 써서 **운영 비용이 0원**입니다.

![헷갈리는 단어 팩 카드](docs/screenshots/confusing-words-card.png)

**단어 글 모음** · 비교한 단어들을 글로도 정리해 두었습니다 → [blog.naver.com/gringang](https://blog.naver.com/gringang)

**Word notes** · The word comparisons are also written up as short posts (Korean) → [blog.naver.com/gringang](https://blog.naver.com/gringang)

---

## 1. 무엇을 하는 앱인가

| 항목 | 내용 |
| --- | --- |
| 대상 사용자 | 영어·한국어를 혼자 공부하며 단어와 표현을 모아 두고 싶은 학습자 (1인 사용 중심) |
| 핵심 흐름 | 언어 홈 → English Study Box → 단어 저장 → 플래시카드/철자 연습 → 헷갈리는 단어 팩에서 발음 비교·퀴즈 |
| 차별점 | 발음이 헷갈리는 단어를 "같은 카드 안에서 두 뜻으로" 보여 주고, 브라우저 음성으로 바로 듣게 함. 외부 유료 TTS·발음 API 없음 |
| 현재 상태 | 개인용으로 실제 동작. 로그인 없음(1인 사용 전제), 데이터는 서버 DB에 저장 |

## 2. 화면

| 화면 | 설명 |
| --- | --- |
| ![English Study Box](docs/screenshots/english-study-box.png) | **English Study Box** — 단어·메모·표현 저장, 연습, 새 단어 팩으로 가는 배너 |
| ![퀴즈](docs/screenshots/confusing-words-quiz.png) | **확인 퀴즈** — 빈칸에 맞는 쪽을 고르면 정답과 해설 표시 |
| ![모바일](docs/screenshots/confusing-words-mobile.png) | **모바일 화면** — 좌우로 넘기는 카드, 발음 듣기 버튼 |

## 3. 주요 기능 (실제로 동작하는 것)

### 헷갈리는 단어 팩 (`/word-packs`) — 2026-12 추가
- **8쌍 16단어**: résumé/resume, record, present, object, contract, content, desert/dessert, affect/effect
- 카드 한 장에 두 가지 읽기의 **철자 · IPA · 품사 · 뜻 · 예문 · 예문 해석**을 함께 표시
- **발음 듣기**: 브라우저 `SpeechSynthesis`(en-US 음성) — 서버 비용 없음, API 키 없음. 단어와 예문을 따로 읽고, 속도 토글(보통/느리게) 제공
- **외웠어요 / 어려워요** 표시는 `localStorage`에 저장 (로그인·DB 불필요)
- **확인 퀴즈 5문항**: 정답/오답 표시 + 해설 + 총점
- 키보드 ←/→, 모바일 스와이프로 카드 넘기기
- 데이터는 `src/main/resources/data/word-packs.json` — 팩을 추가하려면 JSON만 늘리면 됨

### English Study Box (`/english`)
- 단어 CRUD (단어·발음·뜻·뿌리 뜻·카테고리·예문·예문 해석·메모·학습 여부)
- **발음 듣기**: 단어와 예문 옆 🔊 버튼 — 브라우저 음성으로 읽어 주고, 속도(보통/느리게)는 한 번만 정하면 모든 화면에 적용 (무료, API 키 없음)
- **뿌리 뜻(core meaning)**: `apply` 하나가 지원·적용·바르다로 갈라지는 이유처럼, 단어의 중심 뜻을 한 줄로 적어 두면 카드에 `핵심: 갖다 대다`로 표시 (적어 둔 단어만)
- 빠른 메모 CRUD, 표현(expression) CRUD와 태그 필터
- **플래시카드 연습**(못 외운 단어 우선)과 **철자 연습**(점수 집계)
- 검색·상태(학습/미학습)·카테고리 필터

### 그 밖에
- **언어 디렉터리**(`/#languages`): 12개 언어 목록, 검색, 선택 저장 (학습 화면이 있는 언어는 English뿐)
- **한국어 공간**(`/korean`), **단어장**(`/vocabulary`), **학습 요청**(`/study-requests`, 폼으로 요청 저장)
- **PWA 기본 요소**: `manifest.json`, `sw.js`, 홈 화면 아이콘
- **UI 언어 전환**(`/js/i18n.js`): 화면 문구를 여러 언어로 바꾸는 스위처

> 계획만 있고 아직 없는 것: 로그인/계정, 발음 교정(STT 기반 점수), 일본어·중국어 학습 화면,
> 단어 팩 자동 생성. 아래 8번 참고.

## 4. 기술 스택과 구조

| 영역 | 사용 기술 |
| --- | --- |
| 언어/런타임 | Java 21 (Gradle toolchain) |
| 프레임워크 | Spring Boot 4.1.1 (Web MVC, Thymeleaf, Spring Data JPA) |
| DB | PostgreSQL 16 (운영) / H2 파일 DB (로컬) — `application-prod` 프로파일로 분리 |
| JSON | Jackson 3 (`tools.jackson`) |
| 프론트엔드 | 서버 렌더 Thymeleaf + 바닐라 JS, 자체 CSS(외부 UI 프레임워크 없음), Web Speech API |
| 배포 | Docker 멀티스테이지 이미지 + `docker compose`(앱 + PostgreSQL) |
| 테스트 | JUnit 5, AssertJ, MockMvc |

```
src/main/java/com/example/linguaspace/
├── LinguaSpaceApplication.java
├── HomeController.java              # /, /vocabulary, /korean, /english
├── english/                         # 단어·메모·표현 엔티티/리포지토리/REST 컨트롤러
├── korean/                          # 한국어 항목
├── study/                           # 학습 요청 폼
└── words/                           # 헷갈리는 단어 팩 (2026-12 추가)
    ├── WordPack.java                # record 모델 (팩·카드·퀴즈·요약)
    ├── WordPackService.java         # classpath JSON을 기동 시 1회 로드
    └── WordPackController.java      # /word-packs 페이지, /api/word-packs API

src/main/resources/
├── data/word-packs.json             # 단어 팩 데이터 (DB 아님)
├── templates/                       # home, english, korean, vocabulary, word-packs, study-requests
└── static/                          # js/net.js, js/i18n.js, icons/sprite.svg, manifest, sw.js
```

## 5. 로컬 실행

### 방법 A — H2 파일 DB (환경변수 없이 바로)
```bash
./gradlew bootRun
# http://localhost:8080  ·  데이터: ./data/lingua-local.mv.db
```
특정 포트를 쓰려면 `PORT=8081 ./gradlew bootRun`.
(Windows PowerShell은 `$env:PORT='8081'; .\gradlew.bat bootRun`)

### 방법 B — Docker (운영과 동일하게 PostgreSQL)
```bash
cp .env.example .env      # POSTGRES_PASSWORD 채우기
docker compose up -d --build
# http://localhost  (앱 8080 → 호스트 80)
```
이미지만 따로 만들려면 `docker build -t lingua-space .`.

## 6. 테스트

```bash
./gradlew test
```
현재 **12개 통과** (테스트 전용 H2 인메모리 DB 사용, 환경변수 불필요):

| 테스트 | 개수 | 확인 내용 |
| --- | --- | --- |
| `LinguaSpaceApplicationTests` | 1 | 애플리케이션 컨텍스트 기동 |
| `WordPackServiceTest` | 5 | 팩 로드, 요약 카운트(8카드/5문항), 카드마다 2개 이상 변형, 퀴즈 정답 인덱스 유효성, 파일 없을 때 실패 |
| `WordPackControllerTest` | 4 | `/word-packs` 200, `/api/word-packs` 요약, 팩 상세, 없는 팩 404 |
| `EnglishWordCoreTest` | 2 | 뿌리 뜻(core)을 담아 저장하면 그대로 돌아옴, core 없는 단어도 저장됨 |

## 7. 배포

운영은 **PostgreSQL + Docker** 기준입니다. 저장소에 `Dockerfile`, `docker-compose.yml`,
`.env.example`이 있고, 비밀값은 환경변수로만 주입합니다(저장소에 커밋하지 않음).

| 환경변수 | 값 |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DATABASE_URL` | `jdbc:postgresql://HOST:5432/DBNAME` |
| `DATABASE_USERNAME` | DB 사용자 |
| `DATABASE_PASSWORD` | DB 비밀번호 (.env에서만) |
| `PORT` | 호스트가 주입 (없으면 8080) |

무료 호스팅 후보와 단계별 절차는 저장소 밖 작업 기록으로 따로 정리했고, 요약하면:

1. **Oracle Cloud Always Free (서울 리전, 추천)** — VM 1대에 `docker compose`로 앱+PostgreSQL. 카드 인증 필요(실결제 없음), 상시 구동, 콜드 스타트 없음.
2. **Google Cloud Run + Neon 무료 Postgres** — 배포가 간단하지만 카드 등록한 결제 계정이 필요하고, 무료 DB는 별도 서비스이며, scale-to-zero로 첫 응답이 몇 초 늦습니다.

> 이전의 Render 배포(`liguaspace.onrender.com`)는 무료 티어 슬립 때문에 30초 타임아웃이 나서 폐기했습니다.

## 8. 앞으로 할 일 / 알려진 한계

- **로그인 없음**: 1인 사용 전제. 공개 서비스로 키우려면 계정·소유자 구분이 먼저 필요합니다.
- **발음 교정 없음**: 지금은 "듣고 따라 말하기"까지. 녹음 비교·점수(STT)는 미구현입니다.
- **단어 팩 1개**: 팩 추가는 `word-packs.json` 편집으로 가능하나, 관리 화면은 없습니다.
- **학습 화면이 English·Korean뿐**: 디렉터리의 다른 언어는 목록만 있습니다.
- **DB 마이그레이션 도구 없음**: `ddl-auto=update`로 스키마를 맞춥니다. 사용자가 늘면 Flyway 도입이 필요합니다.
- **접근성/국제화**: `i18n.js`가 모든 신규 문구를 덮지는 않습니다(단어 팩 화면은 한국어 고정).
