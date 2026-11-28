package com.prototipo.data.model

import kotlinx.serialization.Serializable

@Serializable
data class PsychologistData(
    val profession: String? = null, // Solo para usuarios profesionales
    val license: String? = null, // Número de licencia profesional
    val experience: Int = 0, // Años de experiencia
    val bio: String? = null,
    val patients: List<Patients> = emptyList() // Lista de pacientes asignados
)

@Serializable
data class Patients(
    val uid: String = "",
    val date_register: String = ""
)