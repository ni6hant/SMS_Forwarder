# ⚠️ CAUTION ⚠️
**Even though this app works on personal number(DOESN'T WORK ON SHORT CODE SMS), attempting to forward large amounts of SMS over the carrier can mark your phone as spam and can get you into trouble later down the road. Use responsibly and at your own risk.**

# SMS Forwarder Open Source — Project Documentation

## Overview
A native Android SMS app whose principal feature, when explicitly enabled by the device owner, automatically forwards incoming SMS messages to a configured destination number. Messages originating from that destination are excluded to prevent forwarding loops. The app also provides per-sender blocking, a separate **Don't Forward** message bin, SIM identification, and conversation grouping.

## Final status
This project is being closed. The app works reliably for personal phone numbers, but short-code OTPs (e.g. JioMart) are intercepted and stopped by carriers for security reasons. A better approach for those use cases is to copy SMS and send via an internet-based channel such as a Telegram bot, avoiding carrier restrictions and SMS costs.

## Features
- **Forward** tab: inbox grouped by sender, latest message preview, conversation drill-down with timestamps.
- **Don't Forward** tab: blocked messages grouped the same way; unblock senders.
- Multi-select senders to block/unblock.
- Search and "Hide OTP" filter.
- Import existing SMS (never forwarded) with confirmation toast.
- Dual-SIM identification (SIM 1/2).
- First-launch consent gate; consent view/revoke in Settings.
- Light/Dark/System theme toggle.
- Visible forwarding status and immediate disable control.
- Compose/send SMS and Sent tab.
- Delete SMS and sync with phone store.

## Challenges encountered
- Carrier-level filtering: short-code OTP messages are intercepted by carriers even though the app marks them SENT.
- Permission and default SMS role requirements on modern Android.
- Dual-SIM subscription handling.
- Ensuring no consent flash on reopen.
- UI grouping and multi-select usability.

## Changes made
- Implemented consent gate, policy engine, Room persistence, SMS receive/forward adapters.
- Added import, grouping, blocking/unblocking, delete, sync, theme toggle, SIM labels, contact names.
- Added real send/delivery status via PendingIntent (later reverted to immediate SENT to match manual path).
- Debug tooling for testing variants.

## Safety, privacy, and platform notes
SMS may contain authentication codes, financial information, and private conversations. Forwarding must be clearly disclosed and enabled through an explicit user action; destination changes require confirmation; forwarding must be visible and easily disabled. Do not conceal the app or its operation. Avoid logs containing message bodies or phone numbers. Use only device-local storage and the stated destination; no third-party transmission.

Google Play restricts SMS permissions and generally requires the app to be the designated default SMS handler before requesting restricted SMS permissions. This app implements the default SMS role.

## Build and run
- SDK: Android SDK at `C:\\Android`, JDK 21, Gradle 8.11.1, AGP 8.10.1.
- Build debug: `gradlew assembleDebug`
- Install: `adb install -r app/build/outputs/apk/debug/app-debug.apk`
- The app requests the default SMS role on first launch after consent. Grant it to enable receiving.
- Runtime permissions for SMS are granted through the default-handler role; READ_PHONE_STATE and READ_CONTACTS requested after consent.

## Download
[![Download from GitHub](app/assets/github.png)](https://github.com/ni6hant/SMS_Forwarder/releases/latest)
[![Get it on Google Play](app/assets/play.png)](https://play.google.com/store/apps/details?id=com.ni6hant.smsforwarder)

## Verification summary
- Unit tests: `PhoneNormalizerTest`, `MessagePolicyTest` pass.
- Device (Xiaomi M2101K6P, Android 16/API 36): default SMS role granted; simulated incoming SMS persisted; forwarding disabled/enabled, loop exclusion, blocked bin, import, grouping, SIM label verified.
- Release artifact: `app/build/outputs/apk/release/app-release.apk` (signed) and `app/build/outputs/bundle/release/app-release.aab`.

## Known limitations
- Physical SMS receive tests without carrier/another device were not possible; verified via in-app debug simulation and SQLite inspection.
- Emulator unavailable (no hardware acceleration).
- SMS delivery status reflects submission to SmsManager, not recipient read/delivery confirmation.
- Short-code OTPs may be blocked by carriers.
