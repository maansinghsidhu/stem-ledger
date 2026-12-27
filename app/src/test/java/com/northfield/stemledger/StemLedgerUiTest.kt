package com.northfield.stemledger

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h915dp")
class StemLedgerUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStartSeedsRecipesAndNavigatesWorkbenchTabs() {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("screen_recipes_workbench")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("text_active_event_title").assertIsDisplayed()
        composeRule.onNodeWithTag("bar_floating_workbench_summary").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_wholesale").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("canvas_bunch_surplus_ring")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("canvas_bunch_surplus_ring").assertIsDisplayed()
        composeRule.onNodeWithTag("canvas_stem_allocation_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("screen_wholesale_surplus")
            .performScrollToNode(hasTestTag("text_grand_retail_total"))
        composeRule.onNodeWithTag("text_grand_retail_total").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_cooler").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("card_cooler_progress")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("card_cooler_progress").assertIsDisplayed()

        composeRule.onNodeWithTag("btn_open_paywall").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("sheet_pro_paywall")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("sheet_pro_paywall").assertIsDisplayed()
        composeRule.onNodeWithTag("switch_debug_pro_preview").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_close_paywall").performScrollTo().performClick()
    }
}
