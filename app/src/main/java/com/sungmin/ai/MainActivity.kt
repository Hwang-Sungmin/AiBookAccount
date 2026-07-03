package com.sungmin.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sungmin.ai.ui.camera.CameraScreen
import com.sungmin.ai.ui.list.ExpenseListScreen
import com.sungmin.ai.ui.statistics.StatisticsScreen
import com.sungmin.ai.ui.theme.AIAccountBookTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AIAccountBookTheme {
                SnapLedgerNavHost()
            }
        }
    }
}

@Composable
fun SnapLedgerNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "camera"
    ) {
        composable("camera") {
            CameraScreen(
                onNavigateToList = {
                    navController.navigate("list")
                }
            )
        }
        composable("list") {
            ExpenseListScreen(
                onBack = {
                    navController.popBackStack()
                },
                onNavigateToStats = {
                    navController.navigate("stats")
                }
            )
        }
        composable("stats") {
            StatisticsScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
