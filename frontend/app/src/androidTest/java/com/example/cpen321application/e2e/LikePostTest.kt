package com.example.cpen321application.e2e

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.MainActivity
import com.example.cpen321application.model.SocialPost
import com.example.cpen321application.screens.social.LIKE_POST_BUTTON_TAG
import com.example.cpen321application.screens.social.SOCIAL_POST_CARD_TAG
import com.example.cpen321application.support.DeviceNetwork
import com.example.cpen321application.support.TesterAccount
import com.example.cpen321application.support.UserB
import com.example.cpen321application.support.closeAfterTest
import com.example.cpen321application.support.waitFor
import com.example.cpen321application.support.waitForText
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The Like Your Friend's Outfits use case end to end (documentation/Testing.md, section 4), against
 * the deployed back-end. The tester likes a post by their friend User B (see [UserB]), who is asked
 * to share one when they have none today. Each test takes back any like it left.
 */
@RunWith(AndroidJUnit4::class)
class LikePostTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val tester = TesterAccount()
    private val userB = UserB(tester)
    private var app: ActivityScenario<MainActivity>? = null
    private var offline = false

    @Before
    fun setUp() {
        userB.assumePresent()
        runBlocking {
            tester.setUp()
            userB.requireFriend()
        }
    }

    @After
    fun cleanUp() {
        if (offline) DeviceNetwork.turnOn(tester)
        app?.closeAfterTest()
        runBlocking {
            val liked = tester.social.listPosts().filter { it.likedByMe && it.caption == CAPTION }
            liked.forEach { tester.social.unlikePost(it.id) }
        }
    }

    private suspend fun userBsPost(): SocialPost? =
        tester.social.listPosts().firstOrNull { it.caption == CAPTION && it.authorId == userB.requireFriend().id }

    // A post lasts until its author's midnight, so User B shares one only when they have none today.
    private fun waitForUserBsPost(): SocialPost = runBlocking {
        if (userBsPost() == null) {
            userB.waitFor("share an outfit of the day on the Social tab with the caption \"$CAPTION\".") {
                userBsPost() != null
            }
        }
        requireNotNull(userBsPost())
    }

    private val postCard = hasTestTag(SOCIAL_POST_CARD_TAG) and hasAnyDescendant(hasText(CAPTION))

    private fun likeButton(description: String): SemanticsMatcher =
        hasTestTag(LIKE_POST_BUTTON_TAG) and hasContentDescription(description) and hasAnyAncestor(postCard)

    // Steps 1-2
    private fun openUserBsPost() {
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.waitForText("My Closet")
        composeRule.onNodeWithText("Social").performClick()
        composeRule.waitFor(postCard)
        composeRule.onNode(postCard).performScrollTo().assert(hasAnyDescendant(hasText("Be the first to like")))
    }

    // Main success scenario
    @Test
    fun likingAFriendsPost_countsTheLikeUntilItsTakenBack() {
        val post = waitForUserBsPost()
        openUserBsPost()

        // Steps 3-4
        composeRule.onNode(likeButton("Like")).performClick()
        composeRule.waitFor(likeButton("Unlike"))
        composeRule.onNode(postCard).assert(hasAnyDescendant(hasText("1 like")))
        assertEquals(true, runBlocking { tester.social.listPosts() }.single { it.id == post.id }.likedByMe)

        // Steps 5-6
        composeRule.onNode(likeButton("Unlike")).performClick()
        composeRule.waitFor(likeButton("Like"))
        composeRule.onNode(postCard).assert(hasAnyDescendant(hasText("Be the first to like")))
        assertEquals(0, runBlocking { tester.social.listPosts() }.single { it.id == post.id }.likeCount)
    }

    // Failure 3a
    @Test
    fun noConnection_leavesTheLikeUnchanged() {
        val post = waitForUserBsPost()
        openUserBsPost()
        DeviceNetwork.turnOff(tester)
        offline = true

        composeRule.onNode(likeButton("Like")).performClick()
        composeRule.waitForText(DeviceNetwork.NO_CONNECTION_MESSAGE, DeviceNetwork.ERROR_TIMEOUT_MS)
        composeRule.onNodeWithText("OK").performClick()
        composeRule.onNode(postCard).assert(hasAnyDescendant(hasText("Be the first to like")))

        DeviceNetwork.turnOn(tester)
        offline = false
        assertEquals(false, runBlocking { tester.social.listPosts() }.single { it.id == post.id }.likedByMe)
    }

    // Failure 3b
    @Test
    fun postRemovedByItsAuthor_cantBeLiked() {
        waitForUserBsPost()
        openUserBsPost()
        runBlocking { userB.waitFor("delete your post \"$CAPTION\" from the Social tab.") { userBsPost() == null } }

        composeRule.onNode(likeButton("Like")).performClick()
        composeRule.waitForText(POST_GONE)
        composeRule.onNodeWithText("OK").performClick()
    }

    private companion object {
        const val CAPTION = "E2E post from User B"
        const val POST_GONE = "This post is no longer available or has expired."
    }
}
