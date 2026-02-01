package com.fieldcalculator.app

import com.fieldcalculator.app.data.model.AreaUnit
import org.junit.Assert.*
import org.junit.Test

class AreaUnitTest {

    @Test
    fun hectares_conversion_is_correct() {
        val sqMeters = 10000.0
        val hectares = AreaUnit.HECTARES.fromSquareMeters(sqMeters)
        assertEquals(1.0, hectares, 0.001)
    }

    @Test
    fun acres_conversion_is_correct() {
        val sqMeters = 4046.8564224
        val acres = AreaUnit.ACRES.fromSquareMeters(sqMeters)
        assertEquals(1.0, acres, 0.001)
    }

    @Test
    fun mu_conversion_is_correct() {
        // 1 亩 ≈ 666.67 m²
        val sqMeters = 666.6666667
        val mu = AreaUnit.MU.fromSquareMeters(sqMeters)
        assertEquals(1.0, mu, 0.001)
    }

    @Test
    fun square_feet_conversion_is_correct() {
        val sqMeters = 1.0
        val sqFeet = AreaUnit.SQUARE_FEET.fromSquareMeters(sqMeters)
        assertEquals(10.7639, sqFeet, 0.001)
    }

    @Test
    fun square_meters_identity() {
        val sqMeters = 12345.0
        assertEquals(sqMeters, AreaUnit.SQUARE_METERS.fromSquareMeters(sqMeters), 0.0)
    }
}
