package com.example.cpen321application.support

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.cpen321application.screens.GENERATED_OUTFIT_ERROR_TAG
import com.example.cpen321application.screens.GENERATED_OUTFIT_NAME_TAG

// The back-end gives Claude 30 s per attempt and tries 3 times, so it answers within about 90 s.
const val GENERATE_TIMEOUT_MS = 120_000L
private const val GENERATE_ATTEMPTS = 3

/**
 * Waits for a generated outfit. The back-end asks Claude for it, which sometimes takes too long, and
 * then the app says it couldn't generate one. A user would tap Try again, so the test does too.
 */
fun ComposeTestRule.waitForGeneratedOutfit() {
    repeat(GENERATE_ATTEMPTS - 1) {
        waitUntil(GENERATE_TIMEOUT_MS) { isShown(GENERATED_OUTFIT_NAME_TAG) || isShown(GENERATED_OUTFIT_ERROR_TAG) }
        if (isShown(GENERATED_OUTFIT_NAME_TAG)) return
        onNodeWithText("Try again").performClick()
    }
    waitForTag(GENERATED_OUTFIT_NAME_TAG, GENERATE_TIMEOUT_MS)
}

private fun ComposeTestRule.isShown(tag: String) = onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()
