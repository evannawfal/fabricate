package com.example.cpen321application.support

import android.os.ParcelFileDescriptor
import androidx.test.platform.app.InstrumentationRegistry

/** Runs [command] in the device's shell, which can change settings the app itself can't. */
fun runShellCommand(command: String) {
    // Reading the output to the end is how to wait for the command to finish.
    InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
        .let(ParcelFileDescriptor::AutoCloseInputStream)
        .use { it.readBytes() }
}
