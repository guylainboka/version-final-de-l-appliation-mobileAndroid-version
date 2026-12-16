package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class GeoResult(
    val latitude: Double,
    val longitude: Double,
    val address: String
)

object LocationHelper {
    @SuppressLint("MissingPermission")
    suspend fun getBestLastLocationAndAddress(context: Context): GeoResult? =
        withContext(Dispatchers.IO) {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return@withContext null

            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )
            var best: Location? = null
            for (provider in providers) {
                runCatching {
                    if (lm.isProviderEnabled(provider)) {
                        val loc = lm.getLastKnownLocation(provider)
                        if (loc != null && (best == null || loc.accuracy < best!!.accuracy)) {
                            best = loc
                        }
                    }
                }
            }
            val location = best ?: return@withContext null
            val addr = reverseGeocode(context, location.latitude, location.longitude)
                ?: String.format(Locale.US, "%.5f, %.5f", location.latitude, location.longitude)
            GeoResult(location.latitude, location.longitude, addr)
        }

    @Suppress("DEPRECATION")
    private fun reverseGeocode(context: Context, lat: Double, lng: Double): String? {
        return try {
            if (!Geocoder.isPresent()) return null
            val geocoder = Geocoder(context, Locale.FRANCE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                var resolved: String? = null
                val latch = java.util.concurrent.CountDownLatch(1)
                geocoder.getFromLocation(lat, lng, 1) { list ->
                    val addr = list.firstOrNull()
                    if (addr != null) {
                        resolved = listOfNotNull(
                            addr.thoroughfare,
                            addr.subLocality,
                            addr.locality
                        ).distinct().joinToString(", ").ifBlank { addr.getAddressLine(0) }
                    }
                    latch.countDown()
                }
                latch.await(2, java.util.concurrent.TimeUnit.SECONDS)
                resolved
            } else {
                val addr = geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
                if (addr != null) {
                    listOfNotNull(
                        addr.thoroughfare,
                        addr.subLocality,
                        addr.locality
                    ).distinct().joinToString(", ").ifBlank { addr.getAddressLine(0) }
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }
}
