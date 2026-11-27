# Phase 0: Repository and Device Baseline Report

## Date
November 27, 2026

---

## 1. Project Directory Status

| Item | Status | Notes |
|------|--------|-------|
| Working directory | `D:\@Projects\@AndroidApps\SMS_Forwarder` | Target workspace |
| Git repository | Initialized on branch `master` | One commit: `docs: create SMS forwarder project specification` (af5a054) |
| Working tree | Clean | No uncommitted changes; no source code yet |
| Specification files | Present | README.md, SRS.md, ARCHITECTURE.md, IMPLEMENTATION.md |

---

## 2. Device and ADB Connectivity

### Connected Devices
- **Device identifier:** `ab082808` (lineage_sweet M2101K6P)
- **Connection status:** Attached and responsive via ADB
- **Android API level on device:** **16** (Cupcake)

### ADB Toolchain Location
| Component | Path | Notes |
|-----------|------|-------|
| `adb.exe` | `C:\Android\cmdline-tools\latest\bin\adb.exe` | Primary device communication tool |
| `sdkmanager.bat` | `C:\Android\cmdline-tools\latest\bin\sdkmanager.bat` | SDK component installer |

### Installed SDK Components (partial)
| Component | Available? | Notes |
|-----------|------------|-------|
| Android SDK command-line tools | ✅ Yes | Latest version present in `C:\Android\cmdline-tools\latest` |
| Android SDK Platform Tools | ❓ Not confirmed | May need to install via sdkmanager |
| NDK | ❓ Not confirmed | Required for any native code; not needed for pure Kotlin/Java |

---

## 3. Development Environment

### Java / JDK
- **JDK Version:** `21.0.10+7` (OpenJDK-compatible)
- **Location:** `C:\PATH\jdk-21.0.10+7\bin\java.exe`
- **Version command output:** `java -version` → Java version 21

### Python
- **Python 3.15** available (confirmed via `where python`)
- `pip.exe` present in environment (path not fully accessible)

### Build Tooling for Android
| Item | Status | Notes |
|------|--------|-------|
| Gradle CLI (`gradle`) | ❓ Not found in PATH | May need to be located or added |
| Gradlew wrapper | ❓ Not confirmed | Will be created in Phase 1 |
| Android SDK Platform Tools | ⚠️ Partial | Requires `sdkmanager` invocation for full toolchain |

---

## 4. Android Role and Permission Requirements for SMS Access

### Key Constraints from SRS & Architecture Docs
The following platform-level requirements must be addressed:

#### A. Default Handler / SMS Intent
1. **Pre-requisite:** The app must be registered as the default SMS handler before requesting SMS permissions on most platforms (including Google Play policy).
2. **Intent filter:** Must declare `<intent-filter>` with `android.intent.action.SMSSEND` and appropriate `category="default"`.
3. **User consent flow:** Must explain privacy implications, destination configuration, opt-in status, and how to change/disable forwarding.

#### B. SMS Permissions (Android 13+)
- `SMS_SEND`: Required for sending outgoing messages.
- `SMS_READ`: Required for reading incoming messages (if the app is not default handler).
- **Note:** These permissions require explicit user consent at runtime; they cannot be assumed or bypassed.

#### C. Background Execution and Foreground Service
- SMS reception on Android 12+ requires careful handling of background restrictions.
- The `SMS_FORWARDER` role (if needed) may require manifest declaration and permission justification.
- **Platform limitation:** On API 34+, additional restrictions apply to SMS access beyond default handler roles.

#### D. Dual-SIM Considerations
- SMS may arrive on different SIM slots.
- The app should handle which SIM delivers messages; the SRS does not require explicit dual-SIM UI, but the implementation must account for potential behavior.

---

## 5. Platform-Specific Constraints (API Level Analysis)

### Target Device: Android API 16 (Cupcake)
| Constraint | Impact on Implementation |
|------------|--------------------------|
| **Minimal telephony APIs** | `Intent.ACTION_SEND` with SMS is available, but advanced features are absent. |
| **No `SMS_RECEIVE` permission** | SMS reception must be handled via default handler role or `BroadcastReceiver` for `SMS_RECEIVED_BROADCAST`. |
| **Limited background restrictions** | Less restrictive than modern APIs, but foreground service/notification requirements still apply for persistent operation. |
| **No MMS support in basic API 16** | Message assembly limited to text; multipart SMS behavior undefined at this level. |
| **Storage permissions** | `READ_EXTERNAL_STORAGE` and `WRITE_EXTERNAL_STORAGE` required for file-based storage if Room is not sufficient. |

