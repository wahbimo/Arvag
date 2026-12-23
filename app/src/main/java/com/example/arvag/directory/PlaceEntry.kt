package com.example.arvag.directory

import java.text.Normalizer
import java.util.Locale

data class PlaceEntry(
    val name: String,
    val address: String,
    val category: String,
    val latitude: Double?,
    val longitude: Double?
) {
    fun matches(query: String, selectedCategory: String?): Boolean {
        if (selectedCategory != null && selectedCategory != category) return false
        val haystack = normalize("$name $address $category")
        return normalize(query).split(Regex("\\s+")).all { it in haystack }
    }

    fun hasCoordinates(): Boolean =
        latitude != null && longitude != null &&
            latitude.isFinite() && longitude.isFinite() &&
            latitude in -90.0..90.0 && longitude in -180.0..180.0

    private fun normalize(text: String): String =
        Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .lowercase(Locale.ROOT)
}
