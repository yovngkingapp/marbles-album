package com.tuapp.marblesalbum

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MarbleViewModel(app: Application) : AndroidViewModel(app) {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("marbles")
    private var listenerRegistration: ListenerRegistration? = null

    private val _marbles = MutableStateFlow<List<Marble>>(emptyList())
    val marbles: StateFlow<List<Marble>> = _marbles.asStateFlow()

    init {
        try {
            _marbles.value = SimpleStore.load(app)
        } catch (e: Exception) { }

        listenerRegistration = collection.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            if (snapshot != null) {
                try {
                    val remoteMarbles = snapshot.toObjects(Marble::class.java)
                    _marbles.value = remoteMarbles
                    SimpleStore.save(app, remoteMarbles)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun addMarble(marble: Marble) {
        try {
            collection.document(marble.id).set(marble)
        } catch (e: Exception) { }
    }

    fun deleteMarble(id: String) {
        try {
            collection.document(id).delete()
        } catch (e: Exception) { }
    }

    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
    }
}
