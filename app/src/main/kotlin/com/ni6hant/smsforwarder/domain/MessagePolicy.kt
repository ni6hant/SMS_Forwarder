package com.ni6hant.smsforwarder.domain

data class IncomingMessage(
    val sender: String,
    val body: String,
    val receivedAt: Long
)

data class PolicyDecision(
    val folder: String,
    val forward: Boolean,
    val forwardingStatus: String,
    val reason: String? = null
)

object MessagePolicy {
    fun decide(
        message: IncomingMessage,
        destination: String?,
        forwardingEnabled: Boolean,
        blockedNormalized: Set<String>,
        consentGranted: Boolean = false
    ): PolicyDecision {
        if (!consentGranted) {
            return PolicyDecision(
                folder = MessageFolder.INBOX,
                forward = false,
                forwardingStatus = "DISABLED",
                reason = "consent_not_granted"
            )
        }
        // Loop exclusion takes precedence.
        if (PhoneNormalizer.equalsNormalized(message.sender, destination)) {
            return PolicyDecision(
                folder = MessageFolder.INBOX,
                forward = false,
                forwardingStatus = "LOOP_EXCLUDED",
                reason = "sender_matches_destination"
            )
        }
        val senderNorm = PhoneNormalizer.normalize(message.sender)
        if (blockedNormalized.any { PhoneNormalizer.equalsNormalized(it, senderNorm) }) {
            return PolicyDecision(
                folder = MessageFolder.BLOCKED,
                forward = false,
                forwardingStatus = "BLOCKED",
                reason = "sender_blocked"
            )
        }
        if (!forwardingEnabled) {
            return PolicyDecision(
                folder = MessageFolder.INBOX,
                forward = false,
                forwardingStatus = "DISABLED",
                reason = "forwarding_disabled"
            )
        }
        if (destination.isNullOrBlank()) {
            return PolicyDecision(
                folder = MessageFolder.INBOX,
                forward = false,
                forwardingStatus = "UNSUPPORTED",
                reason = "no_destination"
            )
        }
        return PolicyDecision(
            folder = MessageFolder.INBOX,
            forward = true,
            forwardingStatus = "QUEUED",
            reason = null
        )
    }
}

object MessageFolder {
    const val INBOX = "INBOX"
    const val BLOCKED = "BLOCKED"
}