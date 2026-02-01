package com.fieldcalculator.app.data.model

enum class AreaUnit(
    val labelRes: Int,
    val fromSquareMeters: (Double) -> Double
) {
    SQUARE_METERS(
        labelRes = com.fieldcalculator.app.R.string.unit_sq_meters,
        fromSquareMeters = { it }
    ),
    HECTARES(
        labelRes = com.fieldcalculator.app.R.string.unit_hectares,
        fromSquareMeters = { it / 10_000.0 }
    ),
    ACRES(
        labelRes = com.fieldcalculator.app.R.string.unit_acres,
        fromSquareMeters = { it / 4_046.8564224 }
    ),
    MU(
        labelRes = com.fieldcalculator.app.R.string.unit_mu,
        fromSquareMeters = { it / 666.6666667 }
    ),
    SQUARE_FEET(
        labelRes = com.fieldcalculator.app.R.string.unit_sq_feet,
        fromSquareMeters = { it * 10.7639104 }
    );
}
