package com.iuriirodyk.newsfeed.postdetails.mapper

import com.iuriirodyk.domain.model.Comment
import com.iuriirodyk.domain.model.PostWithComments
import com.iuriirodyk.newsfeed.post.mapper.toUiModel
import com.iuriirodyk.newsfeed.postdetails.model.CommentUiModel
import com.iuriirodyk.newsfeed.postdetails.model.PostDetailsUiModel

fun Comment.toUiModel() = CommentUiModel(
    id = this.id,
    postId = this.postId,
    name = this.name,
    email = this.email,
    body = this.body
)


fun PostWithComments.toUiModel() = PostDetailsUiModel(
    post = this.post.toUiModel(),
    comments = this.comments.map { it.toUiModel() }.toList()
)