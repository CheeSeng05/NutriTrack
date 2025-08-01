package com.fit2081.nutritrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.fit2081.nutritrack.data.AuthManager
import com.fit2081.nutritrack.data.foodintake.FoodIntakeViewModel
import com.fit2081.nutritrack.data.nutricoachtips.NutriCoachTipsViewModel
import com.fit2081.nutritrack.data.patient.PatientViewModel
import com.fit2081.nutritrack.navigation.HomeNavigation
import com.fit2081.nutritrack.navigation.HomeScreenActivityScreen
import com.fit2081.nutritrack.ui.theme.NutriTrackTheme

class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val selectedId = AuthManager.getPatientId().toString()
        enableEdgeToEdge()
        setContent {
            val foodIntakeViewModel: FoodIntakeViewModel = ViewModelProvider(
                this, FoodIntakeViewModel.FoodIntakeViewModelFactory(this@HomeActivity)
            )[FoodIntakeViewModel::class.java]
            val nutriCoachTipsViewModel: NutriCoachTipsViewModel = ViewModelProvider(
                this, NutriCoachTipsViewModel.NutriCoachTipsViewModelFactory(this@HomeActivity)
            )[NutriCoachTipsViewModel::class.java]
            val patientViewModel: PatientViewModel = ViewModelProvider(
                this, PatientViewModel.PatientsViewModelFactory(this@HomeActivity)
            )[PatientViewModel::class.java]

            NutriTrackTheme {
                val navController: NavHostController = rememberNavController()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        CommonBottomBar(navController)
                    }
                ) { innerPadding ->
                    HomeNavigation(
                        selectedID = selectedId,
                        foodIntakeViewModel = foodIntakeViewModel,
                        nutriCoachTipsViewModel = nutriCoachTipsViewModel,
                        patientViewModel = patientViewModel,
                        modifier = Modifier.padding(innerPadding),
                        navController = navController
                    )
                }
            }
        }
    }
}

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun CommonBottomBar(navController: NavHostController) {
    val context = LocalContext.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        BottomNavItem(
            label = "Home",
            icon = Icons.Filled.Home,
            route = HomeScreenActivityScreen.HomeScreen.route
        ),
        BottomNavItem(
            label = "Insights",
            icon = Icons.Outlined.Info,
            route = HomeScreenActivityScreen.Insights.route
        ),
        BottomNavItem(
            label = "NutriCoach",
            icon = Icons.Outlined.Face,
            route = HomeScreenActivityScreen.NutriCoach.route
        ),
        BottomNavItem(
            label = "Settings",
            icon = Icons.Filled.Settings,
            route = HomeScreenActivityScreen.Settings.route
        )
    )

    NavigationBar(
        modifier = Modifier
            .shadow(elevation = 8.dp),
        containerColor = Color(ContextCompat.getColor(context, R.color.CosmosBlue)),
        contentColor = Color.White,
        tonalElevation = 8.dp
    ) {
        bottomNavItems.forEach { item ->
            val isSelected = currentRoute == item.route

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        modifier = Modifier.size(18.dp),
                        tint = if (isSelected) Color(0xFFFFD700) else Color.White.copy(alpha = 0.7f)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        color = if (isSelected) Color(0xFFFFD700) else Color.White.copy(alpha = 0.7f),
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                selected = isSelected,
                onClick = {
                    if (item.route == HomeScreenActivityScreen.Settings.route) {
                        navController.navigate(item.route) {
                            popUpTo(HomeScreenActivityScreen.HomeScreen.route) {
                                inclusive = false
                            }
                            launchSingleTop = true
                            restoreState = false
                        }
                    } else {
                        navController.navigate(item.route) {
                            popUpTo(HomeScreenActivityScreen.HomeScreen.route) {
                                saveState = false
                            }
                            launchSingleTop = true
                            restoreState = false
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFFFFD700),
                    unselectedIconColor = Color.White.copy(alpha = 0.7f),
                    selectedTextColor = Color(0xFFFFD700),
                    unselectedTextColor = Color.White.copy(alpha = 0.7f),
                    indicatorColor = Color.White.copy(alpha = 0.1f)
                )
            )
        }
    }
}