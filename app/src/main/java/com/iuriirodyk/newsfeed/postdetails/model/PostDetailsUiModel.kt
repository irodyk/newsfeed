package com.iuriirodyk.newsfeed.postdetails.model

import com.iuriirodyk.newsfeed.post.model.PostUiModel

class PostDetailsUiModel (
    val post: PostUiModel,
    val comments: List<CommentUiModel>?
)