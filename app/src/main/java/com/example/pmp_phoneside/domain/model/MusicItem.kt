package com.example.pmp_phoneside.domain.model

data class MusicItem(
    val id: String,
    val name: String,
    val duration: Long,
    val streamUrl: String
)