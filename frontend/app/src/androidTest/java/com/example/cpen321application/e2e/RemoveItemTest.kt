package com.example.cpen321application.e2e

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.MainActivity
import com.example.cpen321application.model.ClothingCategory
import com.example.cpen321application.model.ClothingItem
import com.example.cpen321application.screens.OUTFIT_CARD_TAG
import com.example.cpen321application.screens.OUTFIT_ITEM_CHOICE_TAG
import com.example.cpen321application.support.TesterAccount
import com.example.cpen321application.support.closetCard
import com.example.cpen321application.support.waitFor
import com.example.cpen321application.support.waitForText
import com.example.cpen321application.support.waitUntilGone
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The Remove Items use case end to end (documentation/Testing.md, section 4): the app signed in as
 * the tester, against the deployed back-end. Before opening the app, each test adds a top and a
 * bottom to the tester's closet and saves an outfit of the two; afterwards it removes them all.
 */
@RunWith(AndroidJUnit4::class)
class RemoveItemTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val tester = TesterAccount()
    private var app: ActivityScenario<MainActivity>? = null
    private lateinit var item: ClothingItem

    @Before
    fun setUp() {
        runBlocking {
            tester.setUp()
            item = tester.addItem(TEST_ITEM, ClothingCategory.Top)
            val bottom = tester.addItem(OTHER_ITEM, ClothingCategory.Bottom)
            tester.addOutfit(TEST_OUTFIT, listOf(item, bottom))
        }
    }

    @After
    fun cleanUp() {
        app?.close()
        runBlocking { tester.cleanUp() }
    }

    private fun isInCloset(): Boolean = runBlocking { tester.closet.listItems() }.any { it.id == item.id }

    private val testItemCard = closetCard(TEST_ITEM)

    // Steps 1-3
    private fun askToDelete() {
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.waitFor(testItemCard)
        composeRule.onNode(testItemCard).performClick()
        composeRule.onNodeWithText("Delete item").performScrollTo().performClick()
        composeRule.onNodeWithText("Delete $TEST_ITEM?").assertIsDisplayed()
        composeRule.onNodeWithText("It will be removed from your closet.").assertIsDisplayed()
    }

    // Main success scenario
    @Test
    fun deletingAnItem_removesItFromTheClosetButNotFromSavedOutfits() {
        askToDelete()

        // Steps 4-5
        composeRule.onNodeWithText("Delete").performClick()
        composeRule.waitUntilGone(hasText("Delete item"))
        composeRule.onNodeWithText("Add clothing").assertIsDisplayed()
        composeRule.onAllNodes(testItemCard).assertCountEquals(0)
        composeRule.waitUntil { !isInCloset() }

        // The saved outfit still has the item.
        composeRule.onNodeWithText("Outfits").performClick()
        composeRule.waitFor(hasTestTag(OUTFIT_CARD_TAG) and hasText(TEST_OUTFIT))
        composeRule.onNode(hasTestTag(OUTFIT_CARD_TAG) and hasText(TEST_OUTFIT)).performClick()
        composeRule.onNodeWithText("Edit outfit").assertIsDisplayed()
        // The editor lists items by category, tops first, with removed items after the closet's.
        composeRule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText(TEST_ITEM))
        composeRule.onNode(hasTestTag(OUTFIT_ITEM_CHOICE_TAG) and hasText(TEST_ITEM)).assertIsSelected()
        assertTrue(runBlocking { tester.addedOutfits() }.single().items.any { it.id == item.id })
    }

    // Failure 4a
    @Test
    fun cancelling_keepsTheItem() {
        askToDelete()

        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.waitUntilGone(hasText("Delete $TEST_ITEM?"))
        // The details are still open, scrolled down to the delete button.
        composeRule.onNodeWithText(TEST_ITEM).performScrollTo().assertIsDisplayed()
        assertTrue(isInCloset())

        composeRule.onNodeWithContentDescription("Back").performScrollTo().performClick()
        composeRule.onNode(testItemCard).assertIsDisplayed()
    }

    // Failure 5a
    @Test
    fun itemAlreadyRemovedOnAnotherDevice_showsWhyItCantBeDeleted() {
        askToDelete()
        // Another device signed in as the tester removes the item first.
        runBlocking { tester.closet.deleteItem(item.id) }

        composeRule.onNodeWithText("Delete").performClick()

        composeRule.waitForText("Couldn't delete item")
        composeRule.onNodeWithText(ITEM_NOT_FOUND).assertIsDisplayed()
        composeRule.onNodeWithText("OK").performClick()
        assertFalse(isInCloset())
    }

    private companion object {
        const val TEST_ITEM = "E2E Remove Tee"
        const val OTHER_ITEM = "E2E Remove Jeans"
        const val TEST_OUTFIT = "E2E Remove Outfit"
        const val ITEM_NOT_FOUND = "This item is no longer in your closet."
    }
}
