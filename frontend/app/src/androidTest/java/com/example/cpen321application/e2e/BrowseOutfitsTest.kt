package com.example.cpen321application.e2e

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.MainActivity
import com.example.cpen321application.model.ClothingCategory
import com.example.cpen321application.model.ClothingItem
import com.example.cpen321application.model.Outfit
import com.example.cpen321application.screens.OUTFIT_CARD_TAG
import com.example.cpen321application.screens.OUTFIT_ITEM_CHOICE_TAG
import com.example.cpen321application.screens.OUTFIT_NAME_FIELD_TAG
import com.example.cpen321application.screens.SAVE_OUTFIT_BUTTON_TAG
import com.example.cpen321application.support.DeviceNetwork
import com.example.cpen321application.support.TesterAccount
import com.example.cpen321application.support.closeAfterTest
import com.example.cpen321application.support.closetCard
import com.example.cpen321application.support.waitFor
import com.example.cpen321application.support.waitForText
import com.example.cpen321application.support.waitUntilGone
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The Browse Past Outfits use case end to end (documentation/Testing.md, section 4): the app signed
 * in as the tester, against the deployed back-end. Before opening the app, each test adds a top
 * and two bottoms to the tester's closet and saves an outfit of the top and the first bottom, so
 * it's the tester's newest outfit; afterwards it removes them all.
 */
