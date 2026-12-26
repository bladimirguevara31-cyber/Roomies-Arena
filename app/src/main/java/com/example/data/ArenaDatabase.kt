package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FighterEntity::class,
        GymEntity::class,
        BattleRecordEntity::class,
        TournamentConfigEntity::class,
        TournamentMatchEntity::class
    ],
    version = 3,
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

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE tournament_config ADD COLUMN tournamentName TEXT NOT NULL DEFAULT 'Copa Roomies Arena'"
                )
                db.execSQL(
                    "ALTER TABLE tournament_config ADD COLUMN targetPlayerCount INTEGER NOT NULL DEFAULT 12"
                )
            }
        }

        fun getInstance(context: Context): ArenaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ArenaDatabase::class.java,
                    "roomies_battle_arena.db"
                )
                    .addMigrations(MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
