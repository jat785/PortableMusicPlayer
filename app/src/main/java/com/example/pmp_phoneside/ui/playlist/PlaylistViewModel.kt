package com.example.pmp_phoneside.ui.playlist

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.pmp_phoneside.data.local.MusicStorage
import com.example.pmp_phoneside.domain.model.PlaylistCatalog

internal class PlaylistViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = MusicStorage(application)
    var catalog by mutableStateOf(storage.catalog)
        private set

    fun save(updated: PlaylistCatalog) {
        if (catalog == updated) return
        storage.catalog = updated
        catalog = updated
    }
}
