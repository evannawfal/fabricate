package com.example.cpen321application.e2e

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnySibling
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.MainActivity
import com.example.cpen321application.data.Friend
import com.example.cpen321application.data.Room
import com.example.cpen321application.screens.ADD_BOARD_ITEM_TAG
import com.example.cpen321application.screens.CREATE_ROOM_TAG
import com.example.cpen321application.screens.FRIEND_CHECKBOX_TAG
import com.example.cpen321application.screens.ROOM_ITEM_TAG
import com.example.cpen321application.screens.ROOM_NAME_FIELD_TAG
import com.example.cpen321application.screens.SAVE_ROOM_OUTFIT_TAG
import com.example.cpen321application.support.TesterAccount
import com.example.cpen321application.support.closeAfterTest
import com.example.cpen321application.support.openRooms
import com.example.cpen321application.support.waitForTag
import com.example.cpen321application.support.waitUntilDisplayed
import com.example.cpen321application.support.waitUntilGone
import com.example.cpen321application.support.waitUntilRoomConnected
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The Create a Room use case end to end (documentation/Testing.md, section 4): the app signed in as
 * the tester, against the deployed back-end, inviting one of the tester's friends. The app can't
 * delete rooms, so a room the test creates stays in the members' lists until it expires 2 days later.
 */
@RunWith(AndroidJUnit4::class)
class CreateRoomTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val tester = TesterAccount()
    private var app: ActivityScenario<MainActivity>? = null
    private lateinit var friend: Friend

    @Before
    fun setUp() {
        val friends = runBlocking {
            tester.setUp()
            tester.rooms.listFriends()
        }
        // Having no friends to invite is failure 1a of Create Outfits in a Room (JoinRoomTest).
        assumeTrue("Needs the tester to have a friend to invite", friends.isNotEmpty())
        friend = friends.first()
    }

    @After
    fun cleanUp() {
        app?.closeAfterTest()
    }

    private fun roomsCreated(): List<Room> = runBlocking { tester.rooms.listRooms() }.filter { it.name == ROOM_NAME }

    private val friendCheckbox get() = hasTestTag(FRIEND_CHECKBOX_TAG) and hasAnySibling(hasText(friend.name))

    // Steps 1-2
    private fun openCreateRoom() {
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.openRooms()
        composeRule.waitForTag(CREATE_ROOM_TAG)
        composeRule.onNodeWithTag(CREATE_ROOM_TAG).performClick()
        // The dialog is titled "Create room" like the button that opens it, so it's found by its fields.
        composeRule.waitUntilDisplayed(hasTestTag(ROOM_NAME_FIELD_TAG))
        composeRule.onNodeWithText("Invite friends").assertIsDisplayed()
        composeRule.onNode(friendCheckbox).assertIsDisplayed()
        composeRule.onNodeWithText("Create").assertIsNotEnabled()
    }

    // Main success scenario
    @Test
    fun creatingARoom_opensItAndListsItFirst() {
        val roomsBefore = roomsCreated().size
        openCreateRoom()

        // Steps 3-4
        composeRule.onNodeWithTag(ROOM_NAME_FIELD_TAG).performTextInput(ROOM_NAME)
        composeRule.onNode(friendCheckbox).performClick()
        composeRule.onNodeWithText("Create").performClick()

        // Step 5: the new room opens, with the tester as its host.
        composeRule.waitUntilRoomConnected()
        composeRule.onNodeWithText(ROOM_NAME).assertIsDisplayed()
        composeRule.onNodeWithText("Shared outfit").assertIsDisplayed()
        composeRule.onNodeWithTag(ADD_BOARD_ITEM_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(SAVE_ROOM_OUTFIT_TAG).assertIsDisplayed()
        val created = roomsCreated().first()
        assertEquals(roomsBefore + 1, roomsCreated().size)
        assertEquals(runBlocking { tester.rooms.currentUserId() }, created.hostId)
        assertEquals(true, created.members.any { it.id == friend.id })

        // Step 6
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.waitForTag(ROOM_ITEM_TAG)
        composeRule.onAllNodesWithTag(ROOM_ITEM_TAG).onFirst()
            .assert(hasText(ROOM_NAME))
            .assert(hasText(friend.name, substring = true))
            .assert(hasText("Expires in 1 day", substring = true))
    }

    // Failure 3a
    @Test
    fun roomWithoutANameOrFriend_cantBeCreated() {
        val roomsBefore = roomsCreated().size
        openCreateRoom()

        composeRule.onNodeWithTag(ROOM_NAME_FIELD_TAG).performTextInput(ROOM_NAME)
        composeRule.onNodeWithText("Create").assertIsNotEnabled()
        composeRule.onNode(friendCheckbox).performClick()
        composeRule.onNodeWithText("Create").assertIsEnabled()
        composeRule.onNodeWithTag(ROOM_NAME_FIELD_TAG).performTextClearance()
        composeRule.onNodeWithText("Create").assertIsNotEnabled()

        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.waitUntilGone(hasTestTag(ROOM_NAME_FIELD_TAG))
        assertEquals(roomsBefore, roomsCreated().size)
    }

    private companion object {
        const val ROOM_NAME = "E2E Created Room"
    }
}
