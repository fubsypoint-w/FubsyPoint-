package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DefaultStudioCategories
import com.example.data.model.StudioCategory
import com.example.data.model.StudioService
import com.example.ui.components.BrandedDrawableImage
import com.example.ui.components.CategoryAvatar
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.PremiumStudioCard
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioDetailDialog
import com.example.ui.components.formatCurrency
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.localizedStudioName
import com.example.ui.i18n.stringsFor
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
import java.util.Locale

private data class SampleServicePreview(
    val id: String,
    val categoryId: String,
    val titleEn: String,
    val titleBn: String,
    val descEn: String,
    val descBn: String,
    val samplePrice: Double,
    val iconKey: String,
)

/**
 * Static, strictly non-PII sample listings for pre-login preview only.
 * Never connects to Firestore, never exposes real customers, payments, or admin controls.
 */
private val SamplePublicServices = listOf(
    SampleServicePreview(
        id = "sample_photo",
        categoryId = "cat_photo",
        titleEn = "Passport & Visa Photo Prep",
        titleBn = "পাসপোর্ট ও ভিসা ফটো প্রস্তুতি",
        descEn = "Standard official dimensions, clean background & print-ready export.",
        descBn = "অফিসিয়াল মাপ, পরিষ্কার ব্যাকগ্রাউন্ড এবং প্রিন্ট-রেডি ফাইল।",
        samplePrice = 50.0,
        iconKey = "photo",
    ),
    SampleServicePreview(
        id = "sample_pdf",
        categoryId = "cat_pdf",
        titleEn = "PDF Merge & Size Compress",
        titleBn = "পিডিএফ মার্জ ও সাইজ কমপ্রেস",
        descEn = "Combine pages, rotate, and shrink PDFs for portal uploads.",
        descBn = "পৃষ্ঠা যুক্ত করা, ঘোরানো এবং অনলাইন আপলোডের উপযোগী সাইজ।",
        samplePrice = 40.0,
        iconKey = "pdf",
    ),
    SampleServicePreview(
        id = "sample_nsdl",
        categoryId = "cat_nsdl_uti",
        titleEn = "PAN Application Desk (Sample)",
        titleBn = "প্যান আবেদন সহায়তা (নমুনা)",
        descEn = "Guided documentation preparation via authorized desk workflow.",
        descBn = "অনুমোদিত ডেস্ক ওয়ার্কফ্লো অনুযায়ী ডকুমেন্ট প্রস্তুতি সহায়তা।",
        samplePrice = 120.0,
        iconKey = "nsdl",
    ),
    SampleServicePreview(
        id = "sample_insurance",
        categoryId = "cat_insurance",
        titleEn = "Motor & Health Insurance Desk",
        titleBn = "মোটর ও স্বাস্থ্য ইন্স্যুরেন্স ডেস্ক",
        descEn = "Policy assistance via authorized portals after sign-in.",
        descBn = "সাইন ইনের পর অনুমোদিত পোর্টালের মাধ্যমে পলিসি সহায়তা।",
        samplePrice = 200.0,
        iconKey = "insurance",
    ),
    SampleServicePreview(
        id = "sample_business",
        categoryId = "cat_business",
        titleEn = "GST & MSME Assistance",
        titleBn = "জিএসটি ও এমএসএমই সহায়তা",
        descEn = "Sample service listing — sign in to connect with verified desks.",
        descBn = "নমুনা সেবা তালিকা — যাচাইকৃত ডেস্কের সাথে যুক্ত হতে সাইন ইন করুন।",
        samplePrice = 350.0,
        iconKey = "business",
    ),
    SampleServicePreview(
        id = "sample_delivery",
        categoryId = "cat_delivery",
        titleEn = "Local Print Dispatch (Sample)",
        titleBn = "লোকাল প্রিন্ট ডেলিভারি (নমুনা)",
        descEn = "Example dispatch option across West Bengal service points.",
        descBn = "পশ্চিমবঙ্গের সেবা কেন্দ্রগুলোর জন্য নমুনা ডেলিভারি সেবা।",
        samplePrice = 40.0,
        iconKey = "delivery",
    ),
)