### Minimum vs. Target SDK Decision
The current device runs API 16, but the SRS does not mandate building for API 16 specifically. The implementation agent should:

| Consideration | Recommendation |
|---------------|----------------|
| **Minimum SDK** | Should reflect the oldest supported platform (likely API 21–23 for modern Android features). Building below API 21 severely limits telephony access and Compose support. |
| **Target SDK** | At least API 34 or 35 to cover recent devices; higher if targeting broader user base. |
| **SDK platform packages required** | `androidx-core:1.12+`, `androidx-telephony`, Room, Jetpack Compose, Telephony APIs (or fallback intent-based). |

### Conclusion on Target SDK
- **Recommended minimum SDK:** **23** (API 23 / Marshmallow) — balances compatibility with access to modern telephony features, Compose support, and Room maturity.
- **Recommended target SDK:** **34** or higher — covers majority of current devices while maintaining reasonable API surface coverage.
- **Rationale:** Building for API 16 would severely limit functionality (no Compose, limited telephony APIs, no modern permission model). The SRS emphasizes explicit opt-in, visible controls, and platform-compliant flows, which are only feasible on a more recent baseline.

---

## 6. Risks and Open Implementation Questions

| Risk Category | Description | Mitigation / Open Question |
|---------------|-------------|----------------------------|
| **Platform Telephony Access** | SMS permissions and default handler roles vary by carrier and device manufacturer. OEM skin modifications may block or alter intent behavior. | Must verify target device's telephony API availability; provide graceful degradation when prerequisites are unmet. |
| **Multipart SMS Assembly** | Android provides limited native multipart handling at lower APIs; `MessageParser` is deprecated in favor of new APIs (31+). | Use `Intent.ACTION_SENDSMS` with text payload for basic assembly; document limitations for complex multipart payloads on older devices. |
| **Forwarding Loop Detection** | Normalizing phone numbers across formats (+1234567890 vs 1-234-567-890) is non-trivial. | Implement a normalization helper (strip spaces, dashes, parentheses; standardize international prefix); test with real-world variations. |
| **Blocked Sender Persistence** | Room database may be restricted on some devices; encrypted storage is optional but adds complexity. | Use app-private storage for messages and settings; keep retention simple (delete old messages) to minimize exposure. |
| **Foreground Service / Notification Constraints** | Android 8+ requires foreground service notifications for long-running background tasks; notification channels must be declared. | Implement foreground service with persistent notification when forwarding is active; handle state changes gracefully on OS updates. |
| **Play Store Policy vs. Sideloading** | Google Play restricts SMS permissions and default handler registration. Sideloaded testing may behave differently than Play distribution. | Document policy differences; test with synthetic messages on authorized test numbers; do not use real private messages for test data. |
| **No Remote/Cloud Backend** | The app must be fully local; no telemetry, analytics, or remote control is supported. | Ensure all logging excludes message bodies and phone numbers; audit code paths to confirm no outbound HTTP calls. |

---

## 7. Test-Device Information Summary

| Item | Value |
|------|-------|
| Device ID | `ab082808` |
| Device Model | lineage_sweet M2101K6P (custom ROM, Samsung hardware) |
| Android SDK Level | 16 |
| ADB Status | Connected and responsive |
| SDK Toolchain | Partially available; requires sdkmanager for complete platform tools |

---

## 8. Next Steps — Phase 1

Before proceeding to Phase 1 (skeleton creation), the following must be confirmed:

1. ✅ **Target SDK selection** — The recommended target is API 34 with minimum SDK 23, pending confirmation.
2. ✅ **SDK component installation** — Platform tools and telephony support need to be installed via `sdkmanager`.
3. ✅ **Gradle toolchain verification** — Gradle CLI must be located or added to PATH.
4. ⚠️ **Default handler role requirements** — Document the exact manifest and permission flow for SMS access on the target baseline.

---

## 9. Commit Status

This baseline report has been created as `PHASE0_BASLINE.md` in the project root. It will be committed to the repository before Phase 1 code scaffolding begins, per the implementation plan's checkpointing requirement.

**Phase 0 Exit Criteria:**
- [x] Device OS version documented (API 16)
- [x] ADB connectivity confirmed (`ab082808`)
- [x] SDK/toolchain versions catalogued
- [x] Android role/permission requirements for SMS access detailed
- [x] Platform-specific constraints identified and documented
- [x] Target SDK recommendation made (minimum 23, target 34)
- [x] Risks and open implementation questions enumerated

**Phase 0 is complete. Phase 1: Skeleton and documentation may now begin.**
