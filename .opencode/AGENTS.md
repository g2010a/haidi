# Haidi — AI Agent Guidelines

> Concise rules for AI coding agents working on the Haidi Android app.
> Read `.ai/000_concept.md` first. Every task must follow the android-tdd skill.

## Model Routing

Model selection is based on March 2026 benchmarks (SWE-bench Verified):

| Task | Model | SWE-bench | Temperature |
|------|-------|-----------|-------------|
| Planning, architecture, debugging | `opencode/glm-5` | II 50 (top open-weight) | 0.3 |
| Implementation, tests | `opencode/minimax-m2.5-free` | **80.2%** | 0.2 |
| Code review, correctness | `opencode/minimax-m2.5-free` | same | 0.1 |
| Fallback coder/reviewer | `opencode/mimo-v2-pro-free` | 78.0% | 0.2 |

Switch model mid-session with `/model <model-id>` or use the Task tool with explicit `model` parameter.

Benchmark sources: SWE-bench Verified, Artificial Analysis Intelligence Index, whatllm.org (March 2026).

## Core Workflow (android-tdd)

1. Read `.ai/000_concept.md` and the current phase doc (`.ai/phases/NNN_*.md`)
2. Read acceptance criteria — they are the BDD scenarios in the `.feature` files
3. Write failing test FIRST (Cucumber `.feature` + unit test)
4. Implement until tests pass: `./gradlew test connectedAndroidTest`
5. If tests fail: switch to `opencode/glm-5`, debug, then switch back
6. On pass: commit with conventional commits + "Why" statement

## Build & Test Commands

```bash
./gradlew test                                    # Unit tests (all modules)
./gradlew :app:test                              # App unit tests only
./gradlew connectedAndroidTest                    # Instrumented tests (device/emulator)
./gradlew :app:connectedAndroidTest              # App instrumented tests only
./gradlew lintDebug                              # Lint
./gradlew check                                  # Full checks (lint + tests)
```

All tests must pass (`./gradlew check`) before marking a task complete.

## Code Standards

| Aspect | Rule |
|--------|------|
| Language | Kotlin only |
| UI | Jetpack Compose (Material 3) |
| DI | Hilt — use `@HiltAndroidApp`, `@AndroidEntryPoint`, `@Inject` |
| Async | Kotlin Coroutines + Flow; no blocking calls on main thread |
| Networking | Ktor client |
| Persistence | Room with migrations |
| Null safety | No `!!` operator; no `lateinit` without nullable check; prefer `?.` and Elvis |
| Types | No `Any` or `as Any` casts to silence errors — fix the root cause |
| Complexity | Max cognitive complexity 15 per function |
| Logging | Timber (not `Log.*`); no `println` |

## Commit Format

```
<type>(<scope>): <description>

Why: <reasoning behind the change>

Refs: <optional ticket/issue>
```

**Types**: `feat`, `fix`, `docs`, `test`, `refactor`, `chore`, `perf`, `ci`, `build`

**Examples**:
- `feat(data): add Room entity for model registry`
- `fix(sdk): correct AIDL parcelable ordering in chat request`
- `test(domain): add unit test for action resolver priority`
- `refactor(app): extract inference service into BoundService`

## File Organization

| Location | Purpose |
|----------|---------|
| `app/` | Android application module |
| `sdk/` | Third-party app SDK library (AIDL interfaces, client bindings) |
| `core/` | Shared utilities (JSON, logging, threading) |
| `data/` | Repository implementations, Room DB, network clients |
| `domain/` | Use cases, domain models, repository interfaces |
| `features/*/` | Feature modules (isolated per user story) |
| `.ai/` | Project documentation (concepts, phases, decisions) |
| `.ai/phases/` | Phase task files — each task is self-contained |
| `.opencode/` | opencode configuration, agents, skills |

## Architecture Rules

- **Domain layer is pure**: no Android dependencies (`android.*`, `javax.inject.*`, `Room.*`, `Ktor.*`)
- **Data layer depends on domain**: domain models are the boundary
- **Feature modules are isolated**: no cross-feature imports
- **AIDL in `:sdk` only**: app module must not reference AIDL classes directly
- **Bound Service in `:app`**: implements the service declared in `:sdk`'s AIDL

## When Tests Fail

1. Read the failing test — understand what it's asserting
2. Read the error message — exact line and reason
3. If compilation error: fix types, imports, or API mismatches
4. If runtime failure: reproduce in mind, fix the implementation (not the test)
5. If flaky test: mark with `@FlakyTest`, create issue, don't skip permanently
6. Never delete a failing test to make it pass

## Decisions Log

Append to `.ai/decisions.md` when:
- Choosing between architectural patterns (e.g., AIDL vs. ContentProvider)
- Selecting a library or approach (e.g., Ktor vs. Retrofit)
- Changing module boundaries or dependency direction
- Any trade-off with significant consequences

Format:
```markdown
## YYYY-MM-DD — <Title>

**Context**: <what forced the decision>
**Decision**: <what was chosen>
**Consequences**: <positive and negative outcomes>
```

## Anti-Patterns

- Deleting tests to make CI green
- Using `sleep()` instead of `await()` in tests
- Introducing `Thread.sleep` anywhere except test setup helpers
- Adding `as Any` or `@Suppress("UNCHECKED_CAST")` without a tracking issue
- Committing with vague messages: "fix", "update", "WIP"
- Skipping lint: `./gradlew check` must run before every commit
