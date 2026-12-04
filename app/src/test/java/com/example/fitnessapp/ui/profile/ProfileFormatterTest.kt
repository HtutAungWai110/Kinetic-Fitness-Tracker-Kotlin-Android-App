package com.example.fitnessapp.ui.profile

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProfileFormatterTest {

    @Test
    fun `iso date is shown in readable form`() {
        assertEquals("15 Jun 1995", formatProfileDate("1995-06-15", Locale.UK))
    }

    @Test
    fun `surrounding whitespace is ignored`() {
        assertEquals("1 Jan 2000", formatProfileDate(" 2000-01-01 ", Locale.UK))
    }

    @Test
    fun `missing or blank date has no display value`() {
        assertNull(formatProfileDate(null, Locale.UK))
        assertNull(formatProfileDate("", Locale.UK))
        assertNull(formatProfileDate("   ", Locale.UK))
    }

    @Test
    fun `impossible dates and malformed values are rejected`() {
        assertNull(formatProfileDate("1995-02-30", Locale.UK))
        assertNull(formatProfileDate("1995-13-01", Locale.UK))
        assertNull(formatProfileDate("15/06/1995", Locale.UK))
        assertNull(formatProfileDate("1995-6-15", Locale.UK))
        assertNull(formatProfileDate("1995-06-15T00:00:00Z", Locale.UK))
    }

    @Test
    fun `whole numbers drop the decimal part`() {
        assertEquals("72", formatMetric(72.0))
        assertEquals("0", formatMetric(0.0))
    }

    @Test
    fun `fractional values keep their decimals`() {
        assertEquals("69.1", formatMetric(69.1))
        assertEquals("72.5", formatMetric(72.5))
    }

    @Test
    fun `converted values are rounded to one decimal place`() {
        assertEquals("68.9", formatMetric(68.89763779527559))
        assertEquals("2.2", formatMetric(2.2046226218487757))
        assertEquals("159.8", formatMetric(159.8352))
        assertEquals("160", formatMetric(159.96))
    }

    @Test
    fun `absent metric has no display value`() {
        assertNull(formatMetric(null))
    }
}
