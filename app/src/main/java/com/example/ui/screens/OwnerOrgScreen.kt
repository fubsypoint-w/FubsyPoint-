package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.firebase.UiState
import com.example.data.model.AppErrorLog
import com.example.data.model.AuditLog
import com.example.data.model.DefaultStudioCategories
import com.example.data.model.Department
import com.example.data.model.Franchise
import com.example.data.model.StudioCategory
import com.example.data.model.SystemBackupRecord
import com.example.data.model.SystemConfig
import com.example.ui.components.CategoryAvatar
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.LoadMorePaginationButton
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioThumbnailBanner
import com.example.ui.components.formatCurrency
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.localizedStudioName
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.Crimson600
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.Navy900
import com.example.ui.theme.NumericFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Royal50
import com.example.ui.theme.Royal600

@Composable
fun OwnerOrgAndStudiosScreen(
    categories: List<StudioCategory>,
    departmentsState: UiState<List<Department>>,
    franchisesState: UiState<List<Franchise>>,
    systemConfig: SystemConfig,
    auditLogsState: UiState<List<AuditLog>>,
    backupsState: UiState<List<SystemBackupRecord>> = UiState.Success(emptyList()),
    errorLogsState: UiState<List<AppErrorLog>> = UiState.Success(emptyList()),
    onSyncStudios: () -> Unit,
    onSaveStudio: (StudioCategory) -> Unit,
    onSaveDepartment: (id: String?, name: String, headName: String, desc: String, active: Boolean) -> Unit,
    onDeleteDepartment: (String) -> Unit,
    onSaveFranchise: (
        id: String?, code: String, name: String, ownerName: String,
        city: String, state: String, phone: String, status: String,
    ) -> Unit,
    onDeleteFranchise: (String) -> Unit,
    onSaveSystemConfig: (SystemConfig) -> Unit,
    onCreateBackup: (String) -> Unit = {},
    onRestoreBackup: (String) -> Unit = {},
    onDeleteBackup: (String) -> Unit = {},
) {
    val strings = LocalStrings.current
    val language = LocalAppLanguage.current
    var selectedTab by remember { mutableIntStateOf(0) }

    var editingCat by remember { mutableStateOf<StudioCategory?>(null) }
    var showCreateCat by remember { mutableStateOf(false) }

    var editingDept by remember { mutableStateOf<Department?>(null) }
    var showCreateDept by remember { mutableStateOf(false) }

    var editingFranchise by remember { mutableStateOf<Franchise?>(null) }
    var showCreateFranchise by remember { mutableStateOf(false) }

    val tabs = listOf(
        strings.studioBuilderTab,
        strings.departments,
        strings.franchises,
        strings.configAuditTab,
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = PureWhite,
            contentColor = Royal600,
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("org_tab_$idx"),
                )
            }
        }

        when (selectedTab) {
            0 -> StudiosBuilderTab(
                categories = categories,
                onSyncStudios = onSyncStudios,
                onToggleStudio = { cat, enabled -> onSaveStudio(cat.copy(active = enabled)) },
                onEditStudio = { editingCat = it },
            )
            1 -> DepartmentsTab(
                state = departmentsState,
                onEdit = { editingDept = it },
                onDelete = onDeleteDepartment,
            )
            2 -> FranchisesTab(
                state = franchisesState,
                onEdit = { editingFranchise = it },
                onDelete = onDeleteFranchise,
            )
            else -> ConfigAndAuditTab(
                config = systemConfig,
                auditLogsState = auditLogsState,
                backupsState = backupsState,
                errorLogsState = errorLogsState,
                onSaveConfig = onSaveSystemConfig,
                onCreateBackup = onCreateBackup,
                onRestoreBackup = onRestoreBackup,
                onDeleteBackup = onDeleteBackup,
            )
        }
    }

    if (showCreateCat || editingCat != null) {
        StudioBuilderDialog(
            initial = editingCat,
            nextSortOrder = categories.size + 1L,
            onDismiss = { showCreateCat = false; editingCat = null },
            onSave = { updated ->
                onSaveStudio(updated)
                showCreateCat = false
                editingCat = null
            },
        )
    }

    if (showCreateDept || editingDept != null) {
        DepartmentEditorDialog(
            initial = editingDept,
            onDismiss = { showCreateDept = false; editingDept = null },
            onSave = { id, name, head, desc, active ->
                onSaveDepartment(id, name, head, desc, active)
                showCreateDept = false
                editingDept = null
            },
        )
    }

    if (showCreateFranchise || editingFranchise != null) {
        val fr = editingFranchise
        var code by remember { mutableStateOf(fr?.code ?: "FP-WB-${(100..999).random()}") }
        var name by remember { mutableStateOf(fr?.name.orEmpty()) }
        var owner by remember { mutableStateOf(fr?.ownerName.orEmpty()) }
        var city by remember { mutableStateOf(fr?.city.orEmpty()) }
        var state by remember { mutableStateOf(fr?.state ?: "West Bengal") }
        var phone by remember { mutableStateOf(fr?.phone.orEmpty()) }
        var status by remember { mutableStateOf(fr?.status ?: "ACTIVE") }

        AlertDialog(
            onDismissRequest = { showCreateFranchise = false; editingFranchise = null },
            title = { Text(if (fr == null) "Add Franchise" else "Edit Franchise") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Branch Code") }, enabled = fr == null, singleLine = true)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Franchise Name") }, singleLine = true)
                    OutlinedTextField(value = owner, onValueChange = { owner = it }, label = { Text("Owner Name") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City / District") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("State") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ACTIVE", "PENDING", "SUSPENDED").forEach { st ->
                            FilterChip(
                                selected = status == st,
                                onClick = { status = st },
                                label = { Text(st.take(6)) },
                                modifier = Modifier.height(48.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveFranchise(fr?.id, code, name, owner, city, state, phone, status)
                        showCreateFranchise = false; editingFranchise = null
                    },
                    enabled = name.trim().length >= 2 && owner.trim().length >= 2 && city.trim().length >= 2 && phone.trim().length >= 5,
                    colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                ) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showCreateFranchise = false; editingFranchise = null }) { Text(strings.cancel) } },
        )
    }
}

