package com.arvag.app

import android.content.Context
import org.json.JSONObject
import java.text.Normalizer
import java.util.Locale

data class Product(
    val id: Int,
    val name: String,
    val brand: String,
    val category: String,
    val quantity: String,
    val nutri: String,
    val eco: String,
    val ingredients: String,
    val allergens: String,
    val packaging: String
)

data class Place(
    val id: String,
    val name: String,
    val address: String,
    val category: String,
    val latitude: Double?,
    val longitude: Double?
) {
    val hasCoordinates: Boolean
        get() = latitude != null && longitude != null &&
            latitude.isFinite() && longitude.isFinite() &&
            latitude in -90.0..90.0 && longitude in -180.0..180.0
}

data class Catalog(val products: List<Product>, val places: List<Place>, val partners: List<String>)

fun normalized(value: String): String =
    Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT)

fun matches(query: String, vararg fields: String): Boolean {
    val haystack = normalized(fields.joinToString(" "))
    return normalized(query).split(Regex("\\s+")).all { it in haystack }
}

enum class ProductSort(val label: String) {
    NAME("Nom"), NUTRI("Nutri-Score"), ECO("Eco-Score")
}

fun filterProducts(
    products: List<Product>,
    query: String,
    category: String?,
    sort: ProductSort,
    onlyFavorites: Boolean = false,
    favorites: Set<Int> = emptySet()
): List<Product> {
    val filtered = products.filter {
        (!onlyFavorites || it.id in favorites) &&
        (category == null || it.category == category) &&
        matches(query, it.name, it.brand, it.category)
    }
    fun rank(grade: String) = if (grade in listOf("A", "B", "C", "D", "E")) grade[0].code - 'A'.code else 99
    val byName = compareBy<Product> { normalized(it.name) }.thenBy { it.id }
    return when (sort) {
        ProductSort.NAME -> filtered.sortedWith(byName)
        ProductSort.NUTRI -> filtered.sortedWith(compareBy<Product> { rank(it.nutri) }.then(byName))
        ProductSort.ECO -> filtered.sortedWith(compareBy<Product> { rank(it.eco) }.then(byName))
    }
}

fun filterPlaces(places: List<Place>, query: String, category: String?): List<Place> =
    places.filter { (category == null || it.category == category) && matches(query, it.name, it.address, it.category) }
        .sortedBy { normalized(it.name) }

class CatalogRepository(private val context: Context) {
    private fun read(file: String) = context.assets.open(file).bufferedReader().use { JSONObject(it.readText()) }
    private fun JSONObject.field(key: String) = if (isNull(key)) "" else optString(key).trim()
    private fun JSONObject.grade(key: String) = field(key).uppercase(Locale.ROOT).takeIf { it in listOf("A", "B", "C", "D", "E") } ?: "—"

    fun load(): Catalog {
        val raw = read("dataBaseProducts.json").getJSONArray("products")
        val products = buildList {
            for (i in 0 until raw.length()) {
                val row = raw.getJSONObject(i)
                add(Product(row.getInt("id"), row.field("name").ifBlank { "Produit sans nom" },
                    row.field("brands"), row.field("cat"), row.field("quantity"),
                    row.grade("nutriscore_grade"), row.grade("ecoscore_grade"), row.field("ingredients"),
                    row.field("allergens"), row.field("packaging")))
            }
        }
        val sources = listOf(
            Triple("superu.json", "lll", "Super U"),
            Triple("biocoop.json", "bbb", "Biocoop"),
            Triple("belle_iloise.json", "bbb", "Belle-Îloise"),
            Triple("ports_data.json", "ports", "Ports")
        )
        val places = buildList {
            for ((file, key, category) in sources) {
                val rows = read(file).getJSONArray(key)
                for (i in 0 until rows.length()) {
                    val row = rows.getJSONObject(i)
                    add(Place("$file:$i", row.field("Address").ifBlank { row.field("loc") },
                        row.field("loc"), category,
                        row.optDouble("lat").takeUnless { it.isNaN() }, row.optDouble("lon").takeUnless { it.isNaN() }))
                }
            }
        }
        val partnersRaw = read("partenaires.json").getJSONArray("part")
        val partners = List(partnersRaw.length()) { partnersRaw.getJSONObject(it).field("part") }.filter { it.isNotBlank() }
        return Catalog(products.distinctBy { it.id }, places, partners)
    }

    private val favorites = context.getSharedPreferences("arvag2_favorites", Context.MODE_PRIVATE)
    fun favorites(): Set<Int> = favorites.getStringSet("ids", emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
    fun saveFavorites(ids: Set<Int>) {
        favorites.edit().putStringSet("ids", ids.map { it.toString() }.toSet()).apply()
    }
}
