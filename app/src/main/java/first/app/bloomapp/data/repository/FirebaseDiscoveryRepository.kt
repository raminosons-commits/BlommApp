package first.app.bloomapp.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import first.app.bloomapp.data.model.Discovery
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseDiscoveryRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val discoveriesCollection = firestore.collection("discoveries")

    /**
     * Retourne un flux temps réel de toutes les découvertes d'un utilisateur, triées du plus récent au plus ancien.
     */
    fun getAllDiscoveries(userId: String): Flow<List<Discovery>> = callbackFlow {
        val subscription = discoveriesCollection
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirebaseRepo", "Error loading discoveries", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val discoveries = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Discovery::class.java)?.copy(id = doc.id)
                } ?: emptyList()

                // Debug log pour suivre les résultats et le userId utilisé
                Log.d("FirebaseRepo", "Découvertes reçues : ${discoveries.size} pour userId=$userId")
                trySend(discoveries)
            }

        awaitClose { subscription.remove() }
    }

    /**
     * Insère une nouvelle découverte et retourne l'ID du document créé.
     */
    suspend fun insertDiscovery(discovery: Discovery): String {
        Log.d("FirebaseRepo", "Insertion découverte pour userId=${discovery.userId}")
        val docRef = discoveriesCollection.add(discovery).await()
        return docRef.id
    }

    /**
     * Supprime une découverte précise.
     */
    suspend fun deleteDiscovery(discovery: Discovery) {
        if (discovery.id.isNotEmpty()) {
            discoveriesCollection.document(discovery.id).delete().await()
        }
    }

    /**
     * Récupère une découverte par son ID.
     */
    suspend fun getDiscoveryById(id: String): Discovery? {
        return try {
            val doc = discoveriesCollection.document(id).get().await()
            doc.toObject(Discovery::class.java)?.copy(id = doc.id)
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "Error getting discovery by id", e)
            null
        }
    }

    /**
     * Supprime toutes les découvertes d'un utilisateur.
     */
    suspend fun deleteAllDiscoveriesByUser(userId: String) {
        val snapshot = discoveriesCollection
            .whereEqualTo("userId", userId)
            .get()
            .await()

        for (doc in snapshot.documents) {
            doc.reference.delete().await()
        }
    }
}
