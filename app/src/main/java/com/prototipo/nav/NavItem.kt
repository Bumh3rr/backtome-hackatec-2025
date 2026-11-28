package com.prototipo.nav

sealed class NavItem(var title: String, typeUser: TypeUser?, var icon: Int?, var route: String) {
    object splash : NavItem("Splash", null, null, "Splash")
    object onboarding : NavItem("Onboarding", null, null, "Onboarding")

    object login : NavItem("Login", null, null, "Login")
    object register : NavItem("Register", null, null, "Register")
    object register_success : NavItem("Register Success",null, null, "Success")

    object MainUser : NavItem("Main User", TypeUser.USER, null, "MainUser")
    object MainPsic : NavItem("Main Psychologist", TypeUser.PROFESSIONAL, null, "MainPsic")
}