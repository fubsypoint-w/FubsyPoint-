package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Approval
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.firebase.UiState
import com.example.data.model.BookingStatus
import com.example.data.model.PaymentRecord
import com.example.data.model.ProviderApplication
import com.example.data.model.ProviderStatus
import com.example.data.model.StudioBooking
import com.example.data.model.StudioCategory
import com.example.data.model.StudioService
import com.example.data.model.UserProfile
import com.example.ui.components.BrandedDrawableImage
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.LoadMorePaginationButton
import com.example.ui.components.RevenueBarChart
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioThumbnailBanner
import com.example.ui.components.formatCurrency
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.localizedStudioName
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.theme.Amber600
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.Crimson600
import com.example.ui.theme.Emerald600
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950
import com.example.ui.theme.NumericFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Royal100
import com.example.ui.theme.Royal50
import com.example.ui.theme.Royal600

@Composable
fun OwnerDashboardScreen(
    categories: List<StudioCategory>,
    usersState: UiState<List<UserProfile>>,
    applicationsState: UiState<List<ProviderApplication>>,
    servicesState: UiState<List<StudioService>>,
    bookingsState: UiState<List<StudioBooking>>,
    paymentsState: UiState<List<PaymentRecord>>,
    departmentsCount: Int = 0,
    franchisesCount: Int = 0,
    onOpenOrgHub: () -> Unit,
    onOpenApprovals: () -> Unit,
    onOpenAiReport: () -> Unit = {},
    onToggleService: (StudioService, Boolean, Boolean) -> Unit,
) {
    val language = LocalAppLanguage.current
    var visibleServiceCount by remember { mutableIntStateOf(10) }
    val users = (usersState as? UiState.Success)?.data.orEmpty()
    val apps = (applicationsState as? UiState.Success)?.data.orEmpty()
    val services = (servicesState as? UiState.Success)?.data.orEmpty()
    val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()
    val payments = (paymentsState as? UiState.Success)?.data.orEmpty()

    val grossVolume = payments.filter { it.status == "COMPLETED" }.sumOf { it.amount }
    val platformFees = payments.filter { it.status == "COMPLETED" }.sumOf { it.platformFee }
    val pendingApprovals = apps.count { it.parsedStatus == ProviderStatus.PENDING }
    val activeProviders = users.count { it.parsedProviderStatus == ProviderStatus.APPROVED }

    val revenueByCat = remember(bookings) {
        bookings
            .filter { it.parsedStatus != BookingStatus.CANCELLED && it.parsedStatus != BookingStatus.REJECTED }
            .groupBy { it.categoryName }
            .mapValues { (_, list) -> list.sumOf { it.totalAmount } }
            .entries
            .sortedByDescending { it.value }
            .take(5)
            .map { it.key to it.value }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 780.dp

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Executive Header Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(24.dp)),
                ) {
                    BrandedDrawableImage(
                        resId = R.drawable.img_owner_analytics,
                        contentDescription = "Fubsy Point owner command background",
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Navy950.copy(alpha = 0.90f), Navy900.copy(alpha = 0.50f))
                                )
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusPill("OWNER")
                            OutlinedButton(
                                onClick = onOpenOrgHub,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("open_org_hub_button"),
                            ) {
                                Icon(Icons.Rounded.Business, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Org & Studios")
                            }
                        }
                        Column {
                            Text("Main Owner & Admin Console", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                            Text("Live governance for approvals, studios, departments & revenue.", style = MaterialTheme.typography.bodySmall, color = Royal100)
                        }
                    }
                }
            }

            // KPI Metrics — executive summary
            item {
                if (isWide) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            KpiMetricCard("Gross Revenue", formatCurrency(grossVolume), Icons.Rounded.Payments, Modifier.weight(1f), subtitle = "Commission: ${formatCurrency(platformFees)}", darkStyle = true)
                            KpiMetricCard("Pending Approvals", "$pendingApprovals", Icons.Rounded.Approval, Modifier.weight(1f), accent = Amber600)
                            KpiMetricCard("Approved Providers", "$activeProviders", Icons.Rounded.Storefront, Modifier.weight(1f), accent = Emerald600)
                            KpiMetricCard("Total Users", "${users.size}", Icons.Rounded.Group, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            KpiMetricCard("Studios", "${categories.size}", Icons.Rounded.Category, Modifier.weight(1f))
                            KpiMetricCard("Services", "${services.size}", Icons.Rounded.Star, Modifier.weight(1f))
                            KpiMetricCard("Departments", "$departmentsCount", Icons.Rounded.Business, Modifier.weight(1f))
                            KpiMetricCard("Franchises", "$franchisesCount", Icons.Rounded.Storefront, Modifier.weight(1f))
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            KpiMetricCard("Gross Revenue", formatCurrency(grossVolume), Icons.Rounded.Payments, Modifier.weight(1f), subtitle = "Fees: ${formatCurrency(platformFees)}", darkStyle = true)
                            KpiMetricCard("Approvals", "$pendingApprovals", Icons.Rounded.Approval, Modifier.weight(1f), accent = Amber600)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            KpiMetricCard("Studios", "${categories.size}", Icons.Rounded.Category, Modifier.weight(1f))
                            KpiMetricCard("Services", "${services.size}", Icons.Rounded.Star, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            KpiMetricCard("Providers", "$activeProviders", Icons.Rounded.Storefront, Modifier.weight(1f), accent = Emerald600)
                            KpiMetricCard("Branches", "$franchisesCount", Icons.Rounded.Business, Modifier.weight(1f), subtitle = "$departmentsCount Depts")
                        }
                    }
                }
            }

            // Studio Registry Strip with unique visuals
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Studio Registry (${categories.size})", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                        TextButton(onClick = onOpenOrgHub, modifier = Modifier.height(48.dp)) { Text("Manage All") }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(categories.take(12), key = { it.id }) { cat ->
                            val svcCount = services.count { it.categoryId == cat.id }
                            val label = localizedStudioName(cat.id, cat.name, cat.banglaName, language)
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, BorderSoft),
                                modifier = Modifier.width(138.dp),
                            ) {
                                Column {
                                    StudioThumbnailBanner(
                                        studio = cat,
                                        modifier = Modifier.fillMaxWidth().height(60.dp),
                                        showIconBadge = true,
                                        compact = true,
                                    )
                                    Column(Modifier.padding(8.dp)) {
                                        Text(label, style = MaterialTheme.typography.labelLarge, color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("$svcCount services", style = MaterialTheme.typography.labelSmall, color = Royal600)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Approval Action
            if (pendingApprovals > 0) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Royal50),
                        border = BorderStroke(1.dp, Royal600.copy(alpha = 0.25f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("$pendingApprovals Provider(s) Awaiting Review", style = MaterialTheme.typography.titleMedium, color = Navy900)
                                Text("Approve verified studios so they can list services.", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            }
                            Button(
                                onClick = onOpenApprovals,
                                colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                                modifier = Modifier.height(48.dp),
                            ) { Text("Review") }
                        }
                    }
                }
            }

            // Revenue Bar Chart
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, BorderSoft),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Booking Revenue by Studio Category", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                        Spacer(modifier = Modifier.height(10.dp))
                        RevenueBarChart(entries = revenueByCat)
                    }
                }
            }

            // Service Moderation Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Service Moderation (${services.size})", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                    OutlinedButton(onClick = onOpenAiReport, modifier = Modifier.height(48.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI Report")
                    }
                }
            }
            if (services.isEmpty()) {
                item {
                    Text("No services submitted yet. Approved providers will appear here.", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                }
            } else {
                val pagedServices = services.take(visibleServiceCount)
                items(pagedServices, key = { it.id }) { svc ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, BorderSoft),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(svc.title, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                                Text("${svc.providerName} • ${svc.categoryName}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onToggleService(svc, svc.active, !svc.featured) },
                                ) {
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = "Toggle featured",
                                        tint = if (svc.featured) Amber600 else InkSecondary,
                                    )
                                }
                                Switch(
                                    checked = svc.active,
                                    onCheckedChange = { onToggleService(svc, it, svc.featured) },
                                )
                            }
                        }
                    }
                }
                if (services.size > pagedServices.size) {
                    item {
                        LoadMorePaginationButton(
                            remainingCount = services.size - pagedServices.size,
                            onLoadMore = { visibleServiceCount += 10 },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerApprovalsScreen(
    applicationsState: UiState<List<ProviderApplication>>,
    onReviewApplication: (providerId: String, businessName: String, approve: Boolean, note: String) -> Unit,
) {
    var rejectingApp by remember { mutableStateOf<ProviderApplication?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Provider Approvals", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
            Text("Verify studio applications before allowing live listings.", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        }

        when (applicationsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading applications...", color = InkSecondary)
            }
            is UiState.Error -> EmptyStatePanel(title = "Approvals Error", subtitle = applicationsState.message)
            is UiState.Success -> {
                val apps = applicationsState.data
                if (apps.isEmpty()) {
                    EmptyStatePanel(
                        title = "Approval Queue Is Clear",
                        subtitle = "New Service Provider registrations will appear here for instant review.",
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(apps, key = { it.id }) { app ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, BorderSoft),
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(app.businessName, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                                        StatusPill(app.status)
                                    }
                                    Text("Applicant: ${app.applicantName} • ${app.city}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                    Text("Phone: ${app.phone}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                    Text("Categories: ${app.categorySummary}", style = MaterialTheme.typography.bodySmall, color = Royal600)
                                    if (app.portfolioNote.isNotBlank()) {
                                        Text(app.portfolioNote, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
                                    }
                                    if (app.reviewNote.isNotBlank()) {
                                        Text("Note: ${app.reviewNote}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                    }
                                    if (app.parsedStatus == ProviderStatus.PENDING) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            OutlinedButton(
                                                onClick = { rejectingApp = app },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Crimson600),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp),
                                            ) {
                                                Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Reject")
                                            }
                                            Button(
                                                onClick = { onReviewApplication(app.providerId, app.businessName, true, "Verified by Fubsy Point Owner") },
                                                colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp),
                                            ) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Approve")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    rejectingApp?.let { app ->
        var note by remember { mutableStateOf("Please include studio photos and updated contact details.") }
        AlertDialog(
            onDismissRequest = { rejectingApp = null },
            title = { Text("Reject ${app.businessName}") },
            text = {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Reason / Feedback") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReviewApplication(app.providerId, app.businessName, false, note)
                        rejectingApp = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Crimson600),
                ) { Text("Confirm Reject") }
            },
            dismissButton = {
                TextButton(onClick = { rejectingApp = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
fun OwnerTransactionsScreen(
    bookingsState: UiState<List<StudioBooking>>,
    paymentsState: UiState<List<PaymentRecord>>,
    onUpdateBookingStatus: (StudioBooking, BookingStatus) -> Unit,
    onRefundPayment: (PaymentRecord) -> Unit,
    onOpenAiReport: () -> Unit = {},
) {
    val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()
    val payments = (paymentsState as? UiState.Success)?.data.orEmpty()
    var visibleBookings by remember { mutableIntStateOf(10) }
    var visiblePayments by remember { mutableIntStateOf(10) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bookings & Payments Ledger", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                    Text("Oversee platform reservations and process refunds.", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                }
                OutlinedButton(onClick = onOpenAiReport, modifier = Modifier.height(48.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Report")
                }
            }
        }

        item {
            Text("All Bookings (${bookings.size})", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
        }
        if (bookings.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = "No Platform Bookings Yet",
                    subtitle = "Customer bookings across all 32 Fubsy Point studios appear here.",
                    showIllustration = false,
                )
            }
        } else {
            val pagedBookings = bookings.take(visibleBookings)
            items(pagedBookings, key = { it.id }) { bk ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, BorderSoft),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${bk.bookingCode} • ${bk.serviceTitle}", style = MaterialTheme.typography.titleSmall, color = InkPrimary, modifier = Modifier.weight(1f))
                            StatusPill(bk.status)
                        }
                        Text("${bk.customerName} → ${bk.providerName}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${bk.bookingDate} • ${formatCurrency(bk.totalAmount)}", style = MaterialTheme.typography.labelMedium.copy(fontFamily = NumericFontFamily), color = Navy900)
                            if (bk.parsedStatus == BookingStatus.PENDING) {
                                TextButton(onClick = { onUpdateBookingStatus(bk, BookingStatus.CONFIRMED) }, modifier = Modifier.height(48.dp)) {
                                    Text("Force Confirm")
                                }
                            }
                        }
                    }
                }
            }
            if (bookings.size > pagedBookings.size) {
                item {
                    LoadMorePaginationButton(
                        remainingCount = bookings.size - pagedBookings.size,
                        onLoadMore = { visibleBookings += 10 },
                    )
                }
            }
        }

        item {
            Text("Payments (${payments.size})", style = MaterialTheme.typography.titleLarge, color = InkPrimary, modifier = Modifier.padding(top = 8.dp))
        }
        val pagedPayments = payments.take(visiblePayments)
        items(pagedPayments, key = { it.id }) { pay ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, BorderSoft),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pay.referenceCode, style = MaterialTheme.typography.labelLarge.copy(fontFamily = NumericFontFamily), color = Royal600)
                        Text("${pay.customerName} • ${pay.serviceTitle}", style = MaterialTheme.typography.bodySmall, color = InkPrimary)
                        Text("Fee: ${formatCurrency(pay.platformFee)} • Net: ${formatCurrency(pay.providerNet)}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(formatCurrency(pay.amount), style = MaterialTheme.typography.titleSmall.copy(fontFamily = NumericFontFamily), color = Navy900)
                        StatusPill(pay.status)
                        if (pay.status == "COMPLETED") {
                            TextButton(onClick = { onRefundPayment(pay) }, modifier = Modifier.height(48.dp)) {
                                Text("Refund", color = Crimson600)
                            }
                        }
                    }
                }
            }
        }
        if (payments.size > pagedPayments.size) {
            item {
                LoadMorePaginationButton(
                    remainingCount = payments.size - pagedPayments.size,
                    onLoadMore = { visiblePayments += 10 },
                )
            }
        }
    }
}
