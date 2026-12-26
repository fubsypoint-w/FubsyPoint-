package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PostAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CanvasLight
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.Navy900
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Royal50
import com.example.ui.theme.Royal600

enum class OwnerQuickAddAction {
    NEW_STUDIO,
    NEW_SERVICE,
    NEW_DEPARTMENT,
    UPDATE_BANNER,
    PUBLISH_ANNOUNCEMENT,
}

@Composable
fun OwnerQuickAddSheetDialog(
    onDismiss: () -> Unit,
    onSelectAction: (OwnerQuickAddAction) -> Unit,
) {
    val language = LocalAppLanguage.current
    val isBn = language == AppLanguage.BENGALI

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CanvasLight),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("owner_quick_add_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBn) "নতুন কিছু যুক্ত করুন" else "Quick Add to Fubsy Point",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Navy900,
                        )
                        Text(
                            text = if (isBn) "সকল পরিবর্তন স্থায়ীভাবে Firebase-এ সংরক্ষিত হয়।" else "Saved permanently to Firebase with duplicate checks.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = InkSecondary)
                    }
                }

                QuickAddRow(
                    icon = Icons.Rounded.AddBusiness,
                    title = if (isBn) "নতুন স্টুডিও" else "New Studio",
                    subtitle = if (isBn) "ডিরেক্টরি ও স্টুডিও বিল্ডারে যুক্ত হবে" else "Adds a new studio to the live registry",
                    tag = "quick_add_studio",
                    onClick = { onSelectAction(OwnerQuickAddAction.NEW_STUDIO) },
                )
                QuickAddRow(
                    icon = Icons.Rounded.PostAdd,
                    title = if (isBn) "নতুন সেবা (সার্ভিস)" else "New Service",
                    subtitle = if (isBn) "নির্দিষ্ট স্টুডিওর অধীনে প্রকাশিত হবে" else "Publishes directly inside its chosen studio",
                    tag = "quick_add_service",
                    onClick = { onSelectAction(OwnerQuickAddAction.NEW_SERVICE) },
                )
                QuickAddRow(
                    icon = Icons.Rounded.Apartment,
                    title = if (isBn) "নতুন বিভাগ / ক্যাটাগরি" else "New Department",
                    subtitle = if (isBn) "বিভাগ ও অপারেশন পরিচালনার জন্য" else "Creates a new operational department",
                    tag = "quick_add_department",
                    onClick = { onSelectAction(OwnerQuickAddAction.NEW_DEPARTMENT) },
                )
                QuickAddRow(
                    icon = Icons.Rounded.Image,
                    title = if (isBn) "ব্যানার আপডেট" else "Update Banner",
                    subtitle = if (isBn) "প্ল্যাটফর্মের HTTPS ব্যানার ছবি যুক্ত করুন" else "Set an authorized HTTPS platform banner URL",
                    tag = "quick_add_banner",
                    onClick = { onSelectAction(OwnerQuickAddAction.UPDATE_BANNER) },
                )
                QuickAddRow(
                    icon = Icons.Rounded.Campaign,
                    title = if (isBn) "ঘোষণা প্রকাশ" else "Publish Announcement",
                    subtitle = if (isBn) "গ্রাহক ও প্রোভাইডার ড্যাশবোর্ডে সরাসরি দেখাবে" else "Displays live across Customer & Provider hubs",
                    tag = "quick_add_announcement",
                    onClick = { onSelectAction(OwnerQuickAddAction.PUBLISH_ANNOUNCEMENT) },
                )
            }
        }
    }
}

@Composable
private fun QuickAddRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BorderSoft),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(tag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = Royal50,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = Royal600, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
        }
    }
}

@Composable
fun OwnerBannerDialog(
    currentUrl: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    val strings = LocalStrings.current
    val isBn = LocalAppLanguage.current == AppLanguage.BENGALI
    var url by remember(currentUrl) { mutableStateOf(currentUrl) }
    val valid = url.trim().isEmpty() || url.trim().startsWith("https://")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "প্ল্যাটফর্ম ব্যানার আপডেট" else "Update Platform Banner") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isBn) {
                        "অনুমোদিত HTTPS ইমেজ লিংক দিন (খালি রাখলে ডিফল্ট ব্যানার ব্যবহৃত হবে)।"
                    } else {
                        "Enter an authorized HTTPS image URL (leave blank to clear)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("HTTPS Banner URL") },
                    singleLine = true,
                    isError = !valid,
                    supportingText = {
                        if (!valid) Text("URL must start with https://")
                    },
                    modifier = Modifier.fillMaxWidth().testTag("owner_banner_url_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(url.trim()) },
                enabled = valid,
                colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                modifier = Modifier.height(48.dp).testTag("save_owner_banner_button"),
            ) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) { Text(strings.cancel) }
        },
    )
}

@Composable
fun OwnerAnnouncementDialog(
    currentAnnouncement: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    val strings = LocalStrings.current
    val isBn = LocalAppLanguage.current == AppLanguage.BENGALI
    var text by remember(currentAnnouncement) { mutableStateOf(currentAnnouncement) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "লাইভ ঘোষণা প্রকাশ করুন" else "Publish Announcement") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isBn) {
                        "এই বার্তাটি গ্রাহক ও প্রোভাইডার ড্যাশবোর্ডের উপরে দেখানো হবে।"
                    } else {
                        "Shown immediately on Customer and Provider dashboards."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(400) },
                    label = { Text(if (isBn) "ঘোষণার বার্তা (বাংলা / EN)" else "Announcement Message") },
                    minLines = 3,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("owner_announcement_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(text.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                modifier = Modifier.height(48.dp).testTag("save_owner_announcement_button"),
            ) { Text(strings.publish) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) { Text(strings.cancel) }
        },
    )
}
