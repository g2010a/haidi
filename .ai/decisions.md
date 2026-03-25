# Haidi Architecture Decisions

## 2026-03-25 — Share Intent Receiver Architecture

**Context**: User wants Haidi to receive shared content (text, images) from other Android apps and display the intent content as text, eventually passing it to a pre-selected model.

**Decision**: 
- Created `ShareReceiverActivity` as a separate activity (not MainActivity) to handle share intents
- Used a dedicated `ShareViewModel` to manage shared content state
- Created `SharedContent` data class to capture all intent data (action, MIME type, extras, clip data)
- Used Jetpack Compose for the UI with Material 3

**Consequences**:
- (+) Clean separation of concerns - share handling is isolated from main app
- (+) Easy to extend with model processing in the future
- (+) Follows Google AI Edge Gallery patterns (Hilt, Compose, MVVM)
- (-) Separate activity means users see a different task in recents
- (-) Need to handle the case where user shares multiple times without leaving the activity

## 2026-03-25 — Intent Filter Strategy

**Context**: Need to receive various types of shared content from other apps.

**Decision**:
- Registered for `ACTION_SEND` with `text/plain` MIME type
- Registered for `ACTION_SEND` with `image/*` MIME type
- Registered for `ACTION_SEND_MULTIPLE` with `image/*` MIME type
- Registered for `ACTION_SEND` with `*/*` MIME type as fallback

**Consequences**:
- (+) Haidi appears in share sheet for most content types
- (+) Can handle text, images, and other content
- (-) Wildcard MIME type may show Haidi for content types we can't process well
- (-) May need to filter unsupported types in the UI

## 2026-03-25 — Text Dump Display Format

**Context**: User wants to see the raw intent data for debugging purposes.

**Decision**:
- Display intent content as a formatted text dump with sections:
  - Action (e.g., "android.intent.action.SEND")
  - MIME Type (e.g., "text/plain")
  - Data URI (if present)
  - Extras (key-value pairs)
  - Clip Data URIs (list of URIs)

**Consequences**:
- (+) Clear, readable format for debugging
- (+) Shows all relevant intent data
- (-) Not optimized for end-user experience (technical format)
- (-) Future: will need a more user-friendly display for model processing
