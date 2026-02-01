package com.fieldcalculator.app.ui.map

import android.Manifest
import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fieldcalculator.app.ui.components.AreaInfoPanel
import com.fieldcalculator.app.ui.components.MapActionButtons
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch

@SuppressLint("MissingPermission")
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MapScreen(
    viewModel: MapViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Camera state
    val cameraPositionState = rememberCameraPositionState()

    // Location permissions
    val locationPermissions = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    // Request permissions on first composition
    LaunchedEffect(Unit) {
        locationPermissions.launchMultiplePermissionRequest()
    }

    val hasLocationPermission = locationPermissions.allPermissionsGranted

    // Map properties
    val mapProperties = remember(state.mapType, hasLocationPermission) {
        MapProperties(
            mapType = MapType.fromValue(state.mapType),
            isMyLocationEnabled = hasLocationPermission
        )
    }

    val mapUiSettings = remember {
        MapUiSettings(
            zoomControlsEnabled = false,
            myLocationButtonEnabled = false,
            mapToolbarEnabled = false
        )
    }

    // Polygon fill and stroke colors
    val fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
    val strokeColor = MaterialTheme.colorScheme.primary

    Box(modifier = Modifier.fillMaxSize()) {
        // Google Map
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = mapProperties,
            uiSettings = mapUiSettings,
            onMapClick = { latLng ->
                viewModel.addPoint(latLng)
            }
        ) {
            val points = state.points

            // Draw polygon fill when we have 3+ points
            if (points.size >= 3) {
                Polygon(
                    points = points,
                    fillColor = fillColor,
                    strokeColor = strokeColor,
                    strokeWidth = 3f
                )
            }

            // Draw polyline when we have 2 points (not yet a polygon)
            if (points.size == 2) {
                Polyline(
                    points = points,
                    color = strokeColor,
                    width = 3f
                )
            }

            // Draw markers for each point
            points.forEachIndexed { index, point ->
                val isFirst = index == 0
                val isLast = index == points.lastIndex

                Marker(
                    state = MarkerState(position = point),
                    title = "Point ${index + 1}",
                    snippet = "%.6f, %.6f".format(point.latitude, point.longitude),
                    icon = BitmapDescriptorFactory.defaultMarker(
                        when {
                            isFirst -> BitmapDescriptorFactory.HUE_GREEN
                            isLast && !state.isPolygonClosed -> BitmapDescriptorFactory.HUE_ORANGE
                            else -> BitmapDescriptorFactory.HUE_RED
                        }
                    ),
                    // Smaller anchor for intermediate points
                    alpha = if (isFirst || isLast) 1f else 0.7f
                )
            }
        }

        // Action buttons (right side)
        MapActionButtons(
            state = state,
            onUndo = { viewModel.undo() },
            onRedo = { viewModel.redo() },
            onClear = { viewModel.clearAll() },
            onMyLocation = {
                if (hasLocationPermission) {
                    val fusedClient = LocationServices.getFusedLocationProviderClient(context)
                    fusedClient.lastLocation.addOnSuccessListener { location ->
                        location?.let {
                            scope.launch {
                                cameraPositionState.animate(
                                    CameraUpdateFactory.newLatLngZoom(
                                        LatLng(it.latitude, it.longitude),
                                        17f
                                    ),
                                    durationMs = 600
                                )
                            }
                        }
                    }
                } else {
                    locationPermissions.launchMultiplePermissionRequest()
                }
            },
            onMapType = { viewModel.cycleMapType() },
            modifier = Modifier.align(Alignment.TopEnd)
        )

        // Area info panel (bottom)
        AreaInfoPanel(
            state = state,
            onUnitSelected = { viewModel.setAreaUnit(it) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

/**
 * Convert int map type constant to compose MapType enum.
 */
private fun MapType.Companion.fromValue(value: Int): MapType {
    return when (value) {
        com.google.android.gms.maps.GoogleMap.MAP_TYPE_NORMAL -> MapType.NORMAL
        com.google.android.gms.maps.GoogleMap.MAP_TYPE_SATELLITE -> MapType.SATELLITE
        com.google.android.gms.maps.GoogleMap.MAP_TYPE_TERRAIN -> MapType.TERRAIN
        com.google.android.gms.maps.GoogleMap.MAP_TYPE_HYBRID -> MapType.HYBRID
        else -> MapType.HYBRID
    }
}
