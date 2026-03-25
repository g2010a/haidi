# android-tdd

> Skill for test-driven Android development using opencode.

## When to Use

Apply this skill whenever you are asked to implement a feature, fix a bug, or refactor any code in the Haidi Android project.

## Loop

```
 ┌──────────────────────────────────────────────────────┐
 │ 1. READ requirements                                 │
 │    - .ai/000_concept.md (project overview)           │
 │    - .ai/phases/NNN_<name>.md (current phase)       │
 │    - .feature files (BDD acceptance criteria)        │
 │    - Related unit test stubs                         │
 └──────────────────────┬───────────────────────────────┘
                       ▼
 ┌──────────────────────────────────────────────────────┐
 │ 2. WRITE failing test FIRST                         │
 │    - Unit test: src/test/java/.../                   │
 │    - BDD scenario: features/*.feature               │
 │    - Instrumented test: src/androidTest/java/.../   │
 │    Run: ./gradlew test (should be RED)              │
 └──────────────────────┬───────────────────────────────┘
                       ▼
 ┌──────────────────────────────────────────────────────┐
 │ 3. IMPLEMENT                                        │
 │    - Write the minimal code to make tests pass       │
 │    - Follow AGENTS.md code standards                │
 │    - Run: ./gradlew :app:test (should be GREEN)    │
 └──────────────────────┬───────────────────────────────┘
                       ▼
 ┌──────────────────────────────────────────────────────┐
 │ 4. VERIFY                                           │
 │    - ./gradlew check                                │
 │    - All unit + instrumented tests pass             │
 │    - Lint clean                                     │
 │    - If fails → debug (step 5) → back to step 3    │
 └──────────────────────┬───────────────────────────────┘
                       ▼
 ┌──────────────────────────────────────────────────────┐
 │ 5. DEBUG (only if step 4 fails)                    │
 │    - Switch model: /model opencode/glm-5            │
 │    - Diagnose root cause                            │
 │    - Fix                                           │
 │    - Switch back: /model opencode/minimax-m2.5-free │
 │    - Back to step 4                                │
 └──────────────────────┬───────────────────────────────┘
                       ▼
 ┌──────────────────────────────────────────────────────┐
 │ 6. COMMIT                                           │
 │    - Conventional commit with "Why" statement       │
 │    - Update phase doc (mark task done)              │
 │    - Append decision to .ai/decisions.md if needed │
 └──────────────────────────────────────────────────────┘
```
 ┌──────────────────────────────────────────────────────┐
 │ 1. READ requirements                                 │
 │    - .ai/000_concept.md (project overview)           │
 │    - .ai/phases/NNN_<name>.md (current phase)        │
 │    - .feature files (BDD acceptance criteria)        │
 │    - Related unit test stubs                         │
 └──────────────────────┬───────────────────────────────┘
                       ▼
 ┌──────────────────────────────────────────────────────┐
 │ 2. WRITE failing test FIRST                          │
 │    - Unit test: src/test/java/.../                   │
 │    - BDD scenario: features/*.feature                │
 │    - Instrumented test: src/androidTest/java/.../    │
 │    Run: ./gradlew test (should be RED)               │
 └──────────────────────┬───────────────────────────────┘
                       ▼
 ┌──────────────────────────────────────────────────────┐
 │ 3. IMPLEMENT                                         │
 │    - Write the minimal code to make tests pass       │
 │    - Follow AGENTS.md code standards                 │
 │    - Run: ./gradlew :app:test (should be GREEN)     │
 └──────────────────────┬───────────────────────────────┘
                       ▼
 ┌──────────────────────────────────────────────────────┐
 │ 4. VERIFY                                           │
 │    - ./gradlew check                                │
 │    - All unit + instrumented tests pass             │
 │    - Lint clean                                     │
 │    - If fails → debug (step 5) → back to step 3    │
 └──────────────────────┬───────────────────────────────┘
                       ▼
 ┌──────────────────────────────────────────────────────┐
 │ 5. DEBUG (only if step 4 fails)                     │
 │    - Switch model: /model opencode/glm-5            │
 │    - Diagnose root cause                            │
 │    - Fix                                           │
 │    - Switch back: /model opencode/mimo-v2-pro-free  │
 │    - Back to step 4                                │
 └──────────────────────┬───────────────────────────────┘
                       ▼
 ┌──────────────────────────────────────────────────────┐
 │ 6. COMMIT                                           │
 │    - Conventional commit with "Why" statement       │
 │    - Update phase doc (mark task done)              │
 │    - Append decision to .ai/decisions.md if needed  │
 └──────────────────────────────────────────────────────┘
```

## Test Layers

| Layer | Framework | Location | Runs on |
|-------|-----------|----------|---------|
| Unit | JUnit 5 + MockK | `src/test/` | JVM |
| BDD | Cucumber-Android | `src/androidTest/` + `features/` | Device |
| Integration | Espresso + Compose | `src/androidTest/` | Device |

## Key Commands

```bash
# Fast feedback loop (unit tests only)
./gradlew test --continue

# Full verification (lint + all tests)
./gradlew check

# Single module
./gradlew :domain:test
./gradlew :data:test
./gradlew :app:test

# Instrumented (requires device/emulator)
./gradlew connectedAndroidTest

# Clean + rebuild
./gradlew clean && ./gradlew check
```

## What "Write Failing Test First" Means

1. **Identify the behavior**: What should this code do? Express it as a test.
2. **Name the test clearly**: `givenUserRegistersOpenAIProvider_whenValidKey_thenProviderIsStored()`
3. **Assert the outcome**: Not just "no crash" — assert the actual result.
4. **Keep tests deterministic**: No random values, no network calls, no `Thread.sleep`.
5. **Test interfaces, not implementations**: Test the contract, not the internal state.

## Common Android Test Patterns

```kotlin
// Unit test example (domain layer — no Android dependencies)
class ActionResolverTest {
    @Test
    fun `given action matches model capability when resolve then returns model`() {
        val resolver = ActionResolver(listOf(MockInferenceEngine()))
        val result = resolver.resolve("summarize", "A long text...")
        assertThat(result).isNotNull()
        assertThat(result!!::class).isEqualTo(MockInferenceEngine::class)
    }
}

// Instrumented test example (requires device)
@RunWith(AndroidJUnit4::class)
class InferenceServiceTest {
    @Test
    fun service_is_exposed() {
        val context = InstrumentationRegistry.getInstrumentation().context
        val services = context.packageManager.queryIntentServices(
            Intent("com.haidi.service.INFERENCE"),
            0
        )
        assertThat(services).isNotEmpty()
    }
}
```

## Debugging Tips

- **Compilation failure**: Check imports — domain layer must not import `android.*`, `Room`, or `Ktor`
- **Flaky test**: Use `kotlinx.coroutines.test.TestDispatcher` instead of `runBlocking`
- **AIDL compile error**: AIDL classes are generated on build — run `./gradlew :sdk:build` first
- **Room migration error**: Bump schema version and provide a migration or `fallbackToDestructiveMigration`
