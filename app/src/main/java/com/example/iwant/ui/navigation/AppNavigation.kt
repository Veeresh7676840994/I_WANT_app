package com.example.iwant.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.iwant.SplashScreen
import com.example.iwant.ui.auth.AuthScreen
import com.example.iwant.ui.comparison.ComparisonScreen
import com.example.iwant.ui.details.ProductDetailsScreen

object Routes {
    const val SPLASH = "splash"
    const val AUTH = "auth"
    const val MAIN_SCAFFOLD = "main_scaffold"
    const val DETAILS = "details"
    const val COMPARE = "compare"
}

@Composable
fun IWantNavGraph(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen {
                navController.navigate(Routes.MAIN_SCAFFOLD) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
        }

        composable(Routes.AUTH) {
            AuthScreen {
                navController.navigate(Routes.MAIN_SCAFFOLD) {
                    popUpTo(Routes.AUTH) { inclusive = true }
                }
            }
        }

        composable(Routes.MAIN_SCAFFOLD) {
            MainAppScaffold(rootNavController = navController)
        }

        composable(Routes.DETAILS) {
            ProductDetailsScreen(
                onBackClick = { navController.popBackStack() },
                onCompareClick = { navController.navigate(Routes.COMPARE) },
            )
        }

        composable(Routes.COMPARE) {
            ComparisonScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
