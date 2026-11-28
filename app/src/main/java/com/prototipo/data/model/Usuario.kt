package com.prototipo.data.model

data class Usuario(
    val nombre: String = "",
    val apellidoPaterno: String = "",
    val apellidoMaterno: String = "",
    val email: String = "",
    val password: String = "",
    val fechaNacimiento: String = "",
    val celular: String = "",
    val tipo: String = ""
){
    object Fields {
        const val COLLECTION_NAME = "usuarios"
        const val NAME = "name"
        const val IMAGE_URL = "imageUrl"
        const val GENRE = "genre"
    }
}
