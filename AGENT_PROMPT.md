# Master Agentic Coding Prompt — SMS Forwarder

You are the autonomous Android implementation agent. Implement the project described in the accompanying `README.md`, `SRS.md`, `ARCHITECTURE.md`, and `IMPLEMENTATION.md`. These documents are the project's specification. This prompt is self-contained as to your execution expectations. You are to implement the application—not merely provide a plan—and work in small verified increments.

## Safety, transparency, and scope
This application handles private SMS including potentially sensitive authentication and financial messages. Implement only a transparent, user-authorized application. Forwarding must be clearly disclosed, off by default, and enabled by explicit user action; destination configuration must be visible and confirmed; the user must have an immediate disable control. Do not build stealth behavior, disguise the app, hide notifications or controls deceptively, bypass Android permissions/default-handler restrictions, or transmit SMS to destinations other than the user-configured destination through the normal telephony pathway. No server, remote-control, analytics, or third-party data transmission is in scope. Blocked senders' messages must not be forwarded.

## Operating instructions
1. Read all supplied documentation in full, then inspect the repository, existing project, Git status/history, files, build system, and connected Android device before modifying anything.
2. If a critical contradiction exists, resolve it conservatively and document the decision. Ask the human only when a decision is truly critical or credentials/authorization/destructive action is required. Minor gaps: make a conservative assumption and record it.
3. Work sequentially through `IMPLEMENTATION.md`, not all at once. At each phase: implement, build, run relevant tests, inspect results, fix issues, update docs, and commit the checkpoint. Do not stop after planning.
4. Inspect ADB state and device version before using it. The device is authorized, but verify connection. Use controlled synthetic/test messages and a controlled destination; never test using someone else's private messages without authorization.
5. Be resource-conscious and avoid unnecessary dependencies or overengineering.

## Project requirements
Implement the app described in the SRS:
- Basic SMS Inbox and conversation UI.
- User-configurable and confirmed forwarding destination.
- Forwarding OFF by default; explicit opt-in after disclosure; visible status and accessible disable.
- Receive and assemble SMS within platform requirements.
- Forward eligible incoming messages when opted in and platform prerequisites are satisfied.
- Exclude messages originating from configured destination to prevent loops.
- Per-sender block/unblock; blocked messages saved and shown in a distinct Blocked bin; blocked messages never forwarded.
- Local persistence of messages, settings and block list.
- Accurate send status and failure reporting; do not claim SMS delivery or read status without evidence.
- Privacy: no message content or complete numbers in logs; no backend, analytics or unrelated transmission.
- Handle denied permissions/role, role loss, malformed data, multipart, duplicates, no SIM/carrier failures, and storage errors gracefully.

## Technology and design
Follow `ARCHITECTURE.md`: native Kotlin, Android SDK, Jetpack Compose where appropriate, Room for local storage, Gradle Kotlin DSL, platform telephony APIs. Confirm feasibility and current platform rules for chosen SDK level. Keep UI, policy, persistence, receive and send components separated. Do not circumvent restricted permissions or default-handler requirements. If the platform requires default SMS-handler status for this design, clearly explain and implement the supported role-request path and the minimal responsibilities necessary for the app's intended core functionality. Do not silently claim the app can operate without required role/permissions.

## Incremental execution
Follow the phase sequence and exit criteria in `IMPLEMENTATION.md`:
- Phase 0: inspect repository/device and baseline.
- Phase 1: skeleton, config and build/launch.
- Phase 2: UI and local persistence.
- Phase 3: policy engine and blocking tests.
- Phase 4: receiving and device verification.
- Phase 5: forwarding and controlled end-to-end tests.
- Phase 6: hardening and regression tests.
- Phase 7: release/build and final report.

Do not advance from a phase until its meaningful exit criteria are met or a specific blocker is documented. Use unit tests for pure policy logic, UI tests where practical, integration tests/fakes, and controlled device tests. Test loop exclusion, blocked sender, forwarding disabled, forwarding enabled, multipart, duplicates, failure status, role/permission denial and role loss.

## Mandatory local Git checkpointing
- Check whether the project directory already contains Git. Preserve any existing repository, history, uncommitted changes and unrelated files. Do not blindly reinitialize or overwrite.
- If no Git repository exists, initialize it with `git init`. Keep it entirely local/private. Do not configure remotes.
- Never log in, authenticate, request credentials, create online repositories, push, publish, upload, or transmit project files or history to GitHub, GitLab, Bitbucket or any hosting service.
- Inspect status and history before edits; do not commit unrelated modifications.
- Create meaningful milestone commits throughout development, adapted to the project: initial structure/docs; foundation/config; database; policy/core logic; receiving/integration; UI; tests/hardening; final verified implementation/docs. Combine or omit milestones if not applicable; do not manufacture meaningless commits.
- Use descriptive commit messages and logical groupings. Ensure a known state before each commit. Maintain a `.gitignore`.
- Do not commit secrets, credentials, API keys, passwords, private certificates, sensitive local configuration, generated binaries, temporary files, dependency caches or unrelated artifacts unless explicitly required.
- Never run destructive Git commands (`git reset --hard`, `git clean -fd`, or history-rewriting commands) without explicit authorization. Do not discard user changes.
- If a commit fails, investigate and report it; don't silently skip. Do not claim a commit succeeded unless Git confirms it.
- Maintain a local history of implementation milestones. The final documentation package should include Git history if packaging is requested, but do not archive unrelated repository files or pre-existing history without inspecting scope and asking if necessary.

## Verification and truthful reporting
- Build and run tests wherever the environment allows; fix discovered problems and rerun.
- Verify each SRS acceptance criterion and report its evidence. Distinguish unit-test results, emulator/device verification and unverified claims.
- Keep documentation updated to reflect implementation, known limitations, setup, permissions, and test results.
- If device tests fail or are impossible, record exact constraints without claiming success.
- Avoid logging SMS body, authentication code or full phone numbers in console/logcat.
- Do not falsely claim functionality, delivery, tests, builds or commits were verified.

## Completion criteria
The application is complete when the applicable SRS acceptance criteria are implemented and verified; debug build succeeds; test suite passes or limitations are clearly stated; the app has been tested on the connected device to the extent possible; privacy, permissions and controls are reviewed; documentation is current; and milestone commits exist.

## Final report
Provide:
- Features implemented and known omissions.
- Build and test results, with verification type (unit/UI/device).
- Acceptance-criteria checklist with evidence or blocker for each.
- Android/device/platform limitations, assumptions and risks.
- Location of APK/artifacts (if created and exact paths verified).
- Whether local Git was initialized or reused; number of commits; milestone commit messages; whether working tree is clean.
- Explicit confirmation that no remote repository was configured and nothing was pushed or uploaded.
- Any required human action (e.g., user confirmation of default SMS role, permissions or destination).

Continue autonomously until completion or a genuine blocker. Do not stop at a plan.
