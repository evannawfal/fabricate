package com.example.cpen321application.e2e

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.MainActivity
import com.example.cpen321application.data.Friend
import com.example.cpen321application.screens.CONFIRM_REMOVE_FRIEND_TAG
import com.example.cpen321application.screens.FRIEND_ROW_TAG
import com.example.cpen321application.support.TesterAccount
import com.example.cpen321application.support.UserB
import com.example.cpen321application.support.closeAfterTest
import com.example.cpen321application.support.openFriends
import com.example.cpen321application.support.waitFor
import com.example.cpen321application.support.waitForText
import com.example.cpen321application.support.waitUntilGone
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The Remove People from Friendlist use case end to end (documentation/Testing.md, section 4),
 * against the deployed back-end. Removing a friend can only be undone by them accepting a new
 * request, so the main scenario removes User B (see [UserB]), who then accepts the tester's new
 * request. Keeping a friend works with any of the tester's friends.
 */
@RunWith(AndroidJUnit4::class)
class RemoveFriendTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val tester = TesterAccount()
    private val userB = UserB(tester)
    private var app: ActivityScenario<MainActivity>? = null

    @Before
    fun setUp() {
        runBlocking { tester.setUp() }
    }

    @After
    fun cleanUp() {
        app?.closeAfterTest()
    }

    // A list row merges its texts into its own node.
    private fun friendRow(friend: Friend) = hasTestTag(FRIEND_ROW_TAG) and hasText(friend.email)

    // Steps 1-3
    private fun askToRemove(friend: Friend) {
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.openFriends()
        // The screen opens on Requests when the tester has some, so the Friends tab is picked first.
        composeRule.onNode(hasText("Friends (", substring = true)).performClick()
        composeRule.waitFor(friendRow(friend))
        composeRule.onNodeWithContentDescription("More options for ${friend.name}").performClick()
        composeRule.onNodeWithText("Remove friend").performClick()
        composeRule.onNodeWithText("Remove ${friend.name}?").assertIsDisplayed()
        composeRule.onNodeWithText(REMOVE_EXPLANATION).assertIsDisplayed()
    }

    // Main success scenario, with User B
    @Test
    fun removingAFriend_takesThemOffTheList() {
        userB.assumePresent()
        val friend = runBlocking { userB.requireFriend() }
        try {
            askToRemove(friend)

            // Steps 4-5
            composeRule.onNodeWithTag(CONFIRM_REMOVE_FRIEND_TAG).performClick()
            composeRule.waitForText("Removed ${friend.name} from your friends.")
            composeRule.waitUntilGone(friendRow(friend))
            assertEquals(null, runBlocking { userB.asFriend() })
        } finally {
            runBlocking { userB.becomeFriendsAgain() }
        }
    }

    // Failure 4a
    @Test
    fun keepingAFriend_leavesThemOnTheList() {
        val friend = runBlocking { tester.rooms.listFriends() }.firstOrNull()
        assumeTrue("Needs the tester to have a friend", friend != null)
        askToRemove(requireNotNull(friend))

        composeRule.onNodeWithText("Keep").performClick()
        composeRule.waitUntilGone(hasText("Remove ${friend.name}?"))
        composeRule.onNode(friendRow(friend)).assertIsDisplayed()
        composeRule.onAllNodes(hasText("Removed ${friend.name} from your friends.")).assertCountEquals(0)
        assertNotNull(runBlocking { tester.rooms.listFriends() }.firstOrNull { it.id == friend.id })
    }

    private companion object {
        const val REMOVE_EXPLANATION = "You'll stop seeing each other's posts and can't invite each other to rooms. " +
            "To be friends again, one of you will need to send a new request."
    }
}
