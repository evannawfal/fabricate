package com.example.cpen321application.support

import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import com.example.cpen321application.data.Friend
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import org.junit.Assume.assumeTrue

/**
 * User B: a second tester, signed in to the app on another device, for the use cases that need
 * two people. Their account email is the `friendEmail` instrumentation argument, which the run
 * scripts pass from `ROOM_FRIEND_EMAIL`; without it, the tests that need User B are skipped. Each
 * step User B takes is logged (`adb logcat -s UserB`), and the test waits up to 3 minutes for it.
 */
class UserB(private val tester: TesterAccount) {
    val email: String? = InstrumentationRegistry.getArguments().getString("friendEmail")

    fun assumePresent() = assumeTrue("Pass User B's email as the friendEmail argument to run this test", email != null)

    fun isUserB(person: Friend) = person.email.equals(email, ignoreCase = true)

    suspend fun asFriend(): Friend? = tester.rooms.listFriends().firstOrNull(::isUserB)

    suspend fun requireFriend(): Friend = asFriend()
        ?: error("User B must be the tester's friend: send them a friend request from Profile > Friends and have them accept it")

    fun say(step: String) = Log.i(TAG, "User B: $step")

    /** Asks User B to do [step], then waits until [isDone] says they have. */
    suspend fun waitFor(step: String, isDone: suspend () -> Boolean) {
        say(step)
        withTimeout(TIMEOUT_MS) {
            while (!isDone()) delay(POLL_MS)
        }
    }

    /** Makes User B the tester's friend again after a test removed them, which User B has to accept. */
    suspend fun becomeFriendsAgain() {
        if (asFriend() != null) return
        tester.rooms.sendFriendRequest(requireNotNull(email))
        waitFor("accept User A's friend request on Profile > Friends > Requests.") { asFriend() != null }
    }

    private companion object {
        const val TAG = "UserB"
        const val TIMEOUT_MS = 180_000L
        const val POLL_MS = 2_000L
    }
}
