package com.iuriirodyk.data

import app.cash.turbine.test
import com.iuriirodyk.data.local.PostDao
import com.iuriirodyk.data.local.entity.PostEntity
import com.iuriirodyk.data.remote.PostRemoteApi
import com.iuriirodyk.data.remote.model.PostModel
import com.iuriirodyk.domain.Resource
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class PostRepositoryImplTest {

    private lateinit var remoteDataSource: PostRemoteApi
    private lateinit var localDataSource: PostDao
    private lateinit var repository: PostRepositoryImpl

    @Before
    fun setUp() {
        remoteDataSource = mockk()
        localDataSource = mockk()
        repository = PostRepositoryImpl(remoteDataSource, localDataSource)
    }

    // =====================================================================================
    // Refresh Posts Tests
    // =====================================================================================

    @Test
    fun `refreshPosts success fetches from remote and saves to local`() = runTest {
        // Given
        val remoteMockList = listOf(PostModel(userId = 1, id = 1, title = "Test Title", body = "Test Body"))
        coEvery { remoteDataSource.getPosts() } returns remoteMockList
        coEvery { localDataSource.insertPosts(any()) } returns Unit

        // When
        val result = repository.refreshPosts()

        // Then
        assertTrue(result is Resource.Success)
        coVerify(exactly = 1) { remoteDataSource.getPosts() }
        coVerify(exactly = 1) { localDataSource.insertPosts(any()) }
    }

    @Test
    fun `refreshPosts failure catches exception and returns domain error`() = runTest {
        // Given
        val networkException = IOException("No internet connection")
        coEvery { remoteDataSource.getPosts() } throws networkException

        // When
        val result = repository.refreshPosts()

        // Then
        assertTrue(result is Resource.Error)
        coVerify(exactly = 1) { remoteDataSource.getPosts() }
        coVerify(exactly = 0) { localDataSource.insertPosts(any()) }
    }

    // =====================================================================================
    // Observe Posts Flow Tests
    // =====================================================================================

    @Test
    fun `observePosts emits local database updates wrapped in success resource`() = runTest {
        // Given
        val localEntities = listOf(PostEntity(userId = 1, id = 1, title = "Local Title", body = "Local Body"))
        every { localDataSource.getPosts() } returns flowOf(localEntities)

        // When & Then
        repository.observePosts().test {
            val emission = awaitItem()
            assertTrue(emission is Resource.Success)
            assertEquals(1, (emission as Resource.Success).data.size)
            assertEquals("Local Title", emission.data.first().title)
            awaitComplete()
        }
    }

    @Test
    fun `observePosts database error is caught and emits error resource`() = runTest {
        // Given
        val dbException = RuntimeException("Database corruption")
        every { localDataSource.getPosts() } returns flow { throw dbException }

        // When & Then
        repository.observePosts().test {
            val emission = awaitItem()
            assertTrue(emission is Resource.Error)
            awaitComplete()
        }
    }
}