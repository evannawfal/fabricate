package com.example.cpen321application.e2e

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.MainActivity
import com.example.cpen321application.model.ClothingCategory
import com.example.cpen321application.screens.CLOSET_ITEM_TAG
import com.example.cpen321application.support.DeviceNetwork
import com.example.cpen321application.support.TesterAccount
import com.example.cpen321application.support.closeAfterTest
import com.example.cpen321application.support.closetCard
import com.example.cpen321application.support.selectCategory
import com.example.cpen321application.support.waitFor
import com.example.cpen321application.support.waitForText
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The Browse Items use case end to end (documentation/Testing.md, section 4): the app signed in as
 * the tester, against the deployed back-end. Before opening the app, each test adds a top and then
 * a bottom to the tester's closet, so they are its two newest items; they're removed afterwards.
 */
@RunWith(AndroidJUnit4::class)
class BrowseClosetTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val tester = TesterAccount()
    private var app: ActivityScenario<MainActivity>? = null
    private var offline = false

    @Before
    fun setUp() {
        runBlocking {
            tester.setUp()
            tester.addItem(TEST_TOP, ClothingCategory.Top)
            tester.addItem(TEST_BOTTOM, ClothingCategory.Bottom)
        }
    }

    @After
    fun cleanUp() {
        if (offline) DeviceNetwork.turnOn(tester)
        app?.closeAfterTest()
        runBlocking { tester.cleanUp() }
    }

    // Step 1. The app is opened only now, so the closet it loads has the test's items.
    private fun openCloset() {
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.waitForText("My Closet")
        composeRule.onNodeWithText("Closet").performClick()
    }

    private fun waitForTestItems() = composeRule.waitFor(closetCard(TEST_BOTTOM))

    private fun assertFirstCards(vararg names: String) {
        val cards = composeRule.onAllNodesWithTag(CLOSET_ITEM_TAG)
        names.forEachIndexed { index, name -> cards[index].assert(hasText(name)) }
    }

    private fun assertNoCard(name: String) =
        composeRule.onAllNodes(closetCard(name)).assertCountEquals(0)

    // Main success scenario
    @Test
    fun closet_showsNewestItemsFirstAndFiltersThemByCategory() {
        openCloset()

        // Step 2: newest first, with the category filter above.
        waitForTestItems()
        assertFirstCards(TEST_BOTTOM, TEST_TOP)
        listOf("All", ClothingCategory.Top.label, ClothingCategory.Bottom.label).forEach {
            composeRule.onNodeWithText(it).assertIsDisplayed()
        }

        // Steps 3-4: each category shows only its own items.
        composeRule.selectCategory(ClothingCategory.Top.label)
        assertFirstCards(TEST_TOP)
        assertNoCard(TEST_BOTTOM)

        composeRule.selectCategory(ClothingCategory.Bottom.label)
        assertFirstCards(TEST_BOTTOM)
        assertNoCard(TEST_TOP)

        composeRule.selectCategory("All")
        assertFirstCards(TEST_BOTTOM, TEST_TOP)
    }

    // Failure 2a
    @Test
    fun closetThatCantLoad_canBeLoadedAgainOnceOnline() {
        DeviceNetwork.turnOff(tester)
        offline = true

        openCloset()
        composeRule.waitForText("Couldn't load your closet", DeviceNetwork.ERROR_TIMEOUT_MS)
        composeRule.onNodeWithText(DeviceNetwork.NO_CONNECTION_MESSAGE).assertIsDisplayed()

        DeviceNetwork.turnOn(tester)
        offline = false
        composeRule.onNodeWithText("Try again").performClick()
        waitForTestItems()
        assertFirstCards(TEST_BOTTOM, TEST_TOP)
    }

    // Failure 4a
    @Test
    fun categoryWithNoItems_saysSoAndSuggestsAnother() {
        val usedCategories = runBlocking { tester.closet.listItems() }.map { it.category }.toSet()
        val emptyCategory = ClothingCategory.entries.firstOrNull { it !in usedCategories }
        assumeTrue("Failure 4a needs a category with nothing in the tester's closet", emptyCategory != null)
        val label = requireNotNull(emptyCategory).label

        openCloset()
        waitForTestItems()
        composeRule.selectCategory(label)

        composeRule.onNodeWithText("No ${label.lowercase()} yet").assertIsDisplayed()
        composeRule.onNodeWithText("Try another category.").assertIsDisplayed()
        composeRule.onAllNodesWithTag(CLOSET_ITEM_TAG).assertCountEquals(0)
    }

    private companion object {
        const val TEST_TOP = "E2E Browse Tee"
        const val TEST_BOTTOM = "E2E Browse Jeans"
    }
}
