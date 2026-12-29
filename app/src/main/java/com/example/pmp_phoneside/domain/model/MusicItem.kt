package com.example.pmp_phoneside.domain.model

import androidx.annotation.Keep

@Keep
internal data class MusicItem(
    val id: String,
    val name: String,
    val duration: Long,
    val streamUrl: String
)
