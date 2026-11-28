# SMS Forwarder Open Source — Project Documentation

## Overview
A basic Android SMS application whose principal feature, when explicitly enabled by the device owner, automatically forwards incoming SMS messages to a configured destination number. Messages originating from that destination are excluded to prevent forwarding loops. The app also provides per-sender blocking and a separate **Blocked** message bin.

This package is documentation and an implementation prompt—not application source code.

## Problem statement and objectives
- Reduce manual handling of incoming SMS by forwarding messages to one user-configured destination.
- Prevent forwarding loops by excluding messages from the forwarding destination.
- Let the user block individual senders and retain blocked messages separately for review.
- Provide an understandable, visible, controllable SMS app that does not operate covertly.

## Scope
**In scope:** Android app, incoming SMS handling, opt-in forwarding, destination configuration, loop prevention, sender blocking, blocked-message bin, basic inbox/conversation UI, local persistence, tests, ADB-based development verification.

**Out of scope:** MMS forwarding, cloud sync, remote control, covert operation, stealth/hidden persistence, server infrastructure, message analytics, backup/export unless separately approved.

## Key features
- Inbox and basic SMS conversation display.
- Forwarding destination configuration and verification.
- Visible forwarding enabled/disabled status and easy stop control.
- Automatic forwarding of incoming SMS while enabled, subject to documented consent and platform restrictions.
- Loop guard: messages originating from the configured destination are not forwarded.
- Per-sender blocking; blocked SMS stored in a separate Blocked view and not forwarded.
- Local delivery/forwarding status where feasible, without retaining unnecessary message metadata.

## Users
Device owner using the app on their own phone or a device they are authorized to administer.

## High-level architecture
Native Android application. UI/configuration layer; message reception and policy layer; local persistence; SMS send/forward layer; platform permission/default-handler integration. Refer to `ARCHITECTURE.md`.

## Safety, privacy, and platform notes
SMS may contain authentication codes, financial information, and private conversations. Forwarding must be clearly disclosed and enabled through an explicit user action; destination changes require confirmation; forwarding must be visible and easily disabled. Do not conceal the app or its operation. Avoid logs containing message bodies or phone numbers. Use only device-local storage and the stated destination; no third-party transmission.

Google Play restricts SMS permissions and generally requires the app to be the designated default SMS handler before requesting restricted SMS permissions. Platform and distribution requirements should be checked before release; this package assumes sideloaded development testing may be used but does not bypass Android's permission model.

## Documentation
- `SRS.md` — requirements and acceptance criteria.
- `ARCHITECTURE.md` — technical decisions.
- `IMPLEMENTATION.md` — staged development plan.
- `AGENT_PROMPT.md` — autonomous coding-agent instructions.

## Assumptions
- Android phone is connected and authorized through ADB.
- The user is authorized to use the phone and configure SMS forwarding.
- Forwarding is explicitly opted into and transparent.
- SMS only; MMS is not included in the first version (MMS receiver present only to satisfy default SMS role).
- Destination number is configured by the user in the app.

## Download
[![Download from GitHub](app/assets/github.png)](https://github.com/ni6hant/SMS_Forwarder/releases/latest)
[![Get it on Google Play](app/assets/play.png)](https://play.google.com/store/apps/details?id=com.ni6hant.smsforwarder)

## Build and run
- SDK: Android SDK at `C:\\Android`, JDK 21, Gradle 8.11.1, AGP 8.10.1.
- Build debug: `gradlew assembleDebug`
- Install: `adb install -r app/build/outputs/apk/debug/app-debug.apk`
- The app requests the default SMS role on first launch. Grant it to enable receiving.
- Runtime permissions for SMS are granted through the default-handler role.

## Current state
- Theme toggle: System / Light / Dark.
- Bottom navigation highlights the active tab.
- Destination save shows a confirmation that auto-hides after 10 seconds.
- Launcher icon uses the provided `icon.png`.
- Release artifact: `app/build/outputs/apk/release/app-release-unsigned.apk` (unsigned; sign before Play upload).

## Verification summary
- Unit tests: `PhoneNormalizerTest`, `MessagePolicyTest` pass (8 tests).
- Device (Xiaomi M2101K6P, Android 16/API 36): default SMS role granted; simulated incoming SMS persisted; forwarding disabled/enabled, multipart assembly, loop exclusion, blocked bin verified via in-app debug simulation and SQLite inspection.
- Release artifact: `app/build/outputs/apk/release/app-release-unsigned.apk`.

## Known limitations
- Physical SMS injection for automated receive tests was not possible without carrier/another device; receive path verified via in-app debug simulation and role/permission checks.
- Emulator unavailable (no hardware acceleration), so emulator-based SMS tests not run.
- SMS delivery status reflects submission to SmsManager, not recipient read/delivery confirmation.
