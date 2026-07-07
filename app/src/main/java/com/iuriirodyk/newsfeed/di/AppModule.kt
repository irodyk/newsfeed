package com.iuriirodyk.newsfeed.di

import com.iuriirodyk.data.di.BaseUrl
import com.iuriirodyk.newsfeed.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
class AppModule {

    @Provides
    @BaseUrl
    fun provideBaseUrl() = BuildConfig.BASE_URL
}