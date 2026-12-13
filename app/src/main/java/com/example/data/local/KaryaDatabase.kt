package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ConversationEntity::class, MessageEntity::class, ArtifactEntity::class],
    version = 1,
    exportSchema = false
)
abstract class KaryaDatabase : RoomDatabase() {
    abstract fun karyaDao(): KaryaDao

    companion object {
        @Volatile
        private var INSTANCE: KaryaDatabase? = null

        fun getInstance(context: Context): KaryaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KaryaDatabase::class.java,
                    "karya_ai_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
