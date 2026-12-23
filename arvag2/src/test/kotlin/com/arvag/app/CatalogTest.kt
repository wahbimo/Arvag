package com.arvag.app

import org.junit.Assert.*
import org.junit.Test

class CatalogTest {
    private val a = Product(1, "Pâté Breton", "Belle-Îloise", "Épicerie", "100 g", "B", "A", "", "", "")
    private val b = a.copy(id = 2, name = "Biscuits", nutri = "—", eco = "E")
    private val c = a.copy(id = 3, name = "Galettes", nutri = "A", eco = "C")

    @Test fun accentInsensitiveSearch() {
        assertTrue(matches("pate ILOISE", a.name, a.brand, a.category))
        assertFalse(matches("pate Brest", a.name, a.brand))
    }

    @Test fun sortingPlacesUnknownScoresLast() {
        assertEquals(listOf(3, 1, 2), filterProducts(listOf(b, a, c), "", null, ProductSort.NUTRI).map { it.id })
        assertEquals(listOf(1, 3, 2), filterProducts(listOf(b, a, c), "", null, ProductSort.ECO).map { it.id })
    }

    @Test fun favoritesAndCategoryFilters() {
        assertEquals(listOf(2), filterProducts(listOf(a, b, c), "biscuits", "Épicerie", ProductSort.NAME, true, setOf(2)).map { it.id })
        assertTrue(filterProducts(listOf(a), "", "Ports", ProductSort.NAME).isEmpty())
    }

    @Test fun placeSearchAndCoordinateValidation() {
        val place = Place("1", "Belle-Îloise", "Quimper 29000", "Commerce", 47.99, -4.1)
        assertTrue(place.hasCoordinates)
        assertFalse(place.copy(latitude = 91.0).hasCoordinates)
        assertFalse(place.copy(longitude = null).hasCoordinates)
        assertFalse(place.copy(latitude = Double.NaN).hasCoordinates)
        assertEquals(listOf(place), filterPlaces(listOf(place), "QUIMPER iloise", "Commerce"))
    }
}
