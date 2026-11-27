package com.example.cpen321application.support

import androidx.test.platform.app.InstrumentationRegistry
import com.example.cpen321application.auth.SessionStore
import com.example.cpen321application.data.ClothingItemChanges
import com.example.cpen321application.data.OutfitChanges
import com.example.cpen321application.model.ClothingCategory
import com.example.cpen321application.model.ClothingItem
import com.example.cpen321application.model.Outfit
import com.example.cpen321application.network.BackendClothingRepository
import com.example.cpen321application.network.BackendOutfitRepository
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertNotNull

/**
 * The tester who signed in to the app, reached through the deployed back-end the app uses. The
 * end-to-end tests add the clothes and outfits they need through it, so they don't depend on what's
 * already in the tester's account, and [cleanUp] removes only what they added.
 */
class TesterAccount {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val sessionStore = SessionStore(instrumentation.targetContext)
    val token: suspend () -> String? = { sessionStore.token.first() }
    val closet = BackendClothingRepository(tokenProvider = token)
    val outfits = BackendOutfitRepository(tokenProvider = token)

    private val addedItemIds = mutableListOf<String>()

    // The tester's own outfits, which cleanUp leaves alone. Null until setUp has read them.
    private var outfitIdsBefore: Set<String>? = null

    suspend fun setUp() {
        assertNotNull("Sign in to the app before running the end-to-end tests", token())
        outfitIdsBefore = outfits.listOutfits().map { it.id }.toSet()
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

    suspend fun addedOutfits(): List<Outfit> {
        val idsBefore = requireNotNull(outfitIdsBefore) { "Call setUp first" }
        return outfits.listOutfits().filterNot { it.id in idsBefore }
    }

    suspend fun cleanUp() {
        // Some tests remove their items themselves, and the back-end refuses to remove them twice.
        val stillInCloset = closet.listItems().map { it.id }.toSet()
        addedItemIds.filter { it in stillInCloset }.forEach { closet.deleteItem(it) }
        if (outfitIdsBefore != null) addedOutfits().forEach { outfits.deleteOutfit(it.id) }
    }

    private companion object {
        const val SHIRT_PHOTO = "shirt.jpg"
    }
}
