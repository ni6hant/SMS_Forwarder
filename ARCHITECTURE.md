# Technical Architecture

## Recommended stack
- **Kotlin**: native Android language; concise, null-safe, strong Android ecosystem integration.
- **Android SDK / Jetpack**: platform UI, lifecycle, permission and default-handler flows.
- **Jetpack Compose** (recommended): declarative UI and testable screen components, unless repository constraints favor another UI stack.
- **Room**: local structured storage for message records and block list.
- **Android telephony APIs**: SMS receive/send within platform role, permission, and carrier constraints.
- **Gradle Kotlin DSL**: build configuration.

This is a small native Android application with no server or model inference requirement. Rust, Go, Python, and cross-platform frameworks offer little benefit for this telephony-centric app compared with Kotlin and Android's first-party ecosystem.

## Platform feasibility and policy
SMS access is sensitive. Google Play policies generally require an app to be the default SMS handler before requesting SMS permissions. Android's SMS delivery intents and role APIs have platform-specific responsibilities. The implementation agent must verify the current target SDK/API requirements and choose a compliant approach; it must not bypass permission or role restrictions. The app must provide user-visible disclosure and an explicit forwarding opt-in.

## Architecture diagram
```mermaid
flowchart TD
  UI[Compose UI] --> VM[ViewModels / State]
  VM --> Repo[Message & Settings Repository]
  Repo --> DB[(Room Database)]
  RX[Platform SMS reception] --> Policy[Message Policy: block / loop / enabled]
  Policy --> Repo
  Policy --> TX[SMS Forwarding Service]
  TX --> OS[Android Telephony APIs / Carrier]
  OS --> Dest[Configured destination]
  Policy --> Status[Local status / UI state]
  Status --> UI
```

## Components
- **UI:** onboarding, Inbox, conversation, Blocked bin, forwarding settings/status.
- **ViewModel/state:** screen state and user actions; no telephony logic in composables.
- **Message policy:** deterministic decision function for forwarding, blocked routing, and loop exclusion.
- **Receive adapter:** Android event entry, parse and assemble multipart payloads; perform bounded work.
- **Forwarding adapter:** send through platform SMS APIs; handle multipart send and status callbacks where available.
- **Repository:** message, settings, and block-list operations.
- **Room database:** local persistence; indexes for sender/time and status.
- **Configuration/role gate:** checks required role/permissions and reports state; forwarding cannot operate without prerequisites.

## Data model (suggested)
- `Message`: local ID, sender string, body, received timestamp, folder (Inbox/Blocked), forwarding status, optional failure category, multipart/duplicate metadata.
- `BlockedSender`: normalized identifier, created timestamp.
- `Settings`: destination, forwarding enabled state, user confirmation metadata.
Avoid storing more metadata than required. Don't log message body or full numbers. Consider database migration strategy.

## Processing sequence
1. Receive and parse SMS, assemble multipart payload.
2. Identify sender and deduplicate where appropriate.
3. Apply loop exclusion against configured destination.
4. Apply block-list check.
5. Persist to Blocked or Inbox according to policy.
6. Forward eligible messages only when forwarding is explicitly enabled and prerequisites are satisfied.
7. Store status and update UI.

## Data flow
Incoming SMS is processed locally. Eligible messages may be sent by carrier SMS to the destination configured by the device owner. No remote service, analytics, or other outbound data pathway is specified.

## Security and privacy
- User-visible disclosure and opt-in.
- No hidden app, stealth service, deceptive notification, or covert controls.
- No remote administration or third-party telemetry.
- Keep logs free of message bodies, authentication codes, and full phone numbers.
- Use app-private storage; evaluate encrypted storage only if justified and compatible.
- Offer immediate disable and destination change confirmation.
- Restrict exported components and validate inbound intents.

## Current implementation notes
- UI tabs: **Forward** (inbox grouped by sender) and **Don't Forward** (blocked grouped by sender).
- Existing SMS can be imported (never forwarded) with a confirmation toast.
- Dual-SIM identification uses subscription ID and, when permitted, SubscriptionManager slot mapping.
- Consent is persisted in Room and re-checked before any forwarding.
- Theme: System/Light/Dark.

## Test design
- Unit tests for decision rules: enabled/disabled, loop match/mismatch, block match/mismatch, normalization, multipart assembly, duplicate handling.
- UI tests for onboarding, toggle, settings, Inbox and Blocked.
- Integration tests with fake telephony adapter.
- ADB/device tests using synthetic SMS where supported, plus real SIM/carrier tests only with authorized test messages and controlled destination. Do not use real third-party private messages for test data.

## Trade-offs
- Kotlin/native Android provides best access to platform SMS role and APIs, at the cost of Android-specific implementation.
- Room supports offline persistence and structured queries, but messages are sensitive and increase local data exposure; retention/deletion should be simple.
- A basic inbox requires some SMS-handler duties if app is selected as default; scope should stay deliberately small and documented.
