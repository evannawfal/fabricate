package com.example.cpen321application.support

import android.os.ParcelFileDescriptor
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import com.example.cpen321application.data.ClothingRepositoryException
import kotlinx.coroutines.runBlocking

/**
 * Turns the device's Wi-Fi and mobile data off and on, for the failures where the app loses its
 * connection. Tests that turn it off turn it back on in their @After, so a failed test doesn't
 * leave the device offline for the next one.
 */
object DeviceNetwork {
    /** What the app says when a request fails because the device is offline. */
    const val NO_CONNECTION_MESSAGE = "Couldn't reach the server. Check your connection and try again."

    private const val TIMEOUT_MS = 30_000L
    private const val POLL_MS = 500L

    fun turnOff(tester: TesterAccount) {
        shell("svc wifi disable")
        shell("svc data disable")
        // Waits until the back-end really is out of reach, or the test would race the switch.
        waitUntil("the device is still online") { !reachesBackEnd(tester) }
    }

    // Wi-Fi comes back first. If mobile data came back with it, the device would connect over data,
    // then switch to Wi-Fi a few seconds later and drop every connection the app had open.
    fun turnOn(tester: TesterAccount) {
        shell("svc wifi enable")
        waitUntil("the device didn't reconnect to the back-end over Wi-Fi") { reachesBackEnd(tester) }
        shell("svc data enable")
    }

    // Reads the command's output to the end, which is how to wait for it to finish.
    private fun shell(command: String) {
        InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
            .let(ParcelFileDescriptor::AutoCloseInputStream)
            .use { it.readBytes() }
    }

    private fun reachesBackEnd(tester: TesterAccount): Boolean = runBlocking {
        try {
            tester.closet.listItems()
            true
        } catch (e: ClothingRepositoryException) {
            false
        }
    }

    private fun waitUntil(failure: String, condition: () -> Boolean) {
        val deadline = SystemClock.uptimeMillis() + TIMEOUT_MS
        while (!condition()) {
            check(SystemClock.uptimeMillis() < deadline) { "After ${TIMEOUT_MS / 1000} s, $failure" }
            SystemClock.sleep(POLL_MS)
        }
    }
}
