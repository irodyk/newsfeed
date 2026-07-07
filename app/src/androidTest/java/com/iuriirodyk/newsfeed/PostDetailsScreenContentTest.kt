package com.iuriirodyk.newsfeed

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.iuriirodyk.newsfeed.post.model.PostUiModel
import com.iuriirodyk.newsfeed.postdetails.PostDetailsScreenContent
import com.iuriirodyk.newsfeed.postdetails.model.CommentUiModel
import com.iuriirodyk.newsfeed.postdetails.model.PostDetailsUiModel
import com.iuriirodyk.newsfeed.postdetails.model.PostDetailsUiState
import com.iuriirodyk.newsfeed.ui.theme.NewsFeedTheme
import org.junit.Rule
import org.junit.Test

class PostDetailsScreenContentTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun initialState_emptyAndLoading_showsCenterSpinner() {
        val state = PostDetailsUiState(
            isLoading = true,
            postDetails = null,
            errorMessage = null
        )

        composeTestRule.setContent {
            NewsFeedTheme {
                PostDetailsScreenContent(
                    state = state,
                    onRefresh = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("loadingSpinner").assertIsDisplayed()
        composeTestRule.onNodeWithText("Retry").assertIsNotDisplayed()
    }


    @Test
    fun errorState_postWithCommentsIsNull_showsErrorMessageAndRetryButton() {
        val state = PostDetailsUiState(
            isLoading = false,
            postDetails = null,
            errorMessage = "No internet connection."
        )

        var retryClicked = false

        composeTestRule.setContent {
            NewsFeedTheme {
                PostDetailsScreenContent(
                    state = state,
                    onRefresh = { retryClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("No internet connection.").assertIsDisplayed()

        val retryButton = composeTestRule.onNodeWithText("Retry")
        retryButton.assertIsDisplayed()
        retryButton.performClick()

        assert(retryClicked)
    }


    @Test
    fun successState_hasData_rendersCommentItems() {
        val postDetailsMock = PostDetailsUiModel(
            post = PostUiModel(userId = 1, id = 1, title = "First Post", body = "Body 1"),
            comments = listOf(
                CommentUiModel(
                    postId = 1,
                    id = 1,
                    name = "Commenter1",
                    email = "example1@email.com",
                    body = "Comment1"
                ),
                CommentUiModel(
                    postId = 1,
                    id = 2,
                    name = "Commenter2",
                    email = "example2@email.com",
                    body = "Comment2"
                ),
            )
        )

        val state = PostDetailsUiState(
            isLoading = false,
            postDetails = postDetailsMock,
            errorMessage = null
        )

        composeTestRule.setContent {
            NewsFeedTheme {
                PostDetailsScreenContent(
                    state = state,
                    onRefresh = {}
                )
            }
        }

        composeTestRule.onNodeWithText("First Post").assertIsDisplayed()
        composeTestRule.onNodeWithText("Comment1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Comment2").assertIsDisplayed()
    }
}