package com.example.cpen321application.support

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule

// The Compose test rule waits for the UI to settle but not for the back-end's response, so
// anything that depends on it is waited for explicitly.

// Waits end as soon as the UI is ready. The limit is generous for slow emulators, which can take
// over 10 s to show a screen that loads from the back-end.
const val UI_TIMEOUT_MS = 30_000L

fun ComposeTestRule.waitFor(
    matcher: SemanticsMatcher,
    timeoutMillis: Long = UI_TIMEOUT_MS,
    useUnmergedTree: Boolean = false,
) = waitUntil(timeoutMillis) { onAllNodes(matcher, useUnmergedTree).fetchSemanticsNodes().isNotEmpty() }

// A dialog opens in its own window, which can take a moment to be laid out after the click.
fun ComposeTestRule.waitUntilDisplayed(matcher: SemanticsMatcher, timeoutMillis: Long = UI_TIMEOUT_MS) =
    waitUntil(timeoutMillis) {
        try {
            onNode(matcher).assertIsDisplayed()
            true
        } catch (e: AssertionError) {
            false
        }
    }

fun ComposeTestRule.waitUntilGone(matcher: SemanticsMatcher, timeoutMillis: Long = UI_TIMEOUT_MS) =
    waitUntil(timeoutMillis) { onAllNodes(matcher).fetchSemanticsNodes().isEmpty() }

fun ComposeTestRule.waitForText(text: String, timeoutMillis: Long = UI_TIMEOUT_MS) = waitFor(hasText(text), timeoutMillis)

fun ComposeTestRule.waitForTag(tag: String, timeoutMillis: Long = UI_TIMEOUT_MS) = waitFor(hasTestTag(tag), timeoutMillis)
