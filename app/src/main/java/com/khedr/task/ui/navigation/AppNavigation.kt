package com.khedr.task.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.khedr.task.ui.screens.userform.UserFormScreen
import com.khedr.task.ui.screens.userlist.UserListScreen

object Routes {
    const val USER_FORM = "user_form"
    const val USER_LIST = "user_list"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.USER_FORM) {
        composable(Routes.USER_FORM) {
            UserFormScreen(
                onNavigateToUserList = { navController.navigate(Routes.USER_LIST) }
            )
        }
        composable(Routes.USER_LIST) {
            UserListScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}