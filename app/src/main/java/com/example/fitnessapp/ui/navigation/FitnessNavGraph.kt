package com.example.fitnessapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.fitnessapp.di.AppContainer
import com.example.fitnessapp.ui.auth.login.LoginRoute
import com.example.fitnessapp.ui.auth.login.LoginViewModel
import com.example.fitnessapp.ui.auth.register.RegisterRoute
import com.example.fitnessapp.ui.auth.register.RegisterViewModel
import com.example.fitnessapp.ui.auth.splash.SplashRoute
import com.example.fitnessapp.ui.auth.splash.SplashViewModel
import com.example.fitnessapp.ui.home.HomeRoute
import com.example.fitnessapp.ui.home.HomeViewModel
import com.example.fitnessapp.ui.profile.ProfileSetupRoute
import com.example.fitnessapp.ui.profile.ProfileSetupViewModel

internal object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PROFILE_SETUP = "profile_setup"
    const val HOME = "home"
}

/**
 * Top-level navigation.
 *
 * Starts at Splash, which verifies the stored bearer token against `/api/auth/user`
 * and fetches `/api/profile`. A complete profile lands on Home; a missing or
 * incomplete profile lands on the setup form; a missing/invalid token lands on
 * Login; a network failure offers a retry.
 */
@Composable
internal fun FitnessNavGraph(appContainer: AppContainer) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            val viewModel: SplashViewModel = viewModel(
                factory = SplashViewModel.factory(appContainer.restoreSessionUseCase),
            )
            SplashRoute(
                viewModel = viewModel,
                onNavigateToHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToProfileSetup = {
                    navController.navigate(Routes.PROFILE_SETUP) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(Routes.LOGIN) {
            val viewModel: LoginViewModel = viewModel(
                factory = LoginViewModel.factory(
                    appContainer.loginUseCase,
                    appContainer.googleLoginUseCase,
                ),
            )
            LoginRoute(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToProfileSetup = {
                    navController.navigate(Routes.PROFILE_SETUP) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
            )
        }

        composable(Routes.REGISTER) {
            val viewModel: RegisterViewModel = viewModel(
                factory = RegisterViewModel.factory(
                    appContainer.registerUseCase,
                    appContainer.googleLoginUseCase,
                ),
            )
            RegisterRoute(
                viewModel = viewModel,
                onNavigateToLogin = {
                    navController.popBackStack(Routes.LOGIN, inclusive = false)
                },
                onRegisterSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToProfileSetup = {
                    navController.navigate(Routes.PROFILE_SETUP) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(Routes.PROFILE_SETUP) {
            val viewModel: ProfileSetupViewModel = viewModel(
                factory = ProfileSetupViewModel.factory(
                    appContainer.updateProfileUseCase,
                    appContainer.authRepository,
                ),
            )
            ProfileSetupRoute(
                viewModel = viewModel,
                onProfileSaved = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.PROFILE_SETUP) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(Routes.HOME) {
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.factory(appContainer.authRepository),
            )
            HomeRoute(viewModel = viewModel)
        }
    }
}