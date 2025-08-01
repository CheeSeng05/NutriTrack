package com.fit2081.nutritrack.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fit2081.nutritrack.screens.HomeScreenContent
import com.fit2081.nutritrack.data.foodintake.FoodIntakeViewModel
import com.fit2081.nutritrack.data.nutricoachtips.NutriCoachTipsViewModel
import com.fit2081.nutritrack.data.patient.PatientViewModel
import com.fit2081.nutritrack.screens.ClinicianDashboardContent
import com.fit2081.nutritrack.screens.ClinicianLoginScreenContent
import com.fit2081.nutritrack.screens.InsightScreenContent
import com.fit2081.nutritrack.screens.login.LoginScreenContent
import com.fit2081.nutritrack.screens.NutriCoachScreenContent
import com.fit2081.nutritrack.screens.ScheduleScreenContent
import com.fit2081.nutritrack.screens.register.RegisterScreenContent
import com.fit2081.nutritrack.screens.SettingsScreenContent
import com.fit2081.nutritrack.screens.WelcomeScreenContent
import com.fit2081.nutritrack.screens.login.LoginViewModel
import com.fit2081.nutritrack.screens.questionnaire.QuestionnaireScreen
import com.fit2081.nutritrack.screens.questionnaire.QuestionnaireViewModel
import com.fit2081.nutritrack.screens.register.RegisterViewModel

sealed class MainActivityScreen(val route: String) {
    data object WelcomeScreen : MainActivityScreen("welcome_screen")
    data object LoginScreen : MainActivityScreen("login_screen")
    data object RegisterScreen : MainActivityScreen("register_screen")
}

sealed class HomeScreenActivityScreen(val route: String) {
    data object HomeScreen : HomeScreenActivityScreen("home_screen")
    data object Insights : HomeScreenActivityScreen("insights")
    data object NutriCoach : HomeScreenActivityScreen("nutri_coach")
    data object Schedule : HomeScreenActivityScreen("schedule")
    data object Settings : HomeScreenActivityScreen("settings")
    data object ClinicianLogin : HomeScreenActivityScreen("clinical_login")
    data object ClinicianDashboard : HomeScreenActivityScreen("clinician_dashboard")
}

sealed class QuestionnaireActivityScreen {
    data object Questionnaire : MainActivityScreen("questionnaire_screen")
}

@Composable
fun MainNavigation(patientViewModel: PatientViewModel,
                   registerViewModel: RegisterViewModel,
                   loginViewModel: LoginViewModel) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = MainActivityScreen.WelcomeScreen.route
    ) {
        composable(MainActivityScreen.WelcomeScreen.route) {
            WelcomeScreenContent(navController)
        }
        composable(MainActivityScreen.LoginScreen.route) {
            LoginScreenContent(navController, patientViewModel, loginViewModel)
        }
        composable(MainActivityScreen.RegisterScreen.route) {
            RegisterScreenContent(navController, patientViewModel, registerViewModel)
        }
    }
}

@Composable
fun QuestionnaireNavigation(
    selectedID: String,
    viewModel: QuestionnaireViewModel,
    foodIntakeViewModel: FoodIntakeViewModel,
    patientViewModel: PatientViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = QuestionnaireActivityScreen.Questionnaire.route
    ) {
        composable(QuestionnaireActivityScreen.Questionnaire.route) {
            QuestionnaireScreen(
                selectedID = selectedID,
                viewModel = viewModel,
                foodIntakeViewModel = foodIntakeViewModel,
                patientViewModel = patientViewModel
            )
        }
    }
}

@Composable
fun HomeNavigation(
    selectedID: String,
    foodIntakeViewModel: FoodIntakeViewModel,
    nutriCoachTipsViewModel: NutriCoachTipsViewModel,
    patientViewModel: PatientViewModel,
    modifier: Modifier = Modifier,
    navController: NavHostController? = null
) {
    val internalNavController = navController ?: rememberNavController()

    NavHost(
        navController = internalNavController,
        startDestination = HomeScreenActivityScreen.HomeScreen.route,
        modifier = modifier
    ) {
        composable(HomeScreenActivityScreen.HomeScreen.route) {
            HomeScreenContent(
                navController = internalNavController
            )
        }
        composable(HomeScreenActivityScreen.Insights.route) {
            InsightScreenContent(navController = internalNavController)
        }
        composable(HomeScreenActivityScreen.NutriCoach.route) {
            NutriCoachScreenContent(
                selectedID = selectedID,
                nutriCoachTipsViewModel = nutriCoachTipsViewModel,
                foodIntakeViewModel = foodIntakeViewModel,
                navController = internalNavController

            )
        }
        composable(HomeScreenActivityScreen.Schedule.route) {
            ScheduleScreenContent(
                foodIntakeViewModel = foodIntakeViewModel,
                navController = internalNavController
            )
        }
        composable(HomeScreenActivityScreen.Settings.route) {
            SettingsScreenContent(internalNavController)
        }
        composable(HomeScreenActivityScreen.ClinicianLogin.route) {
            ClinicianLoginScreenContent(internalNavController)
        }
        composable(HomeScreenActivityScreen.ClinicianDashboard.route) {
            ClinicianDashboardContent(patientViewModel)
        }
    }
}