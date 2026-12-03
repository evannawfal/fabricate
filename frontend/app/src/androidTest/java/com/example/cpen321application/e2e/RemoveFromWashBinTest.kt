package com.example.cpen321application.e2e

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.MainActivity
import com.example.cpen321application.model.ClothingCategory
import com.example.cpen321application.model.ClothingItem
import com.example.cpen321application.screens.CLOSET_ITEM_TAG
import com.example.cpen321application.screens.WASH_BIN_BADGE_TAG
import com.example.cpen321application.support.DeviceNetwork
import com.example.cpen321application.support.TesterAccount
import com.example.cpen321application.support.closeAfterTest
import com.example.cpen321application.support.closetCard
import com.example.cpen321application.support.selectCategory
import com.example.cpen321application.support.waitFor
import com.example.cpen321application.support.waitForText
import com.example.cpen321application.support.waitUntilGone
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The Remove Items from Wash Bin use case end to end (documentation/Testing.md, section 4): the app
 * signed in as the tester, against the deployed back-end. Before opening the app, each test adds a
 * top and a bottom to the tester's closet and moves them to the wash bin; they're removed afterwards.
 */
@RunWith(AndroidJUnit4::class)
class RemoveFromWashBinTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val tester = TesterAccount()
    private var app: ActivityScenario<MainActivity>? = null
    private var offline = false
    private lateinit var top: ClothingItem
    private lateinit var bottom: ClothingItem

    @Before
    fun setUp() {
        runBlocking {
            tester.setUp()
            top = tester.addItem(TEST_TOP, ClothingCategory.Top)
            bottom = tester.addItem(TEST_BOTTOM, ClothingCategory.Bottom)
            tester.closet.setClean(top.id, false)
            tester.closet.setClean(bottom.id, false)
        }
    }

    @After
    fun cleanUp() {
        if (offline) DeviceNetwork.turnOn(tester)
        app?.closeAfterTest()
        runBlocking { tester.cleanUp() }
    }

    private fun isClean(item: ClothingItem): Boolean =
        runBlocking { tester.closet.listItems() }.single { it.id == item.id }.isClean

    // Steps 1-2: the wash bin shows only the items in it, each with the wash bin badge.
    private fun openWashBin() {
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.waitFor(closetCard(TEST_BOTTOM))
        composeRule.onNode(hasText("Wash bin", substring = true)).performClick()
        composeRule.waitFor(closetCard(TEST_TOP))
        val cards = composeRule.onAllNodesWithTag(CLOSET_ITEM_TAG, useUnmergedTree = true)
        repeat(cards.fetchSemanticsNodes().size) { cards[it].assert(hasAnyDescendant(hasTestTag(WASH_BIN_BADGE_TAG))) }
    }

    // Main success scenario, from the item's details
    @Test
    fun markingAnItemClean_takesItOutOfTheWashBin() {
        openWashBin()

        // Steps 3-4
        composeRule.onNode(closetCard(TEST_TOP)).performClick()
        composeRule.onNodeWithText("In the wash bin").assertIsDisplayed()
        composeRule.onNodeWithText("Mark clean").performScrollTo().performClick()

        // Step 5
        composeRule.waitForText("Move to wash bin")
        composeRule.onNodeWithText("Clean").assertIsDisplayed()
        assertEquals(true, isClean(top))
        composeRule.onNodeWithContentDescription("Back").performScrollTo().performClick()
        composeRule.waitUntilGone(closetCard(TEST_TOP))
        composeRule.onNode(closetCard(TEST_BOTTOM)).assertIsDisplayed()
    }

    // Main success scenario, selecting several items
    @Test
    fun markingSelectedItemsClean_takesThemAllOutOfTheWashBin() {
        openWashBin()

        // Steps 3-4
        composeRule.onNodeWithText("Select").performClick()
        composeRule.onNode(closetCard(TEST_TOP)).performClick()
        composeRule.onNode(closetCard(TEST_BOTTOM)).performClick()
        composeRule.onNodeWithText("2 selected").assertIsDisplayed()
        composeRule.onNodeWithText("Mark clean").performClick()

        // Step 5
        composeRule.waitUntilGone(closetCard(TEST_TOP))
        composeRule.waitUntilGone(closetCard(TEST_BOTTOM))
        assertEquals(listOf(true, true), listOf(isClean(top), isClean(bottom)))
    }

    // Failure 2a
    @Test
    fun noItemsOfACategoryInTheWashBin_saysSo() {
        val dirtyCategories = runBlocking { tester.closet.listItems() }.filterNot { it.isClean }.map { it.category }
        val category = ClothingCategory.entries.firstOrNull { it !in dirtyCategories }
        assumeTrue("Failure 2a needs a category with nothing in the tester's wash bin", category != null)
        val label = requireNotNull(category).label

        openWashBin()
        composeRule.selectCategory(label)

        composeRule.onNodeWithText("No ${label.lowercase()} in the wash bin").assertIsDisplayed()
        composeRule.onNodeWithText("Clothes in the wash bin are left out of generated outfits.").assertIsDisplayed()
        composeRule.onAllNodesWithTag(CLOSET_ITEM_TAG).assertCountEquals(0)
    }

    // Failure 4a
    @Test
    fun noConnection_leavesTheItemInTheWashBin() {
        openWashBin()
        composeRule.onNode(closetCard(TEST_TOP)).performClick()
        DeviceNetwork.turnOff(tester)
        offline = true
        composeRule.onNodeWithText("Mark clean").performScrollTo().performClick()

        composeRule.waitForText("Couldn't mark 1 item clean", DeviceNetwork.ERROR_TIMEOUT_MS)
        composeRule.onNodeWithText(DeviceNetwork.NO_CONNECTION_MESSAGE).assertIsDisplayed()
        composeRule.onNodeWithText("OK").performClick()
        composeRule.onNodeWithText("In the wash bin").assertIsDisplayed()

        DeviceNetwork.turnOn(tester)
        offline = false
        assertEquals(false, isClean(top))
    }

    private companion object {
        const val TEST_TOP = "E2E Wash Bin Tee"
        const val TEST_BOTTOM = "E2E Wash Bin Jeans"
    }
}
