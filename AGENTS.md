# AGENTS.md

## Project Scope

This directory contains the Android frontend application.

The application is designed for simple financial and activity recording for small-scale fish farming. The primary users may be parents or older users, so the interface must prioritize simplicity, readability, and ease of use.

This AGENTS.md applies **only to the Android frontend**.

Do not modify the FastAPI backend, PostgreSQL database, deployment configuration, or other projects unless explicitly requested.

---

## Tech Stack

* Kotlin
* Android
* Jetpack Compose
* Android Studio
* Gradle
* Material Design

Use the existing project dependencies and architecture before introducing new libraries.

Do not add a dependency when the existing Android/Compose APIs can solve the problem adequately.

---

## Main Navigation

The application uses a bottom navigation layout with three main use cases:

```text
┌─────────────────────────────────┐
│                                 │
│             CONTENT             │
│                                 │
├────────────┬──────────┬─────────┤
│ Pengaturan │   Catat  │ Laporan │
│    UC3     │   UC1    │   UC2   │
└────────────┴──────────┴─────────┘
```

### UC1 — Catat Transaksi

This is the primary action.

The center button must be visually prominent.

Users can enter information through:

* Keyboard/text input
* Voice input

The interaction should feel conversational rather than like filling out a traditional accounting form.

Example:

```text
User:
"Beli pakan 1 sak harga 410 ribu"

System:
"Beli pakan 1 sak seharga Rp410.000.
Simpan?"

User:
"oke"
```

The frontend is responsible for:

* Capturing text input
* Capturing voice input
* Displaying conversation/history
* Sending input to the backend
* Displaying extraction/confirmation results
* Sending the user's confirmation response
* Showing success/error states

The frontend must NOT independently determine financial transaction data from natural language.

---

### UC2 — Laporan

Users can view financial reports based on:

* Daily
* Weekly
* Monthly
* Yearly
* Custom period

Two display modes are available:

#### Simple

Show a concise summary:

```text
September 2026

Uang Masuk
Rp10.000.000

Uang Keluar
Rp2.450.000

Saldo
Rp7.550.000
```

#### Detail

Display transaction records using:

```text
Date | Description | Input | Output
```

Then show:

```text
Total Input
Total Output
Balance
```

The frontend should display data received from the backend.

Do not implement financial aggregation logic in the UI when the backend already provides the required values.

---

### UC3 — Pengaturan

Settings should remain simple and relevant to the application's users.

Possible preferences include:

* User/profile information
* Business/farm name
* Voice preferences
* Notification preferences
* Application preferences

Do not turn Settings into a general-purpose configuration panel.

---

## UI/UX Principles

The target user may be unfamiliar with complicated digital applications.

Prioritize:

1. Large and readable text
2. Large touch targets
3. Clear labels
4. Minimal navigation depth
5. Simple language
6. Strong visual hierarchy
7. Clear confirmation states
8. Clear error messages

Avoid:

* Dense forms
* Tiny buttons
* Excessive icons without labels
* Unnecessary animations
* Complicated menus
* Technical terminology
* Information overload

The UI language is **Indonesian**.

Code, variable names, API fields, and technical documentation should remain in English unless the existing project convention says otherwise.

---

## Compose Guidelines

Prefer Jetpack Compose for UI implementation.

Use reusable composables for repeated UI elements.

Example:

```kotlin
@Composable
fun TransactionInput(...) {
    // UI only
}
```

Keep composables focused on presentation and user interaction.

Avoid putting API calls, database logic, or complex business logic directly inside composables.

Use the project's existing architecture and state-management approach.

Do not introduce a new architecture pattern without an explicit reason.

---

## State Management

UI state must clearly represent states such as:

* Idle
* Loading
* Success
* Error
* Waiting for confirmation

For UC1, the UI should distinguish between:

```text
User Input
    ↓
Processing
    ↓
Draft / Confirmation
    ↓
Confirmed / Cancelled
```

Do not assume that a transaction has been saved merely because the user submitted an input.

