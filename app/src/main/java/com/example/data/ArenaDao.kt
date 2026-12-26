package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FighterDao {
    @Query("SELECT * FROM fighters ORDER BY xp DESC, wins DESC, name ASC")
    fun observeAllFighters(): Flow<List<FighterEntity>>

    @Query("SELECT * FROM fighters ORDER BY xp DESC, wins DESC, name ASC")
    suspend fun getAllFightersOnce(): List<FighterEntity>

    @Query("SELECT * FROM fighters WHERE id = :id")
    suspend fun getFighterById(id: String): FighterEntity?

    @Query("SELECT COUNT(*) FROM fighters")
    suspend fun countFighters(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFighter(fighter: FighterEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(fighters: List<FighterEntity>)

    @Update
    suspend fun updateFighter(fighter: FighterEntity)

    @Query("DELETE FROM fighters WHERE id = :id")
    suspend fun deleteFighterById(id: String)

    @Query("DELETE FROM fighters")
    suspend fun deleteAll()
}

@Dao
interface GymDao {
    @Query("SELECT * FROM gyms ORDER BY createdAt ASC")
    fun observeAllGyms(): Flow<List<GymEntity>>

    @Query("SELECT * FROM gyms ORDER BY createdAt ASC")
    suspend fun getAllGymsOnce(): List<GymEntity>

    @Query("SELECT COUNT(*) FROM gyms")
    suspend fun countGyms(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGym(gym: GymEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(gyms: List<GymEntity>)

    @Query("DELETE FROM gyms")
    suspend fun deleteAll()
}

@Dao
interface BattleRecordDao {
    @Query("SELECT * FROM battle_records ORDER BY timestamp DESC")
    fun observeAllBattles(): Flow<List<BattleRecordEntity>>

    @Query("SELECT * FROM battle_records ORDER BY timestamp DESC")
    suspend fun getAllBattlesOnce(): List<BattleRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBattle(record: BattleRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<BattleRecordEntity>)

    @Query("DELETE FROM battle_records")
    suspend fun deleteAll()
}

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournament_config WHERE id = 1")
    fun observeConfig(): Flow<TournamentConfigEntity?>

    @Query("SELECT * FROM tournament_config WHERE id = 1")
    suspend fun getConfigOnce(): TournamentConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: TournamentConfigEntity)

    @Query("SELECT * FROM tournament_matches ORDER BY roundOrder ASC")
    fun observeMatches(): Flow<List<TournamentMatchEntity>>

    @Query("SELECT * FROM tournament_matches ORDER BY roundOrder ASC")
    suspend fun getMatchesOnce(): List<TournamentMatchEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: TournamentMatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatches(matches: List<TournamentMatchEntity>)

    @Query("DELETE FROM tournament_matches")
    suspend fun clearMatches()

    @Query("DELETE FROM tournament_config")
    suspend fun clearConfig()
}
