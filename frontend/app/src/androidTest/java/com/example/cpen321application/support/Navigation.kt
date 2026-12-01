package com.example.cpen321application.support

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.cpen321application.screens.CHAT_INPUT_TAG
import com.example.cpen321application.screens.FRIENDS_CARD_TAG
import com.example.cpen321application.screens.RECONNECTING_BANNER_TAG

// Rooms and Profile are icons in the top bar, so they're found by their content description.

fun ComposeTestRule.openRooms() {
    waitForText("My Closet")
    onNodeWithContentDescription("Rooms").performClick()
}

fun ComposeTestRule.openFriends() {
    waitForText("My Closet")
    onNodeWithContentDescription("Profile").performClick()
    onNodeWithText("Profile").performClick()
    waitForTag(FRIENDS_CARD_TAG)
    onNodeWithTag(FRIENDS_CARD_TAG).performClick()
    onNodeWithText("Friends").assertIsDisplayed()
}

/** Waits for an open room to connect: its chat input is shown and the "Reconnecting…" banner isn't. */
fun ComposeTestRule.waitUntilRoomConnected(timeoutMillis: Long = UI_TIMEOUT_MS) = waitUntil(timeoutMillis) {
    onAllNodesWithTag(CHAT_INPUT_TAG).fetchSemanticsNodes().isNotEmpty() &&
        onAllNodesWithTag(RECONNECTING_BANNER_TAG).fetchSemanticsNodes().isEmpty()
}