/**
 * Safe, read-only Dashboard Preview accessible before authentication.
 * Contains zero Firestore queries, zero real customer data, zero payment records,
 * and zero admin/owner controls.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewDashboardScreen(
    onBackToAuth: () -> Unit,
    onSignInRequested: () -> Unit,
) {
    BackHandler(onBack = onBackToAuth)

    var language by remember { mutableStateOf(AppLanguage.BENGALI) }
    val strings = remember(language) { stringsFor(language) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedStudioFilter by remember { mutableStateOf<String?>(null) }
    var previewDetailStudio by remember { mutableStateOf<StudioCategory?>(null) }
    var showSignInPrompt by remember { mutableStateOf(false) }

    val publicStudios = remember {
        DefaultStudioCategories.all
            .filter { it.customerVisible && it.published }
            .sortedBy { it.sortOrder }
    }

    val navItems = remember(language) {
        if (language == AppLanguage.BENGALI) {
            listOf(
                Triple(0, "ড্যাশবোর্ড", Icons.Rounded.Explore),
                Triple(1, "নমুনা সেবা", Icons.Rounded.Apps),
                Triple(2, "প্রবেশ ও লগইন", Icons.Rounded.Lock),
            )
        } else {
            listOf(
                Triple(0, "Preview", Icons.Rounded.Explore),
                Triple(1, "Samples", Icons.Rounded.Apps),
                Triple(2, "Access", Icons.Rounded.Lock),
            )
        }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalStrings provides strings,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().background(CanvasLight)) {
            val useRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        containerColor = Navy900,
                        contentColor = PureWhite,
                        modifier = Modifier.fillMaxHeight().statusBarsPadding(),
                        header = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 12.dp),
                            ) {
                                BrandedDrawableImage(
                                    resId = R.drawable.img_launcher_icon,
                                    contentDescription = "Fubsy Point",
                                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)),
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("FP", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp), color = Royal100)
                            }
                        },
                    ) {
                        navItems.forEach { (idx, label, icon) ->
                            NavigationRailItem(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PureWhite,
                                    selectedTextColor = PureWhite,
                                    indicatorColor = Royal600,
                                    unselectedIconColor = Royal100.copy(alpha = 0.72f),
                                    unselectedTextColor = Royal100.copy(alpha = 0.72f),
                                ),
                                modifier = Modifier.testTag("preview_nav_$idx"),
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = CanvasLight,
                    contentWindowInsets = WindowInsets.safeDrawing,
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
                                            modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(strings.appTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = Navy900, maxLines = 1)
                                            Surface(color = Amber50, shape = RoundedCornerShape(50)) {
                                                Text(
                                                    text = if (language == AppLanguage.BENGALI) "প্রিভিউ" else "PREVIEW",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                                    color = Amber600,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                        Text(strings.tagline, style = MaterialTheme.typography.labelSmall, color = Royal600, maxLines = 1)
                                    }
                                }
                            },
                            actions = {
                                Surface(
                                    onClick = {
                                        language = if (language == AppLanguage.BENGALI) AppLanguage.ENGLISH else AppLanguage.BENGALI
                                    },
                                    color = Royal50,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.padding(end = 4.dp).height(48.dp).testTag("preview_lang_toggle"),
                                ) {
                                    Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Translate, contentDescription = "Toggle language", tint = Royal600, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(language.badge, style = MaterialTheme.typography.labelSmall, color = Navy900)
                                    }
                                }
                                Button(
                                    onClick = onSignInRequested,
                                    colors = ButtonDefaults.buttonColors(containerColor = Royal600, contentColor = PureWhite),
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    modifier = Modifier.padding(end = 8.dp).height(48.dp).testTag("preview_signin_topbar"),
                                ) {
                                    Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (language == AppLanguage.BENGALI) "লগইন" else "Sign In", maxLines = 1)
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
                                navItems.forEach { (idx, label, icon) ->
                                    NavigationBarItem(
                                        selected = selectedTab == idx,
                                        onClick = { selectedTab = idx },
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = { Text(label, maxLines = 1) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Royal600,
                                            selectedTextColor = Navy900,
                                            indicatorColor = Royal50,
                                            unselectedIconColor = InkSecondary,
                                            unselectedTextColor = InkSecondary,
                                        ),
                                        modifier = Modifier.testTag("preview_nav_$idx"),
                                    )
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        // Read-Only Banner (always visible so users know no real/private data is shown)
                        Surface(
                            color = Navy900,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, tint = Royal100, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (language == AppLanguage.BENGALI) {
                                            "রিড-অনলি প্রিভিউ • শুধু নমুনা তথ্য (ব্যক্তিগত বা অ্যাডমিন ডেটা লুকানো)"
                                        } else {
                                            "Read-Only Preview • Sample Data Only (Private & Admin Data Hidden)"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        maxLines = 2,
                                    )
                                }
                            }
                        }

                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                            label = "preview_tab_transition",
                            modifier = Modifier.weight(1f),
                        ) { tab ->
                            when (tab) {
                                0 -> PreviewOverviewTab(
                                    studios = publicStudios,
                                    onStudioTap = { cat -> previewDetailStudio = cat },
                                    onSignInRequested = onSignInRequested,
                                )
                                1 -> PreviewSamplesTab(
                                    selectedStudioId = selectedStudioFilter,
                                    studios = publicStudios,
                                    onClearFilter = { selectedStudioFilter = null },
                                    onActionRequiresAuth = { showSignInPrompt = true },
                                )
                                else -> PreviewAccessTab(onSignInRequested = onSignInRequested)
                            }
                        }
                    }
                }
            }
        }
    }

    previewDetailStudio?.let { studio ->
        val sampleMapped = remember(studio.id, language) {
            SamplePublicServices
                .filter { it.categoryId == studio.id }
                .map { s ->
                    StudioService(
                        id = s.id,
                        providerName = if (language == AppLanguage.BENGALI) "নমুনা প্রোভাইডার" else "Sample Desk",
                        categoryId = s.categoryId,
                        categoryName = studio.name,
                        title = if (language == AppLanguage.BENGALI) s.titleBn else s.titleEn,
                        description = if (language == AppLanguage.BENGALI) s.descBn else s.descEn,
                        pricePerHour = s.samplePrice,
                        capacity = 1L,
                        location = strings.regionLabel,
                        rating = 4.9,
                    )
                }
        }
        StudioDetailDialog(
            studio = studio,
            services = sampleMapped,
            isPreview = true,
            onDismiss = { previewDetailStudio = null },
            onSignInRequested = {
                previewDetailStudio = null
                showSignInPrompt = true
            },
        )
    }

    if (showSignInPrompt) {
        AlertDialog(
            onDismissRequest = { showSignInPrompt = false },
            icon = { Icon(Icons.Rounded.Shield, contentDescription = null, tint = Royal600) },
            title = {
                Text(if (language == AppLanguage.BENGALI) "সাইন ইন প্রয়োজন" else "Authentication Required")
            },
            text = {
                Text(
                    if (language == AppLanguage.BENGALI) {
                        "বুকিং, পেমেন্ট, ডকুমেন্ট আপলোড অথবা প্রোভাইডার/অ্যাডমিন পোর্টাল ব্যবহার করতে অনুগ্রহ করে Google দিয়ে সাইন ইন করুন।"
                    } else {
                        "Sign in securely to book services, upload documents, view invoices, or access protected Provider and Main Owner dashboards."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignInPrompt = false
                        onSignInRequested()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                ) {
                    Text(if (language == AppLanguage.BENGALI) "সাইন ইনে যান" else "Go to Sign In")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignInPrompt = false }) {
                    Text(if (language == AppLanguage.BENGALI) "প্রিভিউতে থাকুন" else "Stay in Preview")
                }
            },
        )
    }
}

@Composable
private fun PreviewOverviewTab(
    studios: List<StudioCategory>,
    onStudioTap: (StudioCategory) -> Unit,
    onSignInRequested: () -> Unit,
) {
    val language = LocalAppLanguage.current
    val strings = LocalStrings.current
    var query by remember { mutableStateOf("") }

    val filtered = remember(studios, query) {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) studios
        else studios.filter {
            it.name.lowercase(Locale.ROOT).contains(q) ||
                it.banglaName.lowercase(Locale.ROOT).contains(q) ||
                it.description.lowercase(Locale.ROOT).contains(q)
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
            modifier = Modifier.fillMaxSize().testTag("preview_studios_grid"),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(24.dp)),
                ) {
                    BrandedDrawableImage(
                        resId = R.drawable.img_hero_studio,
                        contentDescription = "Fubsy Point preview banner",
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Navy950.copy(alpha = 0.92f), Navy900.copy(alpha = 0.60f))
                                )
                            ),
                    )
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        StatusPill("SAMPLE")
                        Column {
                            Text(
                                text = strings.tagline,
                                style = MaterialTheme.typography.headlineSmall,
                                color = PureWhite,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (language == AppLanguage.BENGALI) {
                                    "পশ্চিমবঙ্গের জন্য নির্মিত ডিজিটাল সেবা কেন্দ্রের নিরাপদ প্রিভিউ।"
                                } else {
                                    "Safe public preview of Fubsy Point built for West Bengal, India."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Royal100,
                                maxLines = 2,
                            )
                        }
                    }
                }
            }

            // Public non-sensitive overview KPIs (NO real revenue, customers, or payments)
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiMetricCard(
                        title = if (language == AppLanguage.BENGALI) "পাবলিক স্টুডিও" else "Public Studios",
                        value = "${studios.size}",
                        icon = Icons.Rounded.Apps,
                        modifier = Modifier.weight(1f),
                        subtitle = if (language == AppLanguage.BENGALI) "নমুনা ক্যাটালগ" else "Sample catalog",
                        darkStyle = true,
                    )
                    KpiMetricCard(
                        title = if (language == AppLanguage.BENGALI) "প্রধান অঞ্চল" else "Region",
                        value = "WB",
                        icon = Icons.Rounded.Public,
                        modifier = Modifier.weight(1f),
                        subtitle = strings.regionLabel,
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.searchHint) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("preview_search_input"),
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (language == AppLanguage.BENGALI) "স্টুডিও তালিকা (${filtered.size})" else "Studio Directory (${filtered.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary,
                    )
                    OutlinedButton(
                        onClick = onSignInRequested,
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text(if (language == AppLanguage.BENGALI) "সাইন ইন" else "Sign In")
                    }
                }
            }

            items(filtered, key = { it.id }) { cat ->
                val sampleCount = remember(cat.id) { SamplePublicServices.count { it.categoryId == cat.id } }
                PremiumStudioCard(
                    studio = cat,
                    serviceCount = sampleCount,
                    isPreview = true,
                    onClick = { onStudioTap(cat) },
                    modifier = Modifier.testTag("preview_studio_${cat.id}"),
                )
            }
        }
    }
}

@Composable
private fun PreviewSamplesTab(
    selectedStudioId: String?,
    studios: List<StudioCategory>,
    onClearFilter: () -> Unit,
    onActionRequiresAuth: () -> Unit,
) {
    val language = LocalAppLanguage.current
    val itemsToShow = remember(selectedStudioId) {
        if (selectedStudioId == null) SamplePublicServices
        else SamplePublicServices.filter { it.categoryId == selectedStudioId }.ifEmpty { SamplePublicServices }
    }
    val selectedName = remember(selectedStudioId, language) {
        studios.firstOrNull { it.id == selectedStudioId }?.let {
            localizedStudioName(it.id, it.name, it.banglaName, language)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (language == AppLanguage.BENGALI) "নমুনা সেবাসমূহ (রিড-অনলি)" else "Sample Services (Read-Only)",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary,
                    )
                    Text(
                        text = if (selectedName != null) selectedName else if (language == AppLanguage.BENGALI) "বাস্তব গ্রাহক তথ্য বা পেমেন্ট প্রদর্শিত নয়" else "Generic examples — no real bookings or payments",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
                if (selectedStudioId != null) {
                    TextButton(onClick = onClearFilter, modifier = Modifier.height(48.dp)) {
                        Text(if (language == AppLanguage.BENGALI) "সব দেখুন" else "Show All")
                    }
                }
            }
        }

        items(itemsToShow, key = { it.id }) { svc ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, BorderSoft),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CategoryAvatar(iconKey = svc.iconKey)
                        Column(Modifier.weight(1f)) {
                            Text(if (language == AppLanguage.BENGALI) svc.titleBn else svc.titleEn, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                            Text(if (language == AppLanguage.BENGALI) svc.descBn else svc.descEn, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                        StatusPill("SAMPLE")
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (language == AppLanguage.BENGALI) "নমুনা হার: ${formatCurrency(svc.samplePrice)}+" else "Sample rate: ${formatCurrency(svc.samplePrice)}+",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = NumericFontFamily),
                            color = Navy900,
                        )
                        Button(
                            onClick = onActionRequiresAuth,
                            colors = ButtonDefaults.buttonColors(containerColor = Royal600),
                            modifier = Modifier.height(48.dp).testTag("preview_book_locked_${svc.id}"),
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (language == AppLanguage.BENGALI) "বুক করতে লগইন" else "Sign In to Book")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewAccessTab(onSignInRequested: () -> Unit) {
    val language = LocalAppLanguage.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Text(
                text = if (language == AppLanguage.BENGALI) "অ্যাকাউন্ট ও নিরাপত্তা অ্যাক্সেস" else "Protected Portals & Access",
                style = MaterialTheme.typography.headlineSmall,
                color = InkPrimary,
            )
            Text(
                text = if (language == AppLanguage.BENGALI) "সকল ব্যক্তিগত তথ্য, পেমেন্ট ও অ্যাডমিন কন্ট্রোল লগইনের মাধ্যমে সুরক্ষিত।" else "All real customer records, payments, and admin controls require verified authentication.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
            )
        }
        item {
            LockedPortalCard(
                icon = Icons.Rounded.Person,
                title = if (language == AppLanguage.BENGALI) "গ্রাহক পোর্টাল (লগইন প্রয়োজন)" else "Customer Portal (Sign-In Required)",
                desc = if (language == AppLanguage.BENGALI) "বুকিং, ডকুমেন্ট, ইনভয়েস, পেমেন্ট ইতিহাস এবং সাপোর্ট টিকিট।" else "Bookings, documents, invoices, payment history & support tickets.",
            )
        }
        item {
            LockedPortalCard(
                icon = Icons.Rounded.Storefront,
                title = if (language == AppLanguage.BENGALI) "সার্ভিস প্রোভাইডার পোর্টাল (অনুমোদন ও লগইন)" else "Service Provider Portal (Approval Required)",
                desc = if (language == AppLanguage.BENGALI) "দোকান ড্যাশবোর্ড, বরাদ্দকৃত বুকিং, আয় ও কমিশন পরিচালনা।" else "Shop dashboard, assigned bookings, earnings & commission management.",
            )
        }
        item {
            LockedPortalCard(
                icon = Icons.Rounded.AdminPanelSettings,
                title = if (language == AppLanguage.BENGALI) "প্রধান ওনার ও অ্যাডমিন ড্যাশবোর্ড (কঠোরভাবে সুরক্ষিত)" else "Main Owner & Admin Console (Strictly Locked)",
                desc = if (language == AppLanguage.BENGALI) "স্টুডিও বিল্ডার, বিভাগ, ফ্র্যাঞ্চাইজি, অডিট লগ ও অনুমোদনের জন্য শুধুমাত্র যাচাইকৃত ওনার লগইন বাধ্যতামূলক।" else "Studio Builder, departments, franchises, approvals & audit logs are hidden until verified Main Owner sign-in.",
            )
        }
        item {
            Button(
                onClick = onSignInRequested,
                colors = ButtonDefaults.buttonColors(containerColor = Navy900),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("preview_access_signin_button"),
            ) {
                Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (language == AppLanguage.BENGALI) "নিরাপদ সাইন ইন ও রেজিস্ট্রেশনে যান" else "Proceed to Sign In & Registration")
            }
        }
    }
}

@Composable
private fun LockedPortalCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BorderSoft),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(color = Royal50, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, tint = Royal600) }
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            }
            Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = InkSecondary, modifier = Modifier.size(18.dp))
        }
    }
}
