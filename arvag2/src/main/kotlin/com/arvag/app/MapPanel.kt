package com.arvag.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory.*
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

// Public OpenFreeMap tiles, no credentials. Override this one endpoint for
// self-hosting or another MapLibre-compatible service without changing the UI.
private const val STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"
private const val SOURCE_ID = "arvag-places"
private const val LAYER_ID = "arvag-places-layer"
private const val LOCATION_SOURCE = "arvag-location"
private const val LOCATION_LAYER = "arvag-location-layer"

private fun features(places: List<Place>): FeatureCollection = FeatureCollection.fromFeatures(
    places.filter { it.hasCoordinates }.map {
        Feature.fromGeometry(Point.fromLngLat(it.longitude!!, it.latitude!!)).apply {
            addStringProperty("id", it.id)
        }
    }
)

private fun locationFeature(location: LatLng?): FeatureCollection = FeatureCollection.fromFeatures(
    if (location == null) emptyList() else listOf(Feature.fromGeometry(Point.fromLngLat(location.longitude, location.latitude)))
)

@Composable
fun MapPanel(places: List<Place>, selected: Place?, location: LatLng?, onSelected: (Place) -> Unit,
             onError: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val latestPlaces by rememberUpdatedState(places)
    val latestSelected by rememberUpdatedState(onSelected)
    val latestError by rememberUpdatedState(onError)
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    var loadedStyle by remember { mutableStateOf<Style?>(null) }
    var loading by remember { mutableStateOf(true) }

    val view = remember(context) {
        MapLibre.getInstance(context.applicationContext)
        MapView(context).apply { onCreate(null) }
    }

    DisposableEffect(view, lifecycle) {
        var started = false
        var resumed = false
        var disposed = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> if (!started) { view.onStart(); started = true }
                Lifecycle.Event.ON_RESUME -> if (!resumed) { view.onResume(); resumed = true }
                Lifecycle.Event.ON_PAUSE -> if (resumed) { view.onPause(); resumed = false }
                Lifecycle.Event.ON_STOP -> if (started) { view.onStop(); started = false }
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        view.addOnDidFailLoadingMapListener {
            if (!disposed) { loading = false; latestError(true) }
        }
        view.getMapAsync { ready ->
            if (!disposed) {
                map = ready
                ready.cameraPosition = CameraPosition.Builder().target(LatLng(47.2, -2.6)).zoom(6.6).build()
                ready.setStyle(Style.Builder().fromUri(STYLE_URL)) { style ->
                    if (!disposed) {
                        style.addSource(GeoJsonSource(SOURCE_ID, features(latestPlaces)))
                        style.addLayer(CircleLayer(LAYER_ID, SOURCE_ID).withProperties(
                            circleColor("#0A4B45"), circleRadius(7f),
                            circleStrokeColor("#FFFFFF"), circleStrokeWidth(1.7f)
                        ))
                        style.addSource(GeoJsonSource(LOCATION_SOURCE, locationFeature(location)))
                        style.addLayer(CircleLayer(LOCATION_LAYER, LOCATION_SOURCE).withProperties(
                            circleColor("#267BE8"), circleRadius(10f),
                            circleStrokeColor("#FFFFFF"), circleStrokeWidth(2.5f)
                        ))
                        loadedStyle = style
                        loading = false
                        latestError(false)
                    }
                }
                ready.addOnMapClickListener { point ->
                    val hits = ready.queryRenderedFeatures(ready.projection.toScreenLocation(point), LAYER_ID)
                    val id = hits.firstOrNull()?.getStringProperty("id")
                    val place = latestPlaces.firstOrNull { it.id == id }
                    if (place != null) { latestSelected(place); true } else false
                }
            }
        }
        onDispose {
            disposed = true
            lifecycle.removeObserver(observer)
            if (resumed) view.onPause()
            if (started) view.onStop()
            view.onDestroy()
        }
    }

    LaunchedEffect(loadedStyle, places) {
        loadedStyle?.getSourceAs<GeoJsonSource>(SOURCE_ID)?.setGeoJson(features(places))
    }
    LaunchedEffect(map, selected) {
        val p = selected
        if (p != null && p.hasCoordinates) map?.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(p.latitude!!, p.longitude!!), 14.0))
    }
    LaunchedEffect(loadedStyle, location) {
        loadedStyle?.getSourceAs<GeoJsonSource>(LOCATION_SOURCE)?.setGeoJson(locationFeature(location))
    }
    LaunchedEffect(map, location) {
        if (location != null) map?.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 12.0))
    }
    Box(modifier) {
        AndroidView(factory = { view }, modifier = Modifier.fillMaxSize())
        if (loading) CircularProgressIndicator(Modifier.align(Alignment.Center))
    }
}
