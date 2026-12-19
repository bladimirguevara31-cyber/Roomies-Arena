package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FighterEntity::class,
        GymEntity::class,
        BattleRecordEntity::class,
        TournamentConfigEntity::class,
        TournamentMatchEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class ArenaDatabase : RoomDatabase() {
    abstract fun fighterDao(): FighterDao
    abstract fun gymDao(): GymDao
    abstract fun battleRecordDao(): BattleRecordDao
    abstract fun tournamentDao(): TournamentDao

    companion object {
        @Volatile
        private var INSTANCE: ArenaDatabase? = null

        fun getInstance(context: Context): ArenaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ArenaDatabase::class.java,
                    "roomies_battle_arena.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
