package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.authStateFlow
import com.example.auth.signOutFromFirebase
import com.example.data.JashCatalog
import com.example.data.local.JashDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.FirestoreMarketplaceRepository
import com.example.model.MarketplaceCategory
import com.example.model.Product
import com.example.ui.JashStoreViewModel
import com.example.ui.MarketplaceViewModel
import com.example.ui.components.JashBottomNavigationBar
import com.example.ui.components.JashBrandEmblem
import com.example.ui.components.JashTopHeader
import com.example.ui.screens.AccountAndSettingsScreen
import com.example.ui.screens.AdDetailScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.ChatThreadScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.CreateOrManageStoreScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MessagesInboxScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.PostAdScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.StoreDetailScreen
import com.example.ui.screens.StoresDirectoryScreen
import com.example.ui.theme.HeroPurpleGradient
import com.example.ui.theme.JashGold
import com.example.ui.theme.JashIndigoDark
import com.example.ui.theme.JashLuxuryTheme
import com.example.ui.theme.JashPurple
import com.example.ui.theme.JashRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftPurpleContainer
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

const val ROUTE_HOME = "home"
const val ROUTE_CATEGORIES = "categories"
const val ROUTE_STORES = "stores"
const val ROUTE_POST_AD = "post_ad"
const val ROUTE_MESSAGES = "messages"
const val ROUTE_ACCOUNT = "account"
const val ROUTE_SEARCH = "search"
const val ROUTE_FAVORITES = "favorites"
const val ROUTE_CART = "cart"
const val ROUTE_CHECKOUT = "checkout"
const val ROUTE_ORDERS = "orders"
const val ROUTE_NOTIFICATIONS = "notifications"
const val ROUTE_CREATE_STORE = "create_store"
const val ROUTE_ADMIN = "admin"
const val ROUTE_PRODUCT_DETAIL = "product_detail/{productId}"
const val ROUTE_AD_DETAIL = "ad_detail/{adId}"
const val ROUTE_EDIT_AD = "edit_ad/{adId}"
const val ROUTE_STORE_DETAIL = "store_detail/{storeId}"
const val ROUTE_CHAT_THREAD = "chat/{convId}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )
        setContent {
            JashAppRoot()
        }
    }
}

@Composable
fun JashAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsRepo = remember(context) { UserPreferencesRepository(context) }
    val prefs by prefsRepo.preferencesFlow.collectAsStateWithLifecycle(initialValue = null)
    val auth = remember { Firebase.auth }
    val currentUser by remember(auth) { auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val loadedPrefs = prefs
    JashLuxuryTheme(darkTheme = loadedPrefs?.darkMode ?: false) {
        if (loadedPrefs == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            )
            return@JashLuxuryTheme
        }

        val user = currentUser
        if (user == null && !loadedPrefs.guestMode) {
            AuthScreen(
                onAuthSuccess = {
                    scope.launch { prefsRepo.setGuestMode(false) }
                },
                onContinueAsGuest = {
                    scope.launch { prefsRepo.setGuestMode(true) }
                }
            )
        } else if (user != null) {
            val uid = user.uid
            val credentialManager = remember(context) { CredentialManager.create(context) }
            key(uid) {
                val marketplaceViewModel: MarketplaceViewModel = viewModel(
                    key = uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val dbId = app.getString(R.string.firestore_database_id)
                            val firestore = FirebaseFirestore.getInstance(dbId)
                            val dao = JashDatabase.getInstance(app).jashDao()
                            val userPrefs = UserPreferencesRepository(app)
                            MarketplaceViewModel(
                                userId = uid,
                                userEmail = user.email,
                                userDisplayName = user.displayName,
                                remoteRepo = FirestoreMarketplaceRepository(firestore),
                                jashDao = dao,
                                prefsRepo = userPrefs
                            )
                        }
                    }
                )
                val storeViewModel: JashStoreViewModel = viewModel()
                JashMarketplaceShell(
                    marketplaceViewModel = marketplaceViewModel,
                    storeViewModel = storeViewModel,
                    onRequireSignIn = {
                        scope.launch { prefsRepo.setGuestMode(false) }
                    },
                    onSignOut = {
                        signOutFromFirebase(credentialManager, scope) {
                            scope.launch { prefsRepo.setGuestMode(false) }
                        }
                    }
                )
            }
        } else {
            key("guest") {
                val marketplaceViewModel: MarketplaceViewModel = viewModel(
                    key = "guest",
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val dao = JashDatabase.getInstance(app).jashDao()
                            val userPrefs = UserPreferencesRepository(app)
                            MarketplaceViewModel(
                                userId = null,
                                userEmail = null,
                                userDisplayName = null,
                                remoteRepo = null,
                                jashDao = dao,
                                prefsRepo = userPrefs
                            )
                        }
                    }
                )
                val storeViewModel: JashStoreViewModel = viewModel()
                JashMarketplaceShell(
                    marketplaceViewModel = marketplaceViewModel,
                    storeViewModel = storeViewModel,
                    onRequireSignIn = {
                        scope.launch { prefsRepo.setGuestMode(false) }
                    },
                    onSignOut = {
                        scope.launch { prefsRepo.setGuestMode(false) }
                    }
                )
            }
        }
    }
}

