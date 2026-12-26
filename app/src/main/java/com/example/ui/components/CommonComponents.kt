package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BookOnline
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PhotoSizeSelectLarge
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber600
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.Crimson50
import com.example.ui.theme.Crimson600
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Indigo50
import com.example.ui.theme.Indigo600
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.Navy900
import com.example.ui.theme.NumericFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Royal100
import com.example.ui.theme.Royal50
import com.example.ui.theme.Royal500
import com.example.ui.theme.Royal600
import com.example.ui.theme.Royal700
import java.text.NumberFormat
import java.util.Locale

fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    formatter.maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
    return formatter.format(amount)
}

fun categoryIcon(iconKey: String): ImageVector = when (iconKey.lowercase(Locale.ROOT)) {
    "photo" -> Icons.Rounded.CameraAlt
    "signature" -> Icons.Rounded.Draw
    "pdf" -> Icons.Rounded.PictureAsPdf
    "gov" -> Icons.Rounded.AccountBalance
    "document" -> Icons.Rounded.Description
    "resizer" -> Icons.Rounded.PhotoSizeSelectLarge
    "print" -> Icons.Rounded.Print
    "booking" -> Icons.Rounded.BookOnline
    "ecommerce" -> Icons.Rounded.ShoppingBag
    "nsdl" -> Icons.Rounded.Badge
    "education" -> Icons.Rounded.School
    "business" -> Icons.Rounded.BusinessCenter
    "language" -> Icons.Rounded.Translate
    "insurance" -> Icons.Rounded.HealthAndSafety
    "instantpay" -> Icons.Rounded.FlashOn
    "whatsapp" -> Icons.Rounded.Chat
    "ai_photo" -> Icons.Rounded.AutoAwesome
    "video" -> Icons.Rounded.Videocam
    "graphic" -> Icons.Rounded.Brush
    "audio" -> Icons.Rounded.GraphicEq
    "learning" -> Icons.Rounded.MenuBook
    "crm" -> Icons.Rounded.Contacts
    "inventory" -> Icons.Rounded.Inventory2
    "pos" -> Icons.Rounded.PointOfSale
    "hr" -> Icons.Rounded.Groups
    "delivery" -> Icons.Rounded.LocalShipping
    "appointment" -> Icons.Rounded.EventAvailable
    "marketing" -> Icons.Rounded.Campaign
    "analytics" -> Icons.Rounded.Analytics
    "ai_assistant" -> Icons.Rounded.SmartToy
    "ai_ocr" -> Icons.Rounded.DocumentScanner
    "reserved" -> Icons.Rounded.AddCircleOutline
    else -> Icons.Rounded.Description
}

@Composable
fun CategoryAvatar(
    iconKey: String,
    modifier: Modifier = Modifier,
    containerColor: Color = Royal50,
    tint: Color = Royal600,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = categoryIcon(iconKey),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
fun StatusPill(
    label: String,
    modifier: Modifier = Modifier,
) {
    val normalized = label.uppercase(Locale.ROOT)
    val (bg, fg) = when (normalized) {
        "CONFIRMED", "APPROVED", "COMPLETED", "PAID", "ACTIVE", "OWNER" -> Emerald50 to Emerald600
        "PENDING", "UNPAID" -> Amber50 to Amber600
        "REJECTED", "CANCELLED", "REFUNDED", "FAILED", "INACTIVE" -> Crimson50 to Crimson600
        "ADMIN", "FEATURED", "PROVIDER" -> Indigo50 to Indigo600
        else -> Royal50 to Royal700
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = normalized.replace('_', ' '),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun KpiMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    accent: Color = Royal600,
    darkStyle: Boolean = false,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (darkStyle) Navy900 else PureWhite,
        ),
        border = if (darkStyle) null else BorderStroke(1.dp, BorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = if (darkStyle) 4.dp else 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (darkStyle) Royal100 else InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (darkStyle) Color.White.copy(alpha = 0.14f) else Royal50),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (darkStyle) PureWhite else accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = NumericFontFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = if (darkStyle) PureWhite else InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (darkStyle) Color.White.copy(alpha = 0.72f) else InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun EmptyStatePanel(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    showIllustration: Boolean = true,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (showIllustration) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_booking_empty)
            } else null
            AsyncImage(
                model = R.drawable.img_booking_empty,
                contentDescription = title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(148.dp)
                    .clip(RoundedCornerShape(24.dp)),
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = InkPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            Spacer(modifier = Modifier.height(16.dp))
            action()
        }
    }
}

@Composable
fun RevenueBarChart(
    entries: List<Pair<String, Double>>,
    modifier: Modifier = Modifier,
) {
    val maxVal = (entries.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)
    Column(modifier = modifier.fillMaxWidth()) {
        if (entries.isEmpty()) {
            Text(
                text = "Completed bookings will visualize revenue distribution by category here.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
            )
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .padding(vertical = 8.dp),
            ) {
                val count = entries.size
                val barSpacing = 18.dp.toPx()
                val totalSpacing = barSpacing * (count - 1).coerceAtLeast(0)
                val barWidth = ((size.width - totalSpacing) / count.coerceAtLeast(1)).coerceAtLeast(12f)
                val barBrush = Brush.verticalGradient(listOf(Royal500, Navy900))
                entries.forEachIndexed { idx, (_, value) ->
                    val ratio = (value / maxVal).toFloat().coerceIn(0.08f, 1f)
                    val barHeight = size.height * ratio
                    val x = idx * (barWidth + barSpacing)
                    drawRoundRect(
                        brush = barBrush,
                        topLeft = Offset(x, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(14f, 14f),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                entries.forEach { (label, amount) ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = label.split(" ").firstOrNull().orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = formatCurrency(amount),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = NumericFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                            ),
                            color = Navy900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BrandedDrawableImage(
    resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun OfflineSyncBanner(
    isOnline: Boolean,
    hasPendingSync: Boolean,
    isBengali: Boolean,
    modifier: Modifier = Modifier,
) {
    if (isOnline && !hasPendingSync) return
    val bg = if (!isOnline) Amber50 else Royal50
    val fg = if (!isOnline) Amber600 else Royal700
    val icon = when {
        !isOnline -> Icons.Rounded.CloudOff
        hasPendingSync -> Icons.Rounded.CloudUpload
        else -> Icons.Rounded.CloudDone
    }
    val text = when {
        !isOnline && isBengali -> "অফলাইন মোড • ক্যাশে করা ডেটা চলছে, সংযোগ ফিরলে সিঙ্ক হবে"
        !isOnline -> "Offline Mode • Showing cached data; changes sync automatically online"
        isBengali -> "পেন্ডিং পরিবর্তন ফায়ারবেসে সিঙ্ক হচ্ছে..."
        else -> "Syncing pending offline changes with Firebase..."
    }
    Surface(
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = fg,
            )
        }
    }
}

@Composable
fun LoadMorePaginationButton(
    remainingCount: Int,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (remainingCount <= 0) return
    androidx.compose.material3.OutlinedButton(
        onClick = onLoadMore,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        Icon(Icons.Rounded.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Load More ($remainingCount remaining)")
    }
}
