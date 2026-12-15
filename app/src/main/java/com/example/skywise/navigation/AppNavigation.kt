package com.example.skywise.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.skywise.feature.onboarding.splash.SplashScreen
import com.example.skywise.feature.onboarding.welcome.WelcomeScreen
import com.example.skywise.feature.auth.login.LoginScreen
import com.example.skywise.feature.auth.signup.SignUpScreen

private object Routes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(Routes.SPLASH) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.WELCOME) {
            WelcomeScreen(
                onLoginClick = {
                    navController.navigate(Routes.LOGIN)
                },
                onSignUpClick = {
                    navController.navigate(Routes.SIGN_UP)
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginClick = { _, _ ->
                    // Temporary: Firebase baad mein connect hoga.
                },
                onSignUpClick = {
                    navController.navigate(Routes.SIGN_UP)
                },
                onForgotPasswordClick = {
                    // Forgot password baad mein implement hoga.
                }
            )
        }

        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onSignUpClick = { _, _, _ ->
                    // Temporary: Firebase baad mein connect hoga.
                },
                onLoginClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}