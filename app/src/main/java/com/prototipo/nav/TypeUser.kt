package com.prototipo.nav

enum class TypeUser{
    USER,
    PROFESSIONAL;

    companion object{
        fun fromString(type: String): TypeUser? {
            return when(type.uppercase()){
                USER.name -> USER
                PROFESSIONAL.name -> PROFESSIONAL
                else -> null
            }
        }
    }
}