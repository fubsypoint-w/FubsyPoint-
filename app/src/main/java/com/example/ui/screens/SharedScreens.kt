package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Approval
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.firebase.UiState
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationType
import com.example.data.model.ProviderStatus
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatusPill
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.Crimson600
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.Navy900
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Royal50
import com.example.ui.theme.Royal600
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun NotificationsScreen(
    state: UiState<List<NotificationItem>>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: (List<NotificationItem>) -> Unit,
) {
    when (state) {
        is UiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading alerts...", color = InkSecondary)
            }
        }
        is UiState.Error -> {
            EmptyStatePanel(title = "Alerts Unavailable", subtitle = state.message)
        }
        is UiState.Success -> {
            val items = state.data
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Notifications", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                        val unread = items.count { !it.read }
                        Text(
                            if (unread == 0) "You're all caught up" else "$unread unread alerts",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                    if (items.any { !it.read }) {
                        TextButton(
                            onClick = { onMarkAllRead(items) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("mark_all_read_button"),
                        ) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mark all read")
                        }
                    }
                }

                if (items.isEmpty()) {
                    EmptyStatePanel(
                        title = "No Notifications Yet",
                        subtitle = "Booking updates, provider approvals, and payment confirmations appear here.",
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(items, key = { it.id }) { item ->
                            val icon = when (item.parsedType) {
                                NotificationType.BOOKING -> Icons.Rounded.CalendarMonth
                                NotificationType.APPROVAL -> Icons.Rounded.Approval
                                NotificationType.PAYMENT -> Icons.Rounded.Payments
                                NotificationType.SYSTEM -> Icons.Rounded.Notifications
                            }
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (item.read) PureWhite else Royal50,
                                ),
                                border = BorderStroke(1.dp, if (item.read) BorderSoft else Royal600.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { if (!item.read) onMarkRead(item.id) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(if (item.read) Royal50 else PureWhite),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(icon, contentDescription = null, tint = Royal600, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = if (item.read) FontWeight.Medium else FontWeight.Bold
                                                ),
                                                color = InkPrimary,
                                                modifier = Modifier.weight(1f),
                                            )
                                            if (!item.read) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(Royal600),
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(item.body, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                        item.createdAt?.let { ts ->
                                            Spacer(modifier = Modifier.height(6.dp))
                                            val formatted = remember(ts) {
                                                SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(ts.toDate())
                                            }
                                            Text(formatted, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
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

@Composable
fun ProfileScreen(
    profile: UserProfile,
    onUpdateProfile: (fullName: String, phone: String, city: String, businessName: String, bio: String) -> Unit,
    onApplyAsProvider: (businessName: String, city: String, phone: String, categories: String, note: String) -> Unit,
    onSignOut: () -> Unit,
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showProviderDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Navy900),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Royal600),
                        contentAlignment = Alignment.Center,
                    ) {
                        val initials = profile.fullName
                            .split(" ")
                            .take(2)
                            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                            .joinToString("")
                            .ifBlank { "FP" }
                        Text(initials, style = MaterialTheme.typography.headlineSmall, color = PureWhite)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.fullName, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        Text(profile.email, style = MaterialTheme.typography.bodySmall, color = Royal50)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill(profile.role)
                            if (profile.parsedProviderStatus != ProviderStatus.NONE) {
                                StatusPill(profile.providerStatus)
                            }
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, BorderSoft),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Account Details", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                        OutlinedButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("edit_profile_button"),
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit")
                        }
                    }
                    DetailLine("Phone", profile.phone.ifBlank { "Not added" })
                    DetailLine("City", profile.city.ifBlank { "Not added" })
                    if (profile.businessName.isNotBlank()) {
                        DetailLine("Studio / Business", profile.businessName)
                    }
                    if (profile.bio.isNotBlank()) {
                        DetailLine("Bio", profile.bio)
                    }
                }
            }

            if (profile.parsedRole == UserRole.CUSTOMER) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Royal50),
                    border = BorderStroke(1.dp, Royal600.copy(alpha = 0.25f)),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = Royal600)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Own a Creative Studio?", style = MaterialTheme.typography.titleMedium, color = Navy900)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Apply to become a verified Fubsy Point Service Provider and accept bookings across all 32 studios.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showProviderDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("apply_provider_button"),
                        ) {
                            Text("Apply as Service Provider")
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, BorderSoft),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = Royal600, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "Fubsy Point Android runs live on Firebase Authentication and Cloud Firestore. " +
                            "For Firebase Storage cloud image uploads and FCM push alerts, enable those add-ons in the Firebase Console.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
            }

            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, Crimson600.copy(alpha = 0.4f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Crimson600),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sign_out_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out")
            }
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(profile.fullName) }
        var phone by remember { mutableStateOf(profile.phone) }
        var city by remember { mutableStateOf(profile.city) }
        var biz by remember { mutableStateOf(profile.businessName) }
        var bio by remember { mutableStateOf(profile.bio) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true)
                    OutlinedTextField(value = biz, onValueChange = { biz = it }, label = { Text("Studio / Business") }, singleLine = true)
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, maxLines = 3)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(name, phone, city, biz, bio)
                        showEditDialog = false
                    },
                    enabled = name.trim().length >= 2,
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showProviderDialog) {
        var biz by remember { mutableStateOf(profile.businessName) }
        var city by remember { mutableStateOf(profile.city) }
        var phone by remember { mutableStateOf(profile.phone) }
        var cats by remember { mutableStateOf("Photography Studio, Video Production") }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showProviderDialog = false },
            title = { Text("Service Provider Application") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = biz, onValueChange = { biz = it }, label = { Text("Studio Name") }, singleLine = true)
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                    OutlinedTextField(value = cats, onValueChange = { cats = it }, label = { Text("Categories") })
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Portfolio Note") }, maxLines = 3)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onApplyAsProvider(biz, city, phone, cats, note)
                        showProviderDialog = false
                    },
                    enabled = biz.trim().length >= 2 && city.trim().length >= 2 && phone.trim().length >= 5,
                ) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { showProviderDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        Spacer(modifier = Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = InkPrimary)
    }
}
