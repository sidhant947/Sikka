package com.sidhant.sikka.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpiUriBuilderTest {

    @Test
    fun parsesValidUpiUri() {
        val parsed = UpiUriBuilder.parseUpi(
            "upi://pay?pa=shop%40okhdfcbank&pn=Ramesh%20Kumar&am=250.00&tn=Chai"
        )
        assertEquals("shop@okhdfcbank", parsed?.upiId)
        assertEquals("Ramesh Kumar", parsed?.payeeName)
        assertEquals("250.00", parsed?.amount)
        assertEquals("Chai", parsed?.note)
        assertTrue(parsed?.isValid == true)
    }

    @Test
    fun flagsInvalidUpiUri() {
        val parsed = UpiUriBuilder.parseUpi("upi://pay?pa=not-a-upi-id&pn=Test")
        assertEquals(false, parsed?.isValid)
    }

    @Test
    fun ignoresNonUpiQr() {
        assertNull(UpiUriBuilder.parseUpi("https://example.com/hello"))
    }

    @Test
    fun acceptsPlainUpiId() {
        val parsed = UpiUriBuilder.parseUpi("user@ybl")
        assertEquals("user@ybl", parsed?.upiId)
        assertTrue(parsed?.isValid == true)
    }
}
