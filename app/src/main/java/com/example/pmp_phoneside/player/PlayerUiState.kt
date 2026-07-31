package com.example.pmp_phoneside.player

data class PlayerUiState(
    val currentSongName: String = "",
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val hasPrevious: Boolean = false,
    val hasNext: Boolean = false,
    val isShuffleEnabled: Boolean = false
)