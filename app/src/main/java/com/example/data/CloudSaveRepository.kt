package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.LifeLegacy
import com.example.model.SavedLife
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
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

class CloudSaveRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    fun isAuthenticatedAs(userId: String): Boolean = auth.currentUser?.uid == userId

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Kailangan mag-sign in gamit ang Google bago mag-save sa cloud.")
    }

    fun observeLives(userId: String): Flow<List<SavedLife>> = flow {
        require(userId.isNotBlank()) { "Authenticated userId is required." }
        val path = "users/$userId/lives"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("lives")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedLife::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLegacies(userId: String): Flow<List<LifeLegacy>> = flow {
        require(userId.isNotBlank()) { "Authenticated userId is required." }
        val path = "users/$userId/legacies"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("legacies")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LifeLegacy::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createLife(life: SavedLife): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/lives"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users")
                .document(uid)
                .collection("lives")
                .document()
            docPath = docRef.path
            docRef.set(life.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateLife(life: SavedLife): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/lives/${life.id}"
        return try {
            val uid = requireUserId()
            require(life.id.isNotBlank()) { "Life ID must not be blank for update." }
            val docRef = db.collection("users")
                .document(uid)
                .collection("lives")
                .document(life.id)
            docPath = docRef.path
            docRef.update(life.toUpdateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteLife(lifeId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/lives/$lifeId"
        return try {
            val uid = requireUserId()
            require(lifeId.isNotBlank()) { "Life ID must not be blank for delete." }
            val docRef = db.collection("users")
                .document(uid)
                .collection("lives")
                .document(lifeId)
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

    suspend fun archiveLegacy(legacy: LifeLegacy): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/legacies"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users")
                .document(uid)
                .collection("legacies")
                .document()
            docPath = docRef.path
            docRef.set(legacy.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteLegacy(legacyId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/legacies/$legacyId"
        return try {
            val uid = requireUserId()
            require(legacyId.isNotBlank()) { "Legacy ID must not be blank for delete." }
            val docRef = db.collection("users")
                .document(uid)
                .collection("legacies")
                .document(legacyId)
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
}
