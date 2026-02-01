package com.fieldcalculator.app.ui.map

import androidx.lifecycle.ViewModel
import com.fieldcalculator.app.data.model.AreaUnit
import com.fieldcalculator.app.data.model.MapState
import com.fieldcalculator.app.util.GeoCalculator
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MapViewModel : ViewModel() {

    private val _state = MutableStateFlow(MapState())
    val state: StateFlow<MapState> = _state.asStateFlow()

    /**
     * Add a point from a map tap. Handles snap-to-close and max-point guard.
     */
    fun addPoint(latLng: LatLng) {
        _state.update { current ->
            if (current.isPolygonClosed) return@update current
            if (current.points.size >= GeoCalculator.MAX_POINTS) return@update current

            // Check snap-to-close
            if (GeoCalculator.shouldSnapClose(current.points, latLng)) {
                val area = GeoCalculator.computeArea(current.points)
                val perimeter = GeoCalculator.computePerimeter(current.points)
                return@update current.copy(
                    isPolygonClosed = true,
                    areaSquareMeters = area,
                    perimeterMeters = perimeter,
                    undonePoints = emptyList()
                )
            }

            val newPoints = current.points + latLng
            val area = GeoCalculator.computeArea(newPoints)
            val perimeter = GeoCalculator.computePerimeter(newPoints)
            current.copy(
                points = newPoints,
                areaSquareMeters = area,
                perimeterMeters = perimeter,
                undonePoints = emptyList() // clear redo stack on new action
            )
        }
    }

    fun undo() {
        _state.update { current ->
            if (current.points.isEmpty()) return@update current

            val removed = current.points.last()
            val newPoints = current.points.dropLast(1)
            val area = GeoCalculator.computeArea(newPoints)
            val perimeter = GeoCalculator.computePerimeter(newPoints)

            current.copy(
                points = newPoints,
                undonePoints = listOf(removed) + current.undonePoints,
                areaSquareMeters = area,
                perimeterMeters = perimeter,
                isPolygonClosed = false
            )
        }
    }

    fun redo() {
        _state.update { current ->
            if (current.undonePoints.isEmpty()) return@update current

            val restored = current.undonePoints.first()
            val newPoints = current.points + restored
            val area = GeoCalculator.computeArea(newPoints)
            val perimeter = GeoCalculator.computePerimeter(newPoints)

            current.copy(
                points = newPoints,
                undonePoints = current.undonePoints.drop(1),
                areaSquareMeters = area,
                perimeterMeters = perimeter
            )
        }
    }

    fun clearAll() {
        _state.update {
            MapState(selectedUnit = it.selectedUnit, mapType = it.mapType)
        }
    }

    fun setAreaUnit(unit: AreaUnit) {
        _state.update { it.copy(selectedUnit = unit) }
    }

    fun cycleMapType() {
        _state.update { current ->
            val next = when (current.mapType) {
                GoogleMap.MAP_TYPE_HYBRID -> GoogleMap.MAP_TYPE_SATELLITE
                GoogleMap.MAP_TYPE_SATELLITE -> GoogleMap.MAP_TYPE_TERRAIN
                GoogleMap.MAP_TYPE_TERRAIN -> GoogleMap.MAP_TYPE_NORMAL
                else -> GoogleMap.MAP_TYPE_HYBRID
            }
            current.copy(mapType = next)
        }
    }
}
