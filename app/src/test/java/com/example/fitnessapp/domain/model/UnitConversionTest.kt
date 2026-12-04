package com.example.fitnessapp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UnitConversionTest {

    @Test
    fun `centimetres and inches convert both ways`() {
        assertEquals(1.0, UnitConversion.centimetresToInches(2.54), 1e-9)
        assertEquals(175.0, UnitConversion.inchesToCentimetres(68.89763779527559), 1e-6)
        assertEquals(177.8, UnitConversion.inchesToCentimetres(70.0), 1e-9)
    }

    @Test
    fun `kilograms and pounds convert both ways`() {
        assertEquals(2.2046226218487757, UnitConversion.kilogramsToPounds(1.0), 1e-12)
        assertEquals(1.0, UnitConversion.poundsToKilograms(2.2046226218487757), 1e-12)
        assertEquals(72.5, UnitConversion.poundsToKilograms(UnitConversion.kilogramsToPounds(72.5)), 1e-12)
    }

    @Test
    fun `inches split into whole feet and remaining inches`() {
        val fiveTen = UnitConversion.inchesToFeetInches(70.0)
        assertEquals(5, fiveTen.feet)
        assertEquals(10.0, fiveTen.inches, 1e-9)
    }

    @Test
    fun `height stored in centimetres becomes feet and inches`() {
        val inches = UnitConversion.centimetresToInches(175.0)
        val feetInches = UnitConversion.inchesToFeetInches(inches)

        assertEquals(5, feetInches.feet)
        assertEquals(8.9, feetInches.inches, 1e-9)
    }

    @Test
    fun `rounding the leftover never produces twelve inches`() {
        val almostSixFeet = UnitConversion.inchesToFeetInches(71.96)
        assertEquals(6, almostSixFeet.feet)
        assertEquals(0.0, almostSixFeet.inches, 1e-9)

        val almostOneFoot = UnitConversion.inchesToFeetInches(11.96)
        assertEquals(1, almostOneFoot.feet)
        assertEquals(0.0, almostOneFoot.inches, 1e-9)
    }

    @Test
    fun `just below a foot keeps the feet at zero`() {
        val almostOneFoot = UnitConversion.inchesToFeetInches(11.94)
        assertEquals(0, almostOneFoot.feet)
        assertEquals(11.9, almostOneFoot.inches, 1e-9)
    }

    @Test
    fun `rounding keeps one decimal place`() {
        assertEquals(68.9, UnitConversion.roundTo(68.89763779527559), 1e-9)
        assertEquals(159.8, UnitConversion.roundTo(159.8352), 1e-9)
        assertEquals(160.0, UnitConversion.roundTo(159.96), 1e-9)
    }

    @Test
    fun `profile height converts from the stored unit`() {
        assertEquals(175.0, requireNotNull(centimetreProfile().heightInCentimetres()), 1e-9)
        assertEquals(177.8, requireNotNull(inchProfile().heightInCentimetres()), 1e-9)
    }

    @Test
    fun `profile height cannot convert without a unit or a value`() {
        assertNull(profile(unit = null).heightInCentimetres())
        assertNull(profile(height = null).heightInCentimetres())
    }

    private fun centimetreProfile() = profile(height = 175.0, unit = HeightUnit.Centimetres)

    private fun inchProfile() = profile(height = 70.0, unit = HeightUnit.Inches)

    private fun profile(
        height: Double? = 175.0,
        unit: HeightUnit? = HeightUnit.Centimetres,
    ) = UserProfile(
        dateOfBirth = "1995-06-15",
        age = 31,
        height = height,
        heightUnit = unit,
        weight = 72.5,
    )
}
