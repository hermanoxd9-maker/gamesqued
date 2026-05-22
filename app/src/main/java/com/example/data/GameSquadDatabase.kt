package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        User::class,
        GameRoom::class,
        Message::class,
        LfgPost::class,
        Friend::class,
        DirectMessage::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GameSquadDatabase : RoomDatabase() {
    abstract val dao: GameSquadDao

    companion object {
        @Volatile
        private var INSTANCE: GameSquadDatabase? = null

        fun getDatabase(context: Context): GameSquadDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameSquadDatabase::class.java,
                    "gamesquad_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
