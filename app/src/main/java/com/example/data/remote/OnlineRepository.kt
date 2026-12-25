package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.game.BattleEngine
import com.example.model.BlueLockCatalog
import com.example.model.OnlineConstants
import com.example.model.OnlineMatch
import com.example.model.OnlineMatchStatus
import com.example.model.OnlineProfile
import com.example.model.PlayerProfile
import com.google.firebase.auth.FirebaseAuth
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

class OnlineRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google to use Online Mode.")
        }
        return uid
    }

    fun currentDisplayName(): String {
        val user = auth.currentUser
        val fromName = user?.displayName?.trim()
        if (!fromName.isNullOrEmpty()) return OnlineConstants.sanitizeName(fromName)
        return "Egoist #${(user?.uid?.takeLast(4) ?: "0011").uppercase()}"
    }

    fun observeMyProfile(): Flow<OnlineProfile?> = flow {
        val uid = requireUserId()
        val path = "$COLLECTION_PROFILES/$uid"
        emitAll(
            db.collection(COLLECTION_PROFILES).document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            OnlineProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val (firestoreError, _) = unwrapFirestoreRootError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(): Flow<List<OnlineProfile>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection(COLLECTION_PROFILES)
                .whereEqualTo("publicListing", true)
                .limit(LEADERBOARD_LIMIT)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        OnlineProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<OnlineProfile> { it.rating }
                            .thenByDescending { it.wins }
                    )
                }
                .catch { error ->
                    val (firestoreError, _) = unwrapFirestoreRootError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(
                            firestoreError ?: error,
                            OperationType.LIST,
                            COLLECTION_PROFILES
                        )
                    }
                    throw error
                }
        )
    }

    fun observeOpenMatches(): Flow<List<OnlineMatch>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection(COLLECTION_MATCHES)
                .whereEqualTo("status", OnlineMatchStatus.WAITING.wireValue)
                .limit(OPEN_LOBBY_LIMIT)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        OnlineMatch::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val (firestoreError, _) = unwrapFirestoreRootError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(
                            firestoreError ?: error,
                            OperationType.LIST,
                            COLLECTION_MATCHES
                        )
                    }
                    throw error
                }
        )
    }

    fun observeMyMatches(): Flow<List<OnlineMatch>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection(COLLECTION_MATCHES)
                .whereArrayContains("memberUids", uid)
                .limit(MY_MATCHES_LIMIT)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        OnlineMatch::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val (firestoreError, _) = unwrapFirestoreRootError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(
                            firestoreError ?: error,
                            OperationType.LIST,
                            COLLECTION_MATCHES
                        )
                    }
                    throw error
                }
        )
    }

    fun observeMatch(matchId: String): Flow<OnlineMatch?> = flow {
        val uid = requireUserId()
        val path = "$COLLECTION_MATCHES/$matchId"
        emitAll(
            db.collection(COLLECTION_MATCHES).document(matchId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            OnlineMatch::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val (firestoreError, _) = unwrapFirestoreRootError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun syncMyProfile(localProfile: PlayerProfile, displayName: String): Result<Unit> {
        var path = "$COLLECTION_PROFILES/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection(COLLECTION_PROFILES).document(uid)
            path = docRef.path

            val safeDeck = localProfile.activeDeckIds
                .ifEmpty { BlueLockCatalog.STARTER_DECK_IDS }
                .take(8)
            val avgOvr = safeDeck
                .map { BlueLockCatalog.getCard(it).ovr }
                .average()
                .toLong()
                .coerceIn(50L, 99L)
            val safeName = OnlineConstants.sanitizeName(displayName)
            val safeRank = localProfile.blueLockRank.coerceIn(1L, 300L)

            val snap = docRef.get().await()
            if (!snap.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "blueLockRank" to safeRank,
                    "rating" to OnlineConstants.INITIAL_RATING,
                    "wins" to 0L,
                    "losses" to 0L,
                    "goalsScored" to 0L,
                    "squadAvgOvr" to avgOvr,
                    "deckCardIds" to safeDeck,
                    "publicListing" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "displayName" to safeName,
                    "blueLockRank" to safeRank,
                    "squadAvgOvr" to avgOvr,
                    "deckCardIds" to safeDeck,
                    "publicListing" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createMatch(hostName: String, deckCardIds: List<String>): Result<String> {
        var path = COLLECTION_MATCHES
        return try {
            val uid = requireUserId()
            val safeDeck = deckCardIds.ifEmpty { BlueLockCatalog.STARTER_DECK_IDS }.take(8)
            val starterCard = BlueLockCatalog.getCard(safeDeck.first())
            val maxHp = OnlineConstants.computeMaxHp(starterCard)
            val safeHostName = OnlineConstants.sanitizeName(hostName)

            val docRef = db.collection(COLLECTION_MATCHES).document()
            path = docRef.path

            val payload = mapOf(
                "hostUid" to uid,
                "hostName" to safeHostName,
                "hostDeckCardIds" to safeDeck,
                "memberUids" to listOf(uid),
                "status" to OnlineMatchStatus.WAITING.wireValue,
                "turnUid" to uid,
                "turnNumber" to 1L,
                "hostPoints" to 0L,
                "guestPoints" to 0L,
                "hostActiveCardId" to starterCard.id,
                "hostActiveHp" to maxHp,
                "hostActiveMaxHp" to maxHp,
                "hostActiveEnergy" to 0L,
                "hostActiveIndex" to 0L,
                "guestActiveHp" to 0L,
                "guestActiveMaxHp" to 0L,
                "guestActiveEnergy" to 0L,
                "guestActiveIndex" to 0L,
                "lastActionMessage" to OnlineConstants.sanitizeMessage("$safeHostName opened a 1v1 arena!"),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinMatch(
        match: OnlineMatch,
        guestName: String,
        guestDeckCardIds: List<String>
    ): Result<Unit> {
        val path = "$COLLECTION_MATCHES/${match.id}"
        return try {
            val uid = requireUserId()
            require(match.id.isNotBlank()) { "Match ID is blank" }
            require(match.hostUid != uid) { "You cannot join your own match" }
            require(match.parsedStatus == OnlineMatchStatus.WAITING) { "Match is no longer waiting" }

            val safeDeck = guestDeckCardIds.ifEmpty { BlueLockCatalog.STARTER_DECK_IDS }.take(8)
            val starterCard = BlueLockCatalog.getCard(safeDeck.first())
            val maxHp = OnlineConstants.computeMaxHp(starterCard)
            val safeGuestName = OnlineConstants.sanitizeName(guestName)

            val payload = mapOf(
                "guestUid" to uid,
                "guestName" to safeGuestName,
                "guestDeckCardIds" to safeDeck,
                "memberUids" to listOf(match.hostUid, uid),
                "status" to OnlineMatchStatus.ACTIVE.wireValue,
                "guestActiveCardId" to starterCard.id,
                "guestActiveHp" to maxHp,
                "guestActiveMaxHp" to maxHp,
                "guestActiveEnergy" to 0L,
                "guestActiveIndex" to 0L,
                "lastActionMessage" to OnlineConstants.sanitizeMessage(
                    "$safeGuestName joined! ${match.hostName} to move first."
                ),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection(COLLECTION_MATCHES).document(match.id).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitTurnAction(
        match: OnlineMatch,
        attackIndex: Int?,
        attachEnergyThisTurn: Boolean
    ): Result<TurnOutcome> {
        val path = "$COLLECTION_MATCHES/${match.id}"
        return try {
            val uid = requireUserId()
            require(match.parsedStatus == OnlineMatchStatus.ACTIVE) { "Match is not active" }
            require(match.turnUid == uid) { "Not your turn" }
            val opponentUid = match.opponentUid(uid) ?: error("Opponent missing")
            val isHost = match.isHost(uid)

            var hostCardId = match.hostActiveCardId
            var hostHp = match.hostActiveHp
            var hostMaxHp = match.hostActiveMaxHp
            var hostEnergy = match.hostActiveEnergy
            var hostIndex = match.hostActiveIndex
            var hostPoints = match.hostPoints

            var guestCardId = match.guestActiveCardId ?: error("Guest active striker missing")
            var guestHp = match.guestActiveHp
            var guestMaxHp = match.guestActiveMaxHp
            var guestEnergy = match.guestActiveEnergy
            var guestIndex = match.guestActiveIndex
            var guestPoints = match.guestPoints

            // Attach 1 Ego Energy for this turn if chosen (or charging)
            val energyGain = if (attachEnergyThisTurn || attackIndex == null) 1L else 0L
            if (isHost) {
                hostEnergy = (hostEnergy + energyGain).coerceAtMost(15L)
            } else {
                guestEnergy = (guestEnergy + energyGain).coerceAtMost(15L)
            }

            val myCard = BlueLockCatalog.getCard(if (isHost) hostCardId else guestCardId)
            val oppCard = BlueLockCatalog.getCard(if (isHost) guestCardId else hostCardId)
            val myEnergyNow = (if (isHost) hostEnergy else guestEnergy).toInt()
            val myDeck = if (isHost) match.hostDeckCardIds else (match.guestDeckCardIds ?: emptyList())
            val oppDeck = if (isHost) (match.guestDeckCardIds ?: emptyList()) else match.hostDeckCardIds

            var nextStatus = OnlineMatchStatus.ACTIVE.wireValue
            var nextWinnerUid: String? = null
            var goalsDelta = 0
            val message: String

            if (attackIndex == null) {
                message = "${myCard.name} charged +1 ⚡ Ego Energy!"
            } else {
                val attacks = BattleEngine.getAttacks(myCard)
                val attack = attacks.getOrNull(attackIndex) ?: error("Invalid attack")
                require(myEnergyNow >= attack.energyCost) { "Need ${attack.energyCost} ⚡ for ${attack.name}" }
                val weaknessHit = BattleEngine.hasWeaknessBonus(myCard, oppCard)
                val dmg = BattleEngine.previewDamage(myCard, oppCard, attack).toLong()
                val newOppHp = ((if (isHost) guestHp else hostHp) - dmg).coerceAtLeast(0L)

                if (newOppHp > 0L) {
                    if (isHost) guestHp = newOppHp else hostHp = newOppHp
                    val weakTag = if (weaknessHit) " (+20 WK!)" else ""
                    message = "${myCard.name} used ${attack.name} for $dmg DMG$weakTag!"
                } else {
                    // Goal (KO)!
                    goalsDelta = 1
                    val nextOppIdx = (if (isHost) guestIndex else hostIndex) + 1L
                    val newMyPoints = (if (isHost) hostPoints else guestPoints) + 1L
                    if (isHost) hostPoints = newMyPoints.coerceAtMost(3L)
                    else guestPoints = newMyPoints.coerceAtMost(3L)

                    val oppOutOfStrikers = nextOppIdx.toInt() >= oppDeck.size
                    if (newMyPoints >= OnlineConstants.POINTS_TO_WIN || oppOutOfStrikers) {
                        if (isHost) guestHp = 0L else hostHp = 0L
                        nextStatus = OnlineMatchStatus.FINISHED.wireValue
                        nextWinnerUid = uid
                        message = "GOAL!! ${myCard.name} won the match with ${attack.name}!"
                    } else {
                        val nextOppCard = BlueLockCatalog.getCard(oppDeck[nextOppIdx.toInt()])
                        val nextOppMaxHp = OnlineConstants.computeMaxHp(nextOppCard)
                        if (isHost) {
                            guestIndex = nextOppIdx
                            guestCardId = nextOppCard.id
                            guestHp = nextOppMaxHp
                            guestMaxHp = nextOppMaxHp
                            guestEnergy = 0L
                        } else {
                            hostIndex = nextOppIdx
                            hostCardId = nextOppCard.id
                            hostHp = nextOppMaxHp
                            hostMaxHp = nextOppMaxHp
                            hostEnergy = 0L
                        }
                        message = "GOAL!! +1 PT! ${nextOppCard.name} steps onto the pitch!"
                    }
                }
            }

            val payload = buildMap<String, Any> {
                put("status", nextStatus)
                put("turnUid", if (nextStatus == OnlineMatchStatus.FINISHED.wireValue) uid else opponentUid)
                put("turnNumber", (match.turnNumber + 1L).coerceAtMost(200L))
                put("hostPoints", hostPoints)
                put("guestPoints", guestPoints)
                if (nextWinnerUid != null) put("winnerUid", nextWinnerUid)
                put("hostActiveCardId", hostCardId)
                put("hostActiveHp", hostHp)
                put("hostActiveMaxHp", hostMaxHp)
                put("hostActiveEnergy", hostEnergy)
                put("hostActiveIndex", hostIndex.coerceAtMost(8L))
                put("guestActiveCardId", guestCardId)
                put("guestActiveHp", guestHp)
                put("guestActiveMaxHp", guestMaxHp)
                put("guestActiveEnergy", guestEnergy)
                put("guestActiveIndex", guestIndex.coerceAtMost(8L))
                put("lastActionMessage", OnlineConstants.sanitizeMessage(message))
                put("updatedAt", FieldValue.serverTimestamp())
            }

            db.collection(COLLECTION_MATCHES).document(match.id).update(payload).await()
            val finishedAndWon = nextStatus == OnlineMatchStatus.FINISHED.wireValue && nextWinnerUid == uid
            Result.success(TurnOutcome(finishedAndWon = finishedAndWon, goalsScored = goalsDelta))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun forfeitOrCancelMatch(match: OnlineMatch): Result<Unit> {
        val path = "$COLLECTION_MATCHES/${match.id}"
        return try {
            val uid = requireUserId()
            require(match.parsedStatus != OnlineMatchStatus.FINISHED) { "Match already finished" }
            val opponentUid = match.opponentUid(uid)
            val msg = if (opponentUid != null) {
                "${OnlineConstants.sanitizeName(currentDisplayName())} forfeited."
            } else {
                "Lobby closed by host."
            }
            val payload = buildMap<String, Any> {
                put("status", OnlineMatchStatus.FINISHED.wireValue)
                if (opponentUid != null) put("winnerUid", opponentUid)
                put("lastActionMessage", OnlineConstants.sanitizeMessage(msg))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection(COLLECTION_MATCHES).document(match.id).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWaitingMatch(matchId: String): Result<Unit> {
        val path = "$COLLECTION_MATCHES/$matchId"
        return try {
            requireUserId()
            db.collection(COLLECTION_MATCHES).document(matchId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun recordMatchOutcome(won: Boolean, goalsScored: Int): Result<Unit> {
        var path = "$COLLECTION_PROFILES/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection(COLLECTION_PROFILES).document(uid)
            path = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) return Result.success(Unit)

            val currentRating = (snap.data?.get("rating") as? Number)?.toLong() ?: OnlineConstants.INITIAL_RATING
            val currentWins = (snap.data?.get("wins") as? Number)?.toLong() ?: 0L
            val currentLosses = (snap.data?.get("losses") as? Number)?.toLong() ?: 0L
            val currentGoals = (snap.data?.get("goalsScored") as? Number)?.toLong() ?: 0L

            val nextRating = if (won) {
                (currentRating + OnlineConstants.WIN_RATING_DELTA).coerceAtMost(10000L)
            } else {
                (currentRating - OnlineConstants.LOSS_RATING_DELTA).coerceAtLeast(100L)
            }

            docRef.update(
                mapOf(
                    "rating" to nextRating,
                    "wins" to (currentWins + if (won) 1L else 0L).coerceAtMost(100000L),
                    "losses" to (currentLosses + if (won) 0L else 1L).coerceAtMost(100000L),
                    "goalsScored" to (currentGoals + goalsScored.toLong().coerceAtLeast(0L)).coerceAtMost(500000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    data class TurnOutcome(
        val finishedAndWon: Boolean,
        val goalsScored: Int
    )

    companion object {
        const val COLLECTION_PROFILES = "online_profiles"
        const val COLLECTION_MATCHES = "online_matches"
        private const val LEADERBOARD_LIMIT = 50L
        private const val OPEN_LOBBY_LIMIT = 25L
        private const val MY_MATCHES_LIMIT = 20L
    }
}
