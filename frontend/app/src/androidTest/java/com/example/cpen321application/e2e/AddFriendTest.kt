package com.example.cpen321application.e2e

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.MainActivity
import com.example.cpen321application.data.Friend
import com.example.cpen321application.screens.ADD_FRIEND_EMAIL_TAG
import com.example.cpen321application.screens.FRIEND_ROW_TAG
import com.example.cpen321application.screens.INCOMING_REQUEST_TAG
import com.example.cpen321application.screens.OUTGOING_REQUEST_TAG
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
 * The Add People in Friendlist use case end to end (documentation/Testing.md, section 4), against
 * the deployed back-end. The failures run with the tester alone. Sending, cancelling, declining and
 * accepting requests need a second tester, User B (see [UserB]): the test starts with User B not
 * the tester's friend, and ends with them friends again, as the room tests need.
 */
@RunWith(AndroidJUnit4::class)
class AddFriendTest {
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

    // Steps 1-2. The app reads friend requests when it opens, so it's reopened to see new ones.
    private fun openFriends() {
        app?.closeAfterTest()
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.openFriends()
        composeRule.onNodeWithTag(ADD_FRIEND_EMAIL_TAG).assertIsDisplayed()
    }

    // Step 3
    private fun sendRequestTo(email: String) {
        composeRule.onNodeWithTag(ADD_FRIEND_EMAIL_TAG).performTextInput(email)
        composeRule.onNodeWithText("Send").performClick()
    }

    // The tabs are labelled with their counts, like "Sent (1)".
    private fun openTab(label: String) = composeRule.onNode(hasText("$label (", substring = true)).performClick()

    // A list row merges its texts into its own node.
    private fun personRow(tag: String, person: Friend) = hasTestTag(tag) and hasText(person.email)

    private fun buttonInRow(label: String, tag: String, person: Friend) =
        composeRule.onNode(hasText(label) and hasAnyAncestor(personRow(tag, person)))

    private suspend fun requestsWith(person: Friend) = tester.rooms.listFriendRequests().let { requests ->
        (requests.incoming + requests.outgoing).filter { it.user.id == person.id }
    }

    // Main success scenario and failures 4a and 5a, with User B
    @Test
    fun requestsCanBeSentCancelledDeclinedAndAccepted() {
        userB.assumePresent()
        val userBAsFriend = runBlocking { startAsStrangers() }

        try {
            sendAndCancel(userBAsFriend)
            declineUserBsRequest(userBAsFriend)
            acceptUserBsRequest(userBAsFriend)
        } finally {
            runBlocking { userB.becomeFriendsAgain() }
        }
    }

    // User B starts out as neither a friend nor a pending request, whatever earlier runs left.
    private suspend fun startAsStrangers(): Friend {
        val friend = userB.requireFriend()
        tester.rooms.removeFriend(friend.id)
        requestsWith(friend).forEach { tester.rooms.deleteFriendRequest(it.id) }
        return friend
    }

    // Steps 1-4, then failure 4a: the tester cancels the request before User B answers it.
    private fun sendAndCancel(friend: Friend) {
        openFriends()
        sendRequestTo(friend.email)
        composeRule.waitForText("Friend request sent to ${friend.name}.")
        openTab("Sent")
        composeRule.onNode(personRow(OUTGOING_REQUEST_TAG, friend)).assertIsDisplayed()
        assertEquals(1, runBlocking { requestsWith(friend) }.size)

        buttonInRow("Cancel", OUTGOING_REQUEST_TAG, friend).performClick()
        composeRule.waitUntilGone(personRow(OUTGOING_REQUEST_TAG, friend))
        assertEquals(0, runBlocking { requestsWith(friend) }.size)
    }

    // Failure 5a: User B sends the tester a request, and the tester declines it.
    private fun declineUserBsRequest(friend: Friend) {
        waitForRequestFromUserB("send User A a friend request from Profile > Friends.")
        openFriends()
        composeRule.onNode(personRow(INCOMING_REQUEST_TAG, friend)).assertIsDisplayed()
        buttonInRow("Decline", INCOMING_REQUEST_TAG, friend).performClick()
        composeRule.waitUntilGone(personRow(INCOMING_REQUEST_TAG, friend))
        assertEquals(0, runBlocking { requestsWith(friend) }.size)
        assertEquals(null, runBlocking { userB.asFriend() })
    }

    // Steps 5-6: User B sends the tester a request again, and the tester accepts it.
    private fun acceptUserBsRequest(friend: Friend) {
        waitForRequestFromUserB("User A declined your request: send them another one.")
        openFriends()
        buttonInRow("Accept", INCOMING_REQUEST_TAG, friend).performClick()
        composeRule.waitForText("You and ${friend.name} are now friends.")
        openTab("Friends")
        composeRule.onNode(personRow(FRIEND_ROW_TAG, friend)).assertIsDisplayed()
        assertNotNull(runBlocking { userB.asFriend() })
    }

    private fun waitForRequestFromUserB(step: String) = runBlocking {
        userB.waitFor(step) { tester.rooms.listFriendRequests().incoming.any { userB.isUserB(it.user) } }
    }

    // Failure 3a
    @Test
    fun unknownEmail_saysNoOneHasIt() {
        openFriends()
        sendRequestTo("nobody.e2e.${System.currentTimeMillis()}@example.com")
        composeRule.waitForText("No user has that email")
    }

    // Failure 3a
    @Test
    fun ownEmail_cantBeAdded() {
        val ownEmail = runBlocking { tester.profile.getProfile() }.email
        openFriends()
        sendRequestTo(ownEmail)
        composeRule.waitForText("You can't send yourself a friend request")
    }

    // Failure 3a
    @Test
    fun existingFriend_cantBeAddedAgain() {
        val friend = runBlocking { tester.rooms.listFriends() }.firstOrNull()
        assumeTrue("Needs the tester to have a friend", friend != null)
        openFriends()
        sendRequestTo(requireNotNull(friend).email)
        composeRule.waitForText("You are already friends")
        composeRule.onAllNodes(personRow(OUTGOING_REQUEST_TAG, friend)).assertCountEquals(0)
        openTab("Friends")
        composeRule.waitFor(personRow(FRIEND_ROW_TAG, friend))
    }
}
