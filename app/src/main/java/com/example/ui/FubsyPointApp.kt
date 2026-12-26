package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Approval
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.firebase.UiState
import com.example.data.model.BookingStatus
import com.example.data.model.UserRole
import com.example.data.model.WorkspaceMode
import com.example.ui.components.BrandedDrawableImage
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.OfflineSyncBanner
import com.example.ui.components.OwnerAnnouncementDialog
import com.example.ui.components.OwnerBannerDialog
import com.example.ui.components.OwnerQuickAddAction
import com.example.ui.components.OwnerQuickAddSheetDialog
import com.example.ui.components.PremiumLoadingView
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AiEcosystemScreen
import com.example.ui.screens.CustomerBookingsScreen
import com.example.ui.screens.CustomerExploreScreen
import com.example.ui.screens.DepartmentEditorDialog
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingRegistrationScreen
import com.example.ui.screens.OwnerApprovalsScreen
import com.example.ui.screens.OwnerDashboardScreen
import com.example.ui.screens.OwnerOrgAndStudiosScreen
import com.example.ui.screens.OwnerTransactionsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProviderOverviewScreen
import com.example.ui.screens.ProviderServicesScreen
import com.example.ui.screens.ServiceEditorDialog
import com.example.ui.screens.StudioBuilderDialog
import com.example.ui.theme.CanvasLight
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.Navy900
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Royal100
import com.example.ui.theme.Royal50
import com.example.ui.theme.Royal600
import com.example.ui.viewmodel.FubsyViewModel

