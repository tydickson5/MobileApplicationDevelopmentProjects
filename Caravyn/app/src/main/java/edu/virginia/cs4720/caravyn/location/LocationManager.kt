package edu.virginia.cs4720.caravyn.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

fun hasLocationPermission(context: Context): Boolean =
    LOCATION_PERMISSIONS.any {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

@SuppressLint("MissingPermission") // only call after hasLocationPermission is true
fun fetchLocation(context: Context, onResult: (Pair<Double, Double>?) -> Unit) {
    val client = LocationServices.getFusedLocationProviderClient(context)

    fun fallbackToLastKnown() {
        client.lastLocation
            .addOnSuccessListener { last ->
                Log.d("Location", "lastLocation = $last")
                onResult(last?.let { it.latitude to it.longitude })
            }
            .addOnFailureListener {
                Log.e("Location", "lastLocation failed", it)
                onResult(null)
            }
    }

    client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
        .addOnSuccessListener { loc ->
            Log.d("Location", "getCurrentLocation = $loc")
            if (loc != null) onResult(loc.latitude to loc.longitude) else fallbackToLastKnown()
        }
        .addOnFailureListener {
            Log.e("Location", "getCurrentLocation failed", it)
            fallbackToLastKnown()
        }
}