package com.arvag.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ProductPhoto(product: Product, modifier: Modifier = Modifier, detail: Boolean = false) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(null, product.id, detail) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val path = "imagesDB/image${product.id}.jpg"
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.assets.open(path).use { BitmapFactory.decodeStream(it, null, bounds) }
                val limit = if (detail) 1100 else 420
                var sample = 1
                while (maxOf(bounds.outWidth, bounds.outHeight) / sample > limit * 2) sample *= 2
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                context.assets.open(path).use { BitmapFactory.decodeStream(it, null, options) }
            }.getOrNull()
        }
    }
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
        bitmap?.let {
            Image(it.asImageBitmap(), product.name, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        } ?: Text("Photo indisponible", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun Score(label: String, grade: String, modifier: Modifier = Modifier) {
    val gradeColor = when (grade) {
        "A" -> Color(0xFF167447)
        "B" -> Color(0xFF427A24)
        "C" -> Color(0xFFA07504)
        "D" -> Color(0xFFB05B18)
        "E" -> Color(0xFFAD3439)
        else -> Color(0xFF666C67)
    }
    Row(modifier.clip(MaterialTheme.shapes.small).background(gradeColor.copy(alpha = 0.13f))
        .padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.width(4.dp))
        Box(Modifier.size(24.dp).clip(MaterialTheme.shapes.small).background(gradeColor), contentAlignment = Alignment.Center) {
            Text(grade, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            if (isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
            tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun ProductTile(product: Product, favorite: Boolean, toggle: (Int) -> Unit, detail: (Int) -> Unit) {
    Card(onClick = { detail(product.id) }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Box {
            ProductPhoto(product, Modifier.fillMaxWidth().aspectRatio(1.35f))
            Surface(Modifier.align(Alignment.TopEnd).padding(5.dp), shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface) {
                FavoriteButton(favorite, { toggle(product.id) })
            }
        }
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(product.brand.ifBlank { "Arvag" }, style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(product.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (product.quantity.isNotBlank()) Text(product.quantity, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Score("Nutri", product.nutri)
                Score("Eco", product.eco)
            }
        }
    }
}

@Composable
fun CatalogueScreen(products: List<Product>, favorites: Set<Int>, toggle: (Int) -> Unit, detail: (Int) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    var sortName by rememberSaveable { mutableStateOf(ProductSort.NAME.name) }
    var onlyFav by rememberSaveable { mutableStateOf(false) }
    val categories = remember(products) { products.map { it.category }.filter { it.isNotBlank() }.distinct().sorted() }
    val visible = remember(products, query, category, sortName, onlyFav, favorites) {
        filterProducts(products, query, category, ProductSort.valueOf(sortName), onlyFav, favorites)
    }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Découvrez les produits", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = query, onValueChange = { query = it }, singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, null) }, placeholder = { Text("Produit, marque…") },
                trailingIcon = { if (query.isNotBlank()) IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, "Effacer") } },
                modifier = Modifier.fillMaxWidth().testTag("catalogue-search")
            )
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = category == null, onClick = { category = null }, label = { Text("Tout") })
                categories.forEach { label -> FilterChip(selected = category == label, onClick = { category = label }, label = { Text(label) }) }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                ProductSort.entries.forEach { sort ->
                    FilterChip(selected = sortName == sort.name, onClick = { sortName = sort.name }, label = { Text(sort.label) })
                }
                FilterChip(selected = onlyFav, onClick = { onlyFav = !onlyFav }, label = { Text("Favoris") })
            }
            Text("${visible.size} produit${if (visible.size == 1) "" else "s"} · catalogue historique 2023",
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (visible.isEmpty()) EmptyState("Aucun produit trouvé", "Modifiez la recherche ou les filtres.", "Réinitialiser") {
            query = ""; category = null; onlyFav = false; sortName = ProductSort.NAME.name
        } else ProductGrid(visible, favorites, toggle, detail, Modifier.weight(1f))
    }
}

@Composable
fun ProductGrid(products: List<Product>, favorites: Set<Int>, toggle: (Int) -> Unit, detail: (Int) -> Unit, modifier: Modifier = Modifier) {
    LazyVerticalGrid(columns = GridCells.Adaptive(164.dp), modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(products, key = { it.id }) { p -> ProductTile(p, p.id in favorites, toggle, detail) }
    }
}

@Composable
fun FavoritesScreen(products: List<Product>, favorites: Set<Int>, toggle: (Int) -> Unit, clear: () -> Unit,
                    detail: (Int) -> Unit, catalogue: () -> Unit) {
    var confirmation by rememberSaveable { mutableStateOf(false) }
    val selected = remember(products, favorites) { filterProducts(products, "", null, ProductSort.NAME, true, favorites) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Mes favoris", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${selected.size} produit${if (selected.size == 1) "" else "s"} enregistré${if (selected.size == 1) "" else "s"}", style = MaterialTheme.typography.bodySmall)
            }
            if (selected.isNotEmpty()) TextButton(onClick = { confirmation = true }) { Text("Tout vider") }
        }
        if (selected.isEmpty()) EmptyState("Aucun favori", "Enregistrez vos produits préférés depuis le catalogue.", "Voir le catalogue", catalogue)
        else ProductGrid(selected, favorites, toggle, detail, Modifier.weight(1f))
    }
    if (confirmation) AlertDialog(
        onDismissRequest = { confirmation = false }, title = { Text("Vider les favoris ?") },
        text = { Text("Tous les produits enregistrés seront retirés de vos favoris.") },
        confirmButton = { TextButton(onClick = { clear(); confirmation = false }) { Text("Vider") } },
        dismissButton = { TextButton(onClick = { confirmation = false }) { Text("Annuler") } }
    )
}

@Composable
fun EmptyState(title: String, subtitle: String, button: String, action: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedButton(onClick = action) { Text(button) }
    }
}

@Composable
fun ProductDetail(product: Product, favorite: Boolean, toggle: (Int) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        ProductPhoto(product, Modifier.fillMaxWidth().height(260.dp).clip(MaterialTheme.shapes.large), detail = true)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(product.brand, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(product.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(listOf(product.category, product.quantity).filter { it.isNotBlank() }.joinToString(" · "), style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Score("Nutri-Score", product.nutri)
                Score("Eco-Score", product.eco)
            }
        }
        Button(onClick = { toggle(product.id) }, modifier = Modifier.fillMaxWidth().testTag("detail-favorite")) {
            Icon(if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null)
            Spacer(Modifier.width(8.dp))
            Text(if (favorite) "Retirer des favoris" else "Ajouter aux favoris")
        }
        DetailSection("Ingrédients", product.ingredients)
        DetailSection("Allergènes", product.allergens)
        DetailSection("Conditionnement", product.packaging)
        Text("Informations du catalogue 2023. Vérifiez l’étiquette actuelle du produit, en particulier en cas d’allergie.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DetailSection(title: String, value: String) {
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(value.ifBlank { "Non renseigné" }, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
