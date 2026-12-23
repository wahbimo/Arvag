package com.example.arvag.directory

import org.junit.Assert.*
import org.junit.Test

class PlaceEntryTest {
    private val place = PlaceEntry("Belle-Îloise", "Quimper 29000", "Commerce", 47.99, -4.1)

    @Test fun matchesIgnoringAccentsAndCase() {
        assertTrue(place.matches("belle-iloise QUIMPER", null))
        assertTrue(place.matches("29000", "Commerce"))
        assertTrue(place.matches("", null))
        assertFalse(place.matches("Brest", null))
        assertFalse(place.matches("Quimper", "Ports"))
    }

    @Test fun validatesCoordinates() {
        assertTrue(place.hasCoordinates())
        assertFalse(place.copy(latitude = 91.0).hasCoordinates())
        assertFalse(place.copy(longitude = null).hasCoordinates())
        assertFalse(place.copy(latitude = Double.NaN).hasCoordinates())
    }
}
