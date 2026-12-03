package com.example.cpen321application.e2e

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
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
import com.example.cpen321application.support.TesterAccount
import com.example.cpen321application.support.closeAfterTest
import com.example.cpen321application.support.closetCard
import com.example.cpen321application.support.waitFor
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
 * The Edit Items use case end to end (documentation/Testing.md, section 4): the app signed in as
 * the tester, against the deployed back-end. Before opening the app, each test adds a black casual
 * top to the tester's closet, and removes it afterwards.
 */
@RunWith(AndroidJUnit4::class)
class EditItemTest {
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
        }
    }

    @After
    fun cleanUp() {
        app?.closeAfterTest()
        runBlocking { tester.cleanUp() }
    }

    private fun savedItem(): ClothingItem? = runBlocking { tester.closet.listItems() }.firstOrNull { it.id == item.id }

    // Steps 1-4
    private fun openEditDialog() {
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.waitFor(closetCard(TEST_ITEM))
        composeRule.onNode(closetCard(TEST_ITEM)).performClick()
        assertDetailsShown(TEST_ITEM, ClothingCategory.Top, "Black", "Casual")

        composeRule.onNodeWithText("Edit details").performScrollTo().performClick()
        composeRule.onNodeWithText("Edit item").assertIsDisplayed()
        composeRule.onNode(hasTestTag(NAME_FIELD_TAG) and hasText(TEST_ITEM)).assertIsDisplayed()
        composeRule.onNode(hasTestTag(COLOR_FIELD_TAG) and hasText("black")).assertIsDisplayed()
        composeRule.onNode(hasTestTag(STYLE_FIELD_TAG) and hasText("casual")).assertIsDisplayed()
        composeRule.onNodeWithText("Save").assertIsEnabled()
    }

    private fun assertDetailsShown(name: String, category: ClothingCategory, color: String, style: String) {
        composeRule.onNodeWithText(name).assertIsDisplayed()
        composeRule.onNodeWithText(category.label).assertIsDisplayed()
        composeRule.onNodeWithText(color).assertIsDisplayed()
        composeRule.onNodeWithText(style).assertIsDisplayed()
    }

    private fun replaceText(fieldTag: String, text: String) {
        composeRule.onNodeWithTag(fieldTag).performTextClearance()
        composeRule.onNodeWithTag(fieldTag).performTextInput(text)
    }

    // Main success scenario
    @Test
    fun savingNewDetails_showsThemOnTheItemAndInTheCloset() {
        openEditDialog()

        // Step 5
        replaceText(NAME_FIELD_TAG, EDITED_NAME)
        composeRule.onNodeWithText(ClothingCategory.Bottom.label).performClick()
        replaceText(COLOR_FIELD_TAG, "navy")
        replaceText(STYLE_FIELD_TAG, "formal")
        composeRule.onNodeWithText("Save").performClick()

        // Step 6
        composeRule.waitUntilGone(hasText("Edit item"))
        assertDetailsShown(EDITED_NAME, ClothingCategory.Bottom, "Navy", "Formal")
        val saved = requireNotNull(savedItem())
        assertEquals(EDITED_NAME, saved.name)
        assertEquals(ClothingCategory.Bottom, saved.category)
        assertEquals("navy", saved.color)
        assertEquals("formal", saved.style)

        composeRule.onNodeWithContentDescription("Back").performScrollTo().performClick()
        composeRule.onNode(closetCard(EDITED_NAME)).assertIsDisplayed()
    }

    // Failure 5a
    @Test
    fun emptyField_cantBeSaved() {
        openEditDialog()

        composeRule.onNodeWithTag(NAME_FIELD_TAG).performTextClearance()
        composeRule.onNodeWithText("Save").assertIsNotEnabled()
        composeRule.onNodeWithTag(NAME_FIELD_TAG).performTextInput(EDITED_NAME)
        composeRule.onNodeWithTag(STYLE_FIELD_TAG).performTextClearance()
        composeRule.onNodeWithText("Save").assertIsNotEnabled()

        composeRule.onNodeWithText("Cancel").performClick()
        assertEquals(TEST_ITEM, savedItem()?.name)
    }

    // Failure 5b
    @Test
    fun cancelling_leavesTheItemUnchanged() {
        openEditDialog()

        replaceText(NAME_FIELD_TAG, EDITED_NAME)
        composeRule.onNodeWithText("Cancel").performClick()

        composeRule.waitUntilGone(hasText("Edit item"))
        assertDetailsShown(TEST_ITEM, ClothingCategory.Top, "Black", "Casual")
        assertEquals(TEST_ITEM, savedItem()?.name)
    }

    // Failure 6a
    @Test
    fun itemRemovedOnAnotherDevice_cantBeSaved() {
        openEditDialog()
        // Another device signed in as the tester removes the item while the dialog is open.
        runBlocking { tester.closet.deleteItem(item.id) }

        replaceText(NAME_FIELD_TAG, EDITED_NAME)
        composeRule.onNodeWithText("Save").performClick()

        composeRule.waitForText(ITEM_REMOVED)
        composeRule.onNodeWithText("Edit item").assertIsDisplayed()
        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.waitUntilGone(hasText("Edit item"))
    }

    private companion object {
        const val TEST_ITEM = "E2E Edit Tee"
        const val EDITED_NAME = "E2E Edited Trousers"
        const val ITEM_REMOVED = "This item was removed and can no longer be edited."

        const val NAME_FIELD_TAG = "edit-name"
        const val COLOR_FIELD_TAG = "edit-color"
        const val STYLE_FIELD_TAG = "edit-style"
    }
}
