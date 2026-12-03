package com.example.cpen321application.e2e

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.MainActivity
import com.example.cpen321application.screens.ADD_BOARD_ITEM_TAG
import com.example.cpen321application.screens.CHAT_INPUT_TAG
import com.example.cpen321application.screens.RECONNECTING_BANNER_TAG
import com.example.cpen321application.screens.ROOM_ITEM_TAG
import com.example.cpen321application.screens.SAVE_ROOM_OUTFIT_TAG
import com.example.cpen321application.screens.SEND_MESSAGE_TAG
import com.example.cpen321application.support.DeviceNetwork
import com.example.cpen321application.support.TesterAccount
import com.example.cpen321application.support.closeAfterTest
import com.example.cpen321application.support.openRooms
import com.example.cpen321application.support.waitFor
import com.example.cpen321application.support.waitForText
import com.example.cpen321application.support.waitUntilGone
import com.example.cpen321application.support.waitUntilRoomConnected
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The Join a Room use case end to end (documentation/Testing.md, section 4): the app signed in as
 * the tester, against the deployed back-end. Before opening the app, each test creates a room with
 * one of the tester's friends through the back-end, so it's the first room in the list. Rooms
 * can't be deleted, so it stays in the members' lists until it expires 2 days later.
 */
@RunWith(AndroidJUnit4::class)
class OpenRoomTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val tester = TesterAccount()
    private var app: ActivityScenario<MainActivity>? = null
    private var offline = false

    @Before
    fun setUp() {
        runBlocking {
            tester.setUp()
            val friend = tester.rooms.listFriends().firstOrNull()
            assumeTrue("Needs the tester to have a friend to share a room with", friend != null)
            tester.rooms.createRoom(ROOM_NAME, listOf(requireNotNull(friend).id))
        }
    }

    @After
    fun cleanUp() {
        if (offline) DeviceNetwork.turnOn(tester)
        app?.closeAfterTest()
    }

    private val roomCard = hasTestTag(ROOM_ITEM_TAG) and hasText(ROOM_NAME)

    // Steps 1-2
    private fun openRoomsList() {
        composeRule.openRooms()
        assertTestRoomListed()
    }

    private fun assertTestRoomListed() {
        composeRule.waitFor(roomCard)
        composeRule.onAllNodes(roomCard).onFirst().assert(hasText("Expires in 1 day", substring = true))
    }

    // Steps 3-4
    private fun openTestRoom() {
        composeRule.onAllNodes(roomCard).onFirst().performClick()
        composeRule.waitUntilRoomConnected()
        composeRule.onNodeWithText(ROOM_NAME).assertIsDisplayed()
        composeRule.onNodeWithText("Shared outfit").assertIsDisplayed()
        composeRule.onNodeWithTag(ADD_BOARD_ITEM_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(SAVE_ROOM_OUTFIT_TAG).assertIsDisplayed()
    }

    // Main success scenario
    @Test
    fun openingARoom_showsItsBoardAndChat() {
        app = ActivityScenario.launch(MainActivity::class.java)
        openRoomsList()
        openTestRoom()
    }

    // Failure 2a
    @Test
    fun roomsThatCantLoad_canBeLoadedAgainOnceOnline() {
        DeviceNetwork.turnOff(tester)
        offline = true
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.openRooms()

        composeRule.waitForText(DeviceNetwork.NO_CONNECTION_MESSAGE, DeviceNetwork.ERROR_TIMEOUT_MS)
        DeviceNetwork.turnOn(tester)
        offline = false
        composeRule.onNodeWithText("Try again").performClick()
        assertTestRoomListed()
    }

    // Failure 4a
    @Test
    fun lostConnection_disablesTheRoomUntilItsBack() {
        app = ActivityScenario.launch(MainActivity::class.java)
        openRoomsList()
        openTestRoom()

        DeviceNetwork.turnOff(tester)
        offline = true
        composeRule.waitFor(hasTestTag(RECONNECTING_BANNER_TAG), RECONNECT_TIMEOUT_MS)
        composeRule.onNodeWithText("Reconnecting…").assertIsDisplayed()
        composeRule.onNodeWithTag(CHAT_INPUT_TAG).performTextInput(MESSAGE)
        composeRule.onNodeWithTag(SEND_MESSAGE_TAG).assertIsNotEnabled()
        composeRule.onNodeWithTag(ADD_BOARD_ITEM_TAG).assertIsNotEnabled()

        DeviceNetwork.turnOn(tester)
        offline = false
        composeRule.waitUntilGone(hasTestTag(RECONNECTING_BANNER_TAG), RECONNECT_TIMEOUT_MS)
        composeRule.onNodeWithTag(SEND_MESSAGE_TAG).assertIsEnabled()
        composeRule.onNodeWithTag(ADD_BOARD_ITEM_TAG).assertIsEnabled()
    }

    private companion object {
        const val ROOM_NAME = "E2E Joined Room"
        const val MESSAGE = "Hi from the E2E test"

        // Socket.IO waits up to 5 s between reconnection attempts.
        const val RECONNECT_TIMEOUT_MS = 30_000L
    }
}
