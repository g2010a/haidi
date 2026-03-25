App name: Haidi

Job to be done (core): As an Android user, many of the apps I install come with bundled
inference models (speech-to-text, text-to-speech, classification, text inference) that
take up space, or make use of cloud services over which I have no control (privacy, etc.).
I either install them, or not use them. What I want is a service that apps can use for
inference but where I can define the models used (local or cloud).

Act as an expert software developer and architect. Create an Android app that
exposes an AI service for other applications. Users can configure both local
models as well as cloud services to forward requests to.

# Tech stack

- Language: Kotlin
- UI: Jetpack Compose (Material 3)
- Min SDK: 26 (Android 8.0); Target SDK: latest stable
- Local model inference: Google AI Edge (LiteRT / MediaPipe Tasks) —
  reference https://github.com/google-ai-edge/gallery for model download/registration patterns
- Dependency injection: Hilt
- Async: Kotlin Coroutines + Flow
- Networking: Ktor client (for forwarding requests to OpenAI-compatible cloud providers)
- IPC / inter-app API: Android Bound Service exposing an AIDL interface; the wire format
  mirrors the OpenAI Chat Completions API (JSON over AIDL ParcelFileDescriptor for streaming)
- Persistence: Room (model registry, provider config, actions)
- Testing:
  - BDD: Cucumber-Android (cucumber-android + cucumber-android-hilt) for acceptance tests
  - Unit: JUnit 5 + MockK
  - Integration / UI: Espresso + Compose UI Test
  - All tests must pass (./gradlew test connectedAndroidTest) before a task is considered done

# User stories

As an app user, I want to
- Download and register a local-running model (reference https://github.com/google-ai-edge/gallery )
- Register an OpenAI-compatible online provider (API endpoints, credentials)
- Specify a model and system prompt to use for a specific action (e.g. summarize, rewrite for LinkedIn, etc.)
- Share content from any app with Haidi (e.g. select text, share with Haidi summarize; open image in gallery, share with Haidi describe)

As an app developer, I want to
- Check if Haidi is installed and exposing services (query via PackageManager intent filter)
- Bind to Haidi's service and send inference requests, receiving responses that mirror the
  OpenAI Chat Completions API shape (model, messages, stream flag, response choices)

The inter-app API must mirror the OpenAI Chat Completions API as closely as Android IPC allows.
Provide a companion SDK library module (`:sdk`) that third-party apps can include as a dependency
to interact with Haidi without writing AIDL boilerplate.

# Deliverables for THIS prompt (planning & harness only)

IMPORTANT: Do NOT write application logic or feature code. Produce only:

1. **Action plan** — a set of phase documents saved as `.ai/phases/NNN_<name>.md` (e.g.
   `001_mvp.md`, `002_local_models.md`). Each phase document must include:
   - Goal / value delivered
   - User stories covered
   - Tasks (each task = one agent session), with acceptance criteria expressed as BDD scenarios
   - Definition of Done: all BDD, unit, and integration tests green

2. **Project harness** — the scaffolding that lets agents start implementing immediately:
   - Gradle multi-module project structure (`app`, `sdk`, `core`, `data`, `domain`, `features/*`)
   - `build.gradle.kts` / `settings.gradle.kts` with all dependency versions declared in
     `gradle/libs.versions.toml`
   - CI workflow (`.github/workflows/ci.yml`) running lint, unit tests, and instrumented tests
   - Empty Cucumber feature files (`.feature`) for each phase, one per user story, with scenario
     stubs (Given/When/Then) — no step definitions yet
   - AIDL interface file(s) in `:sdk` matching the OpenAI Chat Completions API shape
   - `README.md` describing the project, how to build, and how to run tests

3. **Decisions log** — start `.ai/decisions.md` with the initial architectural decisions made
   during planning (format: `## YYYY-MM-DD — <title>` followed by context, decision, consequences)

4. **opencode configuration** — under `.opencode/`:
   - `rules/` — any project-specific rules agents must follow (code style, test-first mandate, etc.)
   - `skills/` — reusable skill definitions (e.g. `android-tdd` skill encapsulating the
     test-first loop below)

# Agent workflow

You are running in opencode. When creating agents or skills, place them under `.opencode/`.

Ensure all commits follow conventional commits with a "why" statement in the body, e.g.:
  feat(sdk): add AIDL interface skeleton
  
  Why: establishes the inter-app contract early so app and SDK can be developed in parallel.

Ensure all agents append to `.ai/decisions.md` when an important architectural or design
decision is made (format specified above).

Every task execution must follow this loop:
  1. Select model: run `opencode models` once; use `opencode/glm-5` for planning and debugging,
     `opencode/mimo-v2-pro-free` for coding tasks (falls back to `opencode/nemotron-3-super-free`
     if unavailable)
  2. Read the phase task file and all referenced user stories; confirm acceptance criteria
  3. Write BDD feature scenarios and unit test stubs FIRST — do not write implementation code
     until tests exist
  4. Implement until tests pass (`./gradlew test connectedAndroidTest`)
  5. If tests fail, switch to `opencode/glm-5`, debug, then switch back to coding model
  6. When all tests pass, commit and mark the task done in the phase document

