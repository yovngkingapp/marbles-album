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
        // Cargar caché local primero
        _marbles.value = SimpleStore.load(app)
        // Escuchar cambios en Firestore
        listenerRegistration = collection.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            if (snapshot != null) {
                val remoteMarbles = snapshot.toObjects(Marble::class.java)
                _marbles.value = remoteMarbles
                // Actualizar caché local
                SimpleStore.save(app, remoteMarbles)
            }
        }
    }

    fun addMarble(marble: Marble) {
        // Guardar en Firestore (esto disparará el listener y actualizará la lista)
        collection.document(marble.id).set(marble)
    }

    fun deleteMarble(id: String) {
        collection.document(id).delete()
    }

    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
    }
}
