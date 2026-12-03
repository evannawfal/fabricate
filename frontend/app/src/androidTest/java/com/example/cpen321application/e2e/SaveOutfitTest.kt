package com.example.cpen321application.e2e

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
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
import com.example.cpen321application.model.OutfitOccasion
import com.example.cpen321application.screens.CREATE_OUTFIT_BUTTON_TAG
import com.example.cpen321application.screens.GENERATED_OUTFIT_ITEM_TAG
import com.example.cpen321application.screens.GENERATED_OUTFIT_NAME_TAG
import com.example.cpen321application.screens.GENERATE_OUTFIT_BUTTON_TAG
import com.example.cpen321application.screens.OUTFIT_CARD_TAG
import com.example.cpen321application.screens.OUTFIT_ITEM_CHOICE_TAG
import com.example.cpen321application.screens.OUTFIT_NAME_FIELD_TAG
import com.example.cpen321application.screens.SAVE_GENERATED_OUTFIT_TAG
import com.example.cpen321application.screens.SAVE_OUTFIT_BUTTON_TAG
import com.example.cpen321application.screens.categoryLimitTag
import com.example.cpen321application.screens.occasionOptionTag
import com.example.cpen321application.support.DeviceNetwork
import com.example.cpen321application.support.EmulatorLocation
import com.example.cpen321application.support.TesterAccount
import com.example.cpen321application.support.closeAfterTest
import com.example.cpen321application.support.waitFor
import com.example.cpen321application.support.waitForGeneratedOutfit
import com.example.cpen321application.support.waitForTag
import com.example.cpen321application.support.waitForText
import com.example.cpen321application.support.waitUntilGone
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The Save Outfits use case end to end (documentation/Testing.md, section 4): the app signed in as
 * the tester, against the deployed back-end. Before opening the app, each test adds a top and a
 * bottom to the tester's closet; afterwards it removes them and any outfit it saved.
 */
