package com.iuriirodyk.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.iuriirodyk.data.local.entity.CommentEntity
import com.iuriirodyk.data.local.entity.PostEntity

@Database(entities = [PostEntity::class, CommentEntity::class], version = 1)
abstract class PostDatabase : RoomDatabase() {

    abstract fun postDao(): PostDao
}