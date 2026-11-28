package com.prototipo.data.model

import kotlinx.serialization.Serializable

@Serializable
data class NoteUser(
    val note: Note? = null,
    val user: User? = null
){
}
