# Phase 001: Share Intent Receiver

## Goal

Enable Haidi to receive shared content (text, images) from other Android apps via `ACTION_SEND` and `ACTION_SEND_MULTIPLE` intents, display the intent content as text, and prepare for model processing.

## User Stories Covered

1. **US-Share-Text**: As a user, I want to share text from any app to Haidi so that I can process it with my selected model.
2. **US-Share-Image**: As a user, I want to share images from any app to Haidi so that I can process them with my selected model.
3. **US-View-Intent**: As a user, I want to see the raw intent data (action, type, extras) displayed as text for debugging purposes.

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     External App                             │
│  (Browser, Gallery, Notes - sends ACTION_SEND intent)       │
└─────────────────────────┬───────────────────────────────────┘
                          │ Intent (ACTION_SEND)
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                  ShareReceiverActivity                       │
│  - Declares intent-filter for ACTION_SEND                   │
│  - Extracts intent data (action, type, extras, clipData)   │
│  - Passes to ShareViewModel                                 │
└─────────────────────────┬───────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                    ShareViewModel                            │
│  - Holds SharedContent state                                │
│  - Formats intent data for display                          │
│  - (Future) Triggers model inference                        │
└─────────────────────────┬───────────────────────────────────┘
                          │ StateFlow<SharedContent>
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                    ShareScreen (Compose)                     │
│  - Displays intent dump as formatted text                   │
│  - Shows action, MIME type, extras, clip data               │
│  - (Future) Shows model selection and inference result      │
└─────────────────────────────────────────────────────────────┘
```

## Tasks

### Task 1.1: Project Harness
**Agent**: coder
**Acceptance Criteria**:
```gherkin
Given I run ./gradlew tasks
When the build completes
Then I see all Android tasks available
And the project has modules: app, sdk, core, data, domain
```

### Task 1.2: Share Intent Filter
**Agent**: coder
**Acceptance Criteria**:
```gherkin
Given Haidi is installed on a device
When I share text from another app
Then Haidi appears in the share sheet
And I can select Haidi as the share target
```

```gherkin
Given Haidi is installed on a device
When I share an image from Gallery
Then Haidi appears in the share sheet
And I can select Haidi as the share target
```

### Task 1.3: Intent Data Extraction
**Agent**: coder
**Acceptance Criteria**:
```gherkin
Given I share text "Hello World" to Haidi
When ShareReceiverActivity receives the intent
Then the SharedContent contains action "android.intent.action.SEND"
And the SharedContent contains type "text/plain"
And the SharedContent contains extra "android.intent.extra.TEXT" = "Hello World"
```

```gherkin
Given I share an image URI to Haidi
When ShareReceiverActivity receives the intent
Then the SharedContent contains action "android.intent.action.SEND"
And the SharedContent contains type "image/*"
And the SharedContent contains the image URI in clipData or data
```

### Task 1.4: Intent Dump Display
**Agent**: coder
**Acceptance Criteria**:
```gherkin
Given I have shared content to Haidi
When the ShareScreen is displayed
Then I see the intent action as text
And I see the intent MIME type as text
And I see all intent extras as formatted key-value pairs
And I see the clip data URI if present
```

## Definition of Done

- [ ] All BDD scenarios pass (`./gradlew connectedAndroidTest`)
- [ ] All unit tests pass (`./gradlew test`)
- [ ] Lint clean (`./gradlew lintDebug`)
- [ ] Manual test: share text from Notes app → Haidi displays intent dump
- [ ] Manual test: share image from Gallery → Haidi displays intent dump

## Files to Create

```
app/
├── src/main/
│   ├── AndroidManifest.xml          # Intent filters for ACTION_SEND
│   └── java/com/haidi/
│       ├── HaidiApplication.kt       # @HiltAndroidApp
│       ├── ShareReceiverActivity.kt  # Handles incoming intents
│       └── share/
│           ├── ShareViewModel.kt     # State management
│           ├── ShareScreen.kt        # Compose UI
│           └── SharedContent.kt      # Data class for intent data
├── src/test/java/com/haidi/share/
│   └── SharedContentTest.kt          # Unit tests
└── src/androidTest/java/com/haidi/share/
    └── ShareIntentTest.kt            # Instrumented tests
```

## Dependencies

- Kotlin 2.0+
- Compose BOM 2024.x
- Hilt 2.52
- Min SDK 26, Target SDK 35
- Material 3
