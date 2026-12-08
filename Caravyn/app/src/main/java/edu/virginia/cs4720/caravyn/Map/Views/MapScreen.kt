package edu.virginia.cs4720.caravyn.Map.Views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.ViewAnnotation
import com.mapbox.maps.viewannotation.geometry
import com.mapbox.maps.viewannotation.viewAnnotationOptions
//import edu.virginia.cs4720.caravyn.Map.MapViewModel
import edu.virginia.cs4720.caravyn.Profile.Views.PostImage
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun MapScreen(onPostClick: (String) -> Unit, vm: MapViewModel = viewModel()) {

    val posts by vm.posts.collectAsStateWithLifecycle()
    val secondary = MaterialTheme.colorScheme.secondary

    val viewport = rememberMapViewportState {
        setCameraOptions {
            center(Point.fromLngLat(-78.5080, 38.0336))
            zoom(12.0)
            pitch(0.0)
            bearing(0.0)
        }
    }

    // Move to the newest post once
    var hasMoved by rememberSaveable { mutableStateOf(false) }

    //launch coroutine to get first post and center the map camera
    LaunchedEffect(posts) {
        val newest = posts.firstOrNull()
        if (!hasMoved && newest != null) {
            viewport.setCameraOptions {
                center(Point.fromLngLat(newest.longitude, newest.latitude))
                zoom(12.0)
            }
            hasMoved = true
        }
    }

    MapboxMap(
        modifier = Modifier.fillMaxSize(),
        mapViewportState = viewport
    ) {
        posts.forEach { post ->
            key(post.id) {
                val borderColor = if (isFromLastDay(post.created_at)) secondary else Color.White

                ViewAnnotation(
                    options = viewAnnotationOptions {
                        geometry(Point.fromLngLat(post.longitude, post.latitude))
                        allowOverlap(true)
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 56.dp, height = 90.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(borderColor)
                            .clickable { onPostClick(post.id) }
                            .padding(3.dp) // border thickness
                    ) {
                        PostImage(
                            post.media_url,
                            Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(9.dp))
                        )
                    }
                }
            }
        }
    }
}

// Handles Supabase timestamps and works with your minSdk of 24
private fun isFromLastDay(createdAt: String): Boolean {
    val match = Regex(
        """(\d{4}-\d{2}-\d{2})[T ](\d{2}:\d{2}:\d{2})(?:\.\d+)?(Z|[+-]\d{2}(?::?\d{2})?)?"""
    ).matchEntire(createdAt) ?: return false

    val (date, time, zone) = match.destructured
    // A timestamp with no time zone is treated as UTC
    val offset = if (zone.isEmpty() || zone == "Z") "+0000"
    else zone.replace(":", "").padEnd(5, '0')

    val created = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US)
        .parse("${date}T$time$offset") ?: return false

    return System.currentTimeMillis() - created.time < 24 * 60 * 60 * 1000L
}