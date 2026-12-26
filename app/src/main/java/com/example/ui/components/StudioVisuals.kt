package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.StudioCategory
import com.example.data.model.StudioService
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.localizedStudioName
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber600
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CanvasLight
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950
import com.example.ui.theme.NumericFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Royal100
import com.example.ui.theme.Royal50
import com.example.ui.theme.Royal600
import com.example.ui.theme.Royal700
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class StudioVisualPalette(
    val start: Color,
    val end: Color,
    val accent: Color,
)

/**
 * 32 unique harmonious Navy / Royal / Corporate palettes — one per studio iconKey
 * so no two studios look identical in the directory or detail view.
 */
fun studioVisualPalette(iconKey: String): StudioVisualPalette = when (iconKey.lowercase(Locale.ROOT)) {
    "photo" -> StudioVisualPalette(Color(0xFF0A1B3F), Color(0xFF1D4ED8), Color(0xFF60A5FA))
    "signature" -> StudioVisualPalette(Color(0xFF0C2248), Color(0xFF2563EB), Color(0xFF93C5FD))
    "pdf" -> StudioVisualPalette(Color(0xFF1E1B4B), Color(0xFF3730A3), Color(0xFF818CF8))
    "gov" -> StudioVisualPalette(Color(0xFF0B2545), Color(0xFF134074), Color(0xFF8DA9C4))
    "document" -> StudioVisualPalette(Color(0xFF0F2942), Color(0xFF1E56A0), Color(0xFF6EB5FF))
    "resizer" -> StudioVisualPalette(Color(0xFF0A2E47), Color(0xFF0284C7), Color(0xFF7DD3FC))
    "print" -> StudioVisualPalette(Color(0xFF102A43), Color(0xFF2B6CB0), Color(0xFF90CDF4))
    "booking" -> StudioVisualPalette(Color(0xFF0D1F4C), Color(0xFF1D4ED8), Color(0xFF38BDF8))
    "ecommerce" -> StudioVisualPalette(Color(0xFF111842), Color(0xFF3B82F6), Color(0xFFA5B4FC))
    "nsdl" -> StudioVisualPalette(Color(0xFF0B1F3A), Color(0xFF0F4C81), Color(0xFF56CCF2))
    "education" -> StudioVisualPalette(Color(0xFF162447), Color(0xFF1F4068), Color(0xFF6DD5FA))
    "business" -> StudioVisualPalette(Color(0xFF091E3E), Color(0xFF1B3B6F), Color(0xFF4EA8DE))
    "language" -> StudioVisualPalette(Color(0xFF172554), Color(0xFF2563EB), Color(0xFF7DD3FC))
    "insurance" -> StudioVisualPalette(Color(0xFF0A2342), Color(0xFF0369A1), Color(0xFF38BDF8))
    "instantpay" -> StudioVisualPalette(Color(0xFF082032), Color(0xFF0E7490), Color(0xFF67E8F9))
    "whatsapp" -> StudioVisualPalette(Color(0xFF062E35), Color(0xFF0F766E), Color(0xFF5EEAD4))
    "ai_photo" -> StudioVisualPalette(Color(0xFF171649), Color(0xFF4338CA), Color(0xFFC4B5FD))
    "video" -> StudioVisualPalette(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF60A5FA))
    "graphic" -> StudioVisualPalette(Color(0xFF1B1F4A), Color(0xFF4F46E5), Color(0xFFA5B4FC))
    "audio" -> StudioVisualPalette(Color(0xFF0D2137), Color(0xFF155E75), Color(0xFF67E8F9))
    "learning" -> StudioVisualPalette(Color(0xFF14274E), Color(0xFF2C5282), Color(0xFF90CDF4))
    "crm" -> StudioVisualPalette(Color(0xFF0B2545), Color(0xFF1E40AF), Color(0xFF93C5FD))
    "inventory" -> StudioVisualPalette(Color(0xFF102A43), Color(0xFF0C4A6E), Color(0xFF7DD3FC))
    "pos" -> StudioVisualPalette(Color(0xFF0A1D37), Color(0xFF1D4E89), Color(0xFF63B3ED))
    "hr" -> StudioVisualPalette(Color(0xFF12233F), Color(0xFF2B4C7E), Color(0xFF8BB8E8))
    "delivery" -> StudioVisualPalette(Color(0xFF0C2D48), Color(0xFF145DA0), Color(0xFF75E6DA))
    "appointment" -> StudioVisualPalette(Color(0xFF13224C), Color(0xFF2563EB), Color(0xFFBFDBFE))
    "marketing" -> StudioVisualPalette(Color(0xFF1E2252), Color(0xFF3B5BDB), Color(0xFF91A7FF))
    "analytics" -> StudioVisualPalette(Color(0xFF091B36), Color(0xFF0D47A1), Color(0xFF4FC3F7))
    "ai_assistant" -> StudioVisualPalette(Color(0xFF181442), Color(0xFF3730A3), Color(0xFF60A5FA))
    "ai_ocr" -> StudioVisualPalette(Color(0xFF0A2647), Color(0xFF144272), Color(0xFF2C74B3))
    "reserved" -> StudioVisualPalette(Color(0xFF1E293B), Color(0xFF334155), Color(0xFF94A3B8))
    else -> StudioVisualPalette(Navy950, Royal700, Royal100)
}

