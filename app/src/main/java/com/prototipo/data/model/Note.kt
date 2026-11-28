package com.prototipo.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Note(
    val uid: String? = null,
    val uid_patient: String? = null,
    val uid_psychologist: String? = null,
    val dateRegister: String? = null,
    val seen: Boolean = false,
    val title: String? = null,
    val content: String? = null,
    val comments: List<Comments> = emptyList()
)

@Serializable
data class Comments(
    val comment: String? = null,
    val date: String? = null
)