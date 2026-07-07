package com.iuriirodyk.domain.exception

class ServerException(val errorCode: Int? = null, cause : Throwable? = null) : PostException(cause = cause)