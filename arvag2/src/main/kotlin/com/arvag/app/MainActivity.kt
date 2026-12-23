package com.arvag.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = CatalogRepository(applicationContext)
        setContent { ArvagTheme { ArvagApp(repository) } }
    }
}

enum class Tab(val title: String, val tag: String, val icon: ImageVector) {
    HOME("Accueil", "home", Icons.Default.Home),
    CATALOGUE("Catalogue", "catalogue", Icons.Default.Search),
    PLACES("Carte", "places", Icons.Default.Place),
    FAVORITES("Favoris", "favorites", Icons.Default.Favorite),
    PROJECT("Projet", "project", Icons.Default.Info)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArvagApp(repository: CatalogRepository) {
    var reload by remember { mutableIntStateOf(0) }
    val result by produceState<Result<Catalog>?>(null, repository, reload) {
        value = null
        value = withContext(Dispatchers.IO) { runCatching { repository.load() } }
    }
    var tabName by rememberSaveable { mutableStateOf(Tab.HOME.name) }
    val tab = Tab.valueOf(tabName)
    var productId by rememberSaveable { mutableStateOf<Int?>(null) }
    var favorites by remember { mutableStateOf(repository.favorites()) }
    val toggle: (Int) -> Unit = { id ->
        favorites = if (id in favorites) favorites - id else favorites + id
        repository.saveFavorites(favorites)
    }
    val clear: () -> Unit = { favorites = emptySet(); repository.saveFavorites(favorites) }
    BackHandler(enabled = productId != null || tab != Tab.HOME) {
        if (productId != null) productId = null else tabName = Tab.HOME.name
    }
    val catalog = result?.getOrNull()
    val product = catalog?.products?.firstOrNull { it.id == productId }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (product != null) "Fiche produit" else if (tab == Tab.HOME) "arvag" else tab.title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (product != null) IconButton(onClick = { productId = null }) {
                        Icon(Icons.Default.ArrowBack, "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            if (product == null) NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Tab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tabName = item.name; productId = null },
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(item.title) },
                        modifier = Modifier.testTag("nav-${item.tag}")
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                result == null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                catalog == null -> Column(Modifier.align(Alignment.Center).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Impossible de charger le catalogue.")
                    Button(onClick = { reload++ }) { Text("Réessayer") }
                }
                product != null -> ProductDetail(product, product.id in favorites, toggle)
                else -> when (tab) {
                    Tab.HOME -> HomeScreen(catalog, onNavigate = { tabName = it.name })
                    Tab.CATALOGUE -> CatalogueScreen(catalog.products, favorites, toggle, { productId = it })
                    Tab.PLACES -> PlacesScreen(catalog.places)
                    Tab.FAVORITES -> FavoritesScreen(catalog.products, favorites, toggle, clear, { productId = it }, { tabName = Tab.CATALOGUE.name })
                    Tab.PROJECT -> ProjectScreen(catalog.partners)
                }
            }
        }
    }
}

@Composable
fun openUrlAction(url: String): () -> Unit {
    val context = LocalContext.current
    return {
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        catch (_: Exception) { Toast.makeText(context, "Aucun navigateur disponible.", Toast.LENGTH_SHORT).show() }
    }
}
