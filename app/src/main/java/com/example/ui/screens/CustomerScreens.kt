package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.firebase.UiState
import com.example.data.model.BookingStatus
import com.example.data.model.DefaultStudioCategories
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentStatus
import com.example.data.model.StudioBooking
import com.example.data.model.StudioCategory
import com.example.data.model.StudioService
import com.example.data.model.UserProfile
import com.example.ui.components.AnnouncementBanner
import com.example.ui.components.BrandedDrawableImage
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.LoadMorePaginationButton
import com.example.ui.components.PremiumStudioCard
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioDetailDialog
import com.example.ui.components.formatCurrency
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.localizedStudioName
import com.example.ui.theme.Amber600
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.Crimson600
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950
import com.example.ui.theme.NumericFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Royal100
import com.example.ui.theme.Royal50
import com.example.ui.theme.Royal600
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CustomerExploreScreen(
    profile: UserProfile,
    categories: List<StudioCategory>,
    servicesState: UiState<List<StudioService>>,
    announcement: String = "",
    smartSearchIds: List<String>? = null,
    smartSearchExplanation: String = "",
    smartSearchLoading: Boolean = false,
    smartSearchError: String? = null,
    onSmartSearch: (String) -> Unit = {},
    onClearSmartSearch: () -> Unit = {},
    onOpenAiHubTab: (Int) -> Unit = {},
    onBookService: (
        service: StudioService,
        date: String,
        slot: String,
        hours: Long,
        method: PaymentMethod,
        payNow: Boolean,
        notes: String,
    ) -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var detailStudio by remember { mutableStateOf<StudioCategory?>(null) }
    var bookingService by remember { mutableStateOf<StudioService?>(null) }
    var visibleServiceCount by remember(selectedCategoryId, searchQuery) { mutableIntStateOf(8) }
    val strings = LocalStrings.current
    val language = LocalAppLanguage.current

    val activeCategories = remember(categories, searchQuery, smartSearchIds) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        categories
            .filter { it.customerVisible && it.published }
            .filter { cat ->
                if (smartSearchIds != null) {
                    cat.id in smartSearchIds
                } else {
                    q.isEmpty() ||
                        cat.name.lowercase(Locale.ROOT).contains(q) ||
                        cat.banglaName.lowercase(Locale.ROOT).contains(q) ||
                        cat.description.lowercase(Locale.ROOT).contains(q)
                }
            }
            .sortedBy { it.sortOrder }
    }
    val allServices = (servicesState as? UiState.Success)?.data.orEmpty()

    val filteredServices = remember(allServices, searchQuery, selectedCategoryId) {
        allServices.filter { svc ->
            val matchesCat = selectedCategoryId == null || svc.categoryId == selectedCategoryId
            val q = searchQuery.trim().lowercase(Locale.ROOT)
            val matchesQuery = q.isEmpty() ||
                svc.title.lowercase(Locale.ROOT).contains(q) ||
                svc.categoryName.lowercase(Locale.ROOT).contains(q) ||
                svc.location.lowercase(Locale.ROOT).contains(q) ||
                svc.providerName.lowercase(Locale.ROOT).contains(q)
            matchesCat && matchesQuery
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 1000.dp -> 4
            maxWidth >= 680.dp -> 3
            else -> 2
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Hero Banner
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(24.dp)),
                ) {
                    BrandedDrawableImage(
                        resId = R.drawable.img_hero_studio,
                        contentDescription = "Fubsy Point luxury studio space",
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Navy950.copy(alpha = 0.90f), Navy900.copy(alpha = 0.55f), Color.Transparent)
                                )
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Surface(
                            color = Royal600.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = "${strings.studioCountTitle.uppercase(Locale.ROOT)} • ${strings.regionLabel.uppercase(Locale.ROOT)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                        Column {
                            Text(
                                text = strings.tagline,
                                style = MaterialTheme.typography.headlineSmall,
                                color = PureWhite,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${profile.fullName.split(" ").firstOrNull().orEmpty()} — Photo, PDF, NSDL/UTI, Insurance, InstantPay, WhatsApp & AI tools.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Royal100,
                                maxLines = 2,
                            )
                        }
                    }
                }
            }

            // Live Owner Announcement Banner
            if (announcement.isNotBlank()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    AnnouncementBanner(text = announcement)
                }
            }

            // Search bar + AI Smart Match
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                if (it.isBlank() && smartSearchIds != null) onClearSmartSearch()
                            },
                            placeholder = { Text(strings.searchHint) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty() || smartSearchIds != null) {
                                    IconButton(onClick = {
                                        searchQuery = ""
                                        onClearSmartSearch()
                                    }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("studio_search_input"),
                        )
                        Button(
                            onClick = { onSmartSearch(searchQuery) },
                            enabled = searchQuery.trim().length >= 2 && !smartSearchLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("ai_smart_search_button"),
                        ) {
                            if (smartSearchLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = PureWhite, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = "AI Search", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("AI")
                            }
                        }
                    }

                    if (smartSearchExplanation.isNotBlank()) {
                        Surface(color = Royal50, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Royal600.copy(alpha = 0.25f))) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(smartSearchExplanation, style = MaterialTheme.typography.bodySmall, color = Navy900, modifier = Modifier.weight(1f))
                                TextButton(onClick = onClearSmartSearch, modifier = Modifier.height(48.dp)) { Text(strings.showAll) }
                            }
                        }
                    }

                    if (!smartSearchError.isNullOrBlank()) {
                        Text(smartSearchError, style = MaterialTheme.typography.labelSmall, color = Crimson600)
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenAiHubTab(0) },
                                leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("AI Assistant") },
                                modifier = Modifier.height(48.dp),
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenAiHubTab(1) },
                                label = { Text("Doc OCR") },
                                modifier = Modifier.height(48.dp),
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenAiHubTab(2) },
                                label = { Text("Photo AI") },
                                modifier = Modifier.height(48.dp),
                            )
                        }
                    }
                }
            }

            // 32 Studios Section Header
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "${strings.studioCountTitle} (${activeCategories.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary,
                        )
                        Text(
                            text = strings.regionLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Royal600,
                        )
                    }
                    if (selectedCategoryId != null) {
                        TextButton(
                            onClick = { selectedCategoryId = null },
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text(strings.showAll)
                        }
                    }
                }
            }

            // Individual Studio Cards — unique visual identity per Studio
            items(activeCategories, key = { it.id }) { cat ->
                val isSelected = selectedCategoryId == cat.id
                val count = allServices.count { it.categoryId == cat.id }
                PremiumStudioCard(
                    studio = cat,
                    serviceCount = count,
                    selected = isSelected,
                    onClick = { detailStudio = cat },
                    modifier = Modifier.testTag("category_card_${cat.id}"),
                )
            }

            // Services Header
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "${strings.availableServices} (${filteredServices.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            when (servicesState) {
                is UiState.Loading -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text("Loading verified services...", color = InkSecondary, modifier = Modifier.padding(16.dp))
                    }
                }
                is UiState.Error -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyStatePanel(title = "Couldn't Load Services", subtitle = servicesState.message)
                    }
                }
                is UiState.Success -> {
                    if (filteredServices.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            EmptyStatePanel(
                                title = strings.noServicesYet,
                                subtitle = if (selectedCategoryId != null) {
                                    "Try another studio or clear your search filter."
                                } else {
                                    "Approved Service Providers can list bookable services across all ${activeCategories.size} studios."
                                },
                            )
                        }
                    } else {
                        val pagedServices = filteredServices.take(visibleServiceCount)
                        items(pagedServices, key = { it.id }) { service ->
                            StudioServiceCard(
                                service = service,
                                onBookClick = { bookingService = service },
                            )
                        }
                        if (filteredServices.size > pagedServices.size) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                LoadMorePaginationButton(
                                    remainingCount = filteredServices.size - pagedServices.size,
                                    onLoadMore = { visibleServiceCount += 8 },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    detailStudio?.let { studio ->
        StudioDetailDialog(
            studio = studio,
            services = allServices,
            isPreview = false,
            onDismiss = { detailStudio = null },
            onBookService = { svc ->
                detailStudio = null
                bookingService = svc
            },
        )
    }

    bookingService?.let { service ->
        BookingCheckoutDialog(
            service = service,
            onDismiss = { bookingService = null },
            onConfirm = { date, slot, hours, method, payNow, notes ->
                onBookService(service, date, slot, hours, method, payNow, notes)
                bookingService = null
            },
        )
    }
}

@Composable
fun StudioServiceCard(
    service: StudioService,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(color = Royal50, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = service.categoryName,
                        style = MaterialTheme.typography.labelSmall,
                        color = Royal600,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Amber600, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f", service.rating),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericFontFamily),
                        color = InkPrimary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = service.title,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = service.providerName,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(service.location, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.width(10.dp))
                Icon(Icons.Rounded.People, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text("${service.capacity}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderSoft)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Rate", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                    Text(
                        text = "${formatCurrency(service.pricePerHour)}/hr",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = NumericFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Navy900,
                    )
                }
                Button(
                    onClick = onBookClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("book_service_${service.id}"),
                ) {
                    Text("Book")
                }
            }
        }
    }
}