@Composable
private fun JashMarketplaceShell(
    marketplaceViewModel: MarketplaceViewModel,
    storeViewModel: JashStoreViewModel,
    onRequireSignIn: () -> Unit,
    onSignOut: () -> Unit
) {
    val marketplaceState by marketplaceViewModel.uiState.collectAsStateWithLifecycle()
    val storeState by storeViewModel.uiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val topLevelTabs = remember {
        setOf(ROUTE_HOME, ROUTE_CATEGORIES, ROUTE_CART, ROUTE_FAVORITES, ROUTE_ACCOUNT)
    }
    val isTopLevelTab = currentRoute in topLevelTabs

    LaunchedEffect(marketplaceState.actionFeedback, marketplaceState.streamError) {
        val msg = marketplaceState.actionFeedback ?: marketplaceState.streamError
        if (!msg.isNullOrBlank()) {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            marketplaceViewModel.clearFeedback()
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(ROUTE_HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val handleAddToCart: (Product, String, Int) -> Unit = { product, variant, qty ->
        storeViewModel.addToCart(product, variant, qty)
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "تمت إضافة «${product.nameAr}» إلى السلة",
                actionLabel = "عرض السلة",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                navigateToTab(ROUTE_CART)
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentRoute == ROUTE_HOME,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(HeroPurpleGradient)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = PureWhite,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Box(modifier = Modifier.padding(6.dp)) {
                                JashBrandEmblem(size = 40.dp)
                            }
                        }
                        Column {
                            Text(
                                text = "JASH.COM",
                                style = MaterialTheme.typography.titleLarge,
                                color = JashGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "جياش .. للتسوق الذكي",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp, horizontal = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    DrawerNavItem(
                        label = "الرئيسية",
                        icon = Icons.Filled.Home,
                        selected = currentRoute == ROUTE_HOME,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            navigateToTab(ROUTE_HOME)
                        }
                    )
                    DrawerNavItem(
                        label = "أقسام المتجر والسوق",
                        icon = Icons.Filled.GridView,
                        selected = currentRoute == ROUTE_CATEGORIES,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            navigateToTab(ROUTE_CATEGORIES)
                        }
                    )
                    DrawerNavItem(
                        label = "المتاجر الإلكترونية",
                        icon = Icons.Filled.Storefront,
                        selected = currentRoute == ROUTE_STORES,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            navController.navigate(ROUTE_STORES)
                        }
                    )
                    DrawerNavItem(
                        label = "أضف إعلان جديد",
                        icon = Icons.Filled.AddCircleOutline,
                        selected = currentRoute == ROUTE_POST_AD,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            navController.navigate(ROUTE_POST_AD)
                        }
                    )
                    DrawerNavItem(
                        label = "السيارات والمركبات",
                        icon = Icons.Filled.DirectionsCar,
                        selected = false,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            marketplaceViewModel.selectCategory(MarketplaceCategory.CARS)
                            navController.navigate(ROUTE_SEARCH)
                        }
                    )
                    DrawerNavItem(
                        label = "العقارات والأراضي",
                        icon = Icons.Filled.HomeWork,
                        selected = false,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            marketplaceViewModel.selectCategory(MarketplaceCategory.REAL_ESTATE)
                            navController.navigate(ROUTE_SEARCH)
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    DrawerNavItem(
                        label = "الرسائل والمحادثات",
                        icon = Icons.AutoMirrored.Filled.Chat,
                        selected = currentRoute == ROUTE_MESSAGES,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            navController.navigate(ROUTE_MESSAGES)
                        }
                    )
                    DrawerNavItem(
                        label = "الإشعارات",
                        icon = Icons.Filled.Notifications,
                        selected = currentRoute == ROUTE_NOTIFICATIONS,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            navController.navigate(ROUTE_NOTIFICATIONS)
                        }
                    )
                    DrawerNavItem(
                        label = "طلباتي",
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        selected = currentRoute == ROUTE_ORDERS,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            navController.navigate(ROUTE_ORDERS)
                        }
                    )
                    DrawerNavItem(
                        label = "بحث متقدم",
                        icon = Icons.Filled.Search,
                        selected = currentRoute == ROUTE_SEARCH,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            navController.navigate(ROUTE_SEARCH)
                        }
                    )
                    if (marketplaceState.isAdmin) {
                        DrawerNavItem(
                            label = "لوحة تحكم الإدارة",
                            icon = Icons.Filled.AdminPanelSettings,
                            selected = currentRoute == ROUTE_ADMIN,
                            onClick = {
                                coroutineScope.launch { drawerState.close() }
                                navController.navigate(ROUTE_ADMIN)
                            }
                        )
                    }
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpandedWidth = maxWidth >= 840.dp
            val useNavigationRail = isExpandedWidth && isTopLevelTab
            val homeColumns = if (isExpandedWidth) 3 else 2

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    if (currentRoute == ROUTE_HOME) {
                        JashTopHeader(
                            unreadNotificationsCount = marketplaceState.unreadNotificationsCount,
                            onOpenMenu = { coroutineScope.launch { drawerState.open() } },
                            onOpenNotifications = { navController.navigate(ROUTE_NOTIFICATIONS) }
                        )
                    }
                },
                bottomBar = {
                    if (isTopLevelTab && !useNavigationRail) {
                        JashBottomNavigationBar(
                            currentRoute = currentRoute,
                            cartCount = storeState.cartItemCount,
                            onNavigate = navigateToTab
                        )
                    }
                },
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Surface(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = JashIndigoDark,
                            border = BorderStroke(1.dp, JashPurple)
                        ) {
                            Snackbar(
                                containerColor = JashIndigoDark,
                                contentColor = PureWhite,
                                action = {
                                    data.visuals.actionLabel?.let { actionText ->
                                        TextButton(onClick = { data.performAction() }) {
                                            Text(
                                                text = actionText,
                                                color = JashGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            ) {
                                Text(
                                    text = data.visuals.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureWhite
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        JashNavigationRail(
                            currentRoute = currentRoute,
                            cartCount = storeState.cartItemCount,
                            onNavigate = navigateToTab
                        )
                    }

                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME,
                        modifier = Modifier.weight(1f),
                        enterTransition = {
                            fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 18 }
                        },
                        exitTransition = { fadeOut(tween(180)) },
                        popEnterTransition = { fadeIn(tween(200)) },
                        popExitTransition = {
                            fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 18 }
                        }
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                marketplaceState = marketplaceState,
                                storeState = storeState,
                                columns = homeColumns,
                                onOpenSearch = { navController.navigate(ROUTE_SEARCH) },
                                onOpenCategories = { navigateToTab(ROUTE_CATEGORIES) },
                                onSelectLocation = marketplaceViewModel::setLocationFilter,
                                onSelectCategory = marketplaceViewModel::selectCategory,
                                onAdClick = { ad -> navController.navigate("ad_detail/${ad.id}") },
                                onToggleFavoriteAd = marketplaceViewModel::toggleFavoriteAd,
                                onOpenStores = { navController.navigate(ROUTE_STORES) },
                                onStoreClick = { store -> navController.navigate("store_detail/${store.id}") },
                                onPostAdClick = { navController.navigate(ROUTE_POST_AD) },
                                onProductClick = { prod -> navController.navigate("product_detail/${prod.id}") },
                                onToggleFavoriteProduct = storeViewModel::toggleFavorite,
                                onAddToCart = { prod -> handleAddToCart(prod, prod.variants.first(), 1) },
                                onOpenOffersSearch = { navController.navigate(ROUTE_SEARCH) }
                            )
                        }

                        composable(ROUTE_CATEGORIES) {
                            CategoriesScreen(
                                onBack = { navigateToTab(ROUTE_HOME) },
                                onOpenSearch = { category, queryHint ->
                                    if (category != null) marketplaceViewModel.selectCategory(category)
                                    if (queryHint != null) marketplaceViewModel.updateSearchQuery(queryHint)
                                    navController.navigate(ROUTE_SEARCH)
                                },
                                onOpenStores = { navController.navigate(ROUTE_STORES) }
                            )
                        }

                        composable(ROUTE_STORES) {
                            StoresDirectoryScreen(
                                uiState = marketplaceState,
                                onBack = { navController.popBackStack() },
                                onOpenStore = { store -> navController.navigate("store_detail/${store.id}") },
                                onCreateOrManageStore = { navController.navigate(ROUTE_CREATE_STORE) }
                            )
                        }

                        composable(ROUTE_POST_AD) {
                            PostAdScreen(
                                editingAd = null,
                                myStore = marketplaceState.myStore,
                                isAuthenticated = marketplaceState.isAuthenticated,
                                isSubmitting = marketplaceState.isSubmitting,
                                onBack = { navController.popBackStack() },
                                onRequireSignIn = onRequireSignIn,
                                onSubmitAd = { editingId, title, desc, catId, price, curr, gov, city, phone, linkStore, uris, status ->
                                    marketplaceViewModel.saveAd(
                                        editingId, title, desc, catId, price, curr, gov, city, phone, linkStore, uris, status
                                    ) { newId ->
                                        navController.navigate("ad_detail/$newId") {
                                            popUpTo(ROUTE_POST_AD) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        composable(
                            route = ROUTE_EDIT_AD,
                            arguments = listOf(navArgument("adId") { type = NavType.StringType })
                        ) { entry ->
                            val adId = entry.arguments?.getString("adId").orEmpty()
                            val editingAd = (marketplaceState.myAds + marketplaceState.allAds).firstOrNull { it.id == adId }
                            PostAdScreen(
                                editingAd = editingAd,
                                myStore = marketplaceState.myStore,
                                isAuthenticated = marketplaceState.isAuthenticated,
                                isSubmitting = marketplaceState.isSubmitting,
                                onBack = { navController.popBackStack() },
                                onRequireSignIn = onRequireSignIn,
                                onSubmitAd = { eId, title, desc, catId, price, curr, gov, city, phone, linkStore, uris, status ->
                                    marketplaceViewModel.saveAd(
                                        eId, title, desc, catId, price, curr, gov, city, phone, linkStore, uris, status
                                    ) {
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }

                        composable(ROUTE_MESSAGES) {
                            MessagesInboxScreen(
                                uiState = marketplaceState,
                                initialTab = 0,
                                onBack = { navController.popBackStack() },
                                onOpenConversation = { conv -> navController.navigate("chat/${conv.id}") },
                                onMarkNotificationRead = marketplaceViewModel::markNotificationRead,
                                onRequireSignIn = onRequireSignIn
                            )
                        }

                        composable(ROUTE_NOTIFICATIONS) {
                            MessagesInboxScreen(
                                uiState = marketplaceState,
                                initialTab = 1,
                                onBack = { navController.popBackStack() },
                                onOpenConversation = { conv -> navController.navigate("chat/${conv.id}") },
                                onMarkNotificationRead = marketplaceViewModel::markNotificationRead,
                                onRequireSignIn = onRequireSignIn
                            )
                        }

                        composable(
                            route = ROUTE_CHAT_THREAD,
                            arguments = listOf(navArgument("convId") { type = NavType.StringType })
                        ) { entry ->
                            val convId = entry.arguments?.getString("convId").orEmpty()
                            val conv = marketplaceState.conversations.firstOrNull { it.id == convId }
                            val messagesFlow = remember(convId) { marketplaceViewModel.observeConversationMessages(convId) }
                            val messages by messagesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                            if (conv != null) {
                                ChatThreadScreen(
                                    conversation = conv,
                                    messages = messages,
                                    currentUserId = marketplaceState.currentUserId,
                                    onBack = { navController.popBackStack() },
                                    onSendMessage = { text -> marketplaceViewModel.sendMessage(conv, text) }
                                )
                            } else {
                                OrdersScreen(orders = emptyList(), onBack = { navController.popBackStack() })
                            }
                        }

                        composable(ROUTE_ACCOUNT) {
                            AccountAndSettingsScreen(
                                uiState = marketplaceState,
                                ordersCount = storeState.orders.size,
                                onSignInClick = onRequireSignIn,
                                onSignOutClick = onSignOut,
                                onToggleDarkMode = marketplaceViewModel::setDarkMode,
                                onSelectLocation = marketplaceViewModel::setLocationFilter,
                                onUpdateProfile = marketplaceViewModel::updateProfile,
                                onOpenMyStore = {
                                    val myStore = marketplaceState.myStore
                                    if (myStore != null) navController.navigate("store_detail/${myStore.id}")
                                    else navController.navigate(ROUTE_CREATE_STORE)
                                },
                                onOpenFavorites = { navigateToTab(ROUTE_FAVORITES) },
                                onOpenOrders = { navController.navigate(ROUTE_ORDERS) },
                                onOpenAd = { ad -> navController.navigate("ad_detail/${ad.id}") },
                                onEditAd = { ad -> navController.navigate("edit_ad/${ad.id}") },
                                onDeleteAd = { adId -> marketplaceViewModel.deleteAd(adId) },
                                onOpenAdminDashboard = { navController.navigate(ROUTE_ADMIN) },
                                onSubmitSupport = { reason, onDone ->
                                    marketplaceViewModel.submitReportOrSupport(
                                        targetType = "SUPPORT",
                                        targetId = "jash_support",
                                        targetTitle = "طلب دعم فني",
                                        reason = reason,
                                        onSuccess = onDone
                                    )
                                }
                            )
                        }

                        composable(ROUTE_SEARCH) {
                            SearchScreen(
                                marketplaceState = marketplaceState,
                                storeState = storeState,
                                onBack = { navController.popBackStack() },
                                onQueryChange = marketplaceViewModel::updateSearchQuery,
                                onSelectCategory = marketplaceViewModel::selectCategory,
                                onSelectSort = marketplaceViewModel::selectSortOption,
                                onSelectLocation = marketplaceViewModel::setLocationFilter,
                                onAdClick = { ad -> navController.navigate("ad_detail/${ad.id}") },
                                onToggleFavoriteAd = marketplaceViewModel::toggleFavoriteAd,
                                onProductClick = { prod -> navController.navigate("product_detail/${prod.id}") },
                                onToggleFavoriteProduct = storeViewModel::toggleFavorite,
                                onAddToCart = { prod -> handleAddToCart(prod, prod.variants.first(), 1) }
                            )
                        }

                        composable(
                            route = ROUTE_AD_DETAIL,
                            arguments = listOf(navArgument("adId") { type = NavType.StringType })
                        ) { entry ->
                            val adId = entry.arguments?.getString("adId").orEmpty()
                            val ad = (marketplaceState.allAds + marketplaceState.myAds).firstOrNull { it.id == adId }
                                ?: marketplaceState.allAds.firstOrNull()
                            if (ad != null) {
                                val similarAds = remember(ad.id, marketplaceState.allAds) {
                                    marketplaceState.allAds.filter { it.id != ad.id && it.categoryId == ad.categoryId }.take(6)
                                }
                                AdDetailScreen(
                                    ad = ad,
                                    similarAds = similarAds,
                                    favoriteAdIds = marketplaceState.favoriteAdIds,
                                    currentUserId = marketplaceState.currentUserId,
                                    isAuthenticated = marketplaceState.isAuthenticated,
                                    onBack = { navController.popBackStack() },
                                    onToggleFavorite = marketplaceViewModel::toggleFavoriteAd,
                                    onOpenSimilarAd = { sim -> navController.navigate("ad_detail/${sim.id}") },
                                    onOpenStore = { storeId -> navController.navigate("store_detail/$storeId") },
                                    onEditAd = { target -> navController.navigate("edit_ad/${target.id}") },
                                    onDeleteAd = { targetId ->
                                        marketplaceViewModel.deleteAd(targetId) {
                                            navController.popBackStack()
                                        }
                                    },
                                    onStartChat = { otherUid, otherName, id, title, msg ->
                                        marketplaceViewModel.startConversation(otherUid, otherName, id, title, msg) { convId ->
                                            navController.navigate("chat/$convId")
                                        }
                                    },
                                    onSubmitReport = { type, id, title, reason, onDone ->
                                        marketplaceViewModel.submitReportOrSupport(type, id, title, reason, onDone)
                                    },
                                    onRequireSignIn = onRequireSignIn
                                )
                            } else {
                                LaunchedEffect(adId) { navController.popBackStack() }
                            }
                        }

                        composable(
                            route = ROUTE_STORE_DETAIL,
                            arguments = listOf(navArgument("storeId") { type = NavType.StringType })
                        ) { entry ->
                            val storeId = entry.arguments?.getString("storeId").orEmpty()
                            val store = marketplaceState.stores.firstOrNull { it.id == storeId }
                                ?: marketplaceState.myStore
                                ?: marketplaceState.stores.firstOrNull()
                            if (store != null) {
                                val storeAds = remember(store.id, marketplaceState.allAds) {
                                    marketplaceState.allAds.filter { it.storeId == store.id }
                                }
                                StoreDetailScreen(
                                    store = store,
                                    storeAds = storeAds,
                                    officialProducts = storeState.allProducts,
                                    favoriteAdIds = marketplaceState.favoriteAdIds,
                                    favoriteProductIds = storeState.favoriteIds,
                                    currentUserId = marketplaceState.currentUserId,
                                    isAuthenticated = marketplaceState.isAuthenticated,
                                    onBack = { navController.popBackStack() },
                                    onEditStore = { navController.navigate(ROUTE_CREATE_STORE) },
                                    onAddStoreAd = { navController.navigate(ROUTE_POST_AD) },
                                    onAdClick = { ad -> navController.navigate("ad_detail/${ad.id}") },
                                    onToggleFavoriteAd = marketplaceViewModel::toggleFavoriteAd,
                                    onProductClick = { prod -> navController.navigate("product_detail/${prod.id}") },
                                    onToggleFavoriteProduct = storeViewModel::toggleFavorite,
                                    onAddToCart = { prod -> handleAddToCart(prod, prod.variants.first(), 1) },
                                    onContactStore = { ownerUid, storeName, title ->
                                        marketplaceViewModel.startConversation(
                                            ownerUid,
                                            storeName,
                                            "",
                                            title,
                                            "السلام عليكم، أستفسر عن منتجات متجر $storeName"
                                        ) { convId ->
                                            navController.navigate("chat/$convId")
                                        }
                                    },
                                    onSubmitReport = { type, id, title, reason, onDone ->
                                        marketplaceViewModel.submitReportOrSupport(type, id, title, reason, onDone)
                                    },
                                    onRequireSignIn = onRequireSignIn
                                )
                            } else {
                                LaunchedEffect(storeId) { navController.popBackStack() }
                            }
                        }

                        composable(ROUTE_CREATE_STORE) {
                            CreateOrManageStoreScreen(
                                existingStore = marketplaceState.myStore,
                                isAuthenticated = marketplaceState.isAuthenticated,
                                isSubmitting = marketplaceState.isSubmitting,
                                onBack = { navController.popBackStack() },
                                onRequireSignIn = onRequireSignIn,
                                onSaveStore = { editingId, name, tagline, desc, catId, gov, city, phone, logo ->
                                    marketplaceViewModel.saveStore(
                                        editingId, name, tagline, desc, catId, gov, city, phone, logo
                                    ) { storeId ->
                                        navController.navigate("store_detail/$storeId") {
                                            popUpTo(ROUTE_CREATE_STORE) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        composable(ROUTE_FAVORITES) {
                            val savedAds = remember(marketplaceState.allAds, marketplaceState.favoriteAdIds) {
                                marketplaceState.allAds.filter { it.id in marketplaceState.favoriteAdIds }
                            }
                            FavoritesScreen(
                                favoriteAds = savedAds,
                                favoriteProducts = storeState.favoriteProducts,
                                onBack = { navigateToTab(ROUTE_HOME) },
                                onAdClick = { ad -> navController.navigate("ad_detail/${ad.id}") },
                                onRemoveFavoriteAd = marketplaceViewModel::toggleFavoriteAd,
                                onProductClick = { prod -> navController.navigate("product_detail/${prod.id}") },
                                onRemoveFavoriteProduct = storeViewModel::toggleFavorite,
                                onAddToCart = { prod -> handleAddToCart(prod, prod.variants.first(), 1) },
                                onBrowseStore = { navigateToTab(ROUTE_HOME) }
                            )
                        }

                        composable(ROUTE_CART) {
                            CartScreen(
                                uiState = storeState,
                                onBack = { navigateToTab(ROUTE_HOME) },
                                onUpdateQuantity = storeViewModel::updateCartQuantity,
                                onRemoveItem = storeViewModel::removeFromCart,
                                onClearCart = storeViewModel::clearCart,
                                onPromoInput = storeViewModel::updatePromoCodeInput,
                                onApplyPromo = storeViewModel::applyPromoCode,
                                onProceedCheckout = {
                                    storeViewModel.clearLatestOrder()
                                    navController.navigate(ROUTE_CHECKOUT)
                                },
                                onBrowseStore = { navigateToTab(ROUTE_HOME) }
                            )
                        }

                        composable(
                            route = ROUTE_PRODUCT_DETAIL,
                            arguments = listOf(navArgument("productId") { type = NavType.StringType })
                        ) { entry ->
                            val productId = entry.arguments?.getString("productId").orEmpty()
                            val product = JashCatalog.findById(productId) ?: JashCatalog.products.first()
                            ProductDetailScreen(
                                product = product,
                                isFavorite = storeState.favoriteIds.contains(product.id),
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = { storeViewModel.toggleFavorite(product.id) },
                                onAddToCart = { variant, qty -> handleAddToCart(product, variant, qty) }
                            )
                        }

                        composable(ROUTE_CHECKOUT) {
                            CheckoutScreen(
                                uiState = storeState,
                                onBack = { navController.popBackStack() },
                                onSubmitOrder = storeViewModel::submitOrder,
                                onContinueShopping = {
                                    storeViewModel.clearLatestOrder()
                                    navController.navigate(ROUTE_HOME) {
                                        popUpTo(ROUTE_HOME) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                onOpenOrders = {
                                    storeViewModel.clearLatestOrder()
                                    navController.navigate(ROUTE_ORDERS) {
                                        popUpTo(ROUTE_HOME) { inclusive = false }
                                    }
                                }
                            )
                        }

                        composable(ROUTE_ORDERS) {
                            OrdersScreen(
                                orders = storeState.orders,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_ADMIN) {
                            if (marketplaceState.isAdmin) {
                                AdminDashboardScreen(
                                    uiState = marketplaceState,
                                    onBack = { navController.popBackStack() },
                                    onToggleFeaturedAd = marketplaceViewModel::adminToggleFeaturedAd,
                                    onSetAdStatus = marketplaceViewModel::adminSetAdStatus,
                                    onDeleteAd = marketplaceViewModel::adminDeleteAd,
                                    onToggleVerifyStore = marketplaceViewModel::adminToggleVerifyStore,
                                    onToggleSuspendStore = marketplaceViewModel::adminToggleSuspendStore,
                                    onToggleBanUser = marketplaceViewModel::adminToggleBanUser,
                                    onResolveReport = marketplaceViewModel::adminResolveReport,
                                    onToggleCategory = marketplaceViewModel::adminToggleCategory
                                )
                            } else {
                                OrdersScreen(orders = emptyList(), onBack = { navController.popBackStack() })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null
            )
        },
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = SoftPurpleContainer,
            selectedIconColor = JashPurple,
            selectedTextColor = JashPurple
        ),
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
private fun JashNavigationRail(
    currentRoute: String,
    cartCount: Int,
    onNavigate: (String) -> Unit
) {
    NavigationRail(
        modifier = Modifier.fillMaxHeight(),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        val colors = NavigationRailItemDefaults.colors(
            selectedIconColor = JashPurple,
            selectedTextColor = JashPurple,
            indicatorColor = SoftPurpleContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
        )

        NavigationRailItem(
            selected = currentRoute == ROUTE_HOME,
            onClick = { onNavigate(ROUTE_HOME) },
            colors = colors,
            icon = {
                Icon(
                    if (currentRoute == ROUTE_HOME) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = "الرئيسية"
                )
            },
            label = { Text("الرئيسية") }
        )

        NavigationRailItem(
            selected = currentRoute == ROUTE_CATEGORIES,
            onClick = { onNavigate(ROUTE_CATEGORIES) },
            colors = colors,
            icon = {
                Icon(
                    if (currentRoute == ROUTE_CATEGORIES) Icons.Filled.GridView else Icons.Outlined.GridView,
                    contentDescription = "الأقسام"
                )
            },
            label = { Text("الأقسام") }
        )

        NavigationRailItem(
            selected = currentRoute == ROUTE_CART,
            onClick = { onNavigate(ROUTE_CART) },
            colors = colors,
            icon = {
                BadgedBox(
                    badge = {
                        if (cartCount > 0) {
                            Badge(containerColor = JashRed, contentColor = PureWhite) {
                                Text(cartCount.toString())
                            }
                        }
                    }
                ) {
                    Icon(
                        if (currentRoute == ROUTE_CART) Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart,
                        contentDescription = "السلة"
                    )
                }
            },
            label = { Text("السلة") }
        )

        NavigationRailItem(
            selected = currentRoute == ROUTE_FAVORITES,
            onClick = { onNavigate(ROUTE_FAVORITES) },
            colors = colors,
            icon = {
                Icon(
                    if (currentRoute == ROUTE_FAVORITES) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "المفضلة"
                )
            },
            label = { Text("المفضلة") }
        )

        NavigationRailItem(
            selected = currentRoute == ROUTE_ACCOUNT,
            onClick = { onNavigate(ROUTE_ACCOUNT) },
            colors = colors,
            icon = {
                Icon(
                    if (currentRoute == ROUTE_ACCOUNT) Icons.Filled.Person else Icons.Outlined.Person,
                    contentDescription = "حسابي"
                )
            },
            label = { Text("حسابي") }
        )
    }
}
