package com.iuriirodyk.domain

import com.iuriirodyk.domain.model.Post
import com.iuriirodyk.domain.model.PostWithComments
import kotlinx.coroutines.flow.Flow

interface PostRepository {

    // remote call to refresh local data
    suspend fun refreshPosts(): Resource<Unit>
    suspend fun refreshComments(postId: Int): Resource<Unit>

    // get data from database
    suspend fun observePosts(): Flow<Resource<List<Post>>>
    suspend fun observePostWithComments(postId: Int): Flow<Resource<PostWithComments>>
}