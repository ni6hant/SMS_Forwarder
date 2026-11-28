# Implementation Plan

Use incremental phases. Build, test, inspect and commit each milestone before progressing. A connected authorized ADB device is available, but verify its status and Android version first.

## Phase 0 — Repository and device inspection
- Inspect existing files, Git status/history, build tooling, and connected device (`adb devices`, device/API info).
- Preserve existing work; never reset or discard user changes.
- Confirm constraints, role requirements and minimum/target SDK.
- **Exit:** baseline report, risks, test-device information; commit if new repo/project docs created.

## Phase 1 — Skeleton and documentation
- Create native Kotlin project and minimal app structure.
- Configure Gradle, package ID, build variants, `.gitignore`.
- Create architecture boundaries and README.
- **Test:** build debug variant, launch empty app on device.
- **Exit:** reproducible build and launch.

## Phase 2 — UI and local persistence
- Implement basic Inbox, conversation, Blocked view, destination settings, visible forwarding state.
- Add Room schema and repository.
- **Test:** UI navigation and database CRUD/migrations.
- **Exit:** screens and local data tested, still no forwarding.

## Phase 3 — Sender blocking and policy engine
- Implement sender normalization, block list, routing decision function, loop-exclusion logic.
- Add deterministic unit tests.
- **Test:** loop, blocked, unblocked, disabled, malformed sender, multipart and duplicate scenarios.
- **Exit:** decision tests pass.

## Phase 4 — Platform SMS receiving
- Integrate required Android role/permission flows and receiver/handler logic appropriate to supported API level.
- Assemble multipart messages, persist them, route blocked messages to Blocked.
- **Test:** synthetic ADB/device messages where supported, permission denial, role loss, dual SIM constraints as applicable.
- **Exit:** verified receive/persist and blocked behavior.

## Phase 5 — Forwarding
- Implement explicit user opt-in, destination validation/confirmation, sending adapter, multipart outgoing handling, statuses and bounded failure strategy.
- Enforce loop exclusion and blocked policy before send.
- **Test:** controlled test number, destination-origin exclusion, disabled toggle, blocked sender, failure cases.
- **Exit:** each acceptance criterion supported by evidence.

## Phase 6 — Integration, hardening and usability
- Review privacy/logging, component exposure, permissions, duplicate/retry behavior, retention and accessibility.
- Verify UI state, error messages, disable action, and settings persistence.
- **Test:** unit, UI, integration, device and regression suites.
- **Exit:** all applicable tests pass or limitations explicitly reported.

## Phase 7 — Release preparation
- Build signed/un-signed release artifact as appropriate (do not use or request signing secrets unnecessarily).
- Inspect build output, versioning and documentation.
- Update README and implementation notes.
- **Exit:** build and verification report, complete acceptance-criteria matrix, local Git history.

## Status
All phases 0-7 implemented and verified to the extent possible on the connected device. See README for verification summary.

## Checkpointing
Commit logically at each completed phase. Never commit secrets, user data, unrelated changes, binaries/caches, or private configuration. Preserve existing Git history and uncommitted changes. No remote repository; no push or external upload. See the mandatory Git section in `AGENT_PROMPT.md`.
