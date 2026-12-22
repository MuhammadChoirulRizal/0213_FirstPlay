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
            }

            // ===== CUSTOMER FLOW =====
            composable(Routes.CUSTOMER_HOME) {
                CustomerHomeScreen(
                    user = currentUser,
                    uiState = customerState,
                    onSearchChange = { customerViewModel.updateMovieSearch(it) },
                    onGenreSelect = { customerViewModel.selectGenreFilter(it) },
                    onSeeAllMovies = { navController.navigate(Routes.MOVIE_CATALOG) },
                    onMovieClick = { movie ->
                        customerViewModel.loadMovieDetail(movie.idMovie)
                        navController.navigate(Routes.movieDetail(movie.idMovie))
                    },
                    onSeeAllCategories = {
                        customerViewModel.loadScheduleBoard(categoryId = null)
                        navController.navigate(Routes.SCHEDULE_BOARD)
                    },
                    onCategoryClick = { cat ->
                        customerViewModel.loadScheduleBoard(categoryId = cat.idCategory)
                        navController.navigate(Routes.SCHEDULE_BOARD)
                    },
                    onNotificationClick = {
                        customerViewModel.loadMyBookings()
                        navController.navigate(Routes.BOOKING_HISTORY)
                    },
                    onRefresh = { customerViewModel.loadHomeData() }
                )
            }

            composable(Routes.MOVIE_CATALOG) {
                MovieCatalogScreen(
                    uiState = customerState,
                    onBack = { navController.popBackStack() },
                    onSearchChange = { customerViewModel.updateMovieSearch(it) },
                    onGenreSelect = { customerViewModel.selectGenreFilter(it) },
                    onCategoryFilterSelect = { customerViewModel.selectCategoryFilter(it) },
                    onMovieClick = { movie ->
                        customerViewModel.loadMovieDetail(movie.idMovie)
                        navController.navigate(Routes.movieDetail(movie.idMovie))
                    }
                )
            }

            composable(
                route = Routes.MOVIE_DETAIL,
                arguments = listOf(navArgument("movieId") { type = NavType.StringType })
            ) { backStackEntry ->
                val movieId = backStackEntry.arguments?.getString("movieId").orEmpty()
                LaunchedEffect(movieId) {
                    if (customerState.selectedMovieDetail?.idMovie != movieId) {
                        customerViewModel.loadMovieDetail(movieId)
                    }
                }
                val movie = customerState.selectedMovieDetail
                MovieDetailScreen(
                    movie = movie,
                    isBookmarked = movie != null && customerState.bookmarkedMovieIds.contains(movie.idMovie),
                    isLoading = customerState.isLoading,
                    onBack = { navController.popBackStack() },
                    onToggleBookmark = { movie?.let { customerViewModel.toggleBookmark(it.idMovie) } },
                    onSeeRoomSchedule = { selected ->
                        customerViewModel.prepareBookingFromMovie(selected)
                        navController.navigate(Routes.SCHEDULE_BOARD)
                    }
                )
            }

            composable(Routes.SCHEDULE_BOARD) {
                LaunchedEffect(Unit) {
                    if (customerState.scheduleBoard == null) {
                        customerViewModel.loadScheduleBoard()
                    }
                }
                ScheduleBoardScreen(
                    uiState = customerState,
                    onBack = { navController.popBackStack() },
                    onDateSelect = { date -> customerViewModel.loadScheduleBoard(date = date) },
                    onCategoryFilterSelect = { catId ->
                        customerViewModel.loadScheduleBoard(categoryId = catId)
                    },
                    onSlotRangeSelected = { room, start, end ->
                        customerViewModel.selectScheduleSlotRange(room, start, end)
                    },
                    onProceedToSeats = {
                        navController.navigate(Routes.bookingFlow(2))
                    },
                    onRefresh = { customerViewModel.loadScheduleBoard() }
                )
            }

            composable(
                route = Routes.BOOKING_FLOW,
                arguments = listOf(navArgument("step") { type = NavType.IntType })
            ) { entry ->
                val step = entry.arguments?.getInt("step") ?: 2
                LaunchedEffect(Unit) {
                    if (customerState.scheduleBoard == null) {
                        customerViewModel.loadScheduleBoard()
                    }
                }
                BookingFlowScreen(
                    uiState = customerState,
                    initialStep = step,
                    onBack = { navController.popBackStack() },
                    onSelectMovie = { customerViewModel.updateDraftMovie(it) },
                    onSelectRoom = { customerViewModel.updateDraftRoom(it) },
                    onDateSelect = { date -> customerViewModel.loadScheduleBoard(date = date) },
                    onSlotRangeSelected = { room, start, end ->
                        customerViewModel.selectScheduleSlotRange(room, start, end)
                    },
                    onToggleSeat = { customerViewModel.toggleSeat(it) },
                    onNotesChange = { customerViewModel.updateDraftNotes(it) },
                    onMetadataChange = { customerViewModel.updateDraftMetadata(it) },
                    onAttachProof = { customerViewModel.attachLocalPaymentProof(it) },
                    onValidationError = { msg -> customerViewModel.showError(msg) },
                    onSubmitBooking = { customerViewModel.submitBooking() },
                    onGoToHistory = {
                        customerViewModel.loadMyBookings()
                        navController.navigate(Routes.BOOKING_HISTORY) {
                            popUpTo(Routes.CUSTOMER_HOME)
                        }
                    }
                )
            }

            composable(Routes.BOOKING_HISTORY) {
                LaunchedEffect(Unit) {
                    customerViewModel.loadMyBookings()
                }
                BookingHistoryScreen(
                    uiState = customerState,
                    onSearchChange = { customerViewModel.updateBookingSearch(it) },
                    onStatusFilterSelect = { customerViewModel.selectBookingStatusFilter(it) },
                    onBookingClick = { booking ->
                        customerViewModel.loadBookingDetail(booking.idBooking)
                        navController.navigate(Routes.bookingDetail(booking.idBooking))
                    },
                    onRefresh = { customerViewModel.loadMyBookings() }
                )
            }

            composable(
                route = Routes.BOOKING_DETAIL,
                arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
            ) { entry ->
                val bookingId = entry.arguments?.getString("bookingId").orEmpty()
                LaunchedEffect(bookingId) {
                    if (customerState.selectedBookingDetail?.idBooking != bookingId) {
                        customerViewModel.loadBookingDetail(bookingId)
                    }
                }
                BookingDetailScreen(
                    booking = customerState.selectedBookingDetail,
                    isLoading = customerState.isLoading,
                    onBack = { navController.popBackStack() },
                    onReschedule = { b ->
                        customerViewModel.startReschedule(b)
                        navController.navigate(Routes.bookingFlow(1))
                    },
                    onCancelBooking = { id -> customerViewModel.cancelBooking(id) },
                    onSaveReceipt = { b -> customerViewModel.saveBookingReceiptLocally(b) }
                )
            }

            composable(Routes.PROFILE) {
                LaunchedEffect(Unit) {
                    authViewModel.refreshProfile()
                }
                ProfileScreen(
                    uiState = authState,
                    onUpdateProfile = { nama, phone, meta ->
                        authViewModel.updateProfile(nama, phone, meta)
                    },
                    onSavePhoto = { uri -> authViewModel.saveLocalProfilePhoto(uri) },
                    onChangePassword = { oldP, newP, confP ->
                        authViewModel.changePassword(oldP, newP, confP)
                    },
                    onLogout = { authViewModel.logout() },
                    onDeleteAccount = { authViewModel.deleteAccount() },
                    onGetBaseUrl = { authViewModel.getCustomBaseUrl() },
                    onSaveBaseUrl = { url -> authViewModel.saveCustomBaseUrl(url) }
                )
            }

            // ===== ADMIN FLOW (Role-Based Guard REQ-8) =====
            composable(Routes.ADMIN_DASHBOARD) {
                if (!isAdmin) {
                    LaunchedEffect(Unit) { navController.navigate(Routes.CUSTOMER_HOME) }
                } else {
                    LaunchedEffect(Unit) { adminViewModel.loadDashboard() }
                    AdminDashboardScreen(
                        user = currentUser,
                        uiState = adminState,
                        onNavigateUsers = {
                            adminViewModel.loadUsers()
                            navController.navigate(Routes.ADMIN_USERS)
                        },
                        onNavigateCategories = {
                            adminViewModel.loadCategories()
                            navController.navigate(Routes.ADMIN_CATEGORIES)
                        },
                        onNavigateMovies = {
                            adminViewModel.loadMovies()
                            navController.navigate(Routes.ADMIN_MOVIES)
                        },
                        onNavigateBookings = {
                            adminViewModel.loadBookings()
                            navController.navigate(Routes.ADMIN_BOOKINGS)
                        },
                        onNavigateProfile = { navController.navigate(Routes.PROFILE) },
                        onBookingQuickInspect = {
                            adminViewModel.loadBookings()
                            navController.navigate(Routes.ADMIN_BOOKINGS)
                        },
                        onRefresh = { adminViewModel.loadDashboard() }
                    )
                }
            }

            composable(Routes.ADMIN_USERS) {
                if (isAdmin) {
                    LaunchedEffect(Unit) { adminViewModel.loadUsers() }
                    AdminUsersScreen(
                        currentAdminId = currentUser?.idUser.orEmpty(),
                        uiState = adminState,
                        onSearch = { q, role -> adminViewModel.loadUsers(q, role) },
                        onSaveUser = { id, nama, email, phone, pass, role, status, meta ->
                            adminViewModel.saveUser(id, nama, email, phone, pass, role, status, meta)
                        },
                        onDeleteUser = { adminViewModel.deleteUser(it) }
                    )
                }
            }

            composable(Routes.ADMIN_CATEGORIES) {
                if (isAdmin) {
                    LaunchedEffect(Unit) { adminViewModel.loadCategories() }
                    AdminCategoriesScreen(
                        uiState = adminState,
                        onSearch = { adminViewModel.loadCategories(it) },
                        onSaveCategory = { id, nama, desc, cap, price, meta ->
                            adminViewModel.saveCategory(id, nama, desc, cap, price, meta)
                        },
                        onDeleteCategory = { adminViewModel.deleteCategory(it) }
                    )
                }
            }

            composable(Routes.ADMIN_MOVIES) {
                if (isAdmin) {
                    LaunchedEffect(Unit) { adminViewModel.loadMovies() }
                    AdminMoviesScreen(
                        uiState = adminState,
                        onSearch = { q, catId -> adminViewModel.loadMovies(q, catId) },
                        onPickPoster = { adminViewModel.pickLocalPoster(it) },
                        onClearPoster = { adminViewModel.clearPickedPoster() },
                        onSaveMovie = { id, judul, sinopsis, durasi, catId, poster, rating, status, meta ->
                            adminViewModel.saveMovie(id, judul, sinopsis, durasi, catId, poster, rating, status, meta)
                        },
                        onDeleteMovie = { adminViewModel.deleteMovie(it) }
                    )
                }
            }

            composable(Routes.ADMIN_BOOKINGS) {
                if (isAdmin) {
                    LaunchedEffect(Unit) { adminViewModel.loadBookings() }
                    AdminBookingsScreen(
                        uiState = adminState,
                        onSearch = { q, status -> adminViewModel.loadBookings(q, status) },
                        onUpdateStatus = { id, st, pay -> adminViewModel.updateBookingStatus(id, st, pay) },
                        onDeleteBooking = { adminViewModel.deleteBookingPermanent(it) }
                    )
                }
            }
        }
    }
}
