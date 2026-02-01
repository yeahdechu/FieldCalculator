package com.fieldcalculator.app.util

import java.text.DecimalFormat

object NumberFormat {

    private val largeFormat = DecimalFormat("#,##0.00")
    private val smallFormat = DecimalFormat("#,##0.####")

    /**
     * Format an area value with appropriate precision.
     * Large values (>=1) get 2 decimal places; small values get up to 4.
     */
    fun formatArea(value: Double): String {
        return if (value >= 1.0) {
            largeFormat.format(value)
        } else {
            smallFormat.format(value)
        }
    }
}
