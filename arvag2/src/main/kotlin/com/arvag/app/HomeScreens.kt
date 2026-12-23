package com.arvag.app

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun HomeScreen(catalog: Catalog, onNavigate: (Tab) -> Unit) {
    val site = openUrlAction("https://www.arvag.org/")
    val contact = openUrlAction("https://www.arvag.org/contact/")
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = Ocean, contentColor = Color.White)) {
            Image(painterResource(R.drawable.boat2), "Visuel du voilier Arvag", Modifier.fillMaxWidth().height(208.dp), contentScale = ContentScale.Crop)
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Des produits, une autre façon de les acheminer.", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Découvrez le catalogue et les commerces du projet de transport maritime Arvag.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFDCEEE8))
                Button(onClick = { onNavigate(Tab.CATALOGUE) }, colors = ButtonDefaults.buttonColors(containerColor = Seafoam, contentColor = Ocean)) {
                    Text("Explorer le catalogue")
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HomeMetric(catalog.products.size.toString(), "Produits", Modifier.weight(1f)) { onNavigate(Tab.CATALOGUE) }
            HomeMetric(catalog.places.size.toString(), "Lieux", Modifier.weight(1f)) { onNavigate(Tab.PLACES) }
        }
        Card(onClick = { onNavigate(Tab.PLACES) }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Default.Place, null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary)
                Column(Modifier.weight(1f)) {
                    Text("Explorez la côte", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Commerces et ports sur une carte interactive.", style = MaterialTheme.typography.bodyMedium)
                }
                Icon(Icons.Default.ArrowForward, null)
            }
        }
        Text("Le projet Arvag", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Le projet initial vise à rapprocher les marchandises des consommateurs grâce au transport par voilier sur la façade atlantique.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = site, modifier = Modifier.weight(1f)) { Text("Site web") }
            OutlinedButton(onClick = contact, modifier = Modifier.weight(1f)) { Text("Contact") }
        }
        Text("Les données du catalogue et des lieux proviennent du prototype de 2023.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun HomeMetric(value: String, label: String, modifier: Modifier, action: () -> Unit) {
    Card(onClick = action, modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun ProjectScreen(partners: List<String>) {
    val site = openUrlAction("https://www.arvag.org/")
    var video by remember { mutableStateOf(false) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Image(painterResource(R.drawable.arvag_voilier), "Illustration du voilier", Modifier.fillMaxWidth().height(220.dp).clip(MaterialTheme.shapes.large), contentScale = ContentScale.Crop)
        }
        item {
            Text("Le transport maritime à la voile", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Historiquement, Arvag propose d’acheminer des marchandises sur le littoral de la façade atlantique, entre Bordeaux et Brest. Retrouvez les produits et les acteurs répertoriés dans le POC de 2023.")
            Spacer(Modifier.height(12.dp))
            Button(onClick = site, modifier = Modifier.fillMaxWidth()) { Text("En savoir plus") }
        }
        item {
            OutlinedButton(onClick = { video = !video }, modifier = Modifier.fillMaxWidth()) { Text(if (video) "Fermer la vidéo" else "Voir la vidéo du projet") }
            if (video) ProjectVideo()
        }
        item {
            Text("Partenaires répertoriés en 2023", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Liste historique : les partenariats actuels sont à confirmer.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(partners) { name ->
            Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(36.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                        Text(name.firstOrNull()?.uppercase() ?: "–", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(name, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun ProjectVideo() {
    val context = LocalContext.current
    val player = remember {
        VideoView(context).apply {
            val controls = MediaController(context)
            controls.setAnchorView(this)
            setMediaController(controls)
            setVideoURI(Uri.parse("android.resource://${context.packageName}/${R.raw.video}"))
            setOnPreparedListener { seekTo(1) }
        }
    }
    DisposableEffect(player) { onDispose { player.stopPlayback() } }
    AndroidView(factory = { player }, modifier = Modifier.fillMaxWidth().height(230.dp))
}
