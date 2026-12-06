package com.example.avwsfetest.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.avwsfetest.presentation.navigation.Routes
import com.example.avwsfetest.presentation.screen.CartScreen
import com.example.avwsfetest.presentation.screen.HomeScreen
import com.example.avwsfetest.presentation.screen.LoginScreen
import com.example.avwsfetest.presentation.screen.OrderSummaryScreen
import com.example.avwsfetest.presentation.screen.ProductDetailScreen
import com.example.avwsfetest.presentation.screen.RegisterScreen

@Composable
fun App() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onProductClick = { id -> navController.navigate(Routes.product(id)) },
                onCartClick = { navController.navigate(Routes.CART) },
                onLoginClick = { navController.navigate(Routes.login()) },
                onRegisterClick = { navController.navigate(Routes.REGISTER) },
                onNavigateToLogin = { productId ->
                    navController.navigate(Routes.login(productId))
                },
            )
        }
        composable(
            route = Routes.PRODUCT,
            arguments = listOf(navArgument("productId") { type = NavType.IntType }),
        ) {
            ProductDetailScreen(
                onBack = { navController.popBackStack() },
                onNavigateToLogin = { productId ->
                    navController.navigate(Routes.login(productId))
                },
            )
        }
        composable(Routes.CART) {
            CartScreen(
                onBack = { navController.popBackStack() },
                onOrderPlaced = { orderId ->
                    navController.navigate(Routes.orderSummary(orderId)) {
                        popUpTo(Routes.HOME)
                    }
                },
            )
        }
        composable(
            route = Routes.ORDER_SUMMARY,
            arguments = listOf(navArgument("orderId") { type = NavType.LongType }),
        ) {
            OrderSummaryScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.LOGIN,
            arguments = listOf(
                navArgument("pendingProductId") {
                    type = NavType.IntType
                    defaultValue = -1
                },
            ),
        ) {
            LoginScreen(
                onBack = { navController.popBackStack() },
                onAuthSuccess = { navController.popBackStack() },
                onRegisterClick = { navController.navigate(Routes.REGISTER) },
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onRegistered = { navController.popBackStack() },
            )
        }
    }
}