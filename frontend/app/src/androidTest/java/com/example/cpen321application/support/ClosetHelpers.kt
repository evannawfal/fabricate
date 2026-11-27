package com.example.cpen321application.support

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.cpen321application.screens.CLOSET_ITEM_TAG
import com.example.cpen321application.screens.WASH_BIN_BADGE_TAG

/** A closet card, in the merged tree where the card's name is part of the card's own node. */
fun closetCard(name: String): SemanticsMatcher = hasTestTag(CLOSET_ITEM_TAG) and hasText(name)

// The wash bin badge's tag is only visible in the unmerged tree, where the card's name is on a child.
private fun unmergedClosetCard(name: String) = hasTestTag(CLOSET_ITEM_TAG) and hasAnyDescendant(hasText(name))

fun ComposeTestRule.waitForWashBinBadge(name: String, inWashBin: Boolean) {
    val badge = hasAnyDescendant(hasTestTag(WASH_BIN_BADGE_TAG))
    waitFor(unmergedClosetCard(name) and if (inWashBin) badge else !badge, useUnmergedTree = true)
}

// The category filter is a scrolling row, so a category further along may need scrolling to first.
fun ComposeTestRule.selectCategory(label: String) {
    onNode(hasScrollToNodeAction() and hasAnyDescendant(hasText("All"))).performScrollToNode(hasText(label))
    onNodeWithText(label).performClick()
}
