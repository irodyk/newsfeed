package com.iuriirodyk.data.remote

import com.iuriirodyk.data.remote.model.CommentModel
import com.iuriirodyk.data.remote.model.PostModel
import kotlinx.coroutines.flow.Flow
import okhttp3.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface PostRemoteApi {

    @GET("/posts")
    suspend fun getPosts(): List<PostModel>

    @GET("/posts/{postId}/comments")
    suspend fun getPostCommentsById(@Path("postId") postId: Int): List<CommentModel>
}