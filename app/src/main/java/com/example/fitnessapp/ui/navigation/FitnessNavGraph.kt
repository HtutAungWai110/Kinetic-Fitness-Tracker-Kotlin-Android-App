package com.example.fitnessapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.fitnessapp.di.AppContainer
import com.example.fitnessapp.domain.model.ActivityType
import com.example.fitnessapp.ui.activity.LogActivityRoute
import com.example.fitnessapp.ui.activity.LogActivityViewModel
import com.example.fitnessapp.ui.auth.login.LoginRoute
import com.example.fitnessapp.ui.auth.login.LoginViewModel
import com.example.fitnessapp.ui.auth.register.RegisterRoute
import com.example.fitnessapp.ui.auth.register.RegisterViewModel
import com.example.fitnessapp.ui.auth.splash.SplashRoute
import com.example.fitnessapp.ui.auth.splash.SplashViewModel
import com.example.fitnessapp.ui.goals.CalorieGoalsRoute
import com.example.fitnessapp.ui.goals.CalorieGoalsViewModel
import com.example.fitnessapp.ui.history.HistoryRoute
import com.example.fitnessapp.ui.history.HistoryViewModel
import com.example.fitnessapp.ui.home.HomeRoute
import com.example.fitnessapp.ui.home.HomeViewModel
import com.example.fitnessapp.ui.routine.RoutinePersonalizationRoute
import com.example.fitnessapp.ui.routine.RoutinePersonalizationViewModel
import com.example.fitnessapp.ui.profile.ProfileRoute
import com.example.fitnessapp.ui.profile.ProfileSetupRoute
import com.example.fitnessapp.ui.profile.ProfileSetupViewModel
import com.example.fitnessapp.ui.profile.ProfileViewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument

internal object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PROFILE_SETUP = "profile_setup"
    const val PROFILE = "profile"
    const val CALORIE_GOALS = "calorie_goals"
    const val HISTORY = "history"
    const val ROUTINE = "routine_personalization"
    const val LOG_ACTIVITY = "log_activity/{type}"
    const val HOME = "home"

    fun logActivity(type: String): String = "log_activity/$type"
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
                    // Opened from the profile page? Then go back to it, which
                    // reloads and shows the values that were just saved.
                    val cameFromProfile = navController.previousBackStackEntry
                        ?.destination?.route == Routes.PROFILE
                    if (cameFromProfile) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.PROFILE_SETUP) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
            )
        }

        composable(Routes.HOME) {
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.factory(
                    appContainer.authRepository,
                    appContainer.getDailyCaloriesUseCase,
                    appContainer.getRoutineItemsUseCase,
                    appContainer.createRoutineItemUseCase,
                    appContainer.createActivityUseCase,
                    appContainer.deleteActivityUseCase,
                    appContainer.routineCompletionStore,
                ),
            )
            HomeRoute(
                viewModel = viewModel,
                onProfileClick = { navController.navigate(Routes.PROFILE) },
                onGoalsClick = {
                    navController.navigate(Routes.CALORIE_GOALS) {
                        launchSingleTop = true
                    }
                },
                onHistoryClick = {
                    navController.navigate(Routes.HISTORY) {
                        launchSingleTop = true
                    }
                },
                onActivityClick = { type ->
                    navController.navigate(Routes.logActivity(type.wireValue)) {
                        launchSingleTop = true
                    }
                },
                onPersonalizeClick = {
                    navController.navigate(Routes.ROUTINE) { launchSingleTop = true }
                },
            )
        }

        composable(
            route = Routes.LOG_ACTIVITY,
            arguments = listOf(navArgument("type") { type = NavType.StringType }),
        ) { backStackEntry ->
            val type = ActivityType.fromWire(backStackEntry.arguments?.getString("type"))
                ?: ActivityType.Walking
            val viewModel: LogActivityViewModel = viewModel(
                factory = LogActivityViewModel.factory(
                    appContainer.createActivityUseCase,
                    type,
                ),
            )
            LogActivityRoute(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onLogged = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
            )
        }

        composable(Routes.CALORIE_GOALS) {
            val viewModel: CalorieGoalsViewModel = viewModel(
                factory = CalorieGoalsViewModel.factory(
                    getCalorieGoalsUseCase = appContainer.getCalorieGoalsUseCase,
                    createCalorieGoalUseCase = appContainer.createCalorieGoalUseCase,
                    updateCalorieGoalUseCase = appContainer.updateCalorieGoalUseCase,
                    deleteCalorieGoalUseCase = appContainer.deleteCalorieGoalUseCase,
                    authRepository = appContainer.authRepository,
                ),
            )
            CalorieGoalsRoute(
                viewModel = viewModel,
                onHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
                onPersonalize = {
                    navController.navigate(Routes.ROUTINE) { launchSingleTop = true }
                },
                onHistory = {
                    navController.navigate(Routes.HISTORY) {
                        launchSingleTop = true
                    }
                },
                onProfile = { navController.navigate(Routes.PROFILE) },
            )
        }

        composable(Routes.ROUTINE) {
            val viewModel: RoutinePersonalizationViewModel = viewModel(
                factory = RoutinePersonalizationViewModel.factory(
                    appContainer.authRepository,
                    appContainer.getDailyCaloriesUseCase,
                    appContainer.getRoutineItemsUseCase,
                    appContainer.createRoutineItemUseCase,
                    appContainer.updateRoutineItemUseCase,
                    appContainer.deleteRoutineItemUseCase,
                ),
            )
            RoutinePersonalizationRoute(
                onHome = { navController.popBackStack(Routes.HOME, inclusive = false) },
                onHistory = { navController.navigate(Routes.HISTORY) { launchSingleTop = true } },
                onGoals = { navController.navigate(Routes.CALORIE_GOALS) { launchSingleTop = true } },
                onProfile = { navController.navigate(Routes.PROFILE) },
                viewModel = viewModel,
            )
        }

        composable(Routes.HISTORY) {
            val viewModel: HistoryViewModel = viewModel(
                factory = HistoryViewModel.factory(
                    appContainer.getDailyCaloriesUseCase,
                    appContainer.deleteActivityUseCase,
                    appContainer.routineCompletionStore,
                ),
            )
            HistoryRoute(
                viewModel = viewModel,
                onHome = { navController.popBackStack(Routes.HOME, inclusive = false) },
                onPersonalize = { navController.navigate(Routes.ROUTINE) { launchSingleTop = true } },
                onGoals = {
                    navController.navigate(Routes.CALORIE_GOALS) {
                        launchSingleTop = true
                    }
                },
                onProfile = { navController.navigate(Routes.PROFILE) },
                onLogActivity = { navController.popBackStack(Routes.HOME, inclusive = false) },
            )
        }

        composable(Routes.PROFILE) {
            val viewModel: ProfileViewModel = viewModel(
                factory = ProfileViewModel.factory(appContainer.authRepository),
            )
            ProfileRoute(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onEditProfile = {
                    /*
                     * The setup form is the only edit form the app has; its own
                     * save handler pops back here so the page refreshes.
                     */
                    navController.navigate(Routes.PROFILE_SETUP) {
                        launchSingleTop = true
                    }
                },
                onLoggedOut = {
                    // Drop the whole session back stack: Back must not return
                    // to a signed-out Home or Profile.
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
    }
}