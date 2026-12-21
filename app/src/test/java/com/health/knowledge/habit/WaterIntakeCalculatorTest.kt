package com.health.knowledge.habit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WaterIntakeCalculatorTest {

    @Test
    fun `50 kg gives exactly 2_5 litres 10 glasses and 2500 ml`() {
        val outcome = WaterIntakeCalculator.calculate(50.0)
        assertTrue(outcome is WaterIntakeCalculator.Outcome.Valid)
        val result = (outcome as WaterIntakeCalculator.Outcome.Valid).result

        assertEquals(2.5, result.litres, 0.000001)
        assertEquals(2500, result.millilitres)
        assertEquals(10.0, result.glasses, 0.000001)
        assertFalse(result.exceedsWarningThreshold)
    }

    @Test
    fun `70 kg gives 4_5 litres and triggers high-intake warning`() {
        val outcome = WaterIntakeCalculator.calculate(70.0)
        val result = (outcome as WaterIntakeCalculator.Outcome.Valid).result

        assertEquals(4.5, result.litres, 0.000001)
        assertEquals(4500, result.millilitres)
        assertEquals(18.0, result.glasses, 0.000001)
        assertTrue(result.exceedsWarningThreshold)
    }

    @Test
    fun `80 kg gives 5_5 litres and triggers high-intake warning`() {
        val outcome = WaterIntakeCalculator.calculate(80.0)
        val result = (outcome as WaterIntakeCalculator.Outcome.Valid).result

        assertEquals(5.5, result.litres, 0.000001)
        assertEquals(5500, result.millilitres)
        assertEquals(22.0, result.glasses, 0.000001)
        assertTrue(result.exceedsWarningThreshold)
    }

    @Test
    fun `exactly 4_0 litres does not trigger warning but just above does`() {
        val boundary = WaterIntakeCalculator.calculate(65.0)
        val boundaryResult = (boundary as WaterIntakeCalculator.Outcome.Valid).result
        assertEquals(4.0, boundaryResult.litres, 0.000001)
        assertFalse(boundaryResult.exceedsWarningThreshold)

        val above = WaterIntakeCalculator.calculate(65.1)
        val aboveResult = (above as WaterIntakeCalculator.Outcome.Valid).result
        assertTrue(aboveResult.litres > 4.0)
        assertTrue(aboveResult.exceedsWarningThreshold)
    }

    @Test
    fun `glasses round to nearest half glass`() {
        // 51 kg -> 2.6 L -> 10.4 glasses -> 10.5 glasses (nearest half)
        val outcome = WaterIntakeCalculator.calculate(51.0)
        val result = (outcome as WaterIntakeCalculator.Outcome.Valid).result
        assertEquals(2.6, result.litres, 0.000001)
        assertEquals(2600, result.millilitres)
        assertEquals(10.5, result.glasses, 0.000001)
    }

    @Test
    fun `weights that give zero or negative litres are rejected`() {
        assertTrue(WaterIntakeCalculator.calculate(25.0) is WaterIntakeCalculator.Outcome.Invalid)
        val low = WaterIntakeCalculator.calculate(20.0)
        assertTrue(low is WaterIntakeCalculator.Outcome.Invalid)
        assertEquals(
            WaterIntakeCalculator.INVALID_NON_POSITIVE_BN,
            (low as WaterIntakeCalculator.Outcome.Invalid).messageBn
        )
    }

    @Test
    fun `weights outside sensible range are rejected`() {
        assertTrue(WaterIntakeCalculator.calculate(19.9) is WaterIntakeCalculator.Outcome.Invalid)
        assertTrue(WaterIntakeCalculator.calculate(200.1) is WaterIntakeCalculator.Outcome.Invalid)
        assertTrue(WaterIntakeCalculator.calculate(Double.NaN) is WaterIntakeCalculator.Outcome.Invalid)
        assertTrue(WaterIntakeCalculator.calculate(Double.POSITIVE_INFINITY) is WaterIntakeCalculator.Outcome.Invalid)
        assertTrue(WaterIntakeCalculator.calculate(200.0) is WaterIntakeCalculator.Outcome.Valid)
    }

    @Test
    fun `invalid text inputs show Bengali validation errors`() {
        val empty = WaterIntakeCalculator.calculateFromInput("   ")
        assertTrue(empty is WaterIntakeCalculator.Outcome.Invalid)
        assertEquals(
            WaterIntakeCalculator.INVALID_EMPTY_BN,
            (empty as WaterIntakeCalculator.Outcome.Invalid).messageBn
        )

        val nonNumeric = WaterIntakeCalculator.calculateFromInput("abc")
        assertTrue(nonNumeric is WaterIntakeCalculator.Outcome.Invalid)
        assertEquals(
            WaterIntakeCalculator.INVALID_NON_NUMERIC_BN,
            (nonNumeric as WaterIntakeCalculator.Outcome.Invalid).messageBn
        )

        val negative = WaterIntakeCalculator.calculateFromInput("-50")
        assertTrue(negative is WaterIntakeCalculator.Outcome.Invalid)
        assertEquals(
            WaterIntakeCalculator.INVALID_NON_NUMERIC_BN,
            (negative as WaterIntakeCalculator.Outcome.Invalid).messageBn
        )
    }

    @Test
    fun `Bengali digits input and Bengali output formatting work`() {
        val outcome = WaterIntakeCalculator.calculateFromInput("৫০")
        val result = (outcome as WaterIntakeCalculator.Outcome.Valid).result
        assertEquals(2.5, result.litres, 0.000001)

        assertEquals("২.৫", WaterIntakeCalculator.formatLitresBn(result.litres))
        assertEquals("১০", WaterIntakeCalculator.formatGlassesBn(result.glasses))
        assertEquals("২৫০০", WaterIntakeCalculator.formatMillilitresBn(result.millilitres))
        assertEquals(
            "দৈনিক পানি লক্ষ্য: ২.৫ লিটার (১০ গ্লাস / ২৫০০ মিলি)",
            WaterIntakeCalculator.targetSummaryBn(result)
        )

        val halfGlass = WaterIntakeCalculator.calculate(51.0)
        val halfResult = (halfGlass as WaterIntakeCalculator.Outcome.Valid).result
        assertEquals("১০.৫", WaterIntakeCalculator.formatGlassesBn(halfResult.glasses))
    }
}
