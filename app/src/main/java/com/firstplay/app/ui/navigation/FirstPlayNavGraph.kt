package com.firstplay.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.firstplay.app.ui.screens.*
import com.firstplay.app.ui.theme.*
import com.firstplay.app.ui.viewmodel.AdminViewModel
import com.firstplay.app.ui.viewmodel.AuthViewModel
import com.firstplay.app.ui.viewmodel.CustomerViewModel

object Routes {
    const val AUTH = "auth"
    const val CUSTOMER_HOME = "customer_home"
    const val MOVIE_CATALOG = "movie_catalog"
    const val MOVIE_DETAIL = "movie_detail/{movieId}"
    const val SCHEDULE_BOARD = "schedule_board"
    const val BOOKING_FLOW = "booking_flow/{step}"
    const val BOOKING_HISTORY = "booking_history"
    const val BOOKING_DETAIL = "booking_detail/{bookingId}"
    const val PROFILE = "profile"

    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val ADMIN_USERS = "admin_users"
    const val ADMIN_CATEGORIES = "admin_categories"
    const val ADMIN_MOVIES = "admin_movies"
    const val ADMIN_BOOKINGS = "admin_bookings"

    fun movieDetail(movieId: String) = "movie_detail/$movieId"
    fun bookingFlow(step: Int = 2) = "booking_flow/$step"
    fun bookingDetail(bookingId: String) = "booking_detail/$bookingId"
}

private data class NavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun FirstPlayNavGraph(
    authViewModel: AuthViewModel,
    customerViewModel: CustomerViewModel,
    adminViewModel: AdminViewModel
) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()
    val customerState by customerViewModel.uiState.collectAsState()
    val adminState by adminViewModel.uiState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    // Tampilkan semua pesan error / sukses via Snackbar (SRS 4.1)
    LaunchedEffect(authState.errorMessage, authState.infoMessage) {
        val msg = authState.errorMessage ?: authState.infoMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            authViewModel.clearMessages()
        }
    }
    LaunchedEffect(customerState.errorMessage, customerState.successMessage) {
        val msg = customerState.errorMessage ?: customerState.successMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            customerViewModel.clearMessages()
        }
    }
    LaunchedEffect(adminState.errorMessage, adminState.successMessage) {
        val msg = adminState.errorMessage ?: adminState.successMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            adminViewModel.clearMessages()
        }
    }

    if (authState.isCheckingSession) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BgMidnight),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = PurpleBright)
        }
        return
    }

    val currentUser = authState.currentUser
    val isAdmin = currentUser?.role == "ADMIN"

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Sinkronisasi otomatis antara status autentikasi/role dan layar aktif (RBAC REQ-8)
    LaunchedEffect(currentUser?.idUser, currentUser?.role) {
        if (currentUser == null) {
            if (currentRoute != Routes.AUTH) {
                navController.navigate(Routes.AUTH) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else {
            val targetHome = if (currentUser.role == "ADMIN") Routes.ADMIN_DASHBOARD else Routes.CUSTOMER_HOME
            if (currentRoute == null || currentRoute == Routes.AUTH) {
                navController.navigate(targetHome) {
                    popUpTo(0) { inclusive = true }
                }
            }
            if (currentUser.role == "ADMIN") {
                adminViewModel.loadDashboard()
                adminViewModel.loadCategories()
            } else {
                customerViewModel.loadHomeData()
            }
        }
    }

    val customerTabs = remember {
        listOf(
            NavTab(Routes.CUSTOMER_HOME, "Beranda", Icons.Filled.Home),
            NavTab(Routes.SCHEDULE_BOARD, "Jadwal", Icons.Filled.CalendarMonth),
            NavTab(Routes.BOOKING_HISTORY, "Pesanan", Icons.Filled.ConfirmationNumber),
            NavTab(Routes.PROFILE, "Profil", Icons.Filled.Person)
        )
    }

    val adminTabs = remember {
        listOf(
            NavTab(Routes.ADMIN_DASHBOARD, "Dashboard", Icons.Filled.Dashboard),
            NavTab(Routes.ADMIN_USERS, "Users", Icons.Filled.Group),
            NavTab(Routes.ADMIN_CATEGORIES, "Kategori", Icons.Filled.Category),
            NavTab(Routes.ADMIN_MOVIES, "Film", Icons.Filled.Movie),
            NavTab(Routes.ADMIN_BOOKINGS, "Booking", Icons.Filled.ConfirmationNumber)
        )
    }

    val showCustomerBottomBar = !isAdmin && currentRoute in listOf(
        Routes.CUSTOMER_HOME,
        Routes.SCHEDULE_BOARD,
        Routes.BOOKING_HISTORY,
        Routes.PROFILE
    )
    val showAdminBottomBar = isAdmin && currentRoute in listOf(
        Routes.ADMIN_DASHBOARD,
        Routes.ADMIN_USERS,
        Routes.ADMIN_CATEGORIES,
        Routes.ADMIN_MOVIES,
        Routes.ADMIN_BOOKINGS,
        Routes.PROFILE
    )

    Scaffold(
        containerColor = BgMidnight,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = SurfaceCard,
                    contentColor = TextPrimary,
                    actionColor = PurpleBright
                )
            }
        },
        bottomBar = {
            if (showCustomerBottomBar || showAdminBottomBar) {
                val tabs = if (showAdminBottomBar) adminTabs else customerTabs
                NavigationBar(
                    containerColor = BgElevated,
                    modifier = Modifier.border(1.dp, BorderSubtle)
                ) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (tab.route == Routes.SCHEDULE_BOARD) {
                                    customerViewModel.loadScheduleBoard()
                                } else if (tab.route == Routes.BOOKING_HISTORY) {
                                    customerViewModel.loadMyBookings()
                                } else if (tab.route == Routes.ADMIN_DASHBOARD) {
                                    adminViewModel.loadDashboard()
                                } else if (tab.route == Routes.ADMIN_USERS) {
                                    adminViewModel.loadUsers()
                                } else if (tab.route == Routes.ADMIN_CATEGORIES) {
                                    adminViewModel.loadCategories()
                                } else if (tab.route == Routes.ADMIN_MOVIES) {
                                    adminViewModel.loadMovies()
                                } else if (tab.route == Routes.ADMIN_BOOKINGS) {
                                    adminViewModel.loadBookings()
                                }

                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PurpleBright,
                                selectedTextColor = PurpleBright,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = PurpleSoftBg
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (currentUser == null) Routes.AUTH else if (isAdmin) Routes.ADMIN_DASHBOARD else Routes.CUSTOMER_HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.AUTH) {
                AuthScreen(
                    uiState = authState,
                    onLogin = { id, pass -> authViewModel.login(id, pass) },
                    onRegister = { nama, email, phone, pass, conf, meta ->
                        authViewModel.register(nama, email, phone, pass, conf, meta)
                    },
                    onShowInfo = { msg -> authViewModel.showInfo(msg) },
                    onGetBaseUrl = { authViewModel.getCustomBaseUrl() },
                    onSaveBaseUrl = { url -> authViewModel.saveCustomBaseUrl(url) }
                )
