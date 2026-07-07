package com.iuriirodyk.domain.exception

sealed class PostException(message: String? = null, cause: Throwable? = null) : Exception(message, cause)