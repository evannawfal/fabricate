package com.example.cpen321application.e2e

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.MainActivity
import com.example.cpen321application.data.Room
import com.example.cpen321application.screens.CREATE_ROOM_TAG
import com.example.cpen321application.screens.ROOM_ITEM_TAG
import com.example.cpen321application.support.TesterAccount
import com.example.cpen321application.support.closeAfterTest
import com.example.cpen321application.support.openRooms
import com.example.cpen321application.support.waitForTag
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
 * The Leave a Room use case end to end (documentation/Testing.md, section 4): the app signed in as
 * the tester, against the deployed back-end. Before opening the app, the test creates a room with
 * one of the tester's friends through the back-end. The other members seeing "(name) left the
 * room." needs a second tester, so it's tested by JoinRoomTest (Create Outfits in a Room, failure 4a).
 */
@RunWith(AndroidJUnit4::class)
class LeaveRoomTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val tester = TesterAccount()
    private var app: ActivityScenario<MainActivity>? = null
    private lateinit var room: Room

    @Before
    fun setUp() {
        runBlocking {
            tester.setUp()
            val friend = tester.rooms.listFriends().firstOrNull()
            assumeTrue("Needs the tester to have a friend to share a room with", friend != null)
            room = tester.rooms.createRoom(ROOM_NAME, listOf(requireNotNull(friend).id))
        }
    }

    @After
    fun cleanUp() {
        app?.closeAfterTest()
    }

    // Main success scenario
    @Test
    fun leavingARoom_keepsItInTheListUntilItExpires() {
        // Step 1: the tester is in the room.
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.openRooms()
        composeRule.waitForTag(ROOM_ITEM_TAG)
        composeRule.onAllNodesWithTag(ROOM_ITEM_TAG).onFirst().assert(hasText(ROOM_NAME)).performClick()
        composeRule.waitUntilRoomConnected()

        // Steps 2-3
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.waitForTag(CREATE_ROOM_TAG)
        composeRule.onNodeWithTag(CREATE_ROOM_TAG).assertIsDisplayed()
        composeRule.onAllNodesWithTag(ROOM_ITEM_TAG).onFirst()
            .assert(hasText(ROOM_NAME))
            .assert(hasText("Expires in 1 day", substring = true))
        val stillListed = runBlocking { tester.rooms.listRooms() }.single { it.id == room.id }
        assertEquals(room.expiresAt, stillListed.expiresAt)
    }

    private companion object {
        const val ROOM_NAME = "E2E Left Room"
    }
}
