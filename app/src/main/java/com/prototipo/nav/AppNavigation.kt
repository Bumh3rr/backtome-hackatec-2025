package com.prototipo.nav

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.prototipo.data.model.AuthState
import com.prototipo.data.model.UiState
import com.prototipo.ui.view.section1.FormSplash
import com.prototipo.view.section1.FormRegisterScreen
import com.prototipo.view.section1.FormRegisterSuccess
import com.prototipo.view.section1.LoginScreen
import com.prototipo.view.section1.OnboardingScreen
import com.prototipo.view.section2.MainPatient
import com.prototipo.view.section3.MainPsychologist
import com.prototipo.viewModel.AuthViewModel

@Composable
fun AppNavigation(authViewModel: AuthViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    val authState by authViewModel.authState.collectAsState()
    val userState by authViewModel.userState.collectAsState()
    val onFinishSplash = remember { mutableStateOf(false) }

    LaunchedEffect(authState, userState, onFinishSplash.value) {
        if (!onFinishSplash.value) return@LaunchedEffect
        Log.i("AppNavigation", "AuthState: $authState, UserState: $userState")

        when (authState) {
            is AuthState.Authenticated -> {
                when (val userData = userState) {
                    is UiState.Success -> {
                        val user = userData.data
                        when (user.type) {
                            TypeUser.USER -> {
                                navController.navigate(NavItem.MainUser.route) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }

                            TypeUser.PROFESSIONAL -> {
                                navController.navigate(NavItem.MainPsic.route) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }

                            else -> {
                                authViewModel.signOut()// Cerrar Sesión si el tipo es nulo
                            }
                        }
                    }

                    is UiState.Error -> {
                        authViewModel.signOut()
                    }

                    else -> {}
                }
            }

            is AuthState.Unauthenticated -> {
                navController.navigate(NavItem.onboarding.route) {
                    popUpTo(0) { inclusive = true }
                }
            }

            else -> {}
        }
    }

    NavHost(
        navController = navController,
        startDestination = NavItem.splash.route
    ) {

        composable(NavItem.onboarding.route) {
            OnboardingScreen(navController)
        }

        composable(NavItem.splash.route) {
            FormSplash(time = 3500L) { onFinishSplash.value = true }
        }

        composable(NavItem.login.route) {
            LoginScreen(authViewModel) {
                navController.navigate(NavItem.register.route)
            }
        }

        composable(NavItem.MainUser.route) {
            MainPatient() { authViewModel.signOut()}
        }

        composable(NavItem.register.route) {
            FormRegisterScreen(
                authViewModel,
                onRegisterSuccess = {
                    navController.navigate(NavItem.register_success.route) {
                        popUpTo(NavItem.register.route) {
                            inclusive = true
                        }
                    }
                },
                onBackToLogin = {
                    navController.navigate(NavItem.login.route) {
                        popUpTo(NavItem.register.route) {
                            inclusive = true
                        }
                    }
                })
        }

        composable(NavItem.register_success.route) {
            FormRegisterSuccess(
                onHomeClick = {
                    navController.navigate(NavItem.MainUser.route) {
                        popUpTo(NavItem.register_success.route) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(NavItem.MainPsic.route) {
            MainPsychologist()
        }

    }
}