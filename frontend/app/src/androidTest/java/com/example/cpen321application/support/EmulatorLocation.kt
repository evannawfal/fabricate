package com.example.cpen321application.support

import android.Manifest
import androidx.test.platform.app.InstrumentationRegistry

/**
 * Gives the emulator a fixed location (UBC) through a test GPS provider. The emulator has no
 * location of its own, and generated outfits look up the weather there.
 */
object EmulatorLocation {
    private const val UBC_LOCATION = "49.2606,-123.2460"

    fun set() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.uiAutomation.grantRuntimePermission(
            instrumentation.targetContext.packageName,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        )
        runShellCommand("appops set com.android.shell android:mock_location allow")
        runShellCommand("cmd location providers add-test-provider gps")
        runShellCommand("cmd location providers set-test-provider-enabled gps true")
        runShellCommand("cmd location providers set-test-provider-location gps --location $UBC_LOCATION")
    }

    fun clear() = runShellCommand("cmd location providers remove-test-provider gps")
}