@Composable
private fun StudiosBuilderTab(
    categories: List<StudioCategory>,
    onSyncStudios: () -> Unit,
    onToggleStudio: (StudioCategory, Boolean) -> Unit,
    onEditStudio: (StudioCategory) -> Unit,
) {
    val strings = LocalStrings.current
    val language = LocalAppLanguage.current

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${strings.studioCountTitle} (${categories.size})", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                Text("Create, configure, preview & publish live studios.", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
            OutlinedButton(
                onClick = onSyncStudios,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("sync_32_studios_button"),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.syncStudios)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(categories, key = { it.id }) { cat ->
                val title = localizedStudioName(cat.id, cat.name, cat.banglaName, language)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, BorderSoft),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(shape = RoundedCornerShape(12.dp), modifier = Modifier.size(54.dp)) {
                            StudioThumbnailBanner(
                                studio = cat,
                                modifier = Modifier.fillMaxSize(),
                                showIconBadge = true,
                                compact = true,
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${cat.sortOrder}. $title", style = MaterialTheme.typography.titleSmall, color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                StatusPill(if (cat.published) strings.published else strings.draft)
                            }
                            Text(cat.description, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                buildString {
                                    append(if (cat.startingPrice > 0) "${formatCurrency(cat.startingPrice)}+" else "Configurable")
                                    if (!cat.customerVisible) append(" • Internal")
                                    if (cat.apiIntegrationKey.isNotBlank()) append(" • API")
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericFontFamily),
                                color = Royal600,
                                maxLines = 1,
                            )
                        }
                        Switch(checked = cat.active, onCheckedChange = { onToggleStudio(cat, it) })
                        IconButton(onClick = { onEditStudio(cat) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = Royal600)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun StudioBuilderDialog(
    initial: StudioCategory?,
    nextSortOrder: Long,
    onDismiss: () -> Unit,
    onSave: (StudioCategory) -> Unit,
) {
    val strings = LocalStrings.current
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var banglaName by remember { mutableStateOf(initial?.banglaName.orEmpty()) }
    var desc by remember { mutableStateOf(initial?.description.orEmpty()) }
    var iconKey by remember { mutableStateOf(initial?.iconKey ?: "document") }
    var priceStr by remember { mutableStateOf(initial?.startingPrice?.toInt()?.toString() ?: "0") }
    var orderStr by remember { mutableStateOf(initial?.sortOrder?.toString() ?: nextSortOrder.toString()) }
    var requiredDocs by remember { mutableStateOf(initial?.requiredDocs.orEmpty()) }
    var bannerUrl by remember { mutableStateOf(initial?.bannerUrl.orEmpty()) }
    var apiKey by remember { mutableStateOf(initial?.apiIntegrationKey.orEmpty()) }
    var customerVisible by remember { mutableStateOf(initial?.customerVisible ?: true) }
    var providerVisible by remember { mutableStateOf(initial?.providerVisible ?: true) }
    var requiresBooking by remember { mutableStateOf(initial?.requiresBooking ?: true) }
    var requiresPayment by remember { mutableStateOf(initial?.requiresPayment ?: true) }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    var published by remember { mutableStateOf(initial?.published ?: true) }
    var showPreview by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (initial == null) "Studio Builder — New" else "Edit Studio", modifier = Modifier.weight(1f))
                TextButton(onClick = { showPreview = !showPreview }, modifier = Modifier.height(48.dp)) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.preview)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (showPreview) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Royal50),
                        border = BorderStroke(1.dp, Royal600.copy(alpha = 0.25f)),
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            CategoryAvatar(iconKey = iconKey)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(name.ifBlank { "Studio Name" }, style = MaterialTheme.typography.titleSmall, color = Navy900)
                                if (banglaName.isNotBlank()) Text(banglaName, style = MaterialTheme.typography.labelSmall, color = Royal600)
                                Text(desc.ifBlank { "Description preview" }, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 2)
                            }
                        }
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Studio Name (English)") }, singleLine = true)
                OutlinedTextField(value = banglaName, onValueChange = { banglaName = it }, label = { Text("বাংলা নাম (Bengali)") }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, maxLines = 2)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = priceStr, onValueChange = { priceStr = it.filter(Char::isDigit) }, label = { Text("Base ₹") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = orderStr, onValueChange = { orderStr = it.filter(Char::isDigit) }, label = { Text("Order") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Text("Icon", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DefaultStudioCategories.availableIconKeys.take(16).forEach { key ->
                        FilterChip(selected = iconKey == key, onClick = { iconKey = key }, label = { Text(key) }, modifier = Modifier.height(48.dp))
                    }
                }
                OutlinedTextField(value = requiredDocs, onValueChange = { requiredDocs = it }, label = { Text("Required Documents") }, singleLine = true)
                OutlinedTextField(value = bannerUrl, onValueChange = { bannerUrl = it }, label = { Text("Banner HTTPS URL (optional)") }, singleLine = true)
                OutlinedTextField(value = apiKey, onValueChange = { apiKey = it }, label = { Text("API Integration Tag (no secrets)") }, singleLine = true)
                ToggleRow("Enabled (Active)", active) { active = it }
                ToggleRow("Published Live", published) { published = it }
                ToggleRow("Customer Visible", customerVisible) { customerVisible = it }
                ToggleRow("Provider Visible", providerVisible) { providerVisible = it }
                ToggleRow("Booking Required", requiresBooking) { requiresBooking = it }
                ToggleRow("Payment Required", requiresPayment) { requiresPayment = it }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        (initial ?: StudioCategory()).copy(
                            name = name,
                            banglaName = banglaName,
                            description = desc,
                            iconKey = iconKey,
                            startingPrice = priceStr.toDoubleOrNull() ?: 0.0,
                            sortOrder = orderStr.toLongOrNull() ?: nextSortOrder,
                            requiredDocs = requiredDocs,
                            bannerUrl = bannerUrl,
                            apiIntegrationKey = apiKey,
                            customerVisible = customerVisible,
                            providerVisible = providerVisible,
                            requiresBooking = requiresBooking,
                            requiresPayment = requiresPayment,
                            active = active,
                            published = published,
                        )
                    )
                },
                enabled = name.trim().length >= 2 && desc.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = Royal600),
            ) { Text(if (published) strings.publish else strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
    )
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
internal fun DepartmentEditorDialog(
    initial: Department?,
    onDismiss: () -> Unit,
    onSave: (id: String?, name: String, headName: String, desc: String, active: Boolean) -> Unit,
) {
    val strings = LocalStrings.current
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var head by remember { mutableStateOf(initial?.headName.orEmpty()) }
    var desc by remember { mutableStateOf(initial?.description.orEmpty()) }
    var active by remember { mutableStateOf(initial?.active ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Department" else "Edit Department") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Department Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = head, onValueChange = { head = it }, label = { Text("Department Head") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Active")
                    Switch(checked = active, onCheckedChange = { active = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(initial?.id, name, head, desc, active) },
                enabled = name.trim().length >= 2 && head.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                modifier = Modifier.height(48.dp),
            ) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) { Text(strings.cancel) }
        },
    )
}

