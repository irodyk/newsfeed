package com.iuriirodyk.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.iuriirodyk.data.local.entity.CommentEntity
import com.iuriirodyk.data.local.entity.PostEntity
import com.iuriirodyk.data.local.entity.PostWithCommentsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {

    @Query("SELECT * FROM posts")
    fun getPosts(): Flow<List<PostEntity>>

    @Transaction
    @Query("SELECT * FROM posts WHERE id = :postId")
    fun getPostWithComments(postId: Int): Flow<PostWithCommentsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<PostEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<CommentEntity>)
}