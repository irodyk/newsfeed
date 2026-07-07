package com.iuriirodyk.data

sealed interface Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>
    data class Error<out T>(val exception: Throwable, val cachedData: T? = null) : Resource<T>
    object Loading : Resource<Nothing>
}