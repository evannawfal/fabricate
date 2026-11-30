package com.example.cpen321application.support

import android.content.ContentValues
import android.net.Uri
import android.os.SystemClock
import android.provider.MediaStore
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Configurator
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertTrue

/**
 * Photos the test adds to the device's gallery and picks in the system photo picker. The picker
 * is a separate app that the Compose test rule can't see, so UI Automator drives it. Call
 * [removeAdded] after the test to take the photos out of the gallery again.
 */
class GalleryPhotos {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val device = UiDevice.getInstance(instrumentation)
    private val added = mutableListOf<Uri>()

    // The picker only shows gallery photos. Dating the copy now makes it the newest photo, so it
    // is the first one PICKER_PHOTO matches.
    fun add(assetName: String) {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, assetName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.DATE_TAKEN, System.currentTimeMillis())
        }
        val resolver = context.contentResolver
        val photo = requireNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values))
        added += photo
        instrumentation.context.assets.open(assetName).use { input ->
            resolver.openOutputStream(photo).use { output -> input.copyTo(requireNotNull(output)) }
        }
    }

    fun removeAdded() = added.forEach { context.contentResolver.delete(it, null, null) }

    fun waitForPicker() {
        assertTrue("The photo picker didn't show the test photo", device.wait(Until.hasObject(PICKER_PHOTO), TIMEOUT_MS))
    }

    // Waits for the app to be back on screen: until then the Compose test rule can't see it.
    fun waitForApp() {
        assertTrue(
            "The app didn't return after closing the photo picker",
            device.wait(Until.hasObject(By.pkg(context.packageName)), TIMEOUT_MS),
        )
    }

    fun closePicker() {
        waitForPicker()
        device.pressBack()
        waitForApp()
    }

    fun pickNewest() {
        waitForPicker()
        device.findObject(PICKER_PHOTO).click()
        // UI Automator waits for the screen to be idle before each call, which it never is while the
        // app's loading indicator spins, so the upload could finish before the test sees it.
        val configurator = Configurator.getInstance()
        val idleTimeout = configurator.waitForIdleTimeout
        configurator.waitForIdleTimeout = 0
        try {
            // Newer versions of the picker only select the photo until "Done" is tapped.
            val deadline = SystemClock.uptimeMillis() + TIMEOUT_MS
            while (!device.hasObject(By.pkg(context.packageName)) && SystemClock.uptimeMillis() < deadline) {
                device.findObject(PICKER_DONE)?.click()
            }
            waitForApp()
        } finally {
            configurator.waitForIdleTimeout = idleTimeout
        }
    }

    private companion object {
        const val TIMEOUT_MS = 10_000L

        // A photo in the system photo picker's grid; the first match is the newest photo.
        val PICKER_PHOTO = By.descStartsWith("Photo taken on")
        val PICKER_DONE = By.text("Done")
    }
}
