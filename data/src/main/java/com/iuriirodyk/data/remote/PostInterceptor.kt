package com.iuriirodyk.data.remote

import okhttp3.Interceptor

class PostInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
        val request = chain.request()
        val newRequest = request.newBuilder()
            .addHeader("Content-Type", "application/json")
            .build()
        return chain.proceed(newRequest)
    }
}