/**
 * Unique visual thumbnail/banner for each Studio.
 * Uses Owner-configured HTTPS bannerUrl via Coil when set; otherwise renders
 * a bespoke vector Canvas artwork keyed by the studio's iconKey.
 */
@Composable
fun StudioThumbnailBanner(
    studio: StudioCategory,
    modifier: Modifier = Modifier,
    showIconBadge: Boolean = true,
    compact: Boolean = false,
) {
    val palette = remember(studio.iconKey) { studioVisualPalette(studio.iconKey) }
    val hasRemoteBanner = studio.bannerUrl.startsWith("https://")

    Box(
        modifier = modifier
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.start, palette.end),
                )
            ),
    ) {
        if (hasRemoteBanner) {
            AsyncImage(
                model = studio.bannerUrl,
                contentDescription = studio.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                palette.start.copy(alpha = 0.25f),
                                palette.start.copy(alpha = 0.65f),
                            )
                        )
                    ),
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawStudioMotif(
                    iconKey = studio.iconKey.lowercase(Locale.ROOT),
                    accent = palette.accent,
                    sortOrder = studio.sortOrder,
                )
            }
        }

        if (showIconBadge) {
            Surface(
                color = PureWhite.copy(alpha = 0.16f),
                shape = RoundedCornerShape(if (compact) 8.dp else 12.dp),
                border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.26f)),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(if (compact) 6.dp else 10.dp)
                    .size(if (compact) 28.dp else 38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = categoryIcon(studio.iconKey),
                        contentDescription = studio.name,
                        tint = PureWhite,
                        modifier = Modifier.size(if (compact) 16.dp else 20.dp),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawStudioMotif(
    iconKey: String,
    accent: Color,
    sortOrder: Long,
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.72f
    val cy = h * 0.44f
    val minDim = minOf(w, h)
    val faint = accent.copy(alpha = 0.18f)
    val soft = accent.copy(alpha = 0.34f)
    val bright = Color.White.copy(alpha = 0.22f)

    // Subtle atmospheric glow unique to each studio index
    val shift = ((sortOrder % 5) - 2) * (w * 0.04f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(cx + shift, cy),
            radius = minDim * 0.95f,
        ),
        radius = minDim * 0.95f,
        center = Offset(cx + shift, cy),
    )

    when (iconKey) {
        "photo" -> {
            drawCircle(faint, radius = minDim * 0.56f, center = Offset(cx, cy), style = Stroke(2f))
            drawCircle(soft, radius = minDim * 0.40f, center = Offset(cx, cy), style = Stroke(5f))
            drawCircle(bright, radius = minDim * 0.22f, center = Offset(cx, cy), style = Stroke(3f))
            drawCircle(accent.copy(alpha = 0.45f), radius = minDim * 0.08f, center = Offset(cx, cy))
        }
        "signature" -> {
            val path = Path().apply {
                moveTo(w * 0.36f, h * 0.68f)
                cubicTo(w * 0.48f, h * 0.20f, w * 0.62f, h * 0.80f, w * 0.78f, h * 0.30f)
                quadraticTo(w * 0.86f, h * 0.55f, w * 0.94f, h * 0.42f)
            }
            drawPath(path, color = soft, style = Stroke(width = 6f, cap = StrokeCap.Round))
            drawLine(bright, Offset(w * 0.38f, h * 0.78f), Offset(w * 0.92f, h * 0.78f), strokeWidth = 2.5f)
        }
        "pdf" -> {
            for (i in 2 downTo 0) {
                val dx = i * 10f
                val dy = i * 8f
                drawRoundRect(
                    color = if (i == 0) soft else faint,
                    topLeft = Offset(w * 0.56f + dx, h * 0.18f + dy),
                    size = Size(minDim * 0.48f, minDim * 0.62f),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = if (i == 0) 4f else 2f),
                )
            }
        }
        "gov" -> {
            drawLine(soft, Offset(w * 0.50f, h * 0.32f), Offset(w * 0.92f, h * 0.32f), 5f)
            val roof = Path().apply {
                moveTo(w * 0.48f, h * 0.32f)
                lineTo(w * 0.71f, h * 0.12f)
                lineTo(w * 0.94f, h * 0.32f)
                close()
            }
            drawPath(roof, color = faint)
            drawPath(roof, color = soft, style = Stroke(3f))
            for (i in 0..3) {
                val px = w * (0.55f + i * 0.10f)
                drawLine(bright, Offset(px, h * 0.36f), Offset(px, h * 0.76f), strokeWidth = 6f, cap = StrokeCap.Round)
            }
            drawLine(soft, Offset(w * 0.48f, h * 0.80f), Offset(w * 0.94f, h * 0.80f), 5f)
        }
        "document" -> {
            drawRoundRect(
                color = faint,
                topLeft = Offset(w * 0.54f, h * 0.14f),
                size = Size(w * 0.34f, h * 0.74f),
                cornerRadius = CornerRadius(12f, 12f),
            )
            for (i in 0..3) {
                val ly = h * (0.30f + i * 0.14f)
                drawLine(bright, Offset(w * 0.60f, ly), Offset(w * (if (i == 3) 0.76f else 0.83f), ly), 4f, StrokeCap.Round)
            }
        }
        "resizer" -> {
            val left = w * 0.54f
            val top = h * 0.20f
            val boxW = w * 0.34f
            val boxH = h * 0.60f
            drawRect(faint, Offset(left, top), Size(boxW, boxH), style = Stroke(2.5f))
            drawLine(soft, Offset(left, top), Offset(left + 20f, top), 5f)
            drawLine(soft, Offset(left, top), Offset(left, top + 20f), 5f)
            drawLine(soft, Offset(left + boxW, top + boxH), Offset(left + boxW - 20f, top + boxH), 5f)
            drawLine(soft, Offset(left + boxW, top + boxH), Offset(left + boxW, top + boxH - 20f), 5f)
            drawLine(bright, Offset(left + 12f, top + boxH - 12f), Offset(left + boxW - 12f, top + 12f), 3f)
        }
        "print" -> {
            for (i in 0..4) {
                val x = w * (0.50f + i * 0.09f)
                val barH = h * (0.28f + (i % 3) * 0.18f)
                drawRoundRect(
                    color = if (i % 2 == 0) soft else bright,
                    topLeft = Offset(x, h * 0.82f - barH),
                    size = Size(w * 0.055f, barH),
                    cornerRadius = CornerRadius(6f, 6f),
                )
            }
        }
        "booking" -> {
            drawRoundRect(
                color = soft,
                topLeft = Offset(w * 0.48f, h * 0.24f),
                size = Size(w * 0.44f, h * 0.52f),
                cornerRadius = CornerRadius(14f, 14f),
                style = Stroke(4f),
            )
            drawLine(bright, Offset(w * 0.66f, h * 0.24f), Offset(w * 0.66f, h * 0.76f), 2.5f)
            drawCircle(accent.copy(alpha = 0.55f), radius = 8f, center = Offset(w * 0.79f, h * 0.50f))
        }
        "ecommerce" -> {
            drawArc(soft, 180f, 180f, false, Offset(w * 0.62f, h * 0.14f), Size(w * 0.18f, h * 0.28f), style = Stroke(5f))
            drawRoundRect(faint, Offset(w * 0.54f, h * 0.28f), Size(w * 0.34f, h * 0.52f), CornerRadius(14f, 14f))
            drawRoundRect(bright, Offset(w * 0.54f, h * 0.28f), Size(w * 0.34f, h * 0.52f), CornerRadius(14f, 14f), style = Stroke(3f))
        }
        "nsdl" -> {
            drawRoundRect(faint, Offset(w * 0.46f, h * 0.24f), Size(w * 0.46f, h * 0.54f), CornerRadius(14f, 14f))
            drawRoundRect(soft, Offset(w * 0.46f, h * 0.24f), Size(w * 0.46f, h * 0.54f), CornerRadius(14f, 14f), style = Stroke(3f))
            drawRoundRect(accent.copy(alpha = 0.5f), Offset(w * 0.52f, h * 0.36f), Size(w * 0.11f, h * 0.15f), CornerRadius(4f, 4f))
            drawLine(bright, Offset(w * 0.67f, h * 0.40f), Offset(w * 0.86f, h * 0.40f), 4f, StrokeCap.Round)
            drawLine(bright, Offset(w * 0.67f, h * 0.52f), Offset(w * 0.82f, h * 0.52f), 4f, StrokeCap.Round)
        }
        "education" -> {
            val diamond = Path().apply {
                moveTo(cx, h * 0.16f)
                lineTo(w * 0.94f, h * 0.40f)
                lineTo(cx, h * 0.62f)
                lineTo(w * 0.50f, h * 0.40f)
                close()
            }
            drawPath(diamond, color = faint)
            drawPath(diamond, color = soft, style = Stroke(4f))
            drawLine(bright, Offset(w * 0.90f, h * 0.42f), Offset(w * 0.90f, h * 0.72f), 4f, StrokeCap.Round)
        }
        "business" -> {
            val vals = listOf(0.28f, 0.46f, 0.38f, 0.64f, 0.78f)
            vals.forEachIndexed { idx, frac ->
                val bx = w * (0.48f + idx * 0.095f)
                val bh = h * frac * 0.82f
                drawRoundRect(
                    color = if (idx == vals.lastIndex) accent.copy(alpha = 0.6f) else soft,
                    topLeft = Offset(bx, h * 0.84f - bh),
                    size = Size(w * 0.06f, bh),
                    cornerRadius = CornerRadius(6f, 6f),
                )
            }
        }
        "language" -> {
            drawCircle(faint, radius = minDim * 0.34f, center = Offset(w * 0.64f, h * 0.40f))
            drawCircle(soft, radius = minDim * 0.34f, center = Offset(w * 0.64f, h * 0.40f), style = Stroke(3f))
            drawCircle(bright, radius = minDim * 0.28f, center = Offset(w * 0.80f, h * 0.58f), style = Stroke(3f))
        }
        "insurance" -> {
            val shield = Path().apply {
                moveTo(cx, h * 0.14f)
                lineTo(w * 0.90f, h * 0.26f)
                lineTo(w * 0.86f, h * 0.62f)
                quadraticTo(cx, h * 0.92f, cx, h * 0.92f)
                quadraticTo(cx, h * 0.92f, w * 0.58f, h * 0.62f)
                lineTo(w * 0.54f, h * 0.26f)
                close()
            }
            drawPath(shield, color = faint)
            drawPath(shield, color = soft, style = Stroke(4f))
        }
        "instantpay" -> {
            for (r in 0..2) {
                for (c in 0..2) {
                    drawRoundRect(
                        color = if ((r + c) % 2 == 0) soft else bright,
                        topLeft = Offset(w * (0.56f + c * 0.12f), h * (0.20f + r * 0.22f)),
                        size = Size(minDim * 0.13f, minDim * 0.13f),
                        cornerRadius = CornerRadius(4f, 4f),
                    )
                }
            }
        }
        "whatsapp" -> {
            drawCircle(faint, radius = minDim * 0.46f, center = Offset(cx, cy))
            drawCircle(soft, radius = minDim * 0.46f, center = Offset(cx, cy), style = Stroke(4f))
            drawCircle(bright, radius = minDim * 0.28f, center = Offset(cx, cy), style = Stroke(3f))
            drawCircle(accent.copy(alpha = 0.6f), radius = minDim * 0.10f, center = Offset(cx, cy))
        }
        "ai_photo" -> {
            for (i in 0..7) {
                val angle = (i * 45.0) * PI / 180.0
                val r1 = minDim * 0.10f
                val r2 = if (i % 2 == 0) minDim * 0.52f else minDim * 0.30f
                drawLine(
                    color = if (i % 2 == 0) soft else bright,
                    start = Offset(cx + (cos(angle) * r1).toFloat(), cy + (sin(angle) * r1).toFloat()),
                    end = Offset(cx + (cos(angle) * r2).toFloat(), cy + (sin(angle) * r2).toFloat()),
                    strokeWidth = if (i % 2 == 0) 5f else 3f,
                    cap = StrokeCap.Round,
                )
            }
            drawCircle(accent.copy(alpha = 0.65f), radius = minDim * 0.08f, center = Offset(cx, cy))
        }
        "ai_assistant" -> {
            drawCircle(faint, radius = minDim * 0.44f, center = Offset(cx, cy))
            drawCircle(soft, radius = minDim * 0.44f, center = Offset(cx, cy), style = Stroke(3.5f))
            for (i in 0..5) {
                val angle = (i * 60.0) * PI / 180.0
                val px = cx + (cos(angle) * minDim * 0.44f).toFloat()
                val py = cy + (sin(angle) * minDim * 0.44f).toFloat()
                drawLine(bright, Offset(cx, cy), Offset(px, py), strokeWidth = 2.5f)
                drawCircle(accent.copy(alpha = 0.7f), radius = 6f, center = Offset(px, py))
            }
            drawCircle(PureWhite.copy(alpha = 0.75f), radius = minDim * 0.11f, center = Offset(cx, cy))
        }
        "video" -> {
            drawRoundRect(faint, Offset(w * 0.48f, h * 0.20f), Size(w * 0.44f, h * 0.60f), CornerRadius(14f, 14f))
            drawRoundRect(soft, Offset(w * 0.48f, h * 0.20f), Size(w * 0.44f, h * 0.60f), CornerRadius(14f, 14f), style = Stroke(3f))
            val play = Path().apply {
                moveTo(w * 0.65f, h * 0.35f)
                lineTo(w * 0.80f, h * 0.50f)
                lineTo(w * 0.65f, h * 0.65f)
                close()
            }
            drawPath(play, color = bright)
        }
        "graphic" -> {
            val curve = Path().apply {
                moveTo(w * 0.48f, h * 0.72f)
                cubicTo(w * 0.56f, h * 0.16f, w * 0.82f, h * 0.84f, w * 0.92f, h * 0.24f)
            }
            drawPath(curve, color = soft, style = Stroke(5f, cap = StrokeCap.Round))
            drawCircle(PureWhite.copy(alpha = 0.55f), 7f, Offset(w * 0.48f, h * 0.72f))
            drawCircle(PureWhite.copy(alpha = 0.55f), 7f, Offset(w * 0.92f, h * 0.24f))
        }
        "audio" -> {
            val amps = listOf(0.22f, 0.45f, 0.74f, 0.52f, 0.86f, 0.38f, 0.62f, 0.28f)
            amps.forEachIndexed { idx, a ->
                val x = w * (0.46f + idx * 0.062f)
                val half = h * a * 0.36f
                drawLine(if (idx % 2 == 0) soft else bright, Offset(x, h * 0.50f - half), Offset(x, h * 0.50f + half), 6f, StrokeCap.Round)
            }
        }
        "learning" -> {
            val left = Path().apply {
                moveTo(cx, h * 0.76f)
                lineTo(w * 0.50f, h * 0.66f)
                lineTo(w * 0.50f, h * 0.22f)
                lineTo(cx, h * 0.32f)
                close()
            }
            val right = Path().apply {
                moveTo(cx, h * 0.76f)
                lineTo(w * 0.94f, h * 0.66f)
                lineTo(w * 0.94f, h * 0.22f)
                lineTo(cx, h * 0.32f)
                close()
            }
            drawPath(left, faint)
            drawPath(left, soft, style = Stroke(3f))
            drawPath(right, faint)
            drawPath(right, bright, style = Stroke(3f))
        }
        "crm" -> {
            val p1 = Offset(w * 0.54f, h * 0.34f)
            val p2 = Offset(w * 0.76f, h * 0.24f)
            val p3 = Offset(w * 0.86f, h * 0.64f)
            val p4 = Offset(w * 0.60f, h * 0.70f)
            drawLine(bright, p1, p2, 3f)
            drawLine(bright, p2, p3, 3f)
            drawLine(bright, p3, p4, 3f)
            drawLine(bright, p4, p1, 3f)
            listOf(p1, p2, p3, p4).forEach { drawCircle(soft, 11f, it) }
        }
        "inventory" -> {
            drawRoundRect(soft, Offset(w * 0.56f, h * 0.20f), Size(w * 0.26f, h * 0.28f), CornerRadius(8f, 8f), style = Stroke(3f))
            drawRoundRect(bright, Offset(w * 0.46f, h * 0.50f), Size(w * 0.24f, h * 0.28f), CornerRadius(8f, 8f), style = Stroke(3f))
            drawRoundRect(faint, Offset(w * 0.72f, h * 0.50f), Size(w * 0.22f, h * 0.28f), CornerRadius(8f, 8f))
        }
        "pos" -> {
            drawRoundRect(faint, Offset(w * 0.54f, h * 0.14f), Size(w * 0.34f, h * 0.72f), CornerRadius(10f, 10f))
            drawRoundRect(soft, Offset(w * 0.54f, h * 0.14f), Size(w * 0.34f, h * 0.72f), CornerRadius(10f, 10f), style = Stroke(3f))
            drawLine(bright, Offset(w * 0.60f, h * 0.32f), Offset(w * 0.82f, h * 0.32f), 5f, StrokeCap.Round)
            drawLine(bright, Offset(w * 0.60f, h * 0.50f), Offset(w * 0.76f, h * 0.50f), 4f, StrokeCap.Round)
            drawLine(soft, Offset(w * 0.60f, h * 0.68f), Offset(w * 0.82f, h * 0.68f), 6f, StrokeCap.Round)
        }
        "hr" -> {
            drawCircle(soft, minDim * 0.14f, Offset(cx, h * 0.32f))
            drawCircle(bright, minDim * 0.11f, Offset(w * 0.54f, h * 0.42f))
            drawCircle(bright, minDim * 0.11f, Offset(w * 0.90f, h * 0.42f))
            drawArc(soft, 180f, 180f, false, Offset(cx - minDim * 0.28f, h * 0.50f), Size(minDim * 0.56f, minDim * 0.46f), style = Stroke(4f))
        }
        "delivery" -> {
            val route = Path().apply {
                moveTo(w * 0.42f, h * 0.76f)
                cubicTo(w * 0.56f, h * 0.24f, w * 0.74f, h * 0.78f, w * 0.88f, h * 0.28f)
            }
            drawPath(route, soft, style = Stroke(5f, cap = StrokeCap.Round))
            drawCircle(accent.copy(alpha = 0.75f), 10f, Offset(w * 0.88f, h * 0.28f))
            drawCircle(PureWhite.copy(alpha = 0.55f), 7f, Offset(w * 0.42f, h * 0.76f))
        }
        "appointment" -> {
            drawCircle(faint, minDim * 0.40f, Offset(cx, cy))
            drawCircle(soft, minDim * 0.40f, Offset(cx, cy), style = Stroke(4f))
            drawLine(bright, Offset(cx, cy), Offset(cx, cy - minDim * 0.24f), 5f, StrokeCap.Round)
            drawLine(bright, Offset(cx, cy), Offset(cx + minDim * 0.20f, cy + minDim * 0.08f), 4f, StrokeCap.Round)
        }
        "marketing" -> {
            for (i in 0..5) {
                val angle = (-40 + i * 16) * PI / 180.0
                drawLine(
                    color = if (i % 2 == 0) soft else bright,
                    start = Offset(w * 0.52f, h * 0.62f),
                    end = Offset(w * 0.52f + (cos(angle) * w * 0.42f).toFloat(), h * 0.62f + (sin(angle) * h * 0.55f).toFloat()),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round,
                )
            }
        }
        "analytics" -> {
            val line = Path().apply {
                moveTo(w * 0.42f, h * 0.76f)
                lineTo(w * 0.56f, h * 0.54f)
                lineTo(w * 0.68f, h * 0.62f)
                lineTo(w * 0.84f, h * 0.28f)
                lineTo(w * 0.94f, h * 0.34f)
            }
            drawPath(line, soft, style = Stroke(5f, cap = StrokeCap.Round))
            drawCircle(accent.copy(alpha = 0.75f), 8f, Offset(w * 0.84f, h * 0.28f))
            drawCircle(PureWhite.copy(alpha = 0.55f), 6f, Offset(w * 0.56f, h * 0.54f))
        }
        "ai_ocr" -> {
            drawRoundRect(faint, Offset(w * 0.50f, h * 0.16f), Size(w * 0.40f, h * 0.68f), CornerRadius(10f, 10f))
            drawLine(accent.copy(alpha = 0.75f), Offset(w * 0.44f, h * 0.50f), Offset(w * 0.96f, h * 0.50f), 5f, StrokeCap.Round)
            drawRoundRect(soft, Offset(w * 0.50f, h * 0.16f), Size(w * 0.40f, h * 0.68f), CornerRadius(10f, 10f), style = Stroke(3f))
        }
        else -> {
            // Blueprint grid for reserved/custom studios
            drawLine(faint, Offset(cx - minDim * 0.4f, cy), Offset(cx + minDim * 0.4f, cy), 3f)
            drawLine(faint, Offset(cx, cy - minDim * 0.4f), Offset(cx, cy + minDim * 0.4f), 3f)
            drawCircle(soft, minDim * 0.34f, Offset(cx, cy), style = Stroke(3f))
        }
    }

    // Crisp diagonal glass sheen
    drawLine(
        color = Color.White.copy(alpha = 0.08f),
        start = Offset(w * 0.15f, 0f),
        end = Offset(w * 0.45f, h),
        strokeWidth = w * 0.08f,
    )
}

