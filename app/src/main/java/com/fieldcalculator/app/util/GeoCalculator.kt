package com.fieldcalculator.app.util

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.SphericalUtil

object GeoCalculator {

    /** Maximum number of polygon vertices (memory guard for low-end devices). */
    const val MAX_POINTS = 500

    /** Snap-to-close threshold in meters. */
    const val SNAP_THRESHOLD_METERS = 15.0

    /**
     * Compute the spherical area of a polygon in square meters.
     * Returns 0 if fewer than 3 points.
     */
    fun computeArea(points: List<LatLng>): Double {
        if (points.size < 3) return 0.0
        return SphericalUtil.computeArea(points)
    }

    /**
     * Compute the perimeter (total edge length) of a polygon in meters.
     * The polygon is automatically closed (last point → first point).
     */
    fun computePerimeter(points: List<LatLng>): Double {
        if (points.size < 2) return 0.0
        var perimeter = 0.0
        for (i in 0 until points.size) {
            val next = (i + 1) % points.size
            perimeter += SphericalUtil.computeDistanceBetween(points[i], points[next])
        }
        return perimeter
    }

    /**
     * Check whether [candidate] is close enough to the first point to snap-close the polygon.
     */
    fun shouldSnapClose(points: List<LatLng>, candidate: LatLng): Boolean {
        if (points.size < 3) return false
        val distance = SphericalUtil.computeDistanceBetween(points.first(), candidate)
        return distance <= SNAP_THRESHOLD_METERS
    }

    /**
     * Distance between two points in meters.
     */
    fun distanceBetween(a: LatLng, b: LatLng): Double {
        return SphericalUtil.computeDistanceBetween(a, b)
    }
}
