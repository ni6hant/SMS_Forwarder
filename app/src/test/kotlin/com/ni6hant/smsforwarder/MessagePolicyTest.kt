package com.ni6hant.smsforwarder

import com.ni6hant.smsforwarder.domain.IncomingMessage
import com.ni6hant.smsforwarder.domain.MessagePolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MessagePolicyTest {
    @Test
    fun loopExcluded() {
        val d = MessagePolicy.decide(
            IncomingMessage("111", "hi", 1L),
            "111", true, emptySet()
        )
        assertEquals("LOOP_EXCLUDED", d.forwardingStatus)
        assertFalse(d.forward)
    }

    @Test
    fun blocked() {
        val d = MessagePolicy.decide(
            IncomingMessage("222", "hi", 1L),
            "111", true, setOf("222")
        )
        assertEquals("BLOCKED", d.forwardingStatus)
        assertFalse(d.forward)
    }

    @Test
    fun disabled() {
        val d = MessagePolicy.decide(
            IncomingMessage("333", "hi", 1L),
            "111", false, emptySet()
        )
        assertEquals("DISABLED", d.forwardingStatus)
        assertFalse(d.forward)
    }

    @Test
    fun queuedWhenEnabled() {
        val d = MessagePolicy.decide(
            IncomingMessage("333", "hi", 1L),
            "111", true, emptySet()
        )
        assertEquals("QUEUED", d.forwardingStatus)
        assertTrue(d.forward)
    }

    @Test
    fun loopPrecedenceOverBlocked() {
        val d = MessagePolicy.decide(
            IncomingMessage("111", "hi", 1L),
            "111", true, setOf("111")
        )
        assertEquals("LOOP_EXCLUDED", d.forwardingStatus)
    }
}