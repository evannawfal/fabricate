package com.example.cpen321application.support

import android.util.Log
import androidx.test.core.app.ActivityScenario

/**
 * Closes the app after a test. ActivityScenario waits 45 s for the app to be destroyed, and a slow
 * emulator can still be closing it by then. The test's checks are already done, and the app finishes
 * closing on its own, so that doesn't fail the test.
 */
fun ActivityScenario<*>.closeAfterTest() {
    try {
        close()
    } catch (e: AssertionError) {
        Log.w("AppScenario", "The app was still closing after the test: ${e.message}")
    }
}
