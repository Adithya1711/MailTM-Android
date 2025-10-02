package util.aurorus.mailtm.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import util.aurorus.mailtm.ui.screens.accounts.AccountManagementScreen
import util.aurorus.mailtm.ui.screens.accounts.AccountSelectionScreen
import util.aurorus.mailtm.ui.screens.accounts.CreateAccountScreen
import util.aurorus.mailtm.ui.screens.accounts.LoginAccountScreen
import util.aurorus.mailtm.ui.screens.detail.MessageDetailScreen
import util.aurorus.mailtm.ui.screens.inbox.InboxScreen
import util.aurorus.mailtm.ui.screens.splash.SplashScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController)
        }

        composable(Screen.AccountSelection.route) {
            AccountSelectionScreen(navController = navController)
        }

        composable(Screen.CreateAccount.route) {
            CreateAccountScreen(navController = navController)
        }

        composable(Screen.LoginAccount.route) {
            LoginAccountScreen(navController = navController)
        }

        composable(Screen.Inbox.route) {
            InboxScreen(navController = navController)
        }

        composable(
            route = Screen.MessageDetail.route,
            arguments = listOf(navArgument("messageId") { type = NavType.StringType })
        ) { backStackEntry ->
            val messageId = backStackEntry.arguments?.getString("messageId") ?: return@composable
            MessageDetailScreen(
                messageId = messageId,
                navController = navController
            )
        }

        composable(Screen.AccountManagement.route) {
            AccountManagementScreen(navController = navController)
        }
    }
}