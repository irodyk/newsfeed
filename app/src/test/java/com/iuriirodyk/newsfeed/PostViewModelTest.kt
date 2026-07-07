package com.iuriirodyk.newsfeed

import app.cash.turbine.test
import com.iuriirodyk.domain.PostRepository
import com.iuriirodyk.domain.Resource
import com.iuriirodyk.domain.exception.NoNetworkException
import com.iuriirodyk.domain.model.Post
import com.iuriirodyk.newsfeed.post.PostViewModel
import com.iuriirodyk.newsfeed.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class PostViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var postRepository: PostRepository
    private lateinit var viewModel: PostViewModel

    @Before
    fun setUp() {
        postRepository = mockk()
        viewModel = PostViewModel(postRepository)
    }

    // =====================================================================================
    // Observe Posts Tests
    // =====================================================================================

    @Test
    fun `observePosts success updates UI state with mapped posts`() = runTest {
        val mockPosts = listOf(Post(userId = 1, id = 1, title = "Title", body = "Body"))
        coEvery { postRepository.observePosts() } returns flowOf(Resource.Success(mockPosts))

        viewModel.observePosts()

        viewModel.postListState.test {
            val state = awaitItem()
            assertEquals(1, state.posts.size)
            assertEquals("Title", state.posts.first().title)
            assertNull(state.errorMessage)
        }
    }

    @Test
    fun `observePosts network error updates UI state with specific error message`() = runTest {
        coEvery { postRepository.observePosts() } returns flowOf(Resource.Error(NoNetworkException()))

        viewModel.observePosts()

        viewModel.postListState.test {
            val state = awaitItem()
            assertEquals("Please check your internet connection.", state.errorMessage)
            assertTrue(state.posts.isEmpty())
        }
    }

    // =====================================================================================
    // Load Posts Tests
    // =====================================================================================

    @Test
    fun `loadPosts success toggles loading state and completes`() = runTest {
        coEvery { postRepository.refreshPosts() } returns Resource.Success(Unit)

        viewModel.loadPosts()

        viewModel.postListState.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertNull(state.errorMessage)
            assertFalse(state.isCachedCopy)
        }
        coVerify(exactly = 1) { postRepository.refreshPosts() }
    }

    @Test
    fun `loadPosts failure sets error message and flags cached copy`() = runTest {
        coEvery { postRepository.refreshPosts() } returns Resource.Error(Exception("Generic error"))

        viewModel.loadPosts()

        viewModel.postListState.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertEquals("An unexpected error occurred.", state.errorMessage)
            assertTrue(state.isCachedCopy)
        }
    }

    // =====================================================================================
    // State Mutation Tests
    // =====================================================================================

    @Test
    fun `clearError sets error message to null`() = runTest {
        // Setup initial error state
        coEvery { postRepository.refreshPosts() } returns Resource.Error(NoNetworkException())
        viewModel.loadPosts()

        // Act
        viewModel.clearError()

        // Assert
        viewModel.postListState.test {
            val state = awaitItem()
            assertNull(state.errorMessage)
        }
    }
}