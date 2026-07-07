package com.iuriirodyk.newsfeed.post.mapper

import com.iuriirodyk.domain.model.Post
import com.iuriirodyk.newsfeed.post.model.PostUiModel

fun Post.toUiModel() = PostUiModel(
    id = this.id,
    userId = this.userId,
    title = this.title,
    body = this.body
)