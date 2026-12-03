package com.example.cpen321application.e2e

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.MainActivity
import com.example.cpen321application.model.ClothingCategory
import com.example.cpen321application.model.ClothingItem
import com.example.cpen321application.support.DeviceNetwork
import com.example.cpen321application.support.TesterAccount
import com.example.cpen321application.support.closeAfterTest
import com.example.cpen321application.support.closetCard
import com.example.cpen321application.support.waitFor
import com.example.cpen321application.support.waitForText
import com.example.cpen321application.support.waitForWashBinBadge
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The Add Items in Wash Bin use case end to end (documentation/Testing.md, section 4): the app
 * signed in as the tester, against the deployed back-end. Before opening the app, each test adds a
 * clean top and bottom to the tester's closet, and removes them afterwards.
 */
@RunWith(AndroidJUnit4::class)
class AddToWashBinTest {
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

    private fun dirtyItemCount(): Int = runBlocking { tester.closet.listItems() }.count { !it.isClean }

    // Step 1
    private fun openCloset() {
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.waitFor(closetCard(TEST_BOTTOM))
    }

    // Steps 2-3 from the item's details
    private fun openTopAndMoveItToTheWashBin() {
        openCloset()
        composeRule.onNode(closetCard(TEST_TOP)).performClick()
        composeRule.onNodeWithText("Clean").assertIsDisplayed()
        composeRule.onNodeWithText("Move to wash bin").performScrollTo().performClick()
    }

    // Main success scenario, from the item's details
    @Test
    fun movingAnItemToTheWashBin_marksItAndLeavesItOutOfOutfits() {
        openTopAndMoveItToTheWashBin()

        // Step 4
        composeRule.waitForText("Mark clean")
        composeRule.onNodeWithText("In the wash bin").assertIsDisplayed()
        composeRule.onNodeWithText("Left out of generated outfits until it's clean.").assertIsDisplayed()
        assertEquals(false, isClean(top))

        // Step 5
        composeRule.onNodeWithContentDescription("Back").performScrollTo().performClick()
        composeRule.waitForWashBinBadge(TEST_TOP, inWashBin = true)
        composeRule.waitForWashBinBadge(TEST_BOTTOM, inWashBin = false)
        composeRule.onNodeWithText("Wash bin (${dirtyItemCount()})").assertIsDisplayed()
    }

    // Main success scenario, selecting several items
    @Test
    fun movingSelectedItemsToTheWashBin_marksThemAll() {
        openCloset()

        // Steps 2-3
        composeRule.onNodeWithText("Select").performClick()
        composeRule.onNodeWithText("Tap items to select").assertIsDisplayed()
        composeRule.onNode(closetCard(TEST_TOP)).performClick()
        composeRule.onNode(closetCard(TEST_BOTTOM)).performClick()
        composeRule.onNodeWithText("2 selected").assertIsDisplayed()
        composeRule.onNodeWithText("Move to wash bin").performClick()

        // Steps 4-5
        composeRule.waitForWashBinBadge(TEST_TOP, inWashBin = true)
        composeRule.waitForWashBinBadge(TEST_BOTTOM, inWashBin = true)
        composeRule.waitForText("Select")
        assertEquals(listOf(false, false), listOf(isClean(top), isClean(bottom)))
        composeRule.onNodeWithText("Wash bin (${dirtyItemCount()})").assertIsDisplayed()
    }

    // Failure 3a
    @Test
    fun noConnection_leavesTheItemClean() {
        openCloset()
        composeRule.onNode(closetCard(TEST_TOP)).performClick()
        DeviceNetwork.turnOff(tester)
        offline = true
        composeRule.onNodeWithText("Move to wash bin").performScrollTo().performClick()

        composeRule.waitForText("Couldn't move 1 item to the wash bin", DeviceNetwork.ERROR_TIMEOUT_MS)
        composeRule.onNodeWithText(DeviceNetwork.NO_CONNECTION_MESSAGE).assertIsDisplayed()
        composeRule.onNodeWithText("OK").performClick()
        composeRule.onNodeWithText("Clean").assertIsDisplayed()
        composeRule.onNodeWithText("Move to wash bin").assertIsDisplayed()

        DeviceNetwork.turnOn(tester)
        offline = false
        assertEquals(true, isClean(top))
    }

    private companion object {
        const val TEST_TOP = "E2E Wash Tee"
        const val TEST_BOTTOM = "E2E Wash Jeans"
    }
}