@Composable
private fun DepartmentsTab(
    state: UiState<List<Department>>,
    onEdit: (Department) -> Unit,
    onDelete: (String) -> Unit,
) {
    when (state) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Loading departments...", color = InkSecondary) }
        is UiState.Error -> EmptyStatePanel(title = "Departments Error", subtitle = state.message, showIllustration = false)
        is UiState.Success -> if (state.data.isEmpty()) {
            EmptyStatePanel(title = "No Departments Yet", subtitle = "Tap + to create operational departments.", showIllustration = false)
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 92.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.data, key = { it.id }) { dept ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, BorderSoft)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = Royal50, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(44.dp)) {
                                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Apartment, contentDescription = null, tint = Royal600) }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(dept.name, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                                    StatusPill(if (dept.active) "ACTIVE" else "INACTIVE")
                                }
                                Text("Head: ${dept.headName}", style = MaterialTheme.typography.bodySmall, color = Royal600)
                                Text(dept.description, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { onEdit(dept) }) { Icon(Icons.Rounded.Edit, contentDescription = "Edit department", tint = Royal600) }
                            IconButton(onClick = { onDelete(dept.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "Delete department", tint = Crimson600) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FranchisesTab(
    state: UiState<List<Franchise>>,
    onEdit: (Franchise) -> Unit,
    onDelete: (String) -> Unit,
) {
    when (state) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Loading franchises...", color = InkSecondary) }
        is UiState.Error -> EmptyStatePanel(title = "Franchises Error", subtitle = state.message, showIllustration = false)
        is UiState.Success -> if (state.data.isEmpty()) {
            EmptyStatePanel(title = "No Franchises Added", subtitle = "Tap + to register West Bengal franchise branches.", showIllustration = false)
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 92.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.data, key = { it.id }) { fr ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, BorderSoft)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = Royal50, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(44.dp)) {
                                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Hub, contentDescription = null, tint = Royal600) }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(fr.name, style = MaterialTheme.typography.titleSmall, color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    StatusPill(fr.status)
                                }
                                Text("${fr.code} • ${fr.city}, ${fr.state}", style = MaterialTheme.typography.bodySmall, color = Royal600)
                                Text("Owner: ${fr.ownerName} • ${fr.phone}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            }
                            IconButton(onClick = { onEdit(fr) }) { Icon(Icons.Rounded.Edit, contentDescription = "Edit franchise", tint = Royal600) }
                            IconButton(onClick = { onDelete(fr.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "Delete franchise", tint = Crimson600) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfigAndAuditTab(
    config: SystemConfig,
    auditLogsState: UiState<List<AuditLog>>,
    backupsState: UiState<List<SystemBackupRecord>>,
    errorLogsState: UiState<List<AppErrorLog>>,
    onSaveConfig: (SystemConfig) -> Unit,
    onCreateBackup: (String) -> Unit,
    onRestoreBackup: (String) -> Unit,
    onDeleteBackup: (String) -> Unit,
) {
    val strings = LocalStrings.current
    var turtlemintUrl by remember(config.turtlemintProUrl) { mutableStateOf(config.turtlemintProUrl) }
    var tataAigUrl by remember(config.tataAigUrl) { mutableStateOf(config.tataAigUrl) }
    var waNumber by remember(config.whatsappSupportNumber) { mutableStateOf(config.whatsappSupportNumber) }
    var waUrl by remember(config.whatsappSupportUrl) { mutableStateOf(config.whatsappSupportUrl) }
    var announcement by remember(config.announcement) { mutableStateOf(config.announcement) }
    var backupNote by remember { mutableStateOf("") }
    var confirmRestoreRecord by remember { mutableStateOf<SystemBackupRecord?>(null) }
    var visibleAuditCount by remember { mutableIntStateOf(15) }
    var visibleErrorCount by remember { mutableIntStateOf(10) }

    val logs = (auditLogsState as? UiState.Success)?.data.orEmpty()
    val backups = (backupsState as? UiState.Success)?.data.orEmpty()
    val errorLogs = (errorLogsState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, BorderSoft)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = Royal600)
                        Text(strings.systemConfig, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                    }
                    Text("Region: ${config.primaryRegion} • Primary Language: Bengali (বাংলা)", style = MaterialTheme.typography.bodySmall, color = Royal600)
                    Text("Store authorized HTTPS portal links only. Never enter API secrets or passwords here.", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                    OutlinedTextField(value = turtlemintUrl, onValueChange = { turtlemintUrl = it }, label = { Text("Turtlemint Pro Portal URL (HTTPS)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tataAigUrl, onValueChange = { tataAigUrl = it }, label = { Text("Tata AIG Portal URL (HTTPS)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = waNumber, onValueChange = { waNumber = it }, label = { Text("WhatsApp Support Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = waUrl, onValueChange = { waUrl = it }, label = { Text("WhatsApp Click-to-Chat URL (HTTPS)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = announcement, onValueChange = { announcement = it }, label = { Text("Platform Announcement") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onSaveConfig(
                                config.copy(
                                    turtlemintProUrl = turtlemintUrl,
                                    tataAigUrl = tataAigUrl,
                                    whatsappSupportNumber = waNumber,
                                    whatsappSupportUrl = waUrl,
                                    announcement = announcement,
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_system_config_button"),
                    ) { Text(strings.save) }
                }
            }
        }

        // Cloud Backup & Restore
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, BorderSoft)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Backup, contentDescription = null, tint = Royal600)
                        Text("Cloud Backup & Restore (${backups.size})", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                    }
                    Text(
                        "Snapshot all 32+ Studio configs, Departments, Franchises & System settings to Firestore for one-tap recovery.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                    OutlinedTextField(
                        value = backupNote,
                        onValueChange = { backupNote = it },
                        label = { Text("Backup Label (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            onCreateBackup(backupNote)
                            backupNote = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Navy900),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_cloud_backup_button"),
                    ) {
                        Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Create Cloud Backup")
                    }
                }
            }
        }

        items(backups.take(8), key = { it.id }) { bk ->
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Royal50), border = BorderStroke(1.dp, Royal600.copy(alpha = 0.25f))) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bk.summary, style = MaterialTheme.typography.titleSmall, color = Navy900)
                        Text("${bk.itemCount} items • ${bk.createdByEmail}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                    }
                    IconButton(onClick = { confirmRestoreRecord = bk }) {
                        Icon(Icons.Rounded.Restore, contentDescription = "Restore backup", tint = Royal600)
                    }
                    IconButton(onClick = { onDeleteBackup(bk.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete backup", tint = Crimson600)
                    }
                }
            }
        }

        // Automated Error Telemetry Logs
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.BugReport, contentDescription = null, tint = Crimson600)
                Text("Automated Error Telemetry (${errorLogs.size})", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
            }
        }
        if (errorLogs.isEmpty()) {
            item { Text("Zero client/AI errors logged.", style = MaterialTheme.typography.bodySmall, color = InkSecondary) }
        } else {
            val pagedErrors = errorLogs.take(visibleErrorCount)
            items(pagedErrors, key = { it.id }) { err ->
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, BorderSoft)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(err.source, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Navy900)
                            StatusPill(err.severity)
                        }
                        Text(err.message, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
                        if (err.context.isNotBlank()) {
                            Text(err.context, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                    }
                }
            }
            if (errorLogs.size > pagedErrors.size) {
                item {
                    LoadMorePaginationButton(
                        remainingCount = errorLogs.size - pagedErrors.size,
                        onLoadMore = { visibleErrorCount += 10 },
                    )
                }
            }
        }

        // Governance Audit Logs
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.History, contentDescription = null, tint = Royal600)
                Text("${strings.auditLogs} (${logs.size})", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
            }
        }
        if (logs.isEmpty()) {
            item { Text("No audit events logged yet.", style = MaterialTheme.typography.bodySmall, color = InkSecondary) }
        } else {
            val pagedLogs = logs.take(visibleAuditCount)
            items(pagedLogs, key = { it.id }) { log ->
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, BorderSoft)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(log.action, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Navy900)
                            StatusPill(log.targetType)
                        }
                        Text(log.summary, style = MaterialTheme.typography.bodySmall, color = InkPrimary)
                        Text(log.actorEmail, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                    }
                }
            }
            if (logs.size > pagedLogs.size) {
                item {
                    LoadMorePaginationButton(
                        remainingCount = logs.size - pagedLogs.size,
                        onLoadMore = { visibleAuditCount += 15 },
                    )
                }
            }
        }
    }

    confirmRestoreRecord?.let { bk ->
        AlertDialog(
            onDismissRequest = { confirmRestoreRecord = null },
            title = { Text("Restore Ecosystem Backup?") },
            text = {
                Text("This will overwrite Studios, Departments, Franchises, and System Config from snapshot '${bk.summary}' (${bk.itemCount} items).")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRestoreBackup(bk.payloadJson)
                        confirmRestoreRecord = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                ) { Text("Restore Now") }
            },
            dismissButton = {
                TextButton(onClick = { confirmRestoreRecord = null }) { Text(strings.cancel) }
            },
        )
    }
}
