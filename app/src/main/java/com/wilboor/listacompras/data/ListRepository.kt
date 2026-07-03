package com.wilboor.listacompras.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Toda a comunicação com o Firestore fica aqui.
 * O Firestore mantém as listas sincronizadas em tempo real entre todos os
 * celulares que apontam para o mesmo projeto Firebase.
 */
class ListRepository {

    private val db = Firebase.firestore
    private val listsRef = db.collection("shopping_lists")

    /** Emite a lista de listas ativas sempre que algo muda na nuvem. */
    fun observeLists(): Flow<List<ShoppingList>> = callbackFlow {
        val registration = listsRef
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val lists = snapshot?.documents?.map { doc ->
                    ShoppingList(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        owner = doc.getString("owner") ?: ""
                    )
                } ?: emptyList()
                trySend(lists)
            }
        awaitClose { registration.remove() }
    }

    suspend fun createList(name: String, owner: String) {
        listsRef.add(
            mapOf(
                "name" to name,
                "owner" to owner,
                "createdAt" to Timestamp.now()
            )
        ).await()
    }

    suspend fun deleteList(id: String) {
        val items = listsRef.document(id).collection("items").get().await()
        for (doc in items.documents) {
            doc.reference.delete().await()
        }
        listsRef.document(id).delete().await()
    }

    /** Emite os itens de uma lista sempre que algo muda na nuvem. */
    fun observeItems(listId: String): Flow<List<ShoppingItem>> = callbackFlow {
        val registration = listsRef.document(listId).collection("items")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.map { doc ->
                    ShoppingItem(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        quantity = doc.getString("quantity") ?: "",
                        addedBy = doc.getString("addedBy") ?: "",
                        done = doc.getBoolean("done") ?: false
                    )
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    suspend fun addItem(listId: String, name: String, quantity: String, addedBy: String) {
        listsRef.document(listId).collection("items").add(
            mapOf(
                "name" to name,
                "quantity" to quantity,
                "addedBy" to addedBy,
                "done" to false,
                "createdAt" to Timestamp.now()
            )
        ).await()
    }

    suspend fun toggleItem(listId: String, itemId: String, done: Boolean) {
        listsRef.document(listId).collection("items").document(itemId)
            .update("done", done).await()
    }

    suspend fun deleteItem(listId: String, itemId: String) {
        listsRef.document(listId).collection("items").document(itemId).delete().await()
    }
}
