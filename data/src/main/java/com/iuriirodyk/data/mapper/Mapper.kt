package com.iuriirodyk.data.mapper

import com.iuriirodyk.data.local.entity.CommentEntity
import com.iuriirodyk.data.local.entity.PostEntity
import com.iuriirodyk.data.local.entity.PostWithCommentsEntity
import com.iuriirodyk.data.remote.model.CommentModel
import com.iuriirodyk.data.remote.model.PostModel
import com.iuriirodyk.domain.model.Comment
import com.iuriirodyk.domain.model.Post
import com.iuriirodyk.domain.model.PostWithComments

// POSTS
// 1. Network to Database
fun PostModel.toEntity(): PostEntity {
    return PostEntity(
        id = this.id,
        userId = this.userId,
        title = this.title,
        body = this.body
    )
}

// 2. Database to Domain
fun PostEntity.toDomain(): Post {
    return Post(
        id = this.id,
        userId = this.userId,
        title = this.title,
        body = this.body
    )
}


// COMMENTS
// 1. Network to Database
fun CommentModel.toEntity(): CommentEntity {
    return CommentEntity(
        id = this.id,
        postId = this.postId,
        name = this.name,
        email = this.email,
        body = this.body
    )
}

// 2. Database to Domain
fun CommentEntity.toDomain(): Comment {
    return Comment(
        id = this.id,
        postId = this.postId,
        name = this.name,
        email = this.email,
        body = this.body
    )
}

//POST WITH COMMENTS
// Database to Domain
fun PostWithCommentsEntity.toDomain(): PostWithComments {
    return PostWithComments(
        post = this.post.toDomain(),
        comments = this.comments.map { it.toDomain() }
    )
}