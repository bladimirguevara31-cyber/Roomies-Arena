package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Debes iniciar sesión con Google antes de acceder a Firestore.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun sanitizeDocId(raw: String, fallbackPrefix: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return if (cleaned.isNotBlank()) cleaned else "${fallbackPrefix}_${System.currentTimeMillis()}"
    }

    private fun <T> safeSnapshots(
        uid: String,
        path: String,
        upstream: Flow<T>
    ): Flow<T> = upstream.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
    }

    fun observeFighters(userId: String): Flow<List<FighterEntity>> = flow {
        val uid = userId.ifBlank { requireUserId() }
        val path = "users/$uid/fighters"
        emitAll(
            safeSnapshots(
                uid = uid,
                path = path,
                upstream = userDoc(uid).collection("fighters")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            FirestoreFighter::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).map { it.toEntity() }
                            .sortedByDescending { it.xp }
                    }
            )
        )
    }

    fun observeGyms(userId: String): Flow<List<GymEntity>> = flow {
        val uid = userId.ifBlank { requireUserId() }
        val path = "users/$uid/gyms"
        emitAll(
            safeSnapshots(
                uid = uid,
                path = path,
                upstream = userDoc(uid).collection("gyms")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            FirestoreGym::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).map { it.toEntity() }
                            .sortedBy { it.createdAt }
                    }
            )
        )
    }

    fun observeBattles(userId: String): Flow<List<BattleRecordEntity>> = flow {
        val uid = userId.ifBlank { requireUserId() }
        val path = "users/$uid/battles"
        emitAll(
            safeSnapshots(
                uid = uid,
                path = path,
                upstream = userDoc(uid).collection("battles")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            FirestoreBattle::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).map { it.toEntity() }
                            .sortedByDescending { it.timestamp }
                    }
            )
        )
    }

    fun observeTournamentConfig(userId: String): Flow<TournamentConfigEntity?> = flow {
        val uid = userId.ifBlank { requireUserId() }
        val path = "users/$uid/tournament/config"
        emitAll(
            safeSnapshots(
                uid = uid,
                path = path,
                upstream = userDoc(uid).collection("tournament").document("config")
                    .snapshots()
                    .map { snapshot ->
                        if (snapshot.exists()) {
                            snapshot.toObject(
                                FirestoreTournamentConfig::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )?.toEntity()
                        } else {
                            null
                        }
                    }
            )
        )
    }

    fun observeTournamentMatches(userId: String): Flow<List<TournamentMatchEntity>> = flow {
        val uid = userId.ifBlank { requireUserId() }
        val path = "users/$uid/tournamentMatches"
        emitAll(
            safeSnapshots(
                uid = uid,
                path = path,
                upstream = userDoc(uid).collection("tournamentMatches")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            FirestoreTournamentMatch::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).map { it.toEntity() }
                            .sortedBy { it.roundOrder }
                    }
            )
        )
    }

    suspend fun hasRemoteGyms(): Result<Boolean> {
        var path = "users/unauthenticated/gyms"
        return try {
            val uid = requireUserId()
            path = "users/$uid/gyms"
            val snap = userDoc(uid).collection("gyms").limit(1).get().await()
            Result.success(!snap.isEmpty)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun upsertFighter(entity: FighterEntity, isUpdate: Boolean): Result<Unit> {
        var docPath = "users/unauthenticated/fighters/${entity.id}"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(entity.id, "fighter")
            val docRef = userDoc(uid).collection("fighters").document(docId)
            docPath = docRef.path
            if (isUpdate) {
                val existing = docRef.get().await()
                if (existing.exists()) {
                    docRef.update(FirestoreFighter.fromEntityToUpdateMap(entity)).await()
                } else {
                    docRef.set(FirestoreFighter.fromEntityToCreateMap(entity)).await()
                }
            } else {
                docRef.set(FirestoreFighter.fromEntityToCreateMap(entity)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isUpdate) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFighter(fighterId: String): Result<Unit> {
        var docPath = "users/unauthenticated/fighters/$fighterId"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(fighterId, "fighter")
            val docRef = userDoc(uid).collection("fighters").document(docId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertGym(entity: GymEntity, isUpdate: Boolean = false): Result<Unit> {
        var docPath = "users/unauthenticated/gyms/${entity.id}"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(entity.id, "gym")
            val docRef = userDoc(uid).collection("gyms").document(docId)
            docPath = docRef.path
            if (isUpdate) {
                val existing = docRef.get().await()
                if (existing.exists()) {
                    docRef.update(FirestoreGym.fromEntityToUpdateMap(entity)).await()
                } else {
                    docRef.set(FirestoreGym.fromEntityToCreateMap(entity)).await()
                }
            } else {
                docRef.set(FirestoreGym.fromEntityToCreateMap(entity)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isUpdate) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createBattle(entity: BattleRecordEntity): Result<Unit> {
        var docPath = "users/unauthenticated/battles/${entity.id}"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(entity.id, "battle")
            val docRef = userDoc(uid).collection("battles").document(docId)
            docPath = docRef.path
            docRef.set(FirestoreBattle.fromEntityToCreateMap(entity)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateBattleBadge(battleId: String, badgeAwardedId: String): Result<Unit> {
        var docPath = "users/unauthenticated/battles/$battleId"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(battleId, "battle")
            val docRef = userDoc(uid).collection("battles").document(docId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "badgeAwardedId" to badgeAwardedId.take(128),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertTournamentConfig(entity: TournamentConfigEntity): Result<Unit> {
        var docPath = "users/unauthenticated/tournament/config"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("tournament").document("config")
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(FirestoreTournamentConfig.fromEntityToUpdateMap(entity)).await()
            } else {
                docRef.set(FirestoreTournamentConfig.fromEntityToCreateMap(entity)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertTournamentMatch(entity: TournamentMatchEntity): Result<Unit> {
        var docPath = "users/unauthenticated/tournamentMatches/${entity.id}"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(entity.id, "tm")
            val docRef = userDoc(uid).collection("tournamentMatches").document(docId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(FirestoreTournamentMatch.fromEntityToUpdateMap(entity)).await()
            } else {
                docRef.set(FirestoreTournamentMatch.fromEntityToCreateMap(entity)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearTournamentMatches(): Result<Unit> {
        var path = "users/unauthenticated/tournamentMatches"
        return try {
            val uid = requireUserId()
            path = "users/$uid/tournamentMatches"
            val snap = userDoc(uid).collection("tournamentMatches").get().await()
            for (doc in snap.documents) {
                doc.reference.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun pushFullSnapshot(
        fighters: List<FighterEntity>,
        gyms: List<GymEntity>,
        battles: List<BattleRecordEntity>,
        tournamentConfig: TournamentConfigEntity?,
        tournamentMatches: List<TournamentMatchEntity>
    ): Result<String> {
        return try {
            gyms.forEach { gym -> upsertGym(gym, isUpdate = true).getOrThrow() }
            fighters.forEach { fighter -> upsertFighter(fighter, isUpdate = true).getOrThrow() }
            battles.forEach { battle ->
                val uid = requireUserId()
                val docId = sanitizeDocId(battle.id, "battle")
                val docRef = userDoc(uid).collection("battles").document(docId)
                if (!docRef.get().await().exists()) {
                    createBattle(battle).getOrThrow()
                }
            }
            tournamentConfig?.let { upsertTournamentConfig(it).getOrThrow() }
            tournamentMatches.forEach { upsertTournamentMatch(it).getOrThrow() }
            Result.success("Datos sincronizados con Firebase Firestore.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun pullFullSnapshot(): Result<BackupPayload> {
        return try {
            val uid = requireUserId()
            val gyms = userDoc(uid).collection("gyms").get().await()
                .toObjects(FirestoreGym::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toEntity() }
            val fighters = userDoc(uid).collection("fighters").get().await()
                .toObjects(FirestoreFighter::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toEntity() }
            val battles = userDoc(uid).collection("battles").get().await()
                .toObjects(FirestoreBattle::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toEntity() }
            val configSnap = userDoc(uid).collection("tournament").document("config").get().await()
            val config = if (configSnap.exists()) {
                configSnap.toObject(
                    FirestoreTournamentConfig::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )?.toEntity()
            } else null
            val matches = userDoc(uid).collection("tournamentMatches").get().await()
                .toObjects(FirestoreTournamentMatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toEntity() }
            Result.success(
                BackupPayload(
                    fighters = fighters,
                    gyms = gyms,
                    battles = battles,
                    tournamentConfig = config,
                    tournamentMatches = matches
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/${auth.currentUser?.uid}/snapshot")
            Result.failure(e)
        }
    }
}
