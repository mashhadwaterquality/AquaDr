package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.KnowledgeCenterScreen
import com.example.ui.screens.PurifierScreen
import com.example.ui.screens.ROCalculatorScreen
import com.example.ui.screens.WaterAnalysisScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.WaterViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: WaterViewModel by viewModels {
        val app = application as WaterApplication
        WaterViewModel.Factory(app.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Force RTL Persian direction at the composition root for uniform and solid UI presentation
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val navController = rememberNavController()
                    
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = "dashboard"
                        ) {
                            composable("dashboard") {
                                DashboardScreen(
                                    viewModel = viewModel,
                                    onNavigateToAnalysis = { navController.navigate("water_analysis") },
                                    onNavigateToPurifier = { navController.navigate("purifier_status") },
                                    onNavigateToROCalc = { navController.navigate("ro_calculator") },
                                    onNavigateToKnowledge = { navController.navigate("knowledge_center") }
                                )
                            }
                            composable("water_analysis") {
                                WaterAnalysisScreen(
                                    viewModel = viewModel,
                                    onBackClick = { navController.popBackStack() }
                                )
                            }
                            composable("purifier_status") {
                                PurifierScreen(
                                    viewModel = viewModel,
                                    onBackClick = { navController.popBackStack() }
                                )
                            }
                            composable("ro_calculator") {
                                ROCalculatorScreen(
                                    viewModel = viewModel,
                                    onBackClick = { navController.popBackStack() }
                                )
                            }
                            composable("knowledge_center") {
                                KnowledgeCenterScreen(
                                    viewModel = viewModel,
                                    onBackClick = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
