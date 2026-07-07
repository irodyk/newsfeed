package com.iuriirodyk.newsfeed

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.iuriirodyk.newsfeed.post.PostScreenContent
import com.iuriirodyk.newsfeed.post.model.PostUiModel
import com.iuriirodyk.newsfeed.post.model.PostUiState
import com.iuriirodyk.newsfeed.ui.theme.NewsFeedTheme
import org.junit.Rule
import org.junit.Test

class PostScreenContentTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun initialState_emptyAndLoading_showsCenterSpinner() {
        val state = PostUiState(
            isLoading = true,
            posts = emptyList(),
            errorMessage = null
        )

        composeTestRule.setContent {
            NewsFeedTheme {
                PostScreenContent(
                    state = state,
                    onPostClick = {},
                    onRefresh = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("loadingSpinner").assertIsDisplayed()
        composeTestRule.onNodeWithText("Feed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Retry").assertDoesNotExist()
    }

    @Test
    fun errorState_emptyList_showsErrorMessageAndRetryButton() {
        val errorMessage = "No internet connection."
        val state = PostUiState(
            isLoading = false,
            posts = emptyList(),
            errorMessage = errorMessage
        )

        var retryClicked = false

        composeTestRule.setContent {
            NewsFeedTheme {
                PostScreenContent(
                    state = state,
                    onPostClick = {},
                    onRefresh = { retryClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText(errorMessage).assertIsDisplayed()

        val retryButton = composeTestRule.onNodeWithText("Retry")
        retryButton.assertIsDisplayed()
        retryButton.performClick()

        assert(retryClicked)
    }

    @Test
    fun successState_hasData_rendersListItems() {
        val mockPosts = listOf(
            PostUiModel(userId = 1, id = 1, title = "First Post", body = "Body 1"),
            PostUiModel(userId = 1, id = 2, title = "Second Post", body = "Body 2")
        )
        val state = PostUiState(
            isLoading = false,
            posts = mockPosts,
            errorMessage = null
        )

        composeTestRule.setContent {
            NewsFeedTheme {
                PostScreenContent(
                    state = state,
                    onPostClick = {},
                    onRefresh = {}
                )
            }
        }

        // Verify the items are injected into the LazyColumn
        composeTestRule.onNodeWithText("First Post").assertIsDisplayed()
        composeTestRule.onNodeWithText("Second Post").assertIsDisplayed()
    }
}