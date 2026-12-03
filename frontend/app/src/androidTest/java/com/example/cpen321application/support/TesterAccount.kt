package com.example.cpen321application.support

import androidx.test.platform.app.InstrumentationRegistry
import com.example.cpen321application.auth.SessionStore
import com.example.cpen321application.data.ClothingItemChanges
import com.example.cpen321application.data.OutfitChanges
import com.example.cpen321application.model.ClothingCategory
import com.example.cpen321application.model.ClothingItem
import com.example.cpen321application.model.Outfit
import com.example.cpen321application.model.SocialPost
import com.example.cpen321application.network.BackendClothingRepository
import com.example.cpen321application.network.BackendOutfitRepository
import com.example.cpen321application.network.BackendProfileRepository
import com.example.cpen321application.network.BackendRoomsRepository
import com.example.cpen321application.network.BackendSocialRepository
import com.example.cpen321application.network.HttpConnections
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertNotNull
import java.util.concurrent.TimeUnit

/**
 * The tester who signed in to the app, reached through the deployed back-end the app uses. The
 * end-to-end tests add the clothes and outfits they need through it, so they don't depend on what's
 * already in the tester's account, and [cleanUp] removes only the clothes, outfits and posts they added.
 */
class TesterAccount {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val sessionStore = SessionStore(instrumentation.targetContext)
    val token: suspend () -> String? = { sessionStore.token.first() }
    // Shares the app's connection pool, which is emptied when the device's network changes, so a
    // connection from before Wi-Fi reconnected isn't reused.
    private val http = HttpConnections.clientBuilder()
        .readTimeout(2, TimeUnit.MINUTES)
        .build()
    val closet = BackendClothingRepository(tokenProvider = token, client = http)
    val outfits = BackendOutfitRepository(tokenProvider = token, client = http)
    val rooms = BackendRoomsRepository(tokenProvider = token)
    val social = BackendSocialRepository(tokenProvider = token, client = http)
    val profile = BackendProfileRepository(tokenProvider = token)

    init {
        HttpConnections.watchNetwork(instrumentation.targetContext)
    }

    private val addedItemIds = mutableListOf<String>()

    // The tester's own outfits and posts, which cleanUp leaves alone.
    private var outfitIdsBefore: Set<String>? = null
    private var postIdsBefore: Set<String>? = null

    suspend fun setUp() {
        TesterSession.renewIfEndingSoon()
        assertNotNull("Sign in to the app before running the end-to-end tests", token())
        removeLeftovers()
        outfitIdsBefore = outfits.listOutfits().map { it.id }.toSet()
        postIdsBefore = social.listPosts().map { it.id }.toSet()
    }

    /**
     * Uploads the test shirt photo like the app does, then sets the item's details, so the test
     * gets the item it expects whatever the classifier makes of the photo.
     */
    suspend fun addItem(name: String, category: ClothingCategory, color: String = "black"): ClothingItem {
        val photo = instrumentation.context.assets.open(SHIRT_PHOTO).use { it.readBytes() }
        val uploaded = closet.uploadPhotos(photo, photo)
        addedItemIds += uploaded.id
        return closet.updateItem(uploaded.id, ClothingItemChanges(name, category, color, "casual"))
    }

    suspend fun addOutfit(name: String, items: List<ClothingItem>): Outfit =
        outfits.createOutfit(OutfitChanges(name, items.map { it.id }))

    suspend fun addedPosts(): List<SocialPost> {
        val idsBefore = requireNotNull(postIdsBefore) { "Call setUp first" }
        val myId = social.currentUserId()
        return social.listPosts().filter { it.authorId == myId && it.id !in idsBefore }
    }

    suspend fun addedOutfits(): List<Outfit> {
        val idsBefore = requireNotNull(outfitIdsBefore) { "Call setUp first" }
        return outfits.listOutfits().filterNot { it.id in idsBefore }
    }

    suspend fun cleanUp() {
        // Some tests remove their items themselves, and the back-end refuses to remove them twice.
        val stillInCloset = closet.listItems().map { it.id }.toSet()
        addedItemIds.filter { it in stillInCloset }.forEach { closet.deleteItem(it) }
        if (outfitIdsBefore != null) addedOutfits().forEach { outfits.deleteOutfit(it.id) }
        if (postIdsBefore != null) addedPosts().forEach { social.deletePost(it.id) }
    }

    /** Closes the open connections. One opened before the network was turned off would hang until it timed out. */
    fun dropConnections() = http.connectionPool.evictAll()

    // A test that failed partway may not have cleaned up. Its clothes, outfits and posts would show up
    // twice next to this test's own, so remove them first. All test data is named with TEST_PREFIX.
    private suspend fun removeLeftovers() {
        outfits.listOutfits().filter { it.name.startsWith(TEST_PREFIX) }.forEach { outfits.deleteOutfit(it.id) }
        closet.listItems().filter { it.name.startsWith(TEST_PREFIX) }.forEach { closet.deleteItem(it.id) }
        val myId = social.currentUserId()
        social.listPosts()
            .filter { it.authorId == myId && it.caption.startsWith(TEST_PREFIX) }
            .forEach { social.deletePost(it.id) }
    }

    private companion object {
        const val SHIRT_PHOTO = "shirt.jpg"
        const val TEST_PREFIX = "E2E "
    }
}
