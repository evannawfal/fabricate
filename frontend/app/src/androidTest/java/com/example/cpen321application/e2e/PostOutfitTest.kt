package com.example.cpen321application.e2e

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.MainActivity
import com.example.cpen321application.model.SocialPost
import com.example.cpen321application.screens.social.CREATE_POST_BUTTON_TAG
import com.example.cpen321application.screens.social.POST_CAPTION_INPUT_TAG
import com.example.cpen321application.screens.social.SOCIAL_POST_CARD_TAG
import com.example.cpen321application.screens.social.SUBMIT_POST_BUTTON_TAG
import com.example.cpen321application.support.DeviceNetwork
import com.example.cpen321application.support.GalleryPhotos
import com.example.cpen321application.support.TesterAccount
import com.example.cpen321application.support.closeAfterTest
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
 * The Post Daily Outfits use case end to end (documentation/Testing.md, section 4): the app signed
 * in as the tester, the system photo picker driven with UI Automator, and the deployed back-end.
 * Each test adds the photo it picks to the device's gallery, and afterwards removes that photo and
 * any post it shared.
 */
@RunWith(AndroidJUnit4::class)
class PostOutfitTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val tester = TesterAccount()
    private val gallery = GalleryPhotos()
    private var app: ActivityScenario<MainActivity>? = null
    private var offline = false

    @Before
    fun setUp() {
        runBlocking { tester.setUp() }
        gallery.add(OUTFIT_PHOTO)
    }

    @After
    fun cleanUp() {
        if (offline) DeviceNetwork.turnOn(tester)
        gallery.removeAdded()
        app?.closeAfterTest()
        runBlocking { tester.cleanUp() }
    }

    private fun sharedPosts(): List<SocialPost> = runBlocking { tester.addedPosts() }

    // Steps 1-2
    private fun chooseFromGallery() {
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.waitForText("My Closet")
        composeRule.onNodeWithText("Social").performClick()
        composeRule.onNodeWithTag(CREATE_POST_BUTTON_TAG).performClick()
        composeRule.onNodeWithText("Share today's outfit").assertIsDisplayed()
        composeRule.onNodeWithText("Take photo").assertIsDisplayed()
        composeRule.onNodeWithText("Choose from gallery").performClick()
    }

    // Steps 3-5: the post shows the chosen photo, and the caption is optional.
    private fun pickPhotoAndWriteCaption() {
        chooseFromGallery()
        gallery.pickNewest()
        // The dialog is titled "Post Outfit" like the button that opens it, so it's found by its Share button.
        composeRule.waitForTag(SUBMIT_POST_BUTTON_TAG)
        composeRule.onNodeWithContentDescription("Selected outfit preview").assertIsDisplayed()
        composeRule.onNodeWithTag(POST_CAPTION_INPUT_TAG).performTextInput(CAPTION)
    }

    // Main success scenario
    @Test
    fun sharingAPhoto_showsItFirstInTheFeed() {
        pickPhotoAndWriteCaption()

        // Step 6
        composeRule.onNodeWithTag(SUBMIT_POST_BUTTON_TAG).performClick()

        // Step 7
        composeRule.waitUntilGone(hasTestTag(SUBMIT_POST_BUTTON_TAG), SHARE_TIMEOUT_MS)
        composeRule.waitForTag(SOCIAL_POST_CARD_TAG)
        composeRule.onAllNodesWithTag(SOCIAL_POST_CARD_TAG).onFirst()
            .assert(hasAnyDescendant(hasText(CAPTION)))
            .assert(hasAnyDescendant(hasText("(You)", substring = true)))
            .assert(hasAnyDescendant(hasText("Be the first to like")))
        assertEquals(listOf(CAPTION), sharedPosts().map { it.caption })
    }

    // Failure 3a
    @Test
    fun closingThePhotoPicker_sharesNothing() {
        chooseFromGallery()
        gallery.closePicker()

        composeRule.onNodeWithTag(CREATE_POST_BUTTON_TAG).assertIsDisplayed()
        composeRule.onAllNodesWithTag(SUBMIT_POST_BUTTON_TAG).assertCountEquals(0)
        assertEquals(emptyList<SocialPost>(), sharedPosts())
    }

    // Failure 6a
    @Test
    fun cancellingThePost_sharesNothing() {
        pickPhotoAndWriteCaption()

        composeRule.onNodeWithText("Cancel").performClick()

        composeRule.waitUntilGone(hasTestTag(SUBMIT_POST_BUTTON_TAG), SHARE_TIMEOUT_MS)
        composeRule.onNodeWithTag(CREATE_POST_BUTTON_TAG).assertIsDisplayed()
        assertEquals(emptyList<SocialPost>(), sharedPosts())
    }

    // Failure 6b
    @Test
    fun noConnection_keepsThePostToShareAgain() {
        pickPhotoAndWriteCaption()
        DeviceNetwork.turnOff(tester)
        offline = true

        composeRule.onNodeWithTag(SUBMIT_POST_BUTTON_TAG).performClick()
        composeRule.waitForText(DeviceNetwork.NO_CONNECTION_MESSAGE, DeviceNetwork.ERROR_TIMEOUT_MS)
        composeRule.onNodeWithTag(SUBMIT_POST_BUTTON_TAG).assertIsDisplayed()

        DeviceNetwork.turnOn(tester)
        offline = false
        composeRule.onNodeWithTag(SUBMIT_POST_BUTTON_TAG).performClick()
        composeRule.waitUntilGone(hasTestTag(SUBMIT_POST_BUTTON_TAG), SHARE_TIMEOUT_MS)
        assertEquals(listOf(CAPTION), sharedPosts().map { it.caption })
    }

    private companion object {
        // Sharing uploads the photo to the deployed back-end, which the app waits up to a minute for.
        const val SHARE_TIMEOUT_MS = 90_000L
        const val OUTFIT_PHOTO = "shirt.jpg"
        const val CAPTION = "E2E outfit of the day"
    }
}