@Composable
fun PremiumStudioCard(
    studio: StudioCategory,
    serviceCount: Int,
    selected: Boolean = false,
    isPreview: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val language = LocalAppLanguage.current
    val primaryTitle = localizedStudioName(studio.id, studio.name, studio.banglaName, language)
    val secondaryTitle = if (language == AppLanguage.BENGALI) studio.name else studio.banglaName

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) Royal600 else BorderSoft,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 5.dp else 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(94.dp),
            ) {
                StudioThumbnailBanner(
                    studio = studio,
                    modifier = Modifier.fillMaxSize(),
                    showIconBadge = true,
                )
                // Corner badge: LIVE / RESERVED / count
                Surface(
                    color = when {
                        !studio.active || !studio.published -> Color.Black.copy(alpha = 0.45f)
                        serviceCount > 0 -> PureWhite.copy(alpha = 0.94f)
                        else -> PureWhite.copy(alpha = 0.22f)
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                ) {
                    Text(
                        text = when {
                            !studio.active || !studio.published -> strings.reserved
                            serviceCount > 0 -> "$serviceCount"
                            else -> if (language == AppLanguage.BENGALI) "নতুন" else "READY"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = NumericFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        ),
                        color = if (serviceCount > 0 && studio.active) Navy900 else PureWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = primaryTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (secondaryTitle.isNotBlank() && secondaryTitle != primaryTitle) {
                    Text(
                        text = secondaryTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = studio.description,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 15.sp),
                    color = InkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.height(30.dp),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = when {
                            !studio.active -> strings.reserved
                            studio.startingPrice > 0 -> "${formatCurrency(studio.startingPrice)}+"
                            else -> if (language == AppLanguage.BENGALI) "অনুমোদিত" else "Desk"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = NumericFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Royal600,
                        maxLines = 1,
                    )
                    if (studio.apiIntegrationKey.isNotBlank()) {
                        Surface(color = Royal50, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = "API",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = Royal600,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }
                    } else if (isPreview) {
                        Surface(color = Amber50, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = if (language == AppLanguage.BENGALI) "নমুনা" else "PREVIEW",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = Amber600,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Separate Studio Detail View showing ONLY this single studio's identity,
 * required documents, honest integration status, and services mapped to studio.id.
 */
@Composable
fun StudioDetailDialog(
    studio: StudioCategory,
    services: List<StudioService>,
    isPreview: Boolean,
    onDismiss: () -> Unit,
    onBookService: (StudioService) -> Unit = {},
    onSignInRequested: () -> Unit = {},
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalStrings.current
    val language = LocalAppLanguage.current
    val primaryTitle = localizedStudioName(studio.id, studio.name, studio.banglaName, language)
    val studioServices = remember(services, studio.id) {
        services.filter { it.categoryId == studio.id }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = CanvasLight),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 680.dp)
                .testTag("studio_detail_dialog_${studio.id}"),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Dedicated Studio Hero Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp),
                ) {
                    StudioThumbnailBanner(
                        studio = studio,
                        modifier = Modifier.fillMaxSize(),
                        showIconBadge = true,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.55f))
                                )
                            ),
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .testTag("close_studio_detail_button"),
                    ) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.40f),
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PureWhite)
                            }
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 60.dp, end = 16.dp, bottom = 14.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(if (studio.active && studio.published) strings.published else strings.reserved)
                            if (studio.apiIntegrationKey.isNotBlank()) {
                                Surface(color = PureWhite.copy(alpha = 0.22f), shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = "API AUTH",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        color = PureWhite,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(primaryTitle, style = MaterialTheme.typography.titleLarge, color = PureWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (studio.name != primaryTitle) {
                            Text(studio.name, style = MaterialTheme.typography.labelSmall, color = Royal100)
                        }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(1.dp, BorderSoft),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(studio.description, style = MaterialTheme.typography.bodyMedium, color = InkPrimary)
                                if (studio.requiredDocs.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.Description, contentDescription = null, tint = Royal600, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = if (language == AppLanguage.BENGALI) "প্রয়োজনীয় ডকুমেন্ট: ${studio.requiredDocs}" else "Required Docs: ${studio.requiredDocs}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary,
                                        )
                                    }
                                }
                                if (studio.startingPrice > 0) {
                                    Text(
                                        text = if (language == AppLanguage.BENGALI) "শুরুর হার: ${formatCurrency(studio.startingPrice)}+" else "Starting at ${formatCurrency(studio.startingPrice)}+",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = NumericFontFamily),
                                        color = Royal600,
                                    )
                                }
                            }
                        }
                    }

                    if (studio.apiIntegrationKey.isNotBlank()) {
                        item {
                            Surface(
                                color = Amber50,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Amber600.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Rounded.Security, contentDescription = null, tint = Amber600, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = if (language == AppLanguage.BENGALI) {
                                            "এই স্টুডিওর লাইভ সংযোগ (${studio.apiIntegrationKey}) অনুমোদিত API/পোর্টাল ক্রেডেনশিয়াল সেটআপের পর চালু হবে।"
                                        } else {
                                            "Live external connection (${studio.apiIntegrationKey}) activates once authorized partner credentials are configured."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkPrimary,
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = if (language == AppLanguage.BENGALI) "এই স্টুডিওর সেবাসমূহ (${studioServices.size})" else "Services in this Studio (${studioServices.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                        )
                    }

                    if (studioServices.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, BorderSoft),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = if (isPreview) {
                                            if (language == AppLanguage.BENGALI) "বুকিংয়ের জন্য সাইন ইন করুন" else "Sign In to View Live Services"
                                        } else {
                                            if (language == AppLanguage.BENGALI) "এখনও কোনো সেবা যুক্ত হয়নি" else "No Services Added Yet"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkPrimary,
                                    )
                                    Text(
                                        text = if (isPreview) {
                                            if (language == AppLanguage.BENGALI) "রিড-অনলি প্রিভিউতে শুধুমাত্র নমুনা তালিকা দেখানো হয়।" else "Read-only preview hides live provider and customer records."
                                        } else {
                                            if (language == AppLanguage.BENGALI) "প্রধান ওনার '+' বোতাম থেকে অথবা অনুমোদিত প্রোভাইডার নতুন সেবা যুক্ত করতে পারবেন।" else "The Main Owner can add a service using '+' or approved Providers can publish here."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary,
                                    )
                                }
                            }
                        }
                    } else {
                        items(studioServices, key = { it.id }) { svc ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, BorderSoft),
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(svc.title, style = MaterialTheme.typography.titleSmall, color = InkPrimary, modifier = Modifier.weight(1f))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = Amber600, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(2.dp))
                                            Text(String.format(Locale.getDefault(), "%.1f", svc.rating), style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericFontFamily))
                                        }
                                    }
                                    Text(svc.description, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 2)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text(svc.location, style = MaterialTheme.typography.labelSmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Spacer(Modifier.width(10.dp))
                                        Icon(Icons.Rounded.People, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("${svc.capacity}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                                    }
                                    HorizontalDivider(color = BorderSoft)
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${formatCurrency(svc.pricePerHour)}/hr",
                                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = NumericFontFamily, fontWeight = FontWeight.Bold),
                                            color = Navy900,
                                        )
                                        Button(
                                            onClick = { if (isPreview) onSignInRequested() else onBookService(svc) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                                            modifier = Modifier.height(48.dp),
                                        ) {
                                            if (isPreview) {
                                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                            }
                                            Text(if (isPreview) (if (language == AppLanguage.BENGALI) "সাইন ইন" else "Sign In") else strings.bookNow)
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
fun AnnouncementBanner(
    text: String,
    modifier: Modifier = Modifier,
) {
    if (text.isBlank()) return
    Surface(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth(),
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Navy900, Royal600)))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(color = PureWhite.copy(alpha = 0.18f), shape = CircleShape, modifier = Modifier.size(34.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Campaign, contentDescription = "Announcement", tint = PureWhite, modifier = Modifier.size(18.dp))
                }
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = PureWhite,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun PremiumLoadingView(
    message: String = "Loading Fubsy Point...",
) {
    val transition = rememberInfiniteTransition(label = "fubsy_pulse")
    val scale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse_scale",
    )
    val glowAlpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse_alpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Navy950, Navy900, Royal700))),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Royal100.copy(alpha = 0.16f),
                    modifier = Modifier.size(92.dp).scale(scale).alpha(glowAlpha),
                ) {}
                BrandedDrawableImage(
                    resId = R.drawable.img_launcher_icon,
                    contentDescription = "Fubsy Point",
                    modifier = Modifier.size(68.dp).clip(RoundedCornerShape(20.dp)),
                )
            }
            Text(
                text = "FUBSY POINT",
                style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 3.sp, fontWeight = FontWeight.ExtraBold),
                color = PureWhite,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = Royal100,
            )
        }
    }
}