@RunWith(AndroidJUnit4::class)
class SaveOutfitTest {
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
        EmulatorLocation.clear()
        app?.closeAfterTest()
        runBlocking { tester.cleanUp() }
    }

    private fun savedOutfits(): List<Outfit> = runBlocking { tester.addedOutfits() }

    private fun openOutfits() {
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.waitForText("My Closet")
        composeRule.onNodeWithText("Outfits").performClick()
        composeRule.onNodeWithText("My Outfits").assertIsDisplayed()
    }

    // Steps 1-2: an empty outfit can't be saved yet.
    private fun openNewOutfit() {
        openOutfits()
        composeRule.onNodeWithTag(CREATE_OUTFIT_BUTTON_TAG).performClick()
        composeRule.onNodeWithText("New outfit").assertIsDisplayed()
        composeRule.onNodeWithTag(OUTFIT_NAME_FIELD_TAG).assertIsDisplayed()
        composeRule.onNodeWithText(ClothingCategory.Top.label).assertIsDisplayed()
        composeRule.onNodeWithTag(SAVE_OUTFIT_BUTTON_TAG).assertIsNotEnabled()
        composeRule.onNodeWithText(CANT_SAVE_HINT).performScrollTo().assertIsDisplayed()
        // Scrolling back up to an item from here stops with it under the top bar, out of reach.
        composeRule.onNodeWithTag(OUTFIT_NAME_FIELD_TAG).performScrollTo()
    }

    // The test's clothes are the newest, so they're first in their category's row.
    private fun pickItem(name: String) {
        composeRule.onNode(hasTestTag(OUTFIT_ITEM_CHOICE_TAG) and hasText(name)).performScrollTo().performClick()
        composeRule.onNode(hasTestTag(OUTFIT_ITEM_CHOICE_TAG) and hasText(name)).assertIsSelected()
    }

    // Step 3
    private fun nameAndPickItems() {
        composeRule.onNodeWithTag(OUTFIT_NAME_FIELD_TAG).performTextInput(OUTFIT_NAME)
        pickItem(TEST_TOP)
        pickItem(TEST_BOTTOM)
    }

    // Step 5: back on the list, with the new outfit first.
    private fun assertSavedFirst(name: String, items: Set<String>) {
        composeRule.waitFor(hasText("My Outfits"))
        composeRule.waitForTag(OUTFIT_CARD_TAG)
        composeRule.onAllNodesWithTag(OUTFIT_CARD_TAG).onFirst().assert(hasText(name))
        val saved = savedOutfits().single()
        assertEquals(name, saved.name)
        assertEquals(items, saved.items.map { it.id }.toSet())
    }

    // Main success scenario, building the outfit in the editor
    @Test
    fun buildingAnOutfit_savesItFirstInTheList() {
        openNewOutfit()
        nameAndPickItems()

        // Step 4
        composeRule.onNodeWithTag(SAVE_OUTFIT_BUTTON_TAG).performScrollTo().assertIsEnabled().performClick()

        composeRule.waitUntilGone(hasText("New outfit"))
        assertSavedFirst(OUTFIT_NAME, setOf(top.id, bottom.id))
    }

    // Main success scenario, saving a generated outfit (Generate Daily Outfit, step 6)
    @Test
    fun savingAGeneratedOutfit_savesItFirstInTheList() {
        EmulatorLocation.set()
        openOutfits()
        composeRule.onNodeWithTag(GENERATE_OUTFIT_BUTTON_TAG).performClick()
        composeRule.onNodeWithTag(occasionOptionTag(OutfitOccasion.Casual)).performClick()
        composeRule.waitForGeneratedOutfit()
        val name = composeRule.onNodeWithTag(GENERATED_OUTFIT_NAME_TAG).fetchSemanticsNode()
            .config[SemanticsProperties.Text].joinToString()
        // Each item shows its photo, with its category's initial behind it, then its name last.
        val shownItems = composeRule.onAllNodesWithTag(GENERATED_OUTFIT_ITEM_TAG).fetchSemanticsNodes()
            .map { item -> item.children.last().config[SemanticsProperties.Text].joinToString() }
            .toSet()

        composeRule.onNodeWithTag(SAVE_GENERATED_OUTFIT_TAG).performScrollTo().performClick()

        composeRule.waitUntilGone(hasTestTag(GENERATED_OUTFIT_NAME_TAG))
        composeRule.onAllNodesWithTag(OUTFIT_CARD_TAG).onFirst().assert(hasText(name))
        val saved = savedOutfits().single()
        assertEquals(name, saved.name)
        assertEquals(shownItems, saved.items.map { it.name }.toSet())
    }

    // Failure 3a
    @Test
    fun outfitWithoutANameOrItems_cantBeSaved() {
        openNewOutfit()

        composeRule.onNodeWithTag(OUTFIT_NAME_FIELD_TAG).performTextInput(OUTFIT_NAME)
        composeRule.onNodeWithTag(SAVE_OUTFIT_BUTTON_TAG).assertIsNotEnabled()
        pickItem(TEST_TOP)
        composeRule.onNodeWithTag(SAVE_OUTFIT_BUTTON_TAG).assertIsEnabled()
        composeRule.onNodeWithTag(OUTFIT_NAME_FIELD_TAG).performTextClearance()
        composeRule.onNodeWithTag(SAVE_OUTFIT_BUTTON_TAG).assertIsNotEnabled()
        composeRule.onNodeWithText(CANT_SAVE_HINT).performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Back").performScrollTo().performClick()
        composeRule.onNodeWithText("My Outfits").assertIsDisplayed()
        assertEquals(emptyList<Outfit>(), savedOutfits())
    }

    // Failure 3b
    @Test
    fun fullCategory_cantTakeAnotherItem() {
        runBlocking { tester.addItem(OTHER_BOTTOM, ClothingCategory.Bottom) }
        openNewOutfit()

        pickItem(TEST_BOTTOM)
        composeRule.onNodeWithTag(categoryLimitTag(ClothingCategory.Bottom)).performScrollTo()
            .assert(hasText(BOTTOM_LIMIT_MESSAGE))
        composeRule.onNode(hasTestTag(OUTFIT_ITEM_CHOICE_TAG) and hasText(OTHER_BOTTOM)).assertIsNotEnabled()

        composeRule.onNode(hasTestTag(OUTFIT_ITEM_CHOICE_TAG) and hasText(TEST_BOTTOM)).performClick()
        composeRule.onNode(hasTestTag(OUTFIT_ITEM_CHOICE_TAG) and hasText(OTHER_BOTTOM)).assertIsEnabled()
    }

    // Failure 3c
    @Test
    fun sameItemsAsAnotherOutfit_cantBeSavedAgain() {
        val existing = runBlocking { tester.addOutfit(EXISTING_OUTFIT, listOf(top, bottom)) }
        openNewOutfit()
        nameAndPickItems()

        composeRule.onNodeWithTag(SAVE_OUTFIT_BUTTON_TAG).performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithText("You already have an outfit with these items: “$EXISTING_OUTFIT”.")
            .performScrollTo().assertIsDisplayed()
        assertEquals(listOf(existing.id), savedOutfits().map { it.id })
    }

    // Failure 4a
    @Test
    fun noConnection_keepsTheOutfitToSaveAgain() {
        openNewOutfit()
        nameAndPickItems()
        DeviceNetwork.turnOff(tester)
        offline = true

        composeRule.onNodeWithTag(SAVE_OUTFIT_BUTTON_TAG).performScrollTo().performClick()
        composeRule.waitForText(DeviceNetwork.NO_CONNECTION_MESSAGE, DeviceNetwork.ERROR_TIMEOUT_MS)
        // The editor stays open, still scrolled down to the error under the outfit's items.
        composeRule.onNodeWithText("New outfit").performScrollTo().assertIsDisplayed()
        composeRule.onNode(hasTestTag(OUTFIT_NAME_FIELD_TAG) and hasText(OUTFIT_NAME)).assertIsDisplayed()

        DeviceNetwork.turnOn(tester)
        offline = false
        composeRule.onNodeWithTag(SAVE_OUTFIT_BUTTON_TAG).performScrollTo().performClick()
        composeRule.waitUntilGone(hasText("New outfit"))
        assertSavedFirst(OUTFIT_NAME, setOf(top.id, bottom.id))
    }

    private companion object {
        const val TEST_TOP = "E2E Save Tee"
        const val TEST_BOTTOM = "E2E Save Jeans"
        const val OUTFIT_NAME = "E2E Saved Outfit"
        const val OTHER_BOTTOM = "E2E Save Shorts"
        const val EXISTING_OUTFIT = "E2E Existing Outfit"
        const val CANT_SAVE_HINT = "Give the outfit a name and pick at least one item."
        const val BOTTOM_LIMIT_MESSAGE = "An outfit can have at most 1 bottom. Deselect one to pick another."

        // The back-end can spend over 90 s on generation: Claude's timeout, retried twice.
    }
}
