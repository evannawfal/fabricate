package com.example.cpen321application.support

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule

// The Compose test rule waits for the UI to settle but not for the back-end's response, so
// anything that depends on it is waited for explicitly.

const val UI_TIMEOUT_MS = 10_000L

// [useUnmergedTree] finds tagged nodes inside a clickable card, like a closet card's wash bin badge.
fun ComposeTestRule.waitFor(
    matcher: SemanticsMatcher,
    timeoutMillis: Long = UI_TIMEOUT_MS,
    useUnmergedTree: Boolean = false,
) = waitUntil(timeoutMillis) { onAllNodes(matcher, useUnmergedTree).fetchSemanticsNodes().isNotEmpty() }

fun ComposeTestRule.waitUntilGone(matcher: SemanticsMatcher, timeoutMillis: Long = UI_TIMEOUT_MS) =
    waitUntil(timeoutMillis) { onAllNodes(matcher).fetchSemanticsNodes().isEmpty() }

fun ComposeTestRule.waitForText(text: String, timeoutMillis: Long = UI_TIMEOUT_MS) = waitFor(hasText(text), timeoutMillis)

fun ComposeTestRule.waitForTag(tag: String, timeoutMillis: Long = UI_TIMEOUT_MS) = waitFor(hasTestTag(tag), timeoutMillis)
