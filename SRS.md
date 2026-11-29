# Software Requirements Specification (SRS)

## 1. Purpose and scope
Build a basic native Android SMS app with visible, user-enabled automatic SMS forwarding to a configured destination, sender-based blocking, and a separate Blocked bin. SMS forwarding is a privacy-sensitive operation and must not be covert.

## 2. Actors
- **Device owner/user:** configures the destination, opts into forwarding, reviews inbox/Blocked, blocks/unblocks senders, and disables forwarding.
- **Android OS/carrier:** delivers SMS and enforces permission, default-handler, background-execution, and telephony constraints.

## 3. Functional requirements
- **FR-01 Setup:** App must present onboarding explaining the forwarding behavior, sensitive content risk, permission/default-handler implications, and available controls.
- **FR-02 Destination:** User can configure and confirm a valid destination phone number. Changing it requires confirmation.
- **FR-03 Forwarding consent:** Automatic forwarding is off by default and enabled only through an explicit in-app action after disclosure. Its state is visible.
- **FR-04 Receive:** Handle eligible incoming SMS within Android platform constraints. Multipart SMS must be assembled correctly.
- **FR-05 Forward:** When forwarding is enabled and message is not blocked or loop-excluded, attempt to forward message content and sender context as supported by the selected SMS design. Preserve multipart content without truncation.
- **FR-06 Loop prevention:** Do not forward messages whose sender matches the configured forwarding destination, using normalized phone-number comparison where possible. Record a non-content status reason.
- **FR-07 Block senders:** User can block/unblock a sender from message view or conversation context.
- **FR-08 Blocked bin:** Messages from blocked senders are stored/displayed in a separate Blocked bin and are not forwarded. User can inspect and delete them.
- **FR-09 Inbox:** Display incoming messages/conversations, sender, timestamp, and message body.
- **FR-10 Status:** Show forwarding state and relevant outcome (queued/sent/failed/unsupported) without falsely asserting delivery. SMS transport status is not proof of recipient reading.
- **FR-11 Disable:** User can stop automatic forwarding immediately from the main screen. The app must not reactivate without user action.
- **FR-12 Persistence:** Persist destination, opt-in state, sender block list, and messages locally.
- **FR-13 Permissions:** Explain permissions and request them only through platform-compliant flows. If prerequisites are unavailable, feature must remain disabled and explain why.
- **FR-14 Privacy:** Do not transmit SMS to any destination other than the configured destination and user-authorized carrier SMS pathway; no analytics or remote telemetry with message content.

## 4. Non-functional requirements
- **NFR-01 Privacy:** No cloud backend, remote logging, or third-party analytics. Do not log message bodies, authentication codes, or complete numbers.
- **NFR-02 Security:** Use Android platform security; minimize permissions; protect app data using app-private storage. Do not invent or implement covert access mechanisms.
- **NFR-03 Reliability:** Handle multipart SMS, duplicate deliveries, transient send failures, and permission loss gracefully.
- **NFR-04 Usability:** Controls and forwarding state are clearly visible; disable action accessible; blocking intuitive.
- **NFR-05 Compatibility:** Declare and test an appropriate Android API range selected during architecture work; identify device-specific constraints.
- **NFR-06 Maintainability:** Separate UI, SMS handling, policy, persistence, and telephony abstractions.
- **NFR-07 Testability:** Core forwarding policy and loop/block logic testable without telephony hardware.
- **NFR-08 Resource usage:** Avoid continuous polling; use platform events and bounded work.

## 5. Workflows
### Setup
1. User opens app.
2. App explains forwarding, sensitive SMS risk, destination, opt-in, default-handler/permissions.
3. User enters destination and confirms.
4. App requests only the necessary platform role/permissions via Android's supported flows.
5. Forwarding remains off until user explicitly enables it.

### Incoming message
1. App receives SMS via permitted Android pathway.
2. Parse and assemble multipart content.
3. Normalize sender for comparison.
4. If sender is configured destination, exclude from forwarding.
5. If sender is blocked, persist in Blocked bin and do not forward.
6. Otherwise, persist message and if forwarding is enabled, attempt forwarding.
7. Update local status; handle failure without claiming delivery.

### Block sender
1. User selects sender and blocks.
2. Sender is added to local block list.
3. Subsequent messages from that sender appear in Blocked bin and are not forwarded.
4. User may unblock later.

## 6. Inputs and outputs
**Inputs:** SMS sender, body, received time, multipart metadata, destination number, forwarding toggle, block-list state, platform permission/role state.

**Outputs:** locally displayed Inbox/Blocked messages, outgoing SMS to configured destination for eligible messages, forwarding status.

## 7. Business rules
- Forwarding defaults to OFF and requires explicit opt-in.
- Sender matching configured destination takes precedence as loop prevention.
- Blocked senders are never forwarded.
- Blocked messages are segregated into the Blocked bin.
- Messages are not forwarded if the feature is disabled or platform prerequisites are unmet.
- No silent destination changes or stealth operation.
- Do not assume an SMS sent successfully was read or delivered unless a relevant platform status confirms it.

## 8. Validation and error handling
- Validate destination number, but account for international numbering and local formatting.
- Handle permission denied, role not granted, no SIM, carrier failure, unsupported devices, multipart assembly errors, storage errors, and send failures.
- Retry only with a bounded, non-duplicating strategy; document retry behavior.
- Provide user-facing status and troubleshooting without exposing sensitive message content in logs.

## 9. Acceptance criteria
- **AC-01:** First launch clearly explains forwarding privacy and controls.
- **AC-02:** Forwarding remains disabled until explicit opt-in.
- **AC-03:** Destination configuration/confirmation works and invalid input is rejected or flagged.
- **AC-04:** A test SMS from a nonblocked sender is forwarded when enabled and eligible.
- **AC-05:** A message from the destination itself is not forwarded.
- **AC-06:** Blocked sender's messages appear only in Blocked view and are not forwarded.
- **AC-07:** Unblocking restores normal routing for subsequent messages.
- **AC-08:** Multipart messages are assembled and forwarded/displayed without truncation.
- **AC-09:** Forwarding disabled means no forwarding attempts.
- **AC-10:** Failures are reported accurately and do not silently claim success.
- **AC-11:** App and data remain local except telephony send to configured number.
- **AC-12:** Test evidence and limitations are documented; no unverified feature is marked complete.

## 10. Risks and open implementation questions
### Implementation status (current)
- Consent gate persisted in Room; forwarding blocked until consent.
- Import existing SMS (never forwarded) with toast.
- Inbox/Blocked grouped by sender; conversation drill-down.
- Dual-SIM identification and subscription-based sending.
- Contact names shown when READ_CONTACTS granted.
- Multi-select block/unblock; delete SMS; sync with phone store.
- STOP reply from destination blocks last forwarded sender.
- Android version, OEM, carrier, SIM configuration, dual-SIM behavior, and default-handler rules may affect reception and sending.
- Sideloaded versus Play Store distribution may alter permissible permission/role strategy.
- The project intentionally does not define MMS, SIM selection UI, export, or cloud backup.