@RunWith(AndroidJUnit4::class)
class BrowseOutfitsTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val tester = TesterAccount()
    private var app: ActivityScenario<MainActivity>? = null
    private var offline = false
    private lateinit var top: ClothingItem
    private lateinit var bottom: ClothingItem
    private lateinit var otherBottom: ClothingItem
    private lateinit var outfit: Outfit

    @Before
    fun setUp() {
        runBlocking {
            tester.setUp()
            top = tester.addItem(TEST_TOP, ClothingCategory.Top)
            bottom = tester.addItem(TEST_BOTTOM, ClothingCategory.Bottom)
            otherBottom = tester.addItem(OTHER_BOTTOM, ClothingCategory.Bottom)
            outfit = tester.addOutfit(OUTFIT_NAME, listOf(top, bottom))
        }
    }

    @After
    fun cleanUp() {
        if (offline) DeviceNetwork.turnOn(tester)
        app?.closeAfterTest()
        runBlocking { tester.cleanUp() }
    }

    private fun savedOutfit(): Outfit? = runBlocking { tester.addedOutfits() }.firstOrNull { it.id == outfit.id }

    private fun itemChoice(name: String) = hasTestTag(OUTFIT_ITEM_CHOICE_TAG) and hasText(name)

    private fun outfitCard(name: String) = hasTestTag(OUTFIT_CARD_TAG) and hasText(name)

    // Steps 1-2
    private fun openOutfits() {
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.waitForText("My Closet")
        composeRule.onNodeWithText("Outfits").performClick()
        composeRule.onNodeWithText("My Outfits").assertIsDisplayed()
        composeRule.waitFor(outfitCard(OUTFIT_NAME))
        composeRule.onAllNodesWithTag(OUTFIT_CARD_TAG).onFirst().assert(hasText(OUTFIT_NAME))
    }

    // Steps 3-4: the outfit opens with its name and its own items picked.
    private fun openTestOutfit() {
        openOutfits()
        composeRule.onNode(outfitCard(OUTFIT_NAME)).performClick()
        composeRule.onNodeWithText("Edit outfit").assertIsDisplayed()
        composeRule.onNode(hasTestTag(OUTFIT_NAME_FIELD_TAG) and hasText(OUTFIT_NAME)).assertIsDisplayed()
        composeRule.onNode(itemChoice(TEST_TOP)).assertIsSelected()
        composeRule.onNode(itemChoice(TEST_BOTTOM)).performScrollTo().assertIsSelected()
        composeRule.onNode(itemChoice(OTHER_BOTTOM)).assertIsNotSelected()
    }

    // Main success scenario, editing the outfit
    @Test
    fun editingAnOutfit_savesItsNewNameAndItems() {
        openTestOutfit()

        // Step 5
        composeRule.onNodeWithTag(OUTFIT_NAME_FIELD_TAG).performScrollTo().performTextClearance()
        composeRule.onNodeWithTag(OUTFIT_NAME_FIELD_TAG).performTextInput(RENAMED_OUTFIT)
        composeRule.onNode(itemChoice(TEST_BOTTOM)).performScrollTo().performClick()
        composeRule.onNode(itemChoice(OTHER_BOTTOM)).performClick()
        composeRule.onNodeWithText("Save changes").performScrollTo().performClick()

        // Step 6
        composeRule.waitUntilGone(hasText("Edit outfit"))
        composeRule.onNode(outfitCard(RENAMED_OUTFIT)).assertIsDisplayed()
        composeRule.onAllNodes(outfitCard(OUTFIT_NAME)).assertCountEquals(0)
        val saved = requireNotNull(savedOutfit())
        assertEquals(RENAMED_OUTFIT, saved.name)
        assertEquals(setOf(top.id, otherBottom.id), saved.items.map { it.id }.toSet())
    }

    // Main success scenario, deleting the outfit
    @Test
    fun deletingAnOutfit_keepsItsClothesInTheCloset() {
        openTestOutfit()

        // Step 5
        composeRule.onNodeWithText("Delete outfit").performScrollTo().performClick()
        composeRule.onNodeWithText("Delete this outfit?").assertIsDisplayed()
        composeRule.onNodeWithText("Its clothes stay in your closet.").assertIsDisplayed()
        composeRule.onNodeWithText("Delete").performClick()

        // Step 6
        composeRule.waitUntilGone(hasText("Edit outfit"))
        composeRule.onAllNodes(outfitCard(OUTFIT_NAME)).assertCountEquals(0)
        assertEquals(null, savedOutfit())
        val closetIds = runBlocking { tester.closet.listItems() }.map { it.id }
        assertTrue(closetIds.containsAll(listOf(top.id, bottom.id)))
        composeRule.onNodeWithText("Closet").performClick()
        composeRule.onNode(closetCard(TEST_TOP)).assertIsDisplayed()
        composeRule.onNode(closetCard(TEST_BOTTOM)).assertIsDisplayed()
    }

    // Failure 2a
    // Ignored: switching the emulator's Wi-Fi off and on makes this flaky, and the same error and retry
    // are covered by BrowseClosetTest and OutfitsScreenTest.
    @Ignore("Flaky on emulators: depends on Wi-Fi reconnecting in time")
    @Test
    fun outfitsThatCantLoad_canBeLoadedAgainOnceOnline() {
        DeviceNetwork.turnOff(tester)
        offline = true
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.waitForText("My Closet")
        composeRule.onNodeWithText("Outfits").performClick()

        composeRule.waitForText("Couldn't load your outfits", DeviceNetwork.ERROR_TIMEOUT_MS)
        composeRule.onNodeWithText(DeviceNetwork.NO_CONNECTION_MESSAGE).assertIsDisplayed()

        DeviceNetwork.turnOn(tester)
        offline = false
        composeRule.onNodeWithText("Try again").performClick()
        composeRule.waitFor(outfitCard(OUTFIT_NAME))
        composeRule.onAllNodesWithTag(OUTFIT_CARD_TAG).onFirst().assert(hasText(OUTFIT_NAME))
    }

    // Failure 5a
    @Test
    fun outfitWithoutANameOrItems_cantBeSaved() {
        openTestOutfit()

        composeRule.onNodeWithTag(OUTFIT_NAME_FIELD_TAG).performScrollTo().performTextClearance()
        composeRule.onNodeWithTag(SAVE_OUTFIT_BUTTON_TAG).performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithTag(OUTFIT_NAME_FIELD_TAG).performScrollTo().performTextInput(OUTFIT_NAME)
        composeRule.onNode(itemChoice(TEST_TOP)).performScrollTo().performClick()
        composeRule.onNode(itemChoice(TEST_BOTTOM)).performScrollTo().performClick()
        composeRule.onNodeWithTag(SAVE_OUTFIT_BUTTON_TAG).performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithText(CANT_SAVE_HINT).performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Back").performScrollTo().performClick()
        assertEquals(setOf(top.id, bottom.id), savedOutfit()?.items?.map { it.id }?.toSet())
    }

    // Failure 5b
    @Test
    fun outfitDeletedOnAnotherDevice_cantBeSaved() {
        openTestOutfit()
        // Another device signed in as the tester deletes the outfit while it's open.
        runBlocking { tester.outfits.deleteOutfit(outfit.id) }

        composeRule.onNodeWithTag(OUTFIT_NAME_FIELD_TAG).performScrollTo().performTextInput(" 2")
        composeRule.onNodeWithText("Save changes").performScrollTo().performClick()

        composeRule.waitForText(OUTFIT_NOT_FOUND)
        composeRule.onNodeWithText("Edit outfit").performScrollTo().assertIsDisplayed()
    }

    // Failure 5c
    @Test
    fun cancellingTheDelete_keepsTheOutfit() {
        openTestOutfit()

        composeRule.onNodeWithText("Delete outfit").performScrollTo().performClick()
        composeRule.onNodeWithText("Cancel").performClick()

        composeRule.waitUntilGone(hasText("Delete this outfit?"))
        composeRule.onNodeWithText("Edit outfit").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performScrollTo().performClick()
        composeRule.onNode(outfitCard(OUTFIT_NAME)).assertIsDisplayed()
        assertEquals(OUTFIT_NAME, savedOutfit()?.name)
    }

    private companion object {
        const val TEST_TOP = "E2E Outfit Tee"
        const val TEST_BOTTOM = "E2E Outfit Jeans"
        const val OTHER_BOTTOM = "E2E Outfit Shorts"
        const val OUTFIT_NAME = "E2E Past Outfit"
        const val RENAMED_OUTFIT = "E2E Renamed Outfit"
        const val CANT_SAVE_HINT = "Give the outfit a name and pick at least one item."
        const val OUTFIT_NOT_FOUND = "This outfit no longer exists."
    }
}
