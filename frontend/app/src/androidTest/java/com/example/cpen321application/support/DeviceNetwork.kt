package com.example.cpen321application.support

import android.os.SystemClock
import com.example.cpen321application.data.ClothingRepositoryException
import kotlinx.coroutines.runBlocking

/**
 * Turns the device's Wi-Fi and mobile data off and on, for the failures where the app loses its
 * connection. Tests that turn it off turn it back on in their @After, so a failed test doesn't
 * leave the device offline for the next one.
 */
object DeviceNetwork {
    const val NO_CONNECTION_MESSAGE = "Couldn't reach the server. Check your connection and try again."

    // A request on a connection opened before the network went off isn't refused; it waits until the
    // app's read timeout runs out (up to 2 minutes) before the app says it couldn't reach the server.
    const val ERROR_TIMEOUT_MS = 150_000L

    private const val TIMEOUT_MS = 30_000L
    private const val POLL_MS = 500L

    fun turnOff(tester: TesterAccount) {
        runShellCommand("svc wifi disable")
        runShellCommand("svc data disable")
        // Waits until the back-end really is out of reach, or the test would race the switch.
        try {
            waitUntil("the device is still online") { !reachesBackEnd(tester) }
        } catch (e: IllegalStateException) {
            // The test's @After doesn't know the network was turned off yet, so turn it back on here.
            turnOn(tester)
            throw e
        }
    }

    // Wi-Fi comes back first. If mobile data came back with it, the device would connect over data,
    // then switch to Wi-Fi a few seconds later and drop every connection the app had open.
    fun turnOn(tester: TesterAccount) {
        runShellCommand("svc wifi enable")
        waitUntil("the device didn't reconnect to the back-end over Wi-Fi") { reachesBackEnd(tester) }
        runShellCommand("svc data enable")
    }

    private fun reachesBackEnd(tester: TesterAccount): Boolean = runBlocking {
        // A connection from before the switch would answer wrongly or hang, so each check opens a new one.
        tester.dropConnections()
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
