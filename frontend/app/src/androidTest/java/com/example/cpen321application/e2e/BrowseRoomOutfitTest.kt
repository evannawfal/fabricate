package com.example.cpen321application.e2e

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.MainActivity
import com.example.cpen321application.data.Friend
import com.example.cpen321application.data.Room
import com.example.cpen321application.screens.ADD_BOARD_ITEM_TAG
import com.example.cpen321application.screens.BOARD_ITEM_TAG
import com.example.cpen321application.screens.CLOSET_PICKER_ITEM_TAG
import com.example.cpen321application.screens.ROOM_ITEM_TAG
import com.example.cpen321application.screens.SAVE_ROOM_OUTFIT_TAG
import com.example.cpen321application.support.TesterAccount
import com.example.cpen321application.support.UserB
import com.example.cpen321application.support.closeAfterTest
import com.example.cpen321application.support.openRooms
import com.example.cpen321application.support.waitFor
import com.example.cpen321application.support.waitUntilGone
import com.example.cpen321application.support.waitUntilRoomConnected
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The Browse Room Owner's Outfit use case end to end (documentation/Testing.md, section 4), against
 * the deployed back-end. The room's owner (its host) is User B (see [UserB]), who creates a room
 * with the tester and puts clothes from their closet on its shared outfit; the tester browses it.
 */
@RunWith(AndroidJUnit4::class)
class BrowseRoomOutfitTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val tester = TesterAccount()
    private val userB = UserB(tester)
    private var app: ActivityScenario<MainActivity>? = null
    private lateinit var host: Friend

    @Before
    fun setUp() {
        userB.assumePresent()
        runBlocking {
            tester.setUp()
            host = userB.requireFriend()
        }
    }

    @After
    fun cleanUp() {
        app?.closeAfterTest()
    }

    // The newest room User B hosts with this name that has something on its shared outfit.
    private suspend fun userBsRoom(roomIdsBefore: Set<String>): Room? = tester.rooms.listRooms()
        .filter { it.name == ROOM_NAME && it.hostId == host.id && it.id !in roomIdsBefore }
        .firstOrNull { tester.rooms.getRoom(it.id).outfitItems.isNotEmpty() }

    // Main success scenario
    @Test
    fun roomFromAFriendsCloset_showsTheirOutfitAndCloset() {
        val roomIdsBefore = runBlocking { tester.rooms.listRooms() }.map { it.id }.toSet()
        runBlocking {
            userB.waitFor(
                "create a room called \"$ROOM_NAME\" with User A, then add one or two of your clothes to its shared outfit.",
            ) { userBsRoom(roomIdsBefore) != null }
        }
        val room = runBlocking { tester.rooms.getRoom(requireNotNull(userBsRoom(roomIdsBefore)).id) }

        // Steps 1-2
        app = ActivityScenario.launch(MainActivity::class.java)
        composeRule.openRooms()
        val roomCard = hasTestTag(ROOM_ITEM_TAG) and hasText(ROOM_NAME)
        composeRule.waitFor(roomCard)
        composeRule.onAllNodes(roomCard).onFirst().performClick()
        composeRule.waitUntilRoomConnected()

        // Step 3: User B's outfit, which only User B can save.
        composeRule.onAllNodesWithTag(BOARD_ITEM_TAG).assertCountEquals(room.outfitItems.size)
        room.outfitItems.forEach { item ->
            composeRule.onNode(hasTestTag(BOARD_ITEM_TAG) and hasAnyDescendant(hasText(item.name))).assertIsDisplayed()
        }
        composeRule.onAllNodesWithTag(SAVE_ROOM_OUTFIT_TAG).assertCountEquals(0)

        // Steps 4-5: the rest of User B's closet, to add to the outfit.
        composeRule.onNodeWithTag(ADD_BOARD_ITEM_TAG).performClick()
        composeRule.onNodeWithText("Add from ${host.name}'s closet").assertIsDisplayed()
        composeRule.waitFor(hasTestTag(CLOSET_PICKER_ITEM_TAG))
        composeRule.onNodeWithText("Close").performClick()
        composeRule.waitUntilGone(hasText("Add from ${host.name}'s closet"))
    }

    private companion object {
        const val ROOM_NAME = "E2E Room by User B"
    }
}
