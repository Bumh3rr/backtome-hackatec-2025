package com.prototipo.data.model

import com.prototipo.nav.TypeUser
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Date

@Serializable
data class User(
    val uid: String = "",
    val email: String = "",
    val firstname: String = "",
    val lastname: String = "",
    val phone: String = "",
    val dateRegister: String = SimpleDateFormat("dd/MM/yyyy hh:mm:ss a").format(Date()),
    val dateBirthdate: String = "",
    val type: TypeUser? = null,
    val psychologistData: PsychologistData? = null,
    val patientData: PatientData? = null
)
