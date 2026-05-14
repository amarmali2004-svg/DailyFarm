package com.example.dairyfarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.dairyfarm.ui.screens.AddExpenseScreen
import com.example.dairyfarm.ui.screens.AddIncomeScreen
import com.example.dairyfarm.ui.screens.DashboardScreen
import com.example.dairyfarm.ui.screens.LoginScreen
import com.example.dairyfarm.ui.screens.SignupScreen
import com.example.dairyfarm.ui.theme.DairyFarmTheme
import com.example.dairyfarm.ui.viewmodels.DashboardViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DairyFarmTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val viewModel: DashboardViewModel = viewModel()
                    
                    NavHost(navController = navController, startDestination = "login") {
                        composable("login") {
                            LoginScreen(navController, viewModel)
                        }
                        composable("signup") {
                            SignupScreen(navController)
                        }
                        composable("dashboard") {
                            DashboardScreen(navController, viewModel)
                        }
                        composable("add_income") {
                            AddIncomeScreen(navController, viewModel)
                        }
                        composable("add_expense") {
                            AddExpenseScreen(navController, viewModel)
                        }
                    }
                }
            }
        }
    }
}
