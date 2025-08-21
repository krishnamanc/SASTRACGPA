package com.krish.kkmanc.cgpacalc.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AdsClick
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.krish.kkmanc.cgpacalc.R
import com.krish.kkmanc.cgpacalc.data.repository.PreferencesRepository

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object SGPACalculator : Screen("sgpa_calculator", "SGPA Calculator", Icons.Filled.Calculate)
    object CGPAManager : Screen("cgpa_manager", "CGPA Manager", Icons.Filled.School)
    object Graph : Screen("graph", "Graph", Icons.Filled.BarChart)
    object NextsemPredict : Screen("nextsem_predict", "Nextsem Predict", Icons.Filled.AdsClick)
    object TargetCGPAPredictor : Screen("target_cgpa_predictor", "Target CGPA Predictor", Icons.AutoMirrored.Filled.TrendingUp)
    object Settings : Screen("settings", "Settings", Icons.Filled.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavHostController,
    preferencesRepository: PreferencesRepository,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = remember {
        listOf(
            Screen.SGPACalculator,
            Screen.CGPAManager,
            Screen.Graph,
            Screen.NextsemPredict,
            Screen.TargetCGPAPredictor
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = { if (currentRoute != Screen.Settings.route) navController.navigate(Screen.Settings.route) }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        bottomBar = {
            if (currentRoute in bottomNavItems.map { it.route }) {
                NavigationBar {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.SGPACalculator.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.SGPACalculator.route) {
                SGPACalculatorScreen(preferencesRepository = preferencesRepository, navController = navController)
            }
            composable(Screen.CGPAManager.route) {
                CGPAManagerScreen(preferencesRepository = preferencesRepository)
            }
            composable(Screen.Graph.route) {
                GraphScreen(preferencesRepository = preferencesRepository)
            }
            composable(Screen.NextsemPredict.route) {
                TargetCGPAScreen(preferencesRepository = preferencesRepository)
            }
            composable(Screen.TargetCGPAPredictor.route) {
                TargetCGPAPredictorScreen(preferencesRepository = preferencesRepository)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    preferencesRepository = preferencesRepository,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}