---

## API Integration

The Android application communicates with the FastAPI backend through HTTP APIs.

Keep API communication separated from UI code.

Recommended separation:

```text
UI
 ↓
ViewModel / State Holder
 ↓
Repository
 ↓
API Service
 ↓
FastAPI
```

Follow the existing project structure if one has already been established.

Do not hardcode:

* API keys
* Passwords
* Tokens
* Production URLs
* Secrets

Use configuration/environment mechanisms appropriate for Android.

---

## Voice Input

Voice input is an important part of UC1.

The frontend should:

1. Request microphone permission when necessary.
2. Start voice capture.
3. Convert speech to text using the selected STT mechanism.
4. Display the resulting text to the user.
5. Allow the user to submit or continue the conversation.

Always provide a visible fallback to keyboard input.

Voice input must never be the only way to use UC1.

---

## Error Handling

Errors should be understandable to non-technical users.

Avoid messages such as:

```text
HTTP 500
NullPointerException
SocketException
```

Prefer messages such as:

```text
Terjadi kesalahan.
Silakan coba lagi.
```

For network-related problems:

```text
Tidak dapat terhubung ke server.
Periksa koneksi internet lalu coba lagi.
```

Do not hide errors silently.

---

## Accessibility

Design for users who may have difficulty reading small text or accurately tapping small controls.

Prefer:

* Adequate font sizes
* High contrast
* Large touch targets
* Clear button labels
* Consistent placement
* Minimal reliance on color alone

Icons should support labels, not replace important labels.

---

## Navigation

Keep the primary navigation limited to the three main use cases:

```text
UC3 Pengaturan
       │
       ▼
UC1 Catat ←→ UC2 Laporan
```

Do not add additional bottom-navigation items unless explicitly requested.

The center **Catat** action should remain easy to access from the main application.

---

## Development Rules

Before modifying code:

1. Inspect the existing project structure.
2. Identify the existing architecture and conventions.
3. Reuse existing components where possible.
4. Make the smallest change required.
5. Do not rewrite unrelated files.

When asked to implement a feature, implement **only that feature** unless the user explicitly requests refactoring.

Do not perform large-scale architectural changes for small UI tasks.

---

## Dependencies

Before adding a library:

* Check whether the project already has an equivalent dependency.
* Prefer Android SDK / Jetpack / Compose functionality when sufficient.
* Consider APK size and build complexity.
* Explain the reason for a new dependency when it materially affects the project.

Do not add libraries merely because they are popular.

---

## Build and Verification

After making changes, verify the affected Android module builds successfully when possible.

At minimum check:

```bash
./gradlew assembleDebug
```

For UI changes, prefer testing on:

* Android Emulator
* Physical Android device

Do not introduce automated browser testing tools. This is an Android application.

---

## Git

Keep commits focused.

Good:

```text
feat: add transaction input screen
feat: add report filter
fix: handle voice input error
```

Avoid unrelated changes in the same commit.

Never commit:

* API keys
* Passwords
* Tokens
* Local secrets
* Generated private files

---

## Agent Behavior

The coding agent must:

* Inspect before editing.
* Follow existing project conventions.
* Keep changes scoped.
* Prefer simple solutions.
* Avoid unnecessary abstractions.
* Avoid unnecessary dependencies.
* Preserve working functionality.
* Explain important architectural changes before making them.

The coding agent must NOT:

* Modify backend code from this frontend scope.
* Modify database schema unless explicitly requested.
* Replace the project's architecture without permission.
* Add unnecessary AI functionality.
* Turn simple UI requirements into complex systems.
* Rewrite the entire project to implement a small feature.
* Invent API endpoints or response formats.

If an API contract is unclear, ask for the backend contract instead of guessing.

---

## Priority

When requirements conflict, follow this priority:

1. Explicit user instruction
2. Existing project architecture
3. Existing project conventions
4. This AGENTS.md
5. General best practices

The goal is a **simple, usable Android MVP**, not an over-engineered application.
