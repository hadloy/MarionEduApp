
package com.example.marioneduapp.data.cloud

import com.example.marioneduapp.database.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source

import kotlinx.coroutines.tasks.await

/**
 * Synchronises Room game results to Cloud Firestore.
 *
 * Room remains the local source of truth.
 * Firebase stores a cloud copy of the local results.
 */
class FirebaseScoreDataSource(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    // Sign in anonymously when needed.
    private suspend fun getUserId(): String {

        auth.currentUser?.let { user ->
            return user.uid
        }

        val result = auth.signInAnonymously().await()

        return requireNotNull(result.user?.uid) {
            "Firebase authentication failed."
        }
    }

    // Upload the current Room records to Firestore.
    suspend fun syncScores(localScores: List<User>) {

        val userId = getUserId()

        // Each installation can access only its own collection.
        val collection = firestore
            .collection("users")
            .document(userId)
            .collection("scores")

        // Retrieve the actual server records, not cached results.
        val remoteScores = collection
            .get(Source.SERVER)
            .await()

        // Use stable document IDs based on Room IDs.
        val localIds = localScores.map { score ->
            "score_${score.id}"
        }.toSet()

        // Copy every local result to Firebase.
        for (score in localScores) {

            val documentId = "score_${score.id}"

            val data = mapOf(
                "username" to score.username,
                "level" to score.level,
                "score" to score.score,
                "duration" to score.duration,
                "date" to score.date
            )

            collection
                .document(documentId)
                .set(data)
                .await()
        }

        // Remove cloud records deleted from Room.
        for (remoteScore in remoteScores.documents) {

            if (remoteScore.id !in localIds) {
                remoteScore.reference.delete().await()
            }
        }
    }
}
