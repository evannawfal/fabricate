package com.example.cpen321application.e2e

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cpen321application.MainActivity
import com.example.cpen321application.model.ClothingCategory
import com.example.cpen321application.model.Outfit
import com.example.cpen321application.model.OutfitOccasion
import com.example.cpen321application.screens.GENERATED_OUTFIT_ERROR_TAG
import com.example.cpen321application.screens.GENERATED_OUTFIT_ITEM_TAG
import com.example.cpen321application.screens.GENERATED_OUTFIT_NAME_TAG
import com.example.cpen321application.screens.GENERATED_OUTFIT_WEATHER_TAG
import com.example.cpen321application.screens.GENERATE_OUTFIT_BUTTON_TAG
import com.example.cpen321application.screens.GENERATING_OUTFIT_TAG
import com.example.cpen321application.screens.OUTFIT_CARD_TAG
import com.example.cpen321application.screens.REGENERATE_OUTFIT_TAG
import com.example.cpen321application.screens.SAVE_GENERATED_OUTFIT_TAG
import com.example.cpen321application.screens.occasionOptionTag
import com.example.cpen321application.support.EmulatorLocation
import com.example.cpen321application.support.GENERATE_TIMEOUT_MS
import com.example.cpen321application.support.TesterAccount
import com.example.cpen321application.support.UI_TIMEOUT_MS
import com.example.cpen321application.support.waitForGeneratedOutfit
import com.example.cpen321application.support.waitForTag
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The Generate Daily Outfit use case end to end (documentation/Testing.md, section 4): the app
 * signed in as the tester, and the real back-end with its outfit generator and weather service.
 * Each test adds the clothes it needs to the tester's closet and gives the emulator a fixed
 * location; afterwards it removes those clothes, any outfit it saved and the location.
 */
@RunWith(AndroidJUnit4::class)
class GenerateOutfitTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val tester = TesterAccount()
    private val closet = tester.closet
    private val itemsMadeDirty = mutableListOf<String>()

    @Before
    fun setUp() {
        runBlocking { tester.setUp() }
        EmulatorLocation.set()
    }

    @After
    fun cleanUp() {
        EmulatorLocation.clear()
        runBlocking {
            itemsMadeDirty.forEach { closet.setClean(it, true) }
            tester.cleanUp()
        }
    }

    private fun addTopAndBottom() = runBlocking {
        tester.addItem(TEST_TOP, ClothingCategory.Top, "black")
        tester.addItem(TEST_BOTTOM, ClothingCategory.Bottom, "blue")
    }

    // Use case steps 1-3
    private fun generateFor(occasion: OutfitOccasion) {
        composeRule.onNodeWithText("Outfits").performClick()
        composeRule.onNodeWithText("My Outfits").assertIsDisplayed()
        composeRule.onNodeWithTag(GENERATE_OUTFIT_BUTTON_TAG).performClick()

        composeRule.onNodeWithText("What's the occasion?").assertIsDisplayed()
        OutfitOccasion.entries.forEach { composeRule.onNodeWithTag(occasionOptionTag(it)).assertIsDisplayed() }
        composeRule.onNodeWithTag(occasionOptionTag(occasion)).performClick()
    }

    // Steps 4-5: the loading indicator, then an outfit of the user's own clean clothes.
    private fun awaitGeneratedOutfit(occasion: OutfitOccasion): String {
        composeRule.waitForTag(GENERATING_OUTFIT_TAG, UI_TIMEOUT_MS)
        composeRule.onNodeWithTag(GENERATING_OUTFIT_TAG).assertIsDisplayed()
        composeRule.waitForGeneratedOutfit()

        composeRule.onNodeWithText("${occasion.label} outfit").assertIsDisplayed()
        composeRule.onNodeWithTag(GENERATED_OUTFIT_WEATHER_TAG)
            .assert(hasText("Based on the weather:", substring = true))
        val cleanNames = runBlocking { closet.listItems() }.filter { it.isClean }.map { it.name }.toSet()
        val shownItems = composeRule.onAllNodesWithTag(GENERATED_OUTFIT_ITEM_TAG)
        val count = shownItems.fetchSemanticsNodes().size
        assertTrue("The outfit has no items", count > 0)
        repeat(count) { shownItems[it].assert(hasAnyDescendant(hasTextIn(cleanNames))) }
        return composeRule.onNodeWithTag(GENERATED_OUTFIT_NAME_TAG).fetchSemanticsNode()
            .config[SemanticsProperties.Text].joinToString()
    }

    private fun hasTextIn(names: Set<String>) = SemanticsMatcher("shows one of the user's clean clothes") { node ->
        node.config.getOrElse(SemanticsProperties.Text) { emptyList() }.any { it.text in names }
    }

    // Main success scenario, saving the outfit
    @Test
    fun generatingAnOutfit_showsItWithTheWeatherAndSavesIt() {
        addTopAndBottom()

        generateFor(OutfitOccasion.Casual)
        val name = awaitGeneratedOutfit(OutfitOccasion.Casual)

        // Step 6: saving keeps the outfit, and the list shows it first. A long outfit pushes Save off screen.
        composeRule.onNodeWithTag(SAVE_GENERATED_OUTFIT_TAG).performScrollTo().performClick()
        composeRule.waitUntil(UI_TIMEOUT_MS) {
            composeRule.onAllNodesWithTag(GENERATED_OUTFIT_NAME_TAG).fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithText("My Outfits").assertIsDisplayed()
        composeRule.onAllNodesWithTag(OUTFIT_CARD_TAG).onFirst().assert(hasText(name))
        val saved = runBlocking { tester.addedOutfits() }.single()
        assertEquals(name, saved.name)
        assertEquals(OutfitOccasion.Casual.apiValue, saved.occasion)
    }

    // Main success scenario, regenerating instead of saving
    @Test
    fun regenerating_showsAnotherOutfitWithoutSavingTheFirst() {
        addTopAndBottom()

        generateFor(OutfitOccasion.Work)
        awaitGeneratedOutfit(OutfitOccasion.Work)

        composeRule.onNodeWithTag(REGENERATE_OUTFIT_TAG).performScrollTo().performClick()
        awaitGeneratedOutfit(OutfitOccasion.Work)
        assertEquals(emptyList<Outfit>(), runBlocking { tester.addedOutfits() })
    }

    // Failure 1a
    @Test
    fun noCleanBottom_showsWhatIsMissing() {
        runBlocking {
            tester.addItem(TEST_TOP, ClothingCategory.Top, "black")
            closet.listItems().filter { it.category == ClothingCategory.Bottom && it.isClean }.forEach {
                closet.setClean(it.id, false)
                itemsMadeDirty += it.id
            }
        }

        generateFor(OutfitOccasion.Casual)

        composeRule.waitForTag(GENERATED_OUTFIT_ERROR_TAG, GENERATE_TIMEOUT_MS)
        composeRule.onNodeWithText("Couldn't generate an outfit").assertIsDisplayed()
        composeRule.onNodeWithText(MISSING_BOTTOM_MESSAGE).assertIsDisplayed()
        // Generating again would fail the same way until the closet changes.
        composeRule.onNodeWithText("Try again").assertDoesNotExist()
        assertEquals(emptyList<Outfit>(), runBlocking { tester.addedOutfits() })
    }

    private companion object {
        const val TEST_TOP = "E2E Test Tee"
        const val TEST_BOTTOM = "E2E Test Jeans"
        const val MISSING_BOTTOM_MESSAGE =
            "Your clean clothes don't include a bottom. Add one to your closet or empty your wash bin."

        // The back-end can spend over 90 s on generation: Claude's timeout, retried twice.
    }
}
