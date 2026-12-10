package com.example.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ternakku.ui.auth.LoginScreen
import com.example.ternakku.ui.auth.RegisterScreen
import com.example.ternakku.ui.hewan.HewanFormScreen
import com.example.ternakku.ui.hewan.HewanListScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val LIST = "hewan"
    const val FORM = "hewan/form?id={id}"
    fun form(id: Int? = null) = "hewan/form?id=${id ?: -1}"
}

@Composable
fun AppNavGraph(nav: NavHostController, startLoggedIn: Boolean) {
    val backToLogin: () -> Unit = {
        nav.navigate(Routes.LOGIN) { popUpTo(nav.graph.id) { inclusive = true } }
    }

    NavHost(nav, startDestination = if (startLoggedIn) Routes.LIST else Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoggedIn = {
                    nav.navigate(Routes.LIST) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
                onRegister = { nav.navigate(Routes.REGISTER) }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(onBackToLogin = { nav.popBackStack() })
        }
        composable(Routes.LIST) {
            HewanListScreen(
                onAdd = { nav.navigate(Routes.form()) },
                onEdit = { id -> nav.navigate(Routes.form(id)) },
                onLoggedOut = backToLogin
            )
        }
        composable(
            Routes.FORM,
            arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
        ) {
            HewanFormScreen(onBack = { nav.popBackStack() }, onSessionExpired = backToLogin)
        }
    }
}
