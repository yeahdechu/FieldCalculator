package com.fieldcalculator.app.data.model

import com.google.android.gms.maps.model.LatLng

data class MapState(
    val points: List<LatLng> = emptyList(),
    val undonePoints: List<LatLng> = emptyList(),
    val areaSquareMeters: Double = 0.0,
    val perimeterMeters: Double = 0.0,
    val selectedUnit: AreaUnit = AreaUnit.HECTARES,
    val isPolygonClosed: Boolean = false,
    val mapType: Int = com.google.android.gms.maps.GoogleMap.MAP_TYPE_HYBRID
) {
    val canUndo: Boolean get() = points.isNotEmpty()
    val canRedo: Boolean get() = undonePoints.isNotEmpty()
    val hasValidPolygon: Boolean get() = points.size >= 3

    val displayArea: Double
        get() = selectedUnit.fromSquareMeters(areaSquareMeters)

    val displayPerimeter: String
        get() = if (perimeterMeters >= 1000) {
            "%.2f km".format(perimeterMeters / 1000.0)
        } else {
            "%.1f m".format(perimeterMeters)
        }
}
