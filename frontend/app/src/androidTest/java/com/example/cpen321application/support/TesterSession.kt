package com.example.cpen321application.support

import android.app.Activity
import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import com.example.cpen321application.MainActivity
import com.example.cpen321application.auth.GoogleAuthClient
import com.example.cpen321application.auth.SessionStore
import com.example.cpen321application.auth.SessionToken
import com.example.cpen321application.network.BackendApi
import com.example.cpen321application.network.BackendProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * Keeps the tester signed in. A back-end session lasts 30 minutes and can't be renewed, and the
 * end-to-end tests can take longer than that, so a session about to run out is replaced by signing
 * in again with the tester's Google account, the same way the app's sign-in button does.
 */
object TesterSession {
    private const val MARGIN_MS = 10 * 60_000L
    private const val TIMEOUT_MS = 60_000L
    private const val POLL_MS = 500L

    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    /** Signs the tester in again if their session ends in the next 10 minutes. */
    fun renewIfEndingSoon() {
        val sessionStore = SessionStore(instrumentation.targetContext)
        val token = runBlocking { sessionStore.token.first() } ?: return
        if (!SessionToken.isExpired(token, System.currentTimeMillis() + MARGIN_MS)) return

        // The account chooser lists every Google account on the device, so the tester's is picked by email.
        val email = runCatching { runBlocking { BackendProfileRepository(tokenProvider = { token }).getProfile() } }
            .getOrNull()?.email
        val newToken = ActivityScenario.launch(MainActivity::class.java).use { app ->
            // Google sign-in needs an activity to show its account chooser over. The chooser belongs to
            // Google Play services, so UI Automator picks the account in it.
            var activity: Activity? = null
            app.onActivity { activity = it }
            runBlocking {
                val idToken = async(Dispatchers.Default) { GoogleAuthClient().getGoogleIdToken(requireNotNull(activity)) }
                pickAccount(email) { idToken.isCompleted }
                BackendApi.signInWithGoogle(idToken.await())
            }
        }
        runBlocking { sessionStore.saveToken(newToken) }
    }

    // Taps the tester's account whenever the chooser shows it, until sign-in is done. With only one
    // account on the device, Google may sign in without showing the chooser at all.
    private fun pickAccount(email: String?, signedIn: () -> Boolean) {
        val device = UiDevice.getInstance(instrumentation)
        val account = if (email != null) By.text(email) else By.textContains("@")
        val deadline = SystemClock.uptimeMillis() + TIMEOUT_MS
        while (!signedIn()) {
            check(SystemClock.uptimeMillis() < deadline) { "Signing the tester in again didn't finish" }
            device.findObject(account)?.click()
            SystemClock.sleep(POLL_MS)
        }
    }
}
