package com.iuriirodyk.data.util

import com.iuriirodyk.domain.exception.GenericPostException
import com.iuriirodyk.domain.exception.NoNetworkException
import com.iuriirodyk.domain.exception.PostException
import com.iuriirodyk.domain.exception.ServerException
import retrofit2.HttpException
import java.io.IOException

internal fun Throwable.toDomainException(): PostException {
    return when (this) {
        is IOException -> NoNetworkException(cause = this)
        is HttpException -> ServerException(errorCode = this.code(), cause = this)
        else -> GenericPostException(cause = this)
    }
}