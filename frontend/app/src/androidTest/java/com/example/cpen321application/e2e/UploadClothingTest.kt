package com.example.cpen321application.e2e

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.example.cpen321application.MainActivity
import com.example.cpen321application.auth.SessionStore
import com.example.cpen321application.model.ClothingCategory
import com.example.cpen321application.model.ClothingItem
import com.example.cpen321application.network.BackendClothingRepository
import com.example.cpen321application.screens.CLOSET_ITEM_IMAGE_TAG
import com.example.cpen321application.screens.CLOSET_ITEM_TAG
import com.example.cpen321application.screens.UPLOAD_PROGRESS_TAG
import com.example.cpen321application.support.GalleryPhotos
import com.example.cpen321application.support.TesterSession
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The Add Clothing Items use case end to end (documentation/Testing.md, section 4): the app
 * signed in as the tester, the system photo picker driven with UI Automator, and the real
 * back-end with its photo classifier. Each test adds the photo it picks to the device's gallery
 * and, when it finishes, removes that photo and any item it added to the tester's closet.
 */
@RunWith(AndroidJUnit4::class)
class UploadClothingTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val device = UiDevice.getInstance(instrumentation)
    private val gallery = GalleryPhotos()
    private val sessionStore = SessionStore(context)
    private val closet = BackendClothingRepository(tokenProvider = { sessionStore.token.first() })

    // The tester's closet before the test, so cleanUp removes only the items the test added, never
    // the tester's own. Null if it couldn't be read, in which case nothing is removed.
    private var itemsBefore: List<ClothingItem>? = null

    @Before
    fun readClosetBefore() = runBlocking {
        TesterSession.renewIfEndingSoon()
        assertNotNull("Sign in to the app before running the end-to-end tests", sessionStore.token.first())
        itemsBefore = closet.listItems()
    }

    @After
    fun cleanUp() = runBlocking {
        gallery.removeAdded()
        if (itemsBefore != null) {
            addedItems().forEach { closet.deleteItem(it.id) }
        }
    }

    private suspend fun addedItems(): List<ClothingItem> {
        val idsBefore = requireNotNull(itemsBefore).map { it.id }.toSet()
        return closet.listItems().filterNot { it.id in idsBefore }
    }

    // Use case steps 1-2
    private fun chooseFromGallery() {
        composeRule.onNodeWithText("Closet").performClick()
        composeRule.onNodeWithText("My Closet").assertIsDisplayed()
        composeRule.onNodeWithText("Add clothing").performClick()
        composeRule.onNodeWithText(FRONT_STEP).assertIsDisplayed()
        composeRule.onNodeWithText("Take photo").assertIsDisplayed()
        composeRule.onNodeWithText("Choose from gallery").assertIsDisplayed()
        composeRule.onNodeWithText("Choose from gallery").performClick()
    }

    // The same photo is used for the front and the back: a plain T-shirt looks the same from behind.
    private fun pickFrontAndBack() {
        gallery.pickNewest()
        waitForText(BACK_STEP, PICKER_TIMEOUT_MS)
        composeRule.onNodeWithText("Choose from gallery").performClick()
        gallery.pickNewest()
    }

    // The Compose test rule waits for the UI to settle but not for the back-end's response, so
    // screens that depend on it are waited for explicitly.
    private fun waitForTag(tag: String, timeoutMillis: Long) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForText(text: String, timeoutMillis: Long) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    // Checks the back-end as well as the screen, so an item that was saved but isn't shown yet
    // still fails the test.
    private fun assertClosetUnchanged() {
        composeRule.onNodeWithText("My Closet").assertIsDisplayed()
        composeRule.onNodeWithText("Add clothing").assertIsDisplayed()
        assertEquals(emptyList<ClothingItem>(), runBlocking { addedItems() })
        val firstItem = requireNotNull(itemsBefore).firstOrNull()
        if (firstItem == null) {
            composeRule.onNodeWithText("Your closet is empty").assertIsDisplayed()
        } else {
            composeRule.onAllNodesWithTag(CLOSET_ITEM_TAG).onFirst().assert(hasText(firstItem.name))
        }
    }

    // Main success scenario
    @Test
    fun choosingAClothingPhoto_addsTheItemFirstWithItsDetectedDetails() {
        gallery.add(SHIRT_PHOTO)

        // Steps 1-3
        chooseFromGallery()
        pickFrontAndBack()

        // Step 4: a loading indicator shows while the photo is classified.
        waitForTag(UPLOAD_PROGRESS_TAG, PICKER_TIMEOUT_MS)
        composeRule.onNodeWithTag(UPLOAD_PROGRESS_TAG).assertIsDisplayed()
        composeRule.waitUntil(CLASSIFY_TIMEOUT_MS) {
            composeRule.onAllNodesWithTag(UPLOAD_PROGRESS_TAG).fetchSemanticsNodes().isEmpty()
        }

        // Step 5: the new item is the first card, with its photo and name.
        val added = runBlocking { addedItems() }.single()
        assertEquals(ClothingCategory.Top, added.category)
        assertNotNull(added.imageUrl)
        assertNotNull(added.backImageUrl)
        composeRule.onAllNodesWithTag(CLOSET_ITEM_TAG).onFirst().assert(hasText(added.name))
        // The photo is merged into the card's semantics, so it's only visible in the unmerged tree.
        composeRule.onAllNodesWithTag(CLOSET_ITEM_TAG, useUnmergedTree = true).onFirst()
            .assert(hasAnyDescendant(hasTestTag(CLOSET_ITEM_IMAGE_TAG)))

        // Its details show what was detected.
        composeRule.onAllNodesWithTag(CLOSET_ITEM_TAG).onFirst().performClick()
        composeRule.onNodeWithText("Added to your closet", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText(ClothingCategory.Top.label).assertIsDisplayed()
        // The details screen shows the detected color and style capitalized.
        composeRule.onNodeWithText(added.color.replaceFirstChar(Char::uppercase)).assertIsDisplayed()
        composeRule.onNodeWithText(added.style.replaceFirstChar(Char::uppercase)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithText("My Closet").assertIsDisplayed()
    }

    // Failure 3a
    @Test
    fun closingThePhotoPicker_leavesTheClosetUnchanged() {
        gallery.add(SHIRT_PHOTO)

        chooseFromGallery()
        gallery.closePicker()

        // The app asks again where the front photo should come from; closing that cancels.
        waitForText(FRONT_STEP, PICKER_TIMEOUT_MS)
        device.pressBack()
        composeRule.waitUntil(PICKER_TIMEOUT_MS) {
            composeRule.onAllNodesWithText(FRONT_STEP).fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag(UPLOAD_PROGRESS_TAG).assertDoesNotExist()
        assertClosetUnchanged()
    }

    // Failure 4a
    @Test
    fun photoThatIsNotClothing_showsAMessageAndAddsNothing() {
        gallery.add(MUG_PHOTO)

        chooseFromGallery()
        pickFrontAndBack()

        waitForText(NOT_CLOTHING_MESSAGE, CLASSIFY_TIMEOUT_MS)
        // Retrying is only offered for network and server errors; the same photo would be rejected again.
        composeRule.onNodeWithText("Try again").assertDoesNotExist()
        composeRule.onNodeWithText("OK").performClick()
        assertClosetUnchanged()
    }

    private companion object {
        const val SHIRT_PHOTO = "shirt.jpg"
        const val MUG_PHOTO = "mug.jpg"
        const val FRONT_STEP = "Step 1 of 2: the front"
        const val BACK_STEP = "Step 2 of 2: the back"
        const val NOT_CLOTHING_MESSAGE = "This photo doesn't show a clothing item. Try another photo."
        const val PICKER_TIMEOUT_MS = 10_000L

        // Classifying a photo calls the back-end's AI service, which can take a while.
        const val CLASSIFY_TIMEOUT_MS = 30_000L
    }
}
