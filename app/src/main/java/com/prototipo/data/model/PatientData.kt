package com.prototipo.data.model

import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Date

@Serializable
data class PatientData(
    val uid_psychologist: String? = null,
    val date_register: String? = null
)