package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.model.BOOTSTRAP_OWNER_EMAIL
import com.example.data.model.UserRole
import com.example.ui.components.BrandedDrawableImage
import com.example.ui.components.StatusPill
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CanvasLight
import com.example.ui.theme.Crimson50
import com.example.ui.theme.Crimson600
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Royal100
import com.example.ui.theme.Royal50
import com.example.ui.theme.Royal600
import com.example.ui.theme.Royal700

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onPreviewClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope,
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasLight),
    ) {
        val isWideTablet = maxWidth >= 800.dp

        if (isWideTablet) {
            Row(modifier = Modifier.fillMaxSize()) {
                AuthBrandShowcase(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight(),
                )
                Box(
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxHeight()
                        .background(PureWhite)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AuthActionCard(
                        isLoading = isLoading,
                        errorMsg = errorMsg,
                        onSignInClick = {
                            isLoading = true
                            errorMsg = null
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMsg = msg
                                },
                                onAuthCancelled = { isLoading = false },
                            )
                        },
                        onPreviewClick = onPreviewClick,
                        modifier = Modifier.widthIn(max = 420.dp),
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                AuthBrandShowcase(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AuthActionCard(
                        isLoading = isLoading,
                        errorMsg = errorMsg,
                        onSignInClick = {
                            isLoading = true
                            errorMsg = null
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMsg = msg
                                },
                                onAuthCancelled = { isLoading = false },
                            )
                        },
                        onPreviewClick = onPreviewClick,
                        modifier = Modifier.widthIn(max = 460.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthBrandShowcase(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(listOf(Navy950, Navy900, Royal700))
        ),
    ) {
        BrandedDrawableImage(
            resId = R.drawable.img_auth_banner,
            contentDescription = "Fubsy Point architectural studio art",
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Navy950.copy(alpha = 0.88f),
                            Navy900.copy(alpha = 0.68f),
                            Navy950.copy(alpha = 0.94f),
                        )
                    )
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 28.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandedDrawableImage(
                    resId = R.drawable.img_launcher_icon,
                    contentDescription = "Fubsy Point emblem",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp)),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "FUBSY POINT",
                        style = MaterialTheme.typography.titleLarge.copy(
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = PureWhite,
                    )
                    Text(
                        text = "YOUR TRUSTED SERVICE POINT",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = Royal100,
                    )
                }
            }

            Column {
                Text(
                    text = "32 Service Studios for West Bengal & Beyond",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "One unified tablet and mobile platform for Customers, Service Providers, and Main Owner operations.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.84f),
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    FeaturePill(icon = Icons.Rounded.Apartment, label = "32 Studios")
                    FeaturePill(icon = Icons.Rounded.Verified, label = "Bengali & EN")
                }
            }
        }
    }
}

@Composable
private fun FeaturePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
) {
    Surface(
        color = Color.White.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = PureWhite)
        }
    }
}

@Composable
private fun AuthActionCard(
    isLoading: Boolean,
    errorMsg: String?,
    onSignInClick: () -> Unit,
    onPreviewClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = "Welcome Back",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Sign in securely with Google to access Customer booking, Service Provider registration, or the Owner Admin Dashboard.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
            )
            Spacer(modifier = Modifier.height(20.dp))

            if (!errorMsg.isNullOrBlank()) {
                Surface(
                    color = Crimson50,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = errorMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = Crimson600,
                        modifier = Modifier.padding(12.dp),
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            Button(
                onClick = onSignInClick,
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Royal600,
                    contentColor = PureWhite,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button"),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = PureWhite,
                        strokeWidth = 2.dp,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Connecting...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Continue with Google", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onPreviewClick,
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Royal600.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Royal700),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("preview_dashboard_button"),
            ) {
                Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Preview Dashboard (Read-Only)", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = BorderSoft)
            Spacer(modifier = Modifier.height(14.dp))

            RoleInfoRow(
                icon = Icons.Rounded.Person,
                title = "Customer Access",
                desc = "Browse 32 studios, book services, track alerts & support.",
            )
            Spacer(modifier = Modifier.height(10.dp))
            RoleInfoRow(
                icon = Icons.Rounded.Storefront,
                title = "Service Provider Portal",
                desc = "Register your studio, get verified, manage listings & bookings.",
            )
            Spacer(modifier = Modifier.height(10.dp))
            RoleInfoRow(
                icon = Icons.Rounded.AdminPanelSettings,
                title = "Main Owner & Admin",
                desc = "Automatic elevated console for the verified owner account.",
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = Royal600, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Google Sign-In & Firestore active. Enable OTP/Password, Forgot Password & Storage in Firebase Console.",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary,
                )
            }
        }
    }
}

@Composable
private fun RoleInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Royal50),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = Royal600, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        }
    }
}

/**
 * First-time registration screen after Google Sign-In so users register as
 * Customer or Service Provider (Owner email automatically receives Owner role).
 */
@Composable
fun OnboardingRegistrationScreen(
    initialName: String,
    email: String,
    isBusy: Boolean,
    onSubmit: (
        fullName: String,
        phone: String,
        city: String,
        role: UserRole,
        businessName: String,
        categorySummary: String,
        portfolioNote: String,
    ) -> Unit,
    onSignOut: () -> Unit,
) {
    val isOwnerEmail = email.equals(BOOTSTRAP_OWNER_EMAIL, ignoreCase = true)
    var selectedRole by remember { mutableStateOf(if (isOwnerEmail) UserRole.OWNER else UserRole.CUSTOMER) }
    var fullName by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var businessName by remember { mutableStateOf("") }
    var categorySummary by remember { mutableStateOf("Photography Studio, Video Production") }
    var portfolioNote by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasLight)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandedDrawableImage(
                        resId = R.drawable.img_launcher_icon,
                        contentDescription = "Fubsy Point logo",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp)),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("FUBSY POINT", style = MaterialTheme.typography.titleLarge, color = Navy900)
                }
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.height(48.dp),
                ) {
                    Text("Sign Out")
                }
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, BorderSoft),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (isOwnerEmail) {
                        StatusPill("OWNER")
                        Text(
                            "Initialize Owner & Admin Console",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkPrimary,
                        )
                        Text(
                            "Signed in as $email. Confirm your details below to activate the Main Owner dashboard and sync all 32 service studios.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                        )
                    } else {
                        Text(
                            "Complete Your Registration",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkPrimary,
                        )
                        Text(
                            "Choose how you want to use Fubsy Point.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            SelectableRoleCard(
                                title = "Customer",
                                subtitle = "Book studios & events",
                                icon = Icons.Rounded.Person,
                                selected = selectedRole == UserRole.CUSTOMER,
                                onClick = { selectedRole = UserRole.CUSTOMER },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("role_customer_card"),
                            )
                            SelectableRoleCard(
                                title = "Service Provider",
                                subtitle = "List & manage studios",
                                icon = Icons.Rounded.Storefront,
                                selected = selectedRole == UserRole.PROVIDER,
                                onClick = { selectedRole = UserRole.PROVIDER },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("role_provider_card"),
                            )
                        }
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("City") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    if (selectedRole == UserRole.PROVIDER || isOwnerEmail) {
                        OutlinedTextField(
                            value = businessName,
                            onValueChange = { businessName = it },
                            label = { Text(if (isOwnerEmail) "Organization Name (Optional)" else "Studio / Business Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    if (selectedRole == UserRole.PROVIDER && !isOwnerEmail) {
                        OutlinedTextField(
                            value = categorySummary,
                            onValueChange = { categorySummary = it },
                            label = { Text("Studio Categories Offered") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = portfolioNote,
                            onValueChange = { portfolioNote = it },
                            label = { Text("Portfolio / Experience Note (Optional)") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Surface(
                            color = Royal50,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "New Service Provider accounts are reviewed and approved by the Main Owner before services go live.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Royal700,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            onSubmit(
                                fullName,
                                phone,
                                city,
                                if (isOwnerEmail) UserRole.OWNER else selectedRole,
                                businessName,
                                categorySummary,
                                portfolioNote,
                            )
                        },
                        enabled = !isBusy && fullName.trim().length >= 2,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Navy900),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("complete_registration_button"),
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = PureWhite, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isOwnerEmail -> "Activate Owner Console"
                                    selectedRole == UserRole.PROVIDER -> "Submit Provider Registration"
                                    else -> "Enter Fubsy Point"
                                },
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectableRoleCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) Royal50 else PureWhite,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) Royal600 else BorderSoft),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) Royal600 else InkSecondary,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        }
    }
}
