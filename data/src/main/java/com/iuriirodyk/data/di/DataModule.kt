package com.iuriirodyk.data.di

import android.content.Context
import androidx.room.Room
import com.iuriirodyk.data.PostRepositoryImpl
import com.iuriirodyk.data.local.PostDao
import com.iuriirodyk.data.local.PostDatabase
import com.iuriirodyk.data.remote.PostInterceptor
import com.iuriirodyk.data.remote.PostRemoteApi
import com.iuriirodyk.domain.PostRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    abstract fun bindPostRepository(
        postRepositoryImpl: PostRepositoryImpl
    ): PostRepository

    companion object {

        @Provides
        @Singleton
        fun providePostClient(): OkHttpClient {
            val builder = OkHttpClient.Builder()
                .addInterceptor(PostInterceptor())
            return builder.build()
        }

        @Provides
        @Singleton
        fun provideRetrofit(@BaseUrl baseUrl: String, client: OkHttpClient): Retrofit {
            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build()
        }

        @Provides
        @Singleton
        fun providePostRemoteApi(retrofit: Retrofit): PostRemoteApi {
            return retrofit.create(PostRemoteApi::class.java)
        }

        @Provides
        @Singleton
        fun providePostDatabase(@ApplicationContext context: Context) : PostDatabase {
            return Room.databaseBuilder(
                context,
                PostDatabase::class.java,
                "post_database"
            ).build()
        }

        @Provides
        @Singleton
        fun providePostDao(database: PostDatabase): PostDao {
            return database.postDao()
        }
    }
}