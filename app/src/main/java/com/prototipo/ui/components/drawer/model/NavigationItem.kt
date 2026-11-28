package com.bumh3r.components.drawer.model

import com.prototipo.R


enum class NavigationItem(
    val title: String,
    val icon: Int
) {
    Main_User(
        icon = R.drawable.home,
        title = "Principal"
    ),
    Infomation_Psicologo_User(
        icon = R.drawable.ic_psicologo,
        title = "Mi Psicológo"
    ),
    MyAccount_User(
        icon = R.drawable.ic_account,
        title = "Mi Cuenta"
    ),
    Close_Sesion(
    icon = R.drawable.ic_logout,
    title = "Cerrar Sesión"
    )
}