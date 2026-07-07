package com.iuriirodyk.data

import com.iuriirodyk.data.local.PostDao
import com.iuriirodyk.data.local.entity.PostEntity
import com.iuriirodyk.data.mapper.toDomain
import com.iuriirodyk.data.mapper.toEntity
import com.iuriirodyk.data.remote.PostRemoteApi
import com.iuriirodyk.data.util.toDomainException
import com.iuriirodyk.domain.PostRepository
import com.iuriirodyk.domain.Resource
import com.iuriirodyk.domain.model.Post
import com.iuriirodyk.domain.model.PostWithComments
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class PostRepositoryImpl @Inject constructor(
    val remoteDataSource: PostRemoteApi,
    val localDataSource: PostDao
) : PostRepository {

    override suspend fun refreshPosts(): Resource<Unit> {
        try {
            val remotePosts = remoteDataSource.getPosts()
            localDataSource.insertPosts(remotePosts.map { it.toEntity() })
            return Resource.Success(Unit)
        } catch (e: Exception) {
            return Resource.Error(exception = e.toDomainException())
        }
    }

    override suspend fun refreshComments(postId: Int): Resource<Unit> {
        try {
            val remoteComments = remoteDataSource.getPostCommentsById(postId)
            localDataSource.insertComments(remoteComments.map { it.toEntity() })
            return Resource.Success(Unit)
        } catch (e: Exception) {
            return Resource.Error(exception = e.toDomainException())
        }
    }

    override suspend fun observePosts(): Flow<Resource<List<Post>>> {
        return localDataSource.getPosts()
            .map<List<PostEntity>, Resource<List<Post>>> { entities ->
                val posts = entities.map { it.toDomain() }
                Resource.Success(posts)
            }.catch { e ->
                emit(Resource.Error(exception = e.toDomainException()))
            }

    }

    override suspend fun observePostWithComments(postId: Int): Flow<Resource<PostWithComments>> {
        return localDataSource.getPostWithComments(postId)
            .map { entity ->
                val postWithComments = entity.toDomain()
                Resource.Success(postWithComments) as Resource<PostWithComments>
            }.catch { e ->
                emit(Resource.Error(exception = e.toDomainException()))
            }
    }
}