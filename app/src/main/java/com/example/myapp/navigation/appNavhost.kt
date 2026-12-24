package com.example.myapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapp.screens.OnBoardingScreen.OnboardingScreen
import com.example.myapp.screens.ProductListScreen.ProductListScreen
import com.example.myapp.screens.addproduct.UpdateProductScreen
import com.example.myapp.screens.admin.AddProductScreen
import com.example.myapp.screens.admin.AdminScreen
import com.example.myapp.screens.dashboard.DashboardScreen
import com.example.myapp.screens.login.LoginScreen
import com.example.myapp.screens.register.RegisterScreen
import com.example.myapp.screens.splashscreen.SplashScreen
import com.example.myapp.user.UserScreen


@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUTE_ON_BOARDING
) {
    NavHost(
        navController = navController,
        modifier = modifier,
        startDestination = startDestination
    ) {
        composable(ROUTE_SPLASH) {
            SplashScreen(navController)
        }
        composable(ROUTE_LOGIN) {
            LoginScreen(navController)
        }
        composable(ROUTE_REGISTER) {
            RegisterScreen(navController)
        }
        composable(ROUTE_DASHBOARD) {
            DashboardScreen(navController)
        }
        composable(ROUTE_ON_BOARDING) {
            OnboardingScreen(navController)
        }
        composable(ROUTE_USER_DASHBOARD) {
            UserScreen(navController)
        }
        composable(ROUTE_ADD_PRODUCT) {
            AddProductScreen(navController)
        }
        composable(ROUTE_PRODUCT_LIST) {
            ProductListScreen(navController)
        }
        composable(ROUTE_UPDATE_PRODUCT + "/{productId}") { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")!!
            UpdateProductScreen(navController, productId)
        }
        composable (ROUTE_ADMIN_DASHBOARD){
            AdminScreen(navController) }

    }
}