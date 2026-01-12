package com.example.telecomtechnologies.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.telecomtechnologies.data.model.Transaction
import com.example.telecomtechnologies.data.model.User
import com.example.telecomtechnologies.ui.screen.*
import com.example.telecomtechnologies.ui.viewmodel.AuthState
import com.example.telecomtechnologies.ui.viewmodel.AuthViewModel
import com.google.gson.Gson
import com.example.telecomtechnologies.util.PrefillBus
import com.example.telecomtechnologies.data.model.Request

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object Deposit : Screen("deposit")
    object Expense : Screen("expense")
    object History : Screen("history")
    object MonthlyReports : Screen("monthly_reports")
    object Vehicles : Screen("vehicles")
    object RequestCreate : Screen("request_create")
    object RequestsList : Screen("requests_list")
    object RequestsHistory : Screen("requests_history")
    object ReportsHome : Screen("reports_home")
    object ReportsNokiaList : Screen("reports_nokia_list")
    object ReportsNokiaForm : Screen("reports_nokia_form")
    object ReportsNokiaFormWithId : Screen("reports_nokia_form/{documentId}") {
        fun createRoute(documentId: String) = "reports_nokia_form/$documentId"
    }
    object ReportsEricssonList : Screen("reports_ericsson_list")
    object ReportsEricssonForm : Screen("reports_ericsson_form")
    object ReportsEricssonFormWithId : Screen("reports_ericsson_form/{documentId}") {
        fun createRoute(documentId: String) = "reports_ericsson_form/$documentId"
    }
    object ReportsRanList : Screen("reports_ran_list")
    object ReportsRanForm : Screen("reports_ran_form")
    object ReportsRanFormWithId : Screen("reports_ran_form/{documentId}") {
        fun createRoute(documentId: String) = "reports_ran_form/$documentId"
    }
    object ReportsMetroCeldasList : Screen("reports_metro_celdas_list")
    object ReportsMetroCeldasForm : Screen("reports_metro_celdas_form")
    object ReportsMetroCeldasFormWithId : Screen("reports_metro_celdas_form/{documentId}") {
        fun createRoute(documentId: String) = "reports_metro_celdas_form/$documentId"
    }
    object WorkerDetail : Screen("worker_detail/{workerId}") {
        fun createRoute(workerId: String) = "worker_detail/$workerId"
    }
    object TransactionDetail : Screen("transaction_detail/{transactionJson}") {
        fun createRoute(transaction: Transaction): String {
            val json = Gson().toJson(transaction)
            return "transaction_detail/${java.net.URLEncoder.encode(json, "UTF-8")}"
        }
    }
    object RequestDetail : Screen("request_detail/{requestJson}") {
        fun createRoute(request: Request): String {
            val json = Gson().toJson(request)
            return "request_detail/${java.net.URLEncoder.encode(json, "UTF-8")}"
        }
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel = viewModel(),
    onOpenDrawer: () -> Unit = {}
) {
    val authState by authViewModel.authState.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    val startDestination = when (authState) {
        is AuthState.Authenticated -> Screen.Home.route
        else -> Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                viewModel = authViewModel
            )
        }

        composable(Screen.Home.route) {
            currentUser?.let { user ->
                HomeScreen(
                    user = user,
                    onNavigateToDeposit = {
                        navController.navigate(Screen.Deposit.route)
                    },
                    onNavigateToExpense = {
                        navController.navigate(Screen.Expense.route)
                    },
                    onNavigateToHistory = {
                        navController.navigate(Screen.History.route)
                    },
                    onNavigateToMonthlyReports = {
                        navController.navigate(Screen.MonthlyReports.route)
                    },
                    onNavigateToVehicles = {
                        navController.navigate(Screen.Vehicles.route)
                    },
                    onNavigateToRequestCreate = {
                        navController.navigate(Screen.RequestCreate.route)
                    },
                    onNavigateToRequestsList = {
                        navController.navigate(Screen.RequestsList.route)
                    },
                    onNavigateToWorkerDetail = { workerId ->
                        navController.navigate(Screen.WorkerDetail.createRoute(workerId))
                    },
                    onSignOut = {
                        authViewModel.signOut()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onNavigateToReports = { navController.navigate(Screen.ReportsHome.route) }
                    ,
                    onOpenDrawer = onOpenDrawer
                )
            }
        }

        composable(Screen.Deposit.route) {
            currentUser?.let { user ->
                val prev = navController.previousBackStackEntry?.savedStateHandle
                val current = navController.currentBackStackEntry?.savedStateHandle
                val prefillUserId = prev?.get<String>("prefill_userId") ?: current?.get("prefill_userId") ?: PrefillBus.userId
                val prefillUserName = prev?.get<String>("prefill_userName") ?: current?.get("prefill_userName") ?: PrefillBus.userName
                val prefillAmount = prev?.get<Double>("prefill_amount") ?: current?.get("prefill_amount") ?: PrefillBus.amount
                val prefillDescription = prev?.get<String>("prefill_description") ?: current?.get("prefill_description") ?: PrefillBus.description
                // Consume once
                PrefillBus.clear()
                DepositScreen(
                    coordinatorId = user.id,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    prefillUserId = prefillUserId,
                    prefillUserName = prefillUserName,
                    prefillAmount = prefillAmount,
                    prefillDescription = prefillDescription
                )
            }
        }

        // Reports navigation
        composable(Screen.ReportsHome.route) {
            com.example.telecomtechnologies.reports.ReportsHomeScreen(navController, onOpenDrawer)
        }
        composable(Screen.ReportsNokiaList.route) {
            com.example.telecomtechnologies.reports.RoutersNokiaListScreen(navController)
        }
        composable(Screen.ReportsNokiaForm.route) {
            com.example.telecomtechnologies.reports.ReportesRouterNokiaTigoScreen(navController, null)
        }
        composable(
            route = Screen.ReportsNokiaFormWithId.route,
            arguments = listOf(navArgument("documentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val documentId = backStackEntry.arguments?.getString("documentId")
            com.example.telecomtechnologies.reports.ReportesRouterNokiaTigoScreen(navController, documentId)
        }

        composable(Screen.ReportsEricssonList.route) {
            com.example.telecomtechnologies.reports.EricssonListScreen(navController)
        }
        composable(Screen.ReportsEricssonForm.route) {
            com.example.telecomtechnologies.reports.ReporteEnlaceEricssonTigo(navController, null)
        }
        composable(
            route = Screen.ReportsEricssonFormWithId.route,
            arguments = listOf(navArgument("documentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val documentId = backStackEntry.arguments?.getString("documentId")
            com.example.telecomtechnologies.reports.ReporteEnlaceEricssonTigo(navController, documentId)
        }

        composable(Screen.ReportsRanList.route) {
            com.example.telecomtechnologies.reports.RanListScreen(navController)
        }
        composable(Screen.ReportsRanForm.route) {
            com.example.telecomtechnologies.reports.InstalacionNokiaRanScreen(navController, null)
        }
        composable(
            route = Screen.ReportsRanFormWithId.route,
            arguments = listOf(navArgument("documentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val documentId = backStackEntry.arguments?.getString("documentId")
            com.example.telecomtechnologies.reports.InstalacionNokiaRanScreen(navController, documentId)
        }

        composable(Screen.ReportsMetroCeldasList.route) {
            com.example.telecomtechnologies.reports.MetroCeldasListScreen(navController)
        }
        composable(Screen.ReportsMetroCeldasForm.route) {
            com.example.telecomtechnologies.reports.InstalacionNokiaMetroCeldasScreen(navController, null)
        }
        composable(
            route = Screen.ReportsMetroCeldasFormWithId.route,
            arguments = listOf(navArgument("documentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val documentId = backStackEntry.arguments?.getString("documentId")
            com.example.telecomtechnologies.reports.InstalacionNokiaMetroCeldasScreen(navController, documentId)
        }

        composable(Screen.Expense.route) {
            currentUser?.let { user ->
                ExpenseScreen(
                    user = user,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(Screen.History.route) {
            currentUser?.let { user ->
                TransactionHistoryScreen(
                    user = user,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(Screen.MonthlyReports.route) {
            currentUser?.let { user ->
                MonthlyReportsScreen(
                    user = user,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(Screen.Vehicles.route) {
            currentUser?.let { user ->
                VehicleManagementScreen(
                    user = user,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.RequestCreate.route) {
            currentUser?.let { user ->
                RequestCreateScreen(
                    user = user,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.RequestsList.route) {
            currentUser?.let { _ ->
                RequestsListScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onApproveNavigateToDeposit = { req ->
                        navController.currentBackStackEntry?.savedStateHandle?.apply {
                            set("prefill_userId", req.userId)
                            set("prefill_userName", req.userName)
                            set("prefill_amount", req.amount)
                            set("prefill_description", req.title.ifBlank { req.description })
                        }
                        navController.navigate(Screen.Deposit.route)
                    }
                )
            }
        }

        composable(Screen.RequestsHistory.route) {
            currentUser?.let { user ->
                RequestsHistoryScreen(
                    user = user,
                    onNavigateBack = { navController.popBackStack() },
                    onOpenDetail = { req ->
                        navController.navigate(Screen.RequestDetail.createRoute(req))
                    }
                )
            }
        }

        composable(
            route = Screen.RequestDetail.route,
            arguments = listOf(
                navArgument("requestJson") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val json = backStackEntry.arguments?.getString("requestJson") ?: return@composable
            val decoded = java.net.URLDecoder.decode(json, "UTF-8")
            val request = Gson().fromJson(decoded, Request::class.java)
            RequestDetailScreen(request = request, onNavigateBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.WorkerDetail.route,
            arguments = listOf(
                navArgument("workerId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val workerId = backStackEntry.arguments?.getString("workerId") ?: return@composable
            WorkerDetailScreen(
                workerId = workerId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToTransactionDetail = { transaction ->
                    navController.navigate(Screen.TransactionDetail.createRoute(transaction))
                }
            )
        }

        composable(
            route = Screen.TransactionDetail.route,
            arguments = listOf(
                navArgument("transactionJson") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val transactionJson = backStackEntry.arguments?.getString("transactionJson") ?: return@composable
            val decodedJson = java.net.URLDecoder.decode(transactionJson, "UTF-8")
            val transaction = Gson().fromJson(decodedJson, Transaction::class.java)
            
            TransactionDetailScreen(
                transaction = transaction,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

