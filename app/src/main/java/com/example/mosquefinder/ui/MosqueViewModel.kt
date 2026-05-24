package com.example.mosquefinder.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mosquefinder.data.Mosque
import com.example.mosquefinder.data.MosqueRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MosqueViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = MosqueRepository(app.applicationContext)

    val mosques: StateFlow<List<Mosque>> =
        repository.observeAll().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun mosqueById(id: Long): Mosque? = mosques.value.firstOrNull { it.id == id }

    fun save(mosque: Mosque, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.save(mosque)
            onSaved(id)
        }
    }

    fun delete(mosque: Mosque) {
        viewModelScope.launch { repository.delete(mosque) }
    }

    fun savePhoto(uri: Uri, onSaved: (String?) -> Unit) {
        viewModelScope.launch {
            onSaved(repository.savePhoto(uri))
        }
    }
}
