package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.model.AdListing
import com.example.model.YemenLocations
import com.example.model.formatPriceWithCurrency
import com.example.ui.MarketplaceUiState
import com.example.ui.components.JashBrandEmblem
import com.example.ui.components.LocationPickerDialog
import com.example.ui.components.ReportOrSupportDialog
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.JashGold
import com.example.ui.theme.JashPurple
import com.example.ui.theme.JashPurpleDeep
import com.example.ui.theme.JashRed
import com.example.ui.theme.ProfileHeaderGradient
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleCardBorderBrush
import com.example.ui.theme.SoftRedTint
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onContinueAsGuest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showSecurityInfo by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        delay(300)
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            JashBrandEmblem(size = 86.dp)

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "JASH.COM",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "جياش .. للتسوق الذكي",
                    style = MaterialTheme.typography.titleMedium,
                    color = JashPurple,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "كل ما تحتاجه في مكان واحد — بيع وشراء، سيارات، عقارات، هواتف، ومتاجر موثقة في جميع المحافظات.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_card"),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.2.dp, PurpleCardBorderBrush),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "تسجيل الدخول أو إنشاء حساب",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "سجّل الدخول بحساب Google الموثق لنشر الإعلانات، فتح متجر خاص بك، ومراسلة البائعين بأمان.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    authError?.let { errorMsg ->
                        Surface(
                            color = SoftRedTint,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, JashRed.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = errorMsg,
                                style = MaterialTheme.typography.bodySmall,
                                color = JashRed,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            authError = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    authError = msg
                                },
                                scope = scope,
                                onAuthCancelled = { isLoading = false }
                            )
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("google_sign_in_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = JashPurple,
                            contentColor = PureWhite
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = PureWhite,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "المتابعة بحساب Google",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onContinueAsGuest,
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("guest_mode_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, JashPurple.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "الدخول كزائر وتصفح الإعلانات",
                            style = MaterialTheme.typography.labelLarge,
                            color = JashPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    TextButton(
                        onClick = { showSecurityInfo = true },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "استعادة كلمة المرور وأمان الحساب",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showSecurityInfo) {
        AlertDialog(
            onDismissRequest = { showSecurityInfo = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text("أمان الحساب واستعادة الوصول", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "يعتمد تطبيق JASH.COM على المصادقة الموثوقة عبر Google Sign-In لضمان حماية حسابك دون الحاجة لحفظ كلمات مرور منفصلة. لاستعادة كلمة مرور حساب Google، استخدم صفحة استرداد حسابات Google الرسمية."
                )
            },
            confirmButton = {
                Button(
                    onClick = { showSecurityInfo = false },
                    colors = ButtonDefaults.buttonColors(containerColor = JashPurple)
                ) {
                    Text("حسناً", color = PureWhite)
                }
            }
        )
    }
}

@Composable
fun AccountAndSettingsScreen(
    uiState: MarketplaceUiState,
    ordersCount: Int,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectLocation: (governorate: String, city: String) -> Unit = { _, _ -> },
    onUpdateProfile: (
        displayName: String,
        governorate: String,
        city: String,
        bio: String,
        phone: String,
        isMerchant: Boolean,
        onDone: () -> Unit
    ) -> Unit,
    onOpenMyStore: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenAd: (AdListing) -> Unit,
    onEditAd: (AdListing) -> Unit,
    onDeleteAd: (String) -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSubmitSupport: (String, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditProfile by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showPolicyDialog by remember { mutableStateOf(false) }
    var showPasswordInfoDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showAddressDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Curved Royal Purple Profile Header matching Reference Frame 5
        item(key = "account_curved_header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(ProfileHeaderGradient)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                if (uiState.isAuthenticated) {
                    IconButton(
                        onClick = { showEditProfile = true },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .testTag("edit_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "تعديل الحساب",
                            tint = PureWhite
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDCEAF9))
                            .border(3.dp, PureWhite, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = JashPurpleDeep,
                            modifier = Modifier.size(52.dp)
                        )
                    }

                    val titleName = when {
                        uiState.isGuest -> "زائر جياش"
                        uiState.publicUser != null -> uiState.publicUser.displayName
                        else -> "محمد ناصر جياش"
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = titleName,
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (uiState.isAdmin) {
                            Surface(
                                color = JashGold,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "مشرف",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = JashPurpleDeep,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = if (uiState.isAuthenticated) {
                            uiState.currentUserEmail.ifBlank { "jash@gmail.com" }
                        } else {
                            "تصفح محلي — سجّل بحساب Google للمتاجر والمراسلة"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (uiState.isGuest || !uiState.isAuthenticated) {
            item(key = "guest_signin_cta") {
                Button(
                    onClick = onSignInClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(48.dp)
                        .testTag("account_google_signin"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JashPurple,
                        contentColor = PureWhite
                    )
                ) {
                    Text("تسجيل الدخول بحساب Google", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (uiState.isAdmin) {
            item(key = "admin_dashboard_card") {
                Card(
                    onClick = onOpenAdminDashboard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("open_admin_dashboard_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.1.dp, PurpleCardBorderBrush),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = JashRed,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "لوحة تحكم الإدارة",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "إدارة الإعلانات، المتاجر، المستخدمين، البلاغات والأقسام",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Exact Clean White Menu List matching Reference Frame 5
        item(key = "account_menu_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        title = "طلباتي",
                        trailingLabel = if (ordersCount > 0) "$ordersCount" else null,
                        onClick = onOpenOrders
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.7.dp)

                    ProfileMenuRow(
                        icon = Icons.Filled.LocationOn,
                        title = "عناويني",
                        trailingLabel = uiState.publicUser?.city ?: uiState.filter.governorate,
                        onClick = { showAddressDialog = true }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.7.dp)

                    ProfileMenuRow(
                        icon = Icons.Filled.Favorite,
                        title = "المفضلة",
                        trailingLabel = if (uiState.favoriteAdIds.isNotEmpty()) "${uiState.favoriteAdIds.size}" else null,
                        onClick = onOpenFavorites
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.7.dp)

                    ProfileMenuRow(
                        icon = Icons.Filled.Storefront,
                        title = if (uiState.myStore != null) "متجري: ${uiState.myStore.name}" else "متجري وإعلاناتي",
                        onClick = onOpenMyStore
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.7.dp)

                    ProfileMenuRow(
                        icon = Icons.Filled.Settings,
                        title = "الإعدادات",
                        onClick = { showSettingsDialog = true }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.7.dp)

                    ProfileMenuRow(
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        title = "مساعدة ودعم",
                        onClick = { showSupportDialog = true }
                    )

                    if (uiState.isAuthenticated) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.7.dp)
                        ProfileMenuRow(
                            icon = Icons.AutoMirrored.Filled.Logout,
                            title = "تسجيل الخروج",
                            tintError = true,
                            onClick = onSignOutClick
                        )
                    }
                }
            }
        }

        if (uiState.myAds.isNotEmpty()) {
            item(key = "my_ads_header") {
                SectionHeaderRow(
                    title = "إعلاناتي (${uiState.myAds.size})",
                    subtitle = "تعديل أو حذف إعلاناتك المنشورة",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            items(uiState.myAds, key = { "myad_${it.id}" }) { ad ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(0.9.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenAd(ad) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ad.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatPriceWithCurrency(ad.price, ad.currency)} • ${ad.status}",
                                style = MaterialTheme.typography.bodySmall,
                                color = JashPurple
                            )
                        }
                        IconButton(onClick = { onEditAd(ad) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "تعديل", tint = MaterialTheme.colorScheme.secondary)
                        }
                        IconButton(onClick = { onDeleteAd(ad.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف", tint = JashRed)
                        }
                    }
                }
            }
        }
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    "الإعدادات والأمان",
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.DarkMode, contentDescription = null, tint = JashPurple)
                            Text("الوضع الليلي", style = MaterialTheme.typography.titleSmall)
                        }
                        Switch(
                            checked = uiState.darkMode,
                            onCheckedChange = onToggleDarkMode,
                            modifier = Modifier.testTag("dark_mode_switch"),
                            colors = SwitchDefaults.colors(checkedTrackColor = JashPurple)
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    if (uiState.isAuthenticated) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showSettingsDialog = false
                                    showEditProfile = true
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, tint = JashPurple)
                            Text("تعديل بيانات الحساب والملف", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showSettingsDialog = false
                                showPasswordInfoDialog = true
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = JashPurple)
                        Text("أمان الحساب وكلمة المرور", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showSettingsDialog = false
                                showPolicyDialog = true
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Policy, contentDescription = null, tint = JashPurple)
                        Text("السياسات وشروط الاستخدام", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSettingsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = JashPurple)
                ) {
                    Text("إغلاق", color = PureWhite)
                }
            }
        )
    }

    if (showAddressDialog) {
        LocationPickerDialog(
            selectedGovernorate = uiState.filter.governorate,
            selectedCity = uiState.filter.city,
            includeAllOption = true,
            onDismiss = { showAddressDialog = false },
            onConfirm = { gov, city ->
                onSelectLocation(gov, city)
                showAddressDialog = false
            }
        )
    }

    if (showEditProfile && uiState.isAuthenticated) {
        EditProfileDialog(
            initialName = uiState.publicUser?.displayName.orEmpty(),
            initialGov = uiState.publicUser?.governorate ?: "حضرموت",
            initialCity = uiState.publicUser?.city ?: "المكلا",
            initialBio = uiState.publicUser?.bio.orEmpty(),
            initialPhone = uiState.privateUser?.phone.orEmpty(),
            initialIsMerchant = uiState.publicUser?.accountRole == "MERCHANT",
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showEditProfile = false },
            onSave = { name, gov, city, bio, phone, isMerchant ->
                onUpdateProfile(name, gov, city, bio, phone, isMerchant) {
                    showEditProfile = false
                }
            }
        )
    }

    if (showSupportDialog) {
        ReportOrSupportDialog(
            title = "مساعدة ودعم — JASH.COM",
            hint = "اكتب تفاصيل الاستفسار أو المشكلة",
            onDismiss = { showSupportDialog = false },
            onSubmit = { msg ->
                onSubmitSupport(msg) { showSupportDialog = false }
            }
        )
    }

    if (showPasswordInfoDialog) {
        AlertDialog(
            onDismissRequest = { showPasswordInfoDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("أمان الحساب واستعادة كلمة المرور", fontWeight = FontWeight.Bold) },
            text = {
                Text("حسابك محمي بمصادقة Google Sign-In. لتغيير كلمة المرور أو استعادتها، استخدم إعدادات أمان حساب Google المرتبط بـ ${uiState.currentUserEmail.ifBlank { "بريدك" }}.")
            },
            confirmButton = {
                Button(
                    onClick = { showPasswordInfoDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = JashPurple)
                ) { Text("حسناً", color = PureWhite) }
            }
        )
    }

    if (showPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPolicyDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("سياسات وشروط منصة جياش JASH.COM", fontWeight = FontWeight.Bold) },
            text = {
                Text("• يمنع نشر الإعلانات الوهمية أو المخالفة للقوانين.\n• يلتزم البائع بوصف السلعة بدقة وتحديد السعر والموقع الصحيح.\n• جياش منصة وساطة وإعلان وتجارة موثوقة.\n• يمكنك الإبلاغ عن أي إعلان أو متجر مخالف من صفحته مباشرة.")
            },
            confirmButton = {
                Button(
                    onClick = { showPolicyDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = JashPurple)
                ) { Text("موافق", color = PureWhite) }
            }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    trailingLabel: String? = null,
    tintError: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (tintError) JashRed else MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = if (tintError) JashRed else MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        if (!trailingLabel.isNullOrBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = trailingLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = JashPurple,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialGov: String,
    initialCity: String,
    initialBio: String,
    initialPhone: String,
    initialIsMerchant: Boolean,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var gov by remember { mutableStateOf(initialGov) }
    var city by remember { mutableStateOf(initialCity) }
    var bio by remember { mutableStateOf(initialBio) }
    var phone by remember { mutableStateOf(initialPhone) }
    var isMerchant by remember { mutableStateOf(initialIsMerchant) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("تعديل بيانات الحساب", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; validationError = null },
                    label = { Text("الاسم الكامل") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الجوال (اختياري)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { showLocationDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("$gov • $city")
                }
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("نبذة قصيرة") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("حساب تاجر / صاحب متجر", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isMerchant, onCheckedChange = { isMerchant = it })
                }
                validationError?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = JashRed)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    val clean = name.trim()
                    if (clean.length < 2) {
                        validationError = "الاسم يجب أن يكون حرفين على الأقل"
                    } else {
                        onSave(clean, gov, city, bio, phone, isMerchant)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = JashPurple)
            ) {
                Text("حفظ التعديلات", color = PureWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )

    if (showLocationDialog) {
        LocationPickerDialog(
            selectedGovernorate = gov.ifBlank { YemenLocations.selectableGovernorates.first() },
            selectedCity = city,
            includeAllOption = false,
            onDismiss = { showLocationDialog = false },
            onConfirm = { newGov, newCity ->
                gov = newGov
                city = newCity
                showLocationDialog = false
            }
        )
    }
}
