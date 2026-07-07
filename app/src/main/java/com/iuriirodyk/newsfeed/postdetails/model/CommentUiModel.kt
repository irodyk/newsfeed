package com.iuriirodyk.newsfeed.postdetails.model

data class CommentUiModel (
    val id: Int,
    val postId: Int,
    val name: String,
    val email: String,
    val body: String
)