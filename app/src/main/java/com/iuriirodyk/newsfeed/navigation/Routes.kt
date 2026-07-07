package com.iuriirodyk.newsfeed.navigation

import kotlinx.serialization.Serializable

@Serializable
data object PostRoute

@Serializable
data class PostDetailsRoute(val postId: Int)