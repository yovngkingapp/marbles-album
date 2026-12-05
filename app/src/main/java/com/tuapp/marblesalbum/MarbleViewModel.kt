package com.tuapp.marblesalbum

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MarbleViewModel(app: Application) : AndroidViewModel(app) {
    private val _marbles = MutableStateFlow(SimpleStore.load(app))
    val marbles: StateFlow<List<Marble>> = _marbles.asStateFlow()

    fun addMarble(marble: Marble) {
        _marbles.value = _marbles.value + marble
        SimpleStore.save(getApplication(), _marbles.value)
    }

    fun deleteMarble(id: String) {
        _marbles.value = _marbles.value.filterNot { it.id == id }
        SimpleStore.save(getApplication(), _marbles.value)
    }
}
