package util.aurorus.mailtm.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object AccountSelection : Screen("account_selection")
    object CreateAccount : Screen("create_account")
    object LoginAccount : Screen("login_account")
    object Inbox : Screen("inbox")
    object MessageDetail : Screen("message_detail/{messageId}") {
        fun createRoute(messageId: String) = "message_detail/$messageId"
    }
    object AccountManagement : Screen("account_management")
}