@Composable
private fun BookingCheckoutDialog(
    service: StudioService,
    onDismiss: () -> Unit,
    onConfirm: (date: String, slot: String, hours: Long, method: PaymentMethod, payNow: Boolean, notes: String) -> Unit,
) {
    val defaultDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var date by remember { mutableStateOf(defaultDate) }
    var selectedSlot by remember { mutableStateOf(DefaultStudioCategories.timeSlots.first()) }
    var hours by remember { mutableLongStateOf(2L) }
    var method by remember { mutableStateOf(PaymentMethod.UPI) }
    var payNow by remember { mutableStateOf(true) }
    var notes by remember { mutableStateOf("") }
    val total = service.pricePerHour * hours

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Book Studio", style = MaterialTheme.typography.titleLarge)
                Text(service.title, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                item {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date (YYYY-MM-DD)") },
                        leadingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    Text("Time Slot", style = MaterialTheme.typography.labelMedium, color = InkPrimary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DefaultStudioCategories.timeSlots) { slot ->
                            FilterChip(
                                selected = selectedSlot == slot,
                                onClick = { selectedSlot = slot },
                                label = { Text(slot, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.height(48.dp),
                            )
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Duration (Hours)", style = MaterialTheme.typography.labelMedium, color = InkPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (hours > 1) hours-- }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease hours")
                            }
                            Text(
                                text = "$hours hr",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = NumericFontFamily),
                                modifier = Modifier.padding(horizontal = 8.dp),
                            )
                            IconButton(onClick = { if (hours < 12) hours++ }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase hours")
                            }
                        }
                    }
                }
                item {
                    Text("Payment Method", style = MaterialTheme.typography.labelMedium, color = InkPrimary)
                    PaymentMethod.entries.forEach { pm ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { method = pm },
                        ) {
                            RadioButton(selected = method == pm, onClick = { method = pm })
                            Text(pm.label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                if (method != PaymentMethod.CASH) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Record Payment Now", style = MaterialTheme.typography.labelMedium)
                                Text("Instant checkout receipt (simulated gateway)", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                            }
                            Switch(checked = payNow, onCheckedChange = { payNow = it })
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Setup Notes (Optional)") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    Surface(
                        color = Royal50,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Total Estimate", style = MaterialTheme.typography.titleSmall, color = Navy900)
                            Text(
                                text = formatCurrency(total),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = NumericFontFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Royal600,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(date, selectedSlot, hours, method, payNow && method != PaymentMethod.CASH, notes) },
                enabled = date.trim().length >= 6,
                colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                modifier = Modifier.testTag("confirm_booking_button"),
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun CustomerBookingsScreen(
    bookingsState: UiState<List<StudioBooking>>,
    paymentsState: UiState<List<PaymentRecord>>,
    onPayBooking: (StudioBooking, PaymentMethod) -> Unit,
    onCancelBooking: (StudioBooking) -> Unit,
) {
    var selectedFilter by remember { mutableStateOf("ALL") }
    var payDialogBooking by remember { mutableStateOf<StudioBooking?>(null) }
    var visibleBookings by remember(selectedFilter) { mutableIntStateOf(10) }
    val filters = listOf("ALL", "PENDING", "CONFIRMED", "COMPLETED", "CANCELLED")
    val payments = (paymentsState as? UiState.Success)?.data.orEmpty()

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("My Bookings & Payments", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    FilterChip(
                        selected = selectedFilter == f,
                        onClick = { selectedFilter = f },
                        label = { Text(f.lowercase().replaceFirstChar { it.uppercase() }) },
                        modifier = Modifier.height(48.dp),
                    )
                }
            }
        }

        when (bookingsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading bookings...", color = InkSecondary)
            }
            is UiState.Error -> EmptyStatePanel(title = "Bookings Error", subtitle = bookingsState.message)
            is UiState.Success -> {
                val filtered = bookingsState.data.filter {
                    selectedFilter == "ALL" || it.status == selectedFilter
                }
                if (filtered.isEmpty()) {
                    EmptyStatePanel(
                        title = "No Bookings Found",
                        subtitle = "Explore all 32 Fubsy Point studios to reserve your next service.",
                    )
                } else {
                    val pagedBookings = filtered.take(visibleBookings)
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(pagedBookings, key = { it.id }) { booking ->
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
                                        Text(
                                            text = booking.bookingCode,
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = NumericFontFamily),
                                            color = Royal600,
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            StatusPill(booking.status)
                                            StatusPill(booking.paymentStatus)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(booking.serviceTitle, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                                    Text("${booking.categoryName} • ${booking.providerName}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(booking.bookingDate, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("${booking.timeSlot} (${booking.hours}h)", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = formatCurrency(booking.totalAmount),
                                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = NumericFontFamily),
                                            color = Navy900,
                                        )
                                        if (!booking.isTerminal) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                if (booking.parsedPaymentStatus == PaymentStatus.UNPAID) {
                                                    Button(
                                                        onClick = { payDialogBooking = booking },
                                                        colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                                                        modifier = Modifier.height(48.dp),
                                                    ) {
                                                        Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Pay")
                                                    }
                                                }
                                                OutlinedButton(
                                                    onClick = { onCancelBooking(booking) },
                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Crimson600),
                                                    border = BorderStroke(1.dp, Crimson600.copy(alpha = 0.4f)),
                                                    modifier = Modifier.height(48.dp),
                                                ) {
                                                    Text("Cancel")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (filtered.size > pagedBookings.size) {
                            item {
                                LoadMorePaginationButton(
                                    remainingCount = filtered.size - pagedBookings.size,
                                    onLoadMore = { visibleBookings += 10 },
                                )
                            }
                        }

                        if (payments.isNotEmpty()) {
                            item {
                                Text(
                                    "Recent Payment Receipts",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkPrimary,
                                    modifier = Modifier.padding(top = 8.dp),
                                )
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
                                            Text("${pay.referenceCode} • ${pay.parsedMethod.label}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(formatCurrency(pay.amount), style = MaterialTheme.typography.titleSmall.copy(fontFamily = NumericFontFamily), color = Navy900)
                                            StatusPill(pay.status)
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

    payDialogBooking?.let { bk ->
        var chosenMethod by remember { mutableStateOf(bk.parsedPaymentMethod) }
        AlertDialog(
            onDismissRequest = { payDialogBooking = null },
            title = { Text("Complete Payment (${bk.bookingCode})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Amount: ${formatCurrency(bk.totalAmount)}", style = MaterialTheme.typography.titleMedium.copy(fontFamily = NumericFontFamily))
                    Text("Select method (simulated gateway checkout):", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    PaymentMethod.entries.filter { it != PaymentMethod.CASH }.forEach { pm ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { chosenMethod = pm },
                        ) {
                            RadioButton(selected = chosenMethod == pm, onClick = { chosenMethod = pm })
                            Text(pm.label)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPayBooking(bk, chosenMethod)
                        payDialogBooking = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                ) { Text("Record Payment") }
            },
            dismissButton = {
                TextButton(onClick = { payDialogBooking = null }) { Text("Cancel") }
            },
        )
    }
}
