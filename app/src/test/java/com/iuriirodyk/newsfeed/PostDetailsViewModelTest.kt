package com.iuriirodyk.newsfeed

import app.cash.turbine.test
import com.iuriirodyk.domain.PostRepository
import com.iuriirodyk.domain.Resource
import com.iuriirodyk.domain.exception.GenericPostException
import com.iuriirodyk.domain.exception.NoNetworkException
import com.iuriirodyk.domain.model.Comment
import com.iuriirodyk.domain.model.Post
import com.iuriirodyk.domain.model.PostWithComments
import com.iuriirodyk.newsfeed.postdetails.PostDetailsViewModel
import com.iuriirodyk.newsfeed.postdetails.mapper.toUiModel
import com.iuriirodyk.newsfeed.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import junit.framework.Assert.assertNull
import junit.framework.Assert.assertTrue
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test


class PostDetailsViewModelTest {

    @get:Rule
    val mainDispatcherTestRule = MainDispatcherRule()

    private lateinit var postRepository: PostRepository
    private lateinit var viewModel: PostDetailsViewModel

    @Before
    fun setUp() {
        postRepository = mockk()
        viewModel = PostDetailsViewModel(postRepository)
    }

    @Test
    fun `observePosts success updates UI state with mapped posts`() = runTest {
        val mockPostWithComments = PostWithComments(
            post = Post(userId = 1, id = 1, title = "Title", body = "Body"),
            comments = listOf(
                Comment(postId = 1, id = 1, name = "Commenter1", email = "example1@email.com", body = "Comment1"),
                Comment(postId = 1, id = 2, name = "Commenter2", email = "example2@email.com", body = "Comment2")
            )
        )
        coEvery { postRepository.observePostWithComments(1) } returns flowOf(Resource.Success(mockPostWithComments))

        viewModel.observePostDetails(1)

        viewModel.postDetailsUiState.test {
            val state = awaitItem()
            assertEquals(mockPostWithComments.toUiModel().post.id, state.postDetails?.post?.id)
            assertNull(state.errorMessage)
            assertEquals(2, state.postDetails?.comments?.size)
            cancelAndConsumeRemainingEvents()
        }
    }


    @Test
    fun `observePosts network error updates UI state with specific error message`() = runTest {
        coEvery { postRepository.observePostWithComments(1) } returns flowOf(Resource.Error(NoNetworkException()))

        viewModel.observePostDetails(1)

        viewModel.postDetailsUiState.test {
            val state = awaitItem()
            assertNull(state.postDetails)
            assertEquals("Please check your internet connection.", state.errorMessage)
            cancelAndConsumeRemainingEvents()
        }
    }


    @Test
    fun `loadPosts success toggles loading state and completes`() = runTest {
        coEvery { postRepository.refreshComments(1) } returns Resource.Success(Unit)

        viewModel.refreshPostDetails(1)

        viewModel.postDetailsUiState.test {
            val state = awaitItem()
            assertEquals(false, state.isLoading)
            assertNull(state.errorMessage)
            assertFalse(state.isCachedCopy)
            cancelAndConsumeRemainingEvents()
        }
    }


    @Test
    fun `loadPosts failure sets error message and flags cached copy`() = runTest {
        coEvery { postRepository.refreshComments(1) } returns Resource.Error(GenericPostException())

        viewModel.refreshPostDetails(1)

        viewModel.postDetailsUiState.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertEquals("An unexpected error occurred.", state.errorMessage)
            assertTrue(state.isCachedCopy)
            cancelAndConsumeRemainingEvents()
        }
    }


    @Test
    fun `clearError sets error message to null`() = runTest {
        coEvery { postRepository.refreshComments(1) } returns Resource.Error(NoNetworkException())

        viewModel.refreshPostDetails(1)
        viewModel.clearError()

        viewModel.postDetailsUiState.test {
            val state = awaitItem()
            assertNull(state.errorMessage)
            cancelAndConsumeRemainingEvents()
        }
    }
}