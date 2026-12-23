package com.arvag.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArvagSmokeTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun catalogueFavoritesAndDirectory() {
        val repository = CatalogRepository(rule.activity.applicationContext)
        val data = repository.load()
        assertEquals(418, data.products.size)
        assertEquals(341, data.places.size)
        assertTrue(data.places.all { it.hasCoordinates })
        rule.onNodeWithTag("nav-catalogue").performClick()
        rule.waitUntil(20_000) {
            rule.onAllNodesWithTag("catalogue-search").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("catalogue-search").performTextInput("10 Super Moelleux")
        rule.onNodeWithText("10 Super Moelleux", substring = false).assertIsDisplayed().performClick()
        rule.onNodeWithTag("detail-favorite").performClick()
        rule.onNodeWithContentDescription("Retour").performClick()
        rule.onNodeWithTag("nav-favorites").performClick()
        rule.onNodeWithText("10 Super Moelleux", substring = false).assertIsDisplayed()
        rule.onNodeWithTag("nav-places").performClick()
        rule.onNodeWithTag("places-list").performClick()
        rule.onNodeWithTag("places-search").performTextInput("Plabennec")
        rule.onNodeWithText("SUPER U PLABENNEC", substring = false).assertIsDisplayed()
        rule.onNodeWithTag("nav-project").performClick()
        rule.onNodeWithText("Le transport maritime à la voile").assertIsDisplayed()
    }
}
