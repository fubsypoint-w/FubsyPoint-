package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.firebase.UiState
import com.example.data.model.BookingStatus
import com.example.data.model.PaymentRecord
import com.example.data.model.ProviderApplication
import com.example.data.model.ProviderStatus
import com.example.data.model.StudioBooking
import com.example.data.model.StudioCategory
import com.example.data.model.StudioService
import com.example.data.model.UserProfile
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.components.AnnouncementBanner
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatCurrency
import com.example.ui.theme.Navy950
import com.example.ui.theme.Royal100
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber600
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.Crimson50
import com.example.ui.theme.Crimson600
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.Navy900
import com.example.ui.theme.NumericFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Royal50
import com.example.ui.theme.Royal600

@Composable
fun ProviderOverviewScreen(
    profile: UserProfile,
    application: ProviderApplication?,
    servicesState: UiState<List<StudioService>>,
    bookingsState: UiState<List<StudioBooking>>,
    paymentsState: UiState<List<PaymentRecord>>,
    announcement: String = "",
    onResubmitApplication: (businessName: String, city: String, phone: String, categories: String, note: String) -> Unit,
    onUpdateBookingStatus: (StudioBooking, BookingStatus) -> Unit,
    onManageServicesClick: () -> Unit,
) {
    val services = (servicesState as? UiState.Success)?.data.orEmpty()
    val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()
    val payments = (paymentsState as? UiState.Success)?.data.orEmpty()
    val totalEarnings = payments.filter { it.status == "COMPLETED" }.sumOf { it.providerNet }
    val pendingCount = bookings.count { it.parsedStatus == BookingStatus.PENDING }
    var showResubmitDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(Navy950, Navy900, Royal600)))
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill("PROVIDER")
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = profile.businessName.ifBlank { profile.fullName },
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                            )
                            Text(
                                text = "Service Provider Workspace • 32 Studios",
                                style = MaterialTheme.typography.bodySmall,
                                color = Royal100,
                            )
                        }
                    }
                }
            }

            if (announcement.isNotBlank()) {
                item {
                    AnnouncementBanner(text = announcement)
                }
            }

            // Approval Status Banner
            item {
                val status = profile.parsedProviderStatus
                val (bg, fg, title, body, icon) = when (status) {
                    ProviderStatus.APPROVED -> listOf(
                        Emerald50, Emerald600, "Verified Service Provider",
                        "Your studio is approved and visible across all 32 Fubsy Point studios.",
                        Icons.Rounded.Verified,
                    )
                    ProviderStatus.REJECTED -> listOf(
                        Crimson50, Crimson600, "Application Needs Revision",
                        application?.reviewNote?.ifBlank { "Update your studio details and resubmit for approval." }
                            ?: "Update your studio details and resubmit for approval.",
                        Icons.Rounded.Close,
                    )
                    else -> listOf(
                        Amber50, Amber600, "Pending Owner Approval",
                        "The Main Owner is reviewing your provider account. Once approved, you can publish studios.",
                        Icons.Rounded.HourglassTop,
                    )
                }
                Surface(
                    color = bg as androidx.compose.ui.graphics.Color,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            icon as androidx.compose.ui.graphics.vector.ImageVector,
                            contentDescription = null,
                            tint = fg as androidx.compose.ui.graphics.Color,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title as String, style = MaterialTheme.typography.titleSmall, color = fg)
                            Text(body as String, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
                        }
                        if (status == ProviderStatus.REJECTED) {
                            OutlinedButton(
                                onClick = { showResubmitDialog = true },
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("Resubmit")
                            }
                        }
                    }
                }
            }

            // KPI Grid
            item {
                if (isWide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        KpiMetricCard("Net Earnings", formatCurrency(totalEarnings), Icons.Rounded.Payments, Modifier.weight(1f), darkStyle = true)
                        KpiMetricCard("Pending Requests", "$pendingCount", Icons.Rounded.CalendarMonth, Modifier.weight(1f), accent = Amber600)
                        KpiMetricCard("Active Studios", "${services.count { it.active }}", Icons.Rounded.Storefront, Modifier.weight(1f))
                        KpiMetricCard("Total Bookings", "${bookings.size}", Icons.Rounded.Star, Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            KpiMetricCard("Net Earnings", formatCurrency(totalEarnings), Icons.Rounded.Payments, Modifier.weight(1f), darkStyle = true)
                            KpiMetricCard("Pending", "$pendingCount", Icons.Rounded.CalendarMonth, Modifier.weight(1f), accent = Amber600)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            KpiMetricCard("Active Studios", "${services.count { it.active }}", Icons.Rounded.Storefront, Modifier.weight(1f))
                            KpiMetricCard("Bookings", "${bookings.size}", Icons.Rounded.Star, Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Incoming Bookings", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                    TextButton(onClick = onManageServicesClick, modifier = Modifier.height(48.dp)) {
                        Text("Manage Studios")
                    }
                }
            }

            if (bookings.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = "No Booking Requests Yet",
                        subtitle = "Once customers book your studios, you can confirm, complete, or manage requests here.",
                    )
                }
            } else {
                items(bookings, key = { it.id }) { bk ->
                    ProviderBookingCard(booking = bk, onUpdateStatus = onUpdateBookingStatus)
                }
            }

            if (payments.isNotEmpty()) {
                item {
                    Text("Payout & Earnings Ledger", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                }
                items(payments, key = { it.id }) { pay ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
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
                                Text(pay.serviceTitle, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                                Text(
                                    "Gross ${formatCurrency(pay.amount)} • Fee ${formatCurrency(pay.platformFee)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    formatCurrency(pay.providerNet),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = NumericFontFamily),
                                    color = Emerald600,
                                )
                                StatusPill(pay.status)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResubmitDialog) {
        var biz by remember { mutableStateOf(application?.businessName ?: profile.businessName) }
        var city by remember { mutableStateOf(application?.city ?: profile.city) }
        var phone by remember { mutableStateOf(application?.phone ?: profile.phone) }
        var cats by remember { mutableStateOf(application?.categorySummary ?: "Photography Studio") }
        var note by remember { mutableStateOf(application?.portfolioNote.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showResubmitDialog = false },
            title = { Text("Resubmit Application") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = biz, onValueChange = { biz = it }, label = { Text("Studio Name") }, singleLine = true)
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                    OutlinedTextField(value = cats, onValueChange = { cats = it }, label = { Text("Categories") })
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Portfolio Note") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onResubmitApplication(biz, city, phone, cats, note)
                    showResubmitDialog = false
                }) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { showResubmitDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ProviderBookingCard(
    booking: StudioBooking,
    onUpdateStatus: (StudioBooking, BookingStatus) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BorderSoft),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(booking.bookingCode, style = MaterialTheme.typography.labelLarge.copy(fontFamily = NumericFontFamily), color = Royal600)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(booking.status)
                    StatusPill(booking.paymentStatus)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(booking.serviceTitle, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
            Text("Customer: ${booking.customerName} • ${booking.bookingDate} • ${booking.timeSlot}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(formatCurrency(booking.totalAmount), style = MaterialTheme.typography.titleMedium.copy(fontFamily = NumericFontFamily), color = Navy900)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (booking.parsedStatus == BookingStatus.PENDING) {
                        OutlinedButton(
                            onClick = { onUpdateStatus(booking, BookingStatus.REJECTED) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Crimson600),
                            modifier = Modifier.height(48.dp),
                        ) { Text("Decline") }
                        Button(
                            onClick = { onUpdateStatus(booking, BookingStatus.CONFIRMED) },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                            modifier = Modifier.height(48.dp),
                        ) { Text("Accept") }
                    } else if (booking.parsedStatus == BookingStatus.CONFIRMED) {
                        Button(
                            onClick = { onUpdateStatus(booking, BookingStatus.COMPLETED) },
                            colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mark Done")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderServicesScreen(
    profile: UserProfile,
    categories: List<StudioCategory>,
    servicesState: UiState<List<StudioService>>,
    onSaveService: (
        serviceId: String?,
        providerName: String,
        categoryId: String,
        categoryName: String,
        title: String,
        description: String,
        pricePerHour: Double,
        capacity: Long,
        location: String,
        amenities: String,
        imageUrl: String,
        active: Boolean,
    ) -> Unit,
    onDeleteService: (String) -> Unit,
) {
    val canPublish = profile.parsedProviderStatus == ProviderStatus.APPROVED || profile.isPrivilegedAdmin
    var editorService by remember { mutableStateOf<StudioService?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text("My Studio Services", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                Text(
                    if (canPublish) "Create and manage bookable services across all ${categories.size} studios."
                    else "Publishing unlocks as soon as the Owner approves your provider account.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            }

            when (servicesState) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Loading your services...", color = InkSecondary)
                }
                is UiState.Error -> EmptyStatePanel(title = "Services Error", subtitle = servicesState.message)
                is UiState.Success -> {
                    val list = servicesState.data
                    if (list.isEmpty()) {
                        EmptyStatePanel(
                            title = "No Studio Listings Yet",
                            subtitle = if (canPublish) "Tap + Add Studio to publish your first space." else "Awaiting Owner approval to publish.",
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(list, key = { it.id }) { svc ->
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                                    border = BorderStroke(1.dp, BorderSoft),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(svc.title, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                                                Text("${svc.categoryName} • ${svc.location}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                            }
                                            StatusPill(if (svc.active) "ACTIVE" else "INACTIVE")
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(svc.description, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 2)
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                "${formatCurrency(svc.pricePerHour)}/hr • Cap ${svc.capacity}",
                                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = NumericFontFamily),
                                                color = Navy900,
                                            )
                                            Row {
                                                IconButton(onClick = { editorService = svc }) {
                                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit service", tint = Royal600)
                                                }
                                                IconButton(onClick = { onDeleteService(svc.id) }) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete service", tint = Crimson600)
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

        if (canPublish) {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = Royal600,
                contentColor = PureWhite,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("add_service_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Studio Service")
            }
        }
    }

    if (showCreateDialog || editorService != null) {
        ServiceEditorDialog(
            initial = editorService,
            categories = categories,
            defaultProviderName = profile.businessName.ifBlank { profile.fullName },
            onDismiss = {
                showCreateDialog = false
                editorService = null
            },
            onSave = { catId, catName, title, desc, price, cap, loc, amenities, imgUrl, active ->
                onSaveService(
                    editorService?.id,
                    profile.businessName.ifBlank { profile.fullName },
                    catId, catName, title, desc, price, cap, loc, amenities, imgUrl, active
                )
                showCreateDialog = false
                editorService = null
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ServiceEditorDialog(
    initial: StudioService?,
    categories: List<StudioCategory>,
    defaultProviderName: String,
    onDismiss: () -> Unit,
    onSave: (
        catId: String,
        catName: String,
        title: String,
        desc: String,
        price: Double,
        cap: Long,
        loc: String,
        amenities: String,
        imgUrl: String,
        active: Boolean,
    ) -> Unit,
) {
    var selectedCat by remember {
        mutableStateOf(categories.firstOrNull { it.id == initial?.categoryId } ?: categories.first())
    }
    var catMenuExpanded by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var desc by remember { mutableStateOf(initial?.description.orEmpty()) }
    var priceStr by remember { mutableStateOf(initial?.pricePerHour?.toInt()?.toString() ?: "1500") }
    var capStr by remember { mutableStateOf(initial?.capacity?.toString() ?: "8") }
    var location by remember { mutableStateOf(initial?.location.orEmpty()) }
    var amenities by remember { mutableStateOf(initial?.amenities.orEmpty()) }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> pickedPhotoUri = uri }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Publish Studio Service" else "Edit Studio Service") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    ExposedDropdownMenuBox(
                        expanded = catMenuExpanded,
                        onExpandedChange = { catMenuExpanded = !catMenuExpanded },
                    ) {
                        OutlinedTextField(
                            value = selectedCat.name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Studio (${categories.size} Registered Studios)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catMenuExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        )
                        ExposedDropdownMenu(
                            expanded = catMenuExpanded,
                            onDismissRequest = { catMenuExpanded = false },
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.name) },
                                    onClick = {
                                        selectedCat = cat
                                        catMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }
                item { OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Studio Title") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = priceStr, onValueChange = { priceStr = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Rate / hr") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = capStr, onValueChange = { capStr = it.filter(Char::isDigit) }, label = { Text("Capacity") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
                item { OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location / City") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = amenities, onValueChange = { amenities = it }, label = { Text("Amenities (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item {
                    Surface(
                        color = Royal50,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Cover Photo Preview", style = MaterialTheme.typography.labelMedium, color = Navy900)
                                TextButton(
                                    onClick = {
                                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                ) {
                                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Pick")
                                }
                            }
                            if (pickedPhotoUri != null) {
                                AsyncImage(
                                    model = pickedPhotoUri,
                                    contentDescription = "Selected studio cover",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Local preview selected. Enable Firebase Storage in Firebase Console for cloud uploads.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary,
                                )
                            } else {
                                Text(
                                    "Owner: $defaultProviderName",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary,
                                )
                            }
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Visible to Customers", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceStr.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 1500.0
                    val cap = capStr.toLongOrNull()?.coerceIn(1L, 1000L) ?: 8L
                    onSave(selectedCat.id, selectedCat.name, title, desc, price, cap, location, amenities, initial?.imageUrl.orEmpty(), active)
                },
                enabled = title.trim().length >= 3 && desc.trim().length >= 5 && location.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = Royal600),
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
