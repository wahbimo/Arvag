package com.arvag.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.maplibre.android.geometry.LatLng

@Composable
fun PlacesScreen(places: List<Place>) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    var mapMode by rememberSaveable { mutableStateOf(true) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var currentLocation by remember { mutableStateOf<LatLng?>(null) }
    var locationMessage by remember { mutableStateOf<String?>(null) }
    var mapError by remember { mutableStateOf(false) }
    var retry by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val selected = places.firstOrNull { it.id == selectedId }
    val categories = remember(places) { places.map { it.category }.distinct() }
    val visible = remember(places, query, category) { filterPlaces(places, query, category) }
    val locate = {
        locationMessage = "Recherche de votre position…"
        requestLocation(context) { loc ->
            if (loc == null) locationMessage = "Position indisponible. Vérifiez la localisation du téléphone."
            else {
                currentLocation = LatLng(loc.latitude, loc.longitude)
                selectedId = null
                mapMode = true
                locationMessage = null
            }
        }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        if (allowed) locate() else locationMessage = "Autorisation non accordée. Vous pouvez toujours parcourir les lieux."
    }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = query, onValueChange = { query = it; selectedId = null }, singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, null) }, placeholder = { Text("Ville, adresse ou enseigne") },
                trailingIcon = { if (query.isNotBlank()) IconButton(onClick = { query = ""; selectedId = null }) { Icon(Icons.Default.Close, "Effacer") } },
                modifier = Modifier.fillMaxWidth().testTag("places-search"))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = category == null, onClick = { category = null; selectedId = null }, label = { Text("Tous") })
                categories.forEach { label ->
                    FilterChip(selected = category == label, onClick = { category = label; selectedId = null }, label = { Text(label) })
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(selected = mapMode, onClick = { mapMode = true }, label = { Text("Carte") }, modifier = Modifier.testTag("places-map"))
                FilterChip(selected = !mapMode, onClick = { mapMode = false }, label = { Text("Liste") }, modifier = Modifier.testTag("places-list"))
                Spacer(Modifier.weight(1f))
                TextButton(onClick = {
                    if (context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) locate()
                    else permission.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }) { Text("Ma position") }
            }
            Text("${visible.size} lieu${if (visible.size == 1) "" else "x"} · données 2023", style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            locationMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
        if (mapMode) {
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clip(MaterialTheme.shapes.medium)) {
                key(retry) {
                    MapPanel(
                        places = visible, selected = selected, location = currentLocation,
                        onSelected = { selectedId = it.id },
                        onError = { mapError = it },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (mapError) {
                    Surface(Modifier.align(Alignment.TopCenter).padding(10.dp), shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Fond de carte indisponible. La liste reste consultable hors connexion.")
                            Row {
                                TextButton(onClick = { mapError = false; retry++ }) { Text("Réessayer") }
                                TextButton(onClick = { mapMode = false }) { Text("Voir la liste") }
                            }
                        }
                    }
                }
            }
            val attribution = openUrlAction("https://www.openstreetmap.org/copyright")
            TextButton(onClick = attribution, modifier = Modifier.padding(horizontal = 12.dp)) {
                Text("© OpenStreetMap · OpenMapTiles · OpenFreeMap", style = MaterialTheme.typography.labelSmall)
            }
            selected?.let { place ->
                PlaceCard(place, Modifier.padding(horizontal = 16.dp, vertical = 4.dp), onMap = null)
            }
        } else if (visible.isEmpty()) {
            EmptyState("Aucun lieu trouvé", "Essayez une autre recherche.", "Réinitialiser") { query = ""; category = null }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(visible, key = { it.id }) { place ->
                    PlaceCard(place, onMap = if (place.hasCoordinates) {
                        { selectedId = place.id; mapMode = true }
                    } else null)
                }
            }
        }
    }
}

@Composable
private fun PlaceCard(place: Place, modifier: Modifier = Modifier, onMap: (() -> Unit)?) {
    val external = openUrlAction("https://www.openstreetmap.org/?mlat=${place.latitude}&mlon=${place.longitude}#map=16/${place.latitude}/${place.longitude}")
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(place.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(place.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (place.address.isNotBlank()) Text(place.address, style = MaterialTheme.typography.bodyMedium)
            if (place.hasCoordinates) Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (onMap != null) OutlinedButton(onClick = onMap) { Text("Sur la carte") }
                TextButton(onClick = external) { Text("Ouvrir OpenStreetMap") }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun requestLocation(context: Context, callback: (Location?) -> Unit) {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return callback(null)
    try {
        val providers = manager.getProviders(true)
        val last = providers.mapNotNull { provider -> runCatching { manager.getLastKnownLocation(provider) }.getOrNull() }
            .maxByOrNull { it.time }
        if (last != null && System.currentTimeMillis() - last.time < 120_000L) return callback(last)
        val provider = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER).firstOrNull { it in providers }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && provider != null) {
            manager.getCurrentLocation(provider, null, context.mainExecutor) { callback(it ?: last) }
        } else callback(last)
    } catch (_: Exception) { callback(null) }
}