private data class NavDestination(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val badgeCount: Int = 0,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FubsyPointApp(
    viewModel: FubsyViewModel,
    authDisplayName: String,
    authEmail: String,
    isOnline: Boolean = true,
    onSignOut: () -> Unit,
) {
    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val activeServices by viewModel.activeServices.collectAsStateWithLifecycle()
    val providerServices by viewModel.providerServices.collectAsStateWithLifecycle()
    val customerBookings by viewModel.customerBookings.collectAsStateWithLifecycle()
    val providerBookings by viewModel.providerBookings.collectAsStateWithLifecycle()
    val customerPayments by viewModel.customerPayments.collectAsStateWithLifecycle()
    val providerPayments by viewModel.providerPayments.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val ownApp by viewModel.ownApplication.collectAsStateWithLifecycle()
    val adminUsers by viewModel.adminUsers.collectAsStateWithLifecycle()
    val adminApps by viewModel.adminApplications.collectAsStateWithLifecycle()
    val adminServices by viewModel.adminServices.collectAsStateWithLifecycle()
    val adminBookings by viewModel.adminBookings.collectAsStateWithLifecycle()
    val adminPayments by viewModel.adminPayments.collectAsStateWithLifecycle()
    val adminDepartments by viewModel.adminDepartments.collectAsStateWithLifecycle()
    val adminFranchises by viewModel.adminFranchises.collectAsStateWithLifecycle()
    val systemConfig by viewModel.systemConfig.collectAsStateWithLifecycle()
    val adminAuditLogs by viewModel.adminAuditLogs.collectAsStateWithLifecycle()
    val adminBackups by viewModel.adminBackups.collectAsStateWithLifecycle()
    val adminErrorLogs by viewModel.adminErrorLogs.collectAsStateWithLifecycle()
    val supportTickets by viewModel.supportTickets.collectAsStateWithLifecycle()
    val hasPendingSync by viewModel.hasPendingSync.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val aiChatStreaming by viewModel.aiChatStreaming.collectAsStateWithLifecycle()
    val aiChatError by viewModel.aiChatError.collectAsStateWithLifecycle()
    val ocrState by viewModel.ocrState.collectAsStateWithLifecycle()
    val photoAiState by viewModel.photoAiState.collectAsStateWithLifecycle()
    val supportAiState by viewModel.supportAiState.collectAsStateWithLifecycle()
    val reportAiState by viewModel.reportAiState.collectAsStateWithLifecycle()
    val smartSearchIds by viewModel.smartSearchIds.collectAsStateWithLifecycle()
    val smartSearchExplanation by viewModel.smartSearchExplanation.collectAsStateWithLifecycle()
    val smartSearchLoading by viewModel.smartSearchLoading.collectAsStateWithLifecycle()
    val smartSearchError by viewModel.smartSearchError.collectAsStateWithLifecycle()
    val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val strings = remember(language) { stringsFor(language) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalStrings provides strings,
    ) {
        when (val state = profileState) {
            is UiState.Loading -> {
                PremiumLoadingView(
                    message = if (language == AppLanguage.BENGALI) "ফাবসি পয়েন্ট লোড হচ্ছে..." else "Loading Fubsy Point...",
                )
            }
            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().background(CanvasLight), contentAlignment = Alignment.Center) {
                    EmptyStatePanel(
                        title = "Unable to Load Account",
                        subtitle = state.message,
                        action = {
                            TextButton(onClick = onSignOut) { Text("Sign Out & Retry") }
                        },
                    )
                }
            }
            is UiState.Success -> {
                val profile = state.data
                if (profile == null) {
                    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
                        Box(modifier = Modifier.padding(padding)) {
                            OnboardingRegistrationScreen(
                                initialName = authDisplayName,
                                email = authEmail,
                                isBusy = busy,
                                onSubmit = { name, phone, city, role, biz, cats, note ->
                                    viewModel.registerProfile(name, phone, city, role, biz, cats, note)
                                },
                                onSignOut = onSignOut,
                            )
                        }
                    }
                } else {
                    val allowedModes = remember(profile.role, profile.email) {
                        when {
                            profile.isPrivilegedAdmin -> listOf(
                                WorkspaceMode.OWNER_ADMIN,
                                WorkspaceMode.PROVIDER,
                                WorkspaceMode.CUSTOMER,
                            )
                            profile.parsedRole == UserRole.PROVIDER -> listOf(
                                WorkspaceMode.PROVIDER,
                                WorkspaceMode.CUSTOMER,
                            )
                            else -> listOf(WorkspaceMode.CUSTOMER)
                        }
                    }

                    val activeMode = selectedMode?.takeIf { it in allowedModes } ?: allowedModes.first()
                    val unreadCount = (notifications as? UiState.Success)?.data?.count { !it.read } ?: 0
                    val pendingApprovalsCount = (adminApps as? UiState.Success)?.data
                        ?.count { it.status == "PENDING" } ?: 0

                    val destinations = remember(activeMode, unreadCount, pendingApprovalsCount, strings) {
                        when (activeMode) {
                            WorkspaceMode.CUSTOMER -> listOf(
                                NavDestination("explore", strings.explore, Icons.Rounded.Explore),
                                NavDestination("bookings", strings.bookings, Icons.Rounded.CalendarMonth),
                                NavDestination("alerts", strings.alerts, Icons.Rounded.Notifications, unreadCount),
                                NavDestination("profile", strings.profile, Icons.Rounded.Person),
                            )
                            WorkspaceMode.PROVIDER -> listOf(
                                NavDestination("prov_home", strings.overview, Icons.Rounded.Dashboard),
                                NavDestination("prov_services", strings.studios, Icons.Rounded.Storefront),
                                NavDestination("alerts", strings.alerts, Icons.Rounded.Notifications, unreadCount),
                                NavDestination("profile", strings.profile, Icons.Rounded.Person),
                            )
                            WorkspaceMode.OWNER_ADMIN -> listOf(
                                NavDestination("owner_home", strings.command, Icons.Rounded.Dashboard),
                                NavDestination("owner_approvals", strings.approvals, Icons.Rounded.Approval, pendingApprovalsCount),
                                NavDestination("owner_org", strings.orgHub, Icons.Rounded.Category),
                                NavDestination("owner_ledger", strings.ledger, Icons.Rounded.Payments),
                                NavDestination("profile", strings.profile, Icons.Rounded.Person),
                            )
                        }
                    }

                    var currentTab by remember(activeMode) { mutableStateOf(destinations.first().id) }
                    if (destinations.none { it.id == currentTab }) {
                        currentTab = destinations.first().id
                    }

                    var modeMenuExpanded by remember { mutableStateOf(false) }
                    var showOwnerQuickAdd by remember { mutableStateOf(false) }
                    var activeQuickAddAction by remember { mutableStateOf<OwnerQuickAddAction?>(null) }
                    var showAiHub by remember { mutableStateOf(false) }
                    var aiHubInitialTab by remember { mutableIntStateOf(0) }

                    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(CanvasLight)) {
                        val useRail = maxWidth >= 600.dp

                        Row(modifier = Modifier.fillMaxSize()) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = Navy900,
                                    contentColor = PureWhite,
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .statusBarsPadding(),
                                    header = {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(vertical = 12.dp),
                                        ) {
                                            BrandedDrawableImage(
                                                resId = R.drawable.img_launcher_icon,
                                                contentDescription = "Fubsy Point logo",
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(12.dp)),
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "FP",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    letterSpacing = 2.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                ),
                                                color = Royal100,
                                            )
                                        }
                                    },
                                ) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    destinations.forEach { dest ->
                                        NavigationRailItem(
                                            selected = currentTab == dest.id,
                                            onClick = { currentTab = dest.id },
                                            icon = { NavIconWithBadge(dest.icon, dest.label, dest.badgeCount) },
                                            label = { Text(dest.label, maxLines = 1) },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = PureWhite,
                                                selectedTextColor = PureWhite,
                                                indicatorColor = Royal600,
                                                unselectedIconColor = Royal100.copy(alpha = 0.72f),
                                                unselectedTextColor = Royal100.copy(alpha = 0.72f),
                                            ),
                                            modifier = Modifier.testTag("nav_${dest.id}"),
                                        )
                                    }
                                }
                            }

                            Scaffold(
                                containerColor = CanvasLight,
                                contentWindowInsets = WindowInsets.safeDrawing,
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                topBar = {
                                    TopAppBar(
                                        colors = TopAppBarDefaults.topAppBarColors(
                                            containerColor = PureWhite,
                                            titleContentColor = InkPrimary,
                                        ),
                                        title = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (!useRail) {
                                                    BrandedDrawableImage(
                                                        resId = R.drawable.img_launcher_icon,
                                                        contentDescription = "Fubsy Point",
                                                        modifier = Modifier
                                                            .size(30.dp)
                                                            .clip(RoundedCornerShape(8.dp)),
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                }
                                                Column {
                                                    Text(
                                                        text = strings.appTitle,
                                                        style = MaterialTheme.typography.titleMedium.copy(
                                                            letterSpacing = 1.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                        ),
                                                        color = Navy900,
                                                        maxLines = 1,
                                                    )
                                                    Text(
                                                        text = strings.tagline,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Royal600,
                                                        maxLines = 1,
                                                    )
                                                }
                                            }
                                        },
                                        actions = {
                                            IconButton(
                                                onClick = {
                                                    aiHubInitialTab = 0
                                                    showAiHub = true
                                                },
                                                modifier = Modifier.testTag("open_ai_hub_button"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.AutoAwesome,
                                                    contentDescription = "Open AI Ecosystem",
                                                    tint = Royal600,
                                                )
                                            }
                                            // EN / বাংলা instant language toggle
                                            Surface(
                                                onClick = { viewModel.toggleLanguage() },
                                                color = Royal50,
                                                shape = RoundedCornerShape(50),
                                                modifier = Modifier
                                                    .padding(end = 6.dp)
                                                    .height(48.dp)
                                                    .testTag("language_toggle_button"),
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Icon(Icons.Rounded.Translate, contentDescription = "Toggle language", tint = Royal600, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(language.badge, style = MaterialTheme.typography.labelSmall, color = Navy900)
                                                }
                                            }
                                            if (allowedModes.size > 1) {
                                                Box {
                                                    Surface(
                                                        onClick = { modeMenuExpanded = true },
                                                        color = Navy900,
                                                        shape = RoundedCornerShape(50),
                                                        modifier = Modifier
                                                            .padding(end = 10.dp)
                                                            .height(48.dp)
                                                            .testTag("workspace_mode_switcher"),
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                        ) {
                                                            Icon(Icons.Rounded.SwapHoriz, contentDescription = "Switch workspace", tint = PureWhite, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text(activeMode.label, style = MaterialTheme.typography.labelSmall, color = PureWhite, maxLines = 1)
                                                        }
                                                    }
                                                    DropdownMenu(
                                                        expanded = modeMenuExpanded,
                                                        onDismissRequest = { modeMenuExpanded = false },
                                                    ) {
                                                        allowedModes.forEach { mode ->
                                                            DropdownMenuItem(
                                                                text = { Text(mode.label) },
                                                                onClick = {
                                                                    viewModel.selectMode(mode)
                                                                    modeMenuExpanded = false
                                                                },
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                    )
                                },
                                bottomBar = {
                                    if (!useRail) {
                                        NavigationBar(
                                            containerColor = PureWhite,
                                            windowInsets = WindowInsets.navigationBars,
                                        ) {
                                            destinations.forEach { dest ->
                                                NavigationBarItem(
                                                    selected = currentTab == dest.id,
                                                    onClick = { currentTab = dest.id },
                                                    icon = { NavIconWithBadge(dest.icon, dest.label, dest.badgeCount) },
                                                    label = { Text(dest.label, maxLines = 1) },
                                                    colors = NavigationBarItemDefaults.colors(
                                                        selectedIconColor = Royal600,
                                                        selectedTextColor = Navy900,
                                                        indicatorColor = Royal50,
                                                        unselectedIconColor = InkSecondary,
                                                        unselectedTextColor = InkSecondary,
                                                    ),
                                                    modifier = Modifier.testTag("nav_${dest.id}"),
                                                )
                                            }
                                        }
                                    }
                                },
                                floatingActionButton = {
                                    if (activeMode == WorkspaceMode.OWNER_ADMIN) {
                                        ExtendedFloatingActionButton(
                                            onClick = { showOwnerQuickAdd = true },
                                            icon = { Icon(Icons.Rounded.Add, contentDescription = "Add new item") },
                                            text = {
                                                Text(
                                                    text = if (language == AppLanguage.BENGALI) "নতুন যোগ" else "Add New",
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            },
                                            containerColor = Royal600,
                                            contentColor = PureWhite,
                                            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                                            modifier = Modifier.testTag("owner_master_add_fab"),
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            ) { innerPadding ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding),
                                ) {
                                    OfflineSyncBanner(
                                        isOnline = isOnline,
                                        hasPendingSync = hasPendingSync,
                                        isBengali = language == AppLanguage.BENGALI,
                                    )
                                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    AnimatedContent(
                                        targetState = currentTab,
                                        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                                        label = "main_tab_transition",
                                    ) { tab ->
                                        when (tab) {
                                        "explore" -> CustomerExploreScreen(
                                            profile = profile,
                                            categories = categories,
                                            servicesState = activeServices,
                                            announcement = systemConfig.announcement,
                                            smartSearchIds = smartSearchIds,
                                            smartSearchExplanation = smartSearchExplanation,
                                            smartSearchLoading = smartSearchLoading,
                                            smartSearchError = smartSearchError,
                                            onSmartSearch = { viewModel.runSmartStudioSearch(it) },
                                            onClearSmartSearch = { viewModel.clearSmartSearch() },
                                            onOpenAiHubTab = { tabIdx ->
                                                aiHubInitialTab = tabIdx
                                                showAiHub = true
                                            },
                                            onBookService = { svc, date, slot, hours, method, payNow, notes ->
                                                viewModel.createBooking(
                                                    customerName = profile.fullName,
                                                    service = svc,
                                                    bookingDate = date,
                                                    timeSlot = slot,
                                                    hours = hours,
                                                    paymentMethod = method,
                                                    payNow = payNow,
                                                    notes = notes,
                                                    onCreated = { currentTab = "bookings" },
                                                )
                                            },
                                        )
                                        "bookings" -> CustomerBookingsScreen(
                                            bookingsState = customerBookings,
                                            paymentsState = customerPayments,
                                            onPayBooking = { bk, method -> viewModel.payBooking(bk, method) },
                                            onCancelBooking = { bk -> viewModel.updateBookingStatus(bk, BookingStatus.CANCELLED) },
                                        )
                                        "prov_home" -> ProviderOverviewScreen(
                                            profile = profile,
                                            application = ownApp,
                                            servicesState = providerServices,
                                            bookingsState = providerBookings,
                                            paymentsState = providerPayments,
                                            announcement = systemConfig.announcement,
                                            onResubmitApplication = { biz, city, phone, cats, note ->
                                                viewModel.applyAsProvider(profile.fullName, biz, city, phone, cats, note, isResubmission = ownApp != null)
                                            },
                                            onUpdateBookingStatus = { bk, status -> viewModel.updateBookingStatus(bk, status) },
                                            onManageServicesClick = { currentTab = "prov_services" },
                                        )
                                        "prov_services" -> ProviderServicesScreen(
                                            profile = profile,
                                            categories = categories,
                                            servicesState = providerServices,
                                            onSaveService = { id, pName, catId, catName, title, desc, price, cap, loc, amen, img, active ->
                                                viewModel.saveService(id, pName, catId, catName, title, desc, price, cap, loc, amen, img, active)
                                            },
                                            onDeleteService = { viewModel.deleteService(it) },
                                        )
                                        "owner_home" -> OwnerDashboardScreen(
                                            categories = categories,
                                            usersState = adminUsers,
                                            applicationsState = adminApps,
                                            servicesState = adminServices,
                                            bookingsState = adminBookings,
                                            paymentsState = adminPayments,
                                            departmentsCount = (adminDepartments as? UiState.Success)?.data?.size ?: 0,
                                            franchisesCount = (adminFranchises as? UiState.Success)?.data?.size ?: 0,
                                            onOpenOrgHub = { currentTab = "owner_org" },
                                            onOpenApprovals = { currentTab = "owner_approvals" },
                                            onOpenAiReport = {
                                                aiHubInitialTab = 3
                                                showAiHub = true
                                            },
                                            onToggleService = { svc, active, featured ->
                                                viewModel.toggleServiceModeration(svc.id, active, featured)
                                            },
                                        )
                                        "owner_approvals" -> OwnerApprovalsScreen(
                                            applicationsState = adminApps,
                                            onReviewApplication = { pid, biz, approve, note ->
                                                viewModel.reviewProviderApplication(pid, biz, approve, note)
                                            },
                                        )
                                        "owner_org" -> OwnerOrgAndStudiosScreen(
                                            categories = categories,
                                            departmentsState = adminDepartments,
                                            franchisesState = adminFranchises,
                                            systemConfig = systemConfig,
                                            auditLogsState = adminAuditLogs,
                                            backupsState = adminBackups,
                                            errorLogsState = adminErrorLogs,
                                            onSyncStudios = { viewModel.seedDefaultCategories() },
                                            onSaveStudio = { cat ->
                                                viewModel.saveCategory(
                                                    categoryId = cat.id.takeIf { it.isNotBlank() },
                                                    name = cat.name,
                                                    description = cat.description,
                                                    iconKey = cat.iconKey,
                                                    startingPrice = cat.startingPrice,
                                                    sortOrder = cat.sortOrder,
                                                    active = cat.active,
                                                    featured = cat.featured,
                                                    banglaName = cat.banglaName,
                                                    moduleKey = cat.moduleKey,
                                                    bannerUrl = cat.bannerUrl,
                                                    requiredDocs = cat.requiredDocs,
                                                    apiIntegrationKey = cat.apiIntegrationKey,
                                                    assignedDepartmentId = cat.assignedDepartmentId,
                                                    customerVisible = cat.customerVisible,
                                                    providerVisible = cat.providerVisible,
                                                    requiresBooking = cat.requiresBooking,
                                                    requiresPayment = cat.requiresPayment,
                                                    published = cat.published,
                                                )
                                            },
                                            onSaveDepartment = { id, name, head, desc, active ->
                                                viewModel.saveDepartment(id, name, head, desc, active)
                                            },
                                            onDeleteDepartment = { viewModel.deleteDepartment(it) },
                                            onSaveFranchise = { id, code, name, owner, city, state, phone, status ->
                                                viewModel.saveFranchise(id, code, name, owner, city, state, phone, status)
                                            },
                                            onDeleteFranchise = { viewModel.deleteFranchise(it) },
                                            onSaveSystemConfig = { viewModel.saveSystemConfig(it) },
                                            onCreateBackup = { viewModel.createCloudBackup(it) },
                                            onRestoreBackup = { viewModel.restoreCloudBackup(it) },
                                            onDeleteBackup = { viewModel.deleteCloudBackup(it) },
                                        )
                                        "owner_ledger" -> OwnerTransactionsScreen(
                                            bookingsState = adminBookings,
                                            paymentsState = adminPayments,
                                            onUpdateBookingStatus = { bk, status -> viewModel.updateBookingStatus(bk, status) },
                                            onRefundPayment = { pay -> viewModel.refundPayment(pay) },
                                            onOpenAiReport = {
                                                aiHubInitialTab = 3
                                                showAiHub = true
                                            },
                                        )
                                        "alerts" -> NotificationsScreen(
                                            state = notifications,
                                            onMarkRead = { viewModel.markNotificationRead(it) },
                                            onMarkAllRead = { viewModel.markAllNotificationsRead(it) },
                                        )
                                        "profile" -> ProfileScreen(
                                            profile = profile,
                                            onUpdateProfile = { name, phone, city, biz, bio ->
                                                viewModel.updateProfile(name, phone, city, biz, bio)
                                            },
                                            onApplyAsProvider = { biz, city, phone, cats, note ->
                                                viewModel.applyAsProvider(profile.fullName, biz, city, phone, cats, note, isResubmission = false)
                                            },
                                            onSignOut = onSignOut,
                                        )
                                        }
                                    }
                                    }
                                }
                            }
                        }
                    }

                    if (showAiHub) {
                        AiEcosystemScreen(
                            initialTab = aiHubInitialTab,
                            profile = profile,
                            aiMessages = aiMessages,
                            aiStreaming = aiChatStreaming,
                            aiChatError = aiChatError,
                            ocrState = ocrState,
                            photoAiState = photoAiState,
                            supportAiState = supportAiState,
                            reportAiState = reportAiState,
                            ticketsState = supportTickets,
                            onSendChat = { viewModel.sendAiChat(it) },
                            onClearChat = { viewModel.clearAiChat() },
                            onRunOcr = { viewModel.runDocumentOcr(it) },
                            onRunPhotoEnhance = { bmp, instr -> viewModel.runPhotoEnhance(bmp, instr) },
                            onGenerateSupportDraft = { sub, msg, role -> viewModel.generateSupportAssistance(sub, msg, role) },
                            onGenerateReport = { isOwner -> viewModel.generateInvoiceReport(isOwner) },
                            onCreateTicket = { sub, msg, prio -> viewModel.createSupportTicket(profile.fullName, sub, msg, prio) },
                            onUpdateTicket = { id, status, reply -> viewModel.updateSupportTicket(id, status, reply) },
                            onNotify = { viewModel.showMessage(it) },
                            onClose = { showAiHub = false },
                        )
                    }

                    if (showOwnerQuickAdd) {
                        OwnerQuickAddSheetDialog(
                            onDismiss = { showOwnerQuickAdd = false },
                            onSelectAction = { action ->
                                showOwnerQuickAdd = false
                                activeQuickAddAction = action
                            },
                        )
                    }

                    when (activeQuickAddAction) {
                        OwnerQuickAddAction.NEW_STUDIO -> {
                            StudioBuilderDialog(
                                initial = null,
                                nextSortOrder = categories.size + 1L,
                                onDismiss = { activeQuickAddAction = null },
                                onSave = { cat ->
                                    viewModel.saveCategory(
                                        categoryId = null,
                                        name = cat.name,
                                        description = cat.description,
                                        iconKey = cat.iconKey,
                                        startingPrice = cat.startingPrice,
                                        sortOrder = cat.sortOrder,
                                        active = cat.active,
                                        featured = cat.featured,
                                        banglaName = cat.banglaName,
                                        moduleKey = cat.moduleKey,
                                        bannerUrl = cat.bannerUrl,
                                        requiredDocs = cat.requiredDocs,
                                        apiIntegrationKey = cat.apiIntegrationKey,
                                        assignedDepartmentId = cat.assignedDepartmentId,
                                        customerVisible = cat.customerVisible,
                                        providerVisible = cat.providerVisible,
                                        requiresBooking = cat.requiresBooking,
                                        requiresPayment = cat.requiresPayment,
                                        published = cat.published,
                                    )
                                    activeQuickAddAction = null
                                },
                            )
                        }
                        OwnerQuickAddAction.NEW_SERVICE -> {
                            ServiceEditorDialog(
                                initial = null,
                                categories = categories,
                                defaultProviderName = profile.businessName.ifBlank { profile.fullName },
                                onDismiss = { activeQuickAddAction = null },
                                onSave = { catId, catName, title, desc, price, cap, loc, amenities, imgUrl, active ->
                                    viewModel.saveService(
                                        serviceId = null,
                                        providerName = profile.businessName.ifBlank { profile.fullName },
                                        categoryId = catId,
                                        categoryName = catName,
                                        title = title,
                                        description = desc,
                                        pricePerHour = price,
                                        capacity = cap,
                                        location = loc,
                                        amenities = amenities,
                                        imageUrl = imgUrl,
                                        active = active,
                                    )
                                    activeQuickAddAction = null
                                },
                            )
                        }
                        OwnerQuickAddAction.NEW_DEPARTMENT -> {
                            DepartmentEditorDialog(
                                initial = null,
                                onDismiss = { activeQuickAddAction = null },
                                onSave = { id, name, head, desc, active ->
                                    viewModel.saveDepartment(id, name, head, desc, active)
                                    activeQuickAddAction = null
                                },
                            )
                        }
                        OwnerQuickAddAction.UPDATE_BANNER -> {
                            OwnerBannerDialog(
                                currentUrl = systemConfig.insuranceBannerUrl,
                                onDismiss = { activeQuickAddAction = null },
                                onSave = { url ->
                                    viewModel.saveSystemConfig(systemConfig.copy(insuranceBannerUrl = url))
                                    activeQuickAddAction = null
                                },
                            )
                        }
                        OwnerQuickAddAction.PUBLISH_ANNOUNCEMENT -> {
                            OwnerAnnouncementDialog(
                                currentAnnouncement = systemConfig.announcement,
                                onDismiss = { activeQuickAddAction = null },
                                onSave = { msg ->
                                    viewModel.saveSystemConfig(systemConfig.copy(announcement = msg))
                                    activeQuickAddAction = null
                                },
                            )
                        }
                        null -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun NavIconWithBadge(
    icon: ImageVector,
    label: String,
    badgeCount: Int,
) {
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(if (badgeCount > 9) "9+" else "$badgeCount")
                }
            },
        ) {
            Icon(icon, contentDescription = label)
        }
    } else {
        Icon(icon, contentDescription = label)
    }
}
