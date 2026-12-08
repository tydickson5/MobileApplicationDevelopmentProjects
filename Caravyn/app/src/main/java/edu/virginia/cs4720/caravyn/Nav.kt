package edu.virginia.cs4720.caravyn

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import edu.virginia.cs4720.caravyn.Auth.Views.LoginScreen
import edu.virginia.cs4720.caravyn.Auth.Views.SignupScreen
import edu.virginia.cs4720.caravyn.Data.Remote.SessionManager
import edu.virginia.cs4720.caravyn.Profile.Views.AccountScreen


@Composable
fun Nav(session: SessionManager, startDestination: String) {
    val nav = rememberNavController()


    NavHost(navController = nav, startDestination = startDestination) {

        navigation(
            route = "auth",
            startDestination = AuthRoutes.LOGIN
        ) {
            composable(AuthRoutes.LOGIN) {
                LoginScreen(
                    onLoggedIn = {
                        nav.navigate("main") {
                            popUpTo("auth") {
                                inclusive = true
                            }
                        }
                    },
                    onNavigateToSignup = {
                        nav.navigate(AuthRoutes.SIGNUP)
                    }
                )
            }

            composable(AuthRoutes.SIGNUP) {
                SignupScreen(
                    onSignedUp = {
                        nav.navigate("main") {
                            popUpTo("auth") {
                                inclusive = true
                            }
                        }
                    },
                    onNavigateToLogin = {
                        nav.popBackStack()
                    }
                )
            }
        }





        composable("main") {
            MainNav(
                onLoggedOut = {
                    nav.navigate("auth") {
                        popUpTo("main") {
                            inclusive = true
                        }
                    }
                }
            )
        }
    }
}