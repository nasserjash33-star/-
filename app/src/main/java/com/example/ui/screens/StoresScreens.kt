package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.AdListing
import com.example.model.MarketplaceCategory
import com.example.model.Product
import com.example.model.StoreProfile
import com.example.model.fallbackDrawableForCategory
import com.example.ui.MarketplaceUiState
import com.example.ui.components.AdListingCard
import com.example.ui.components.JashLuxuryProductCard
import com.example.ui.components.JashPurpleSubTopBar
import com.example.ui.components.LocationPickerDialog
import com.example.ui.components.MarketplacePhoto
import com.example.ui.components.ReportOrSupportDialog
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StoreSummaryCard
import com.example.ui.theme.JashRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleCardBorderBrush

@Composable
fun StoresDirectoryScreen(
    uiState: MarketplaceUiState,
    onBack: () -> Unit,
    onOpenStore: (StoreProfile) -> Unit,
    onCreateOrManageStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredStores = remember(uiState.stores, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) uiState.stores
        else uiState.stores.filter {
            it.name.contains(q, true) ||
                it.tagline.contains(q, true) ||
                it.city.contains(q, true) ||
                it.governorate.contains(q, true)
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            JashPurpleSubTopBar(
                title = "المتاجر الإلكترونية",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.2.dp, PurpleCardBorderBrush),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (uiState.myStore != null) "إدارة متجرك: ${uiState.myStore.name}" else "افتح متجرك الإلكتروني الآن",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "اعرض منتجاتك وإعلاناتك في صفحة متجر مستقلة داخل جياش JASH.COM.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = onCreateOrManageStore,
                        modifier = Modifier.testTag("open_my_store_cta"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Filled.AddBusiness, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (uiState.myStore != null) "متجري" else "افتح متجر", color = PureWhite)
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("ابحث عن متجر أو معرض أو مدينة...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            SectionHeaderRow(
                title = "دليل المتاجر (${filteredStores.size})",
                subtitle = "متاجر ومعارض ومكاتب موثقة في اليمن"
            )
        }

            items(filteredStores, key = { it.id }) { store ->
                val count = uiState.allAds.count { it.storeId == store.id }
                StoreSummaryCard(
                    store = store,
                    adsCount = count,
                    onClick = { onOpenStore(store) }
                )
            }
        }
    }
}

@Composable
fun StoreDetailScreen(
    store: StoreProfile,
    storeAds: List<AdListing>,
    officialProducts: List<Product>,
    favoriteAdIds: Set<String>,
    favoriteProductIds: Set<String>,
    currentUserId: String,
    isAuthenticated: Boolean,
    onBack: () -> Unit,
    onEditStore: () -> Unit,
    onAddStoreAd: () -> Unit,
    onAdClick: (AdListing) -> Unit,
    onToggleFavoriteAd: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleFavoriteProduct: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onContactStore: (otherUid: String, otherName: String, title: String) -> Unit,
    onSubmitReport: (targetType: String, targetId: String, targetTitle: String, reason: String, onDone: () -> Unit) -> Unit,
    onRequireSignIn: () -> Unit
) {
    val context = LocalContext.current
    val isOwner = isAuthenticated && currentUserId == store.ownerId
    val fallbackRes = store.localDrawableRes ?: fallbackDrawableForCategory(store.categoryId)
    var showReportDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            JashPurpleSubTopBar(
                title = store.name,
                onBack = onBack,
                actions = {
                    IconButton(onClick = {
                        if (!isAuthenticated) onRequireSignIn()
                        else showReportDialog = true
                    }) {
                        Icon(Icons.Filled.Flag, contentDescription = "إبلاغ", tint = PureWhite)
                    }
                }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            val columns = if (maxWidth >= 840.dp) 3 else 2
            val adRows = remember(storeAds, columns) { storeAds.chunked(columns) }
            val officialRows = remember(officialProducts, columns) { officialProducts.chunked(columns) }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 960.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.2.dp, PurpleCardBorderBrush),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                MarketplacePhoto(
                                    uri = store.logoUri.takeIf { it.isNotBlank() },
                                    fallbackRes = fallbackRes,
                                    contentDescription = store.name,
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = store.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (store.verified) {
                                            Icon(
                                                Icons.Filled.Verified,
                                                contentDescription = "متجر موثق",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = store.tagline,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${store.category.titleAr} • ${store.governorate} (${store.city})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Text(
                                text = store.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (isOwner) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = onEditStore,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(17.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("تعديل المتجر")
                                    }
                                    Button(
                                        onClick = onAddStoreAd,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(17.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("أضف منتج/إعلان", color = PureWhite)
                                    }
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (store.phone.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:${store.phone}"))
                                                )
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(17.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("اتصال")
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            if (!isAuthenticated) onRequireSignIn()
                                            else onContactStore(store.ownerId, store.name, "استفسار لمتجر: ${store.name}")
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(17.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("مراسلة المتجر", color = PureWhite)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    SectionHeaderRow(
                        title = "إعلانات ومنتجات المتجر (${storeAds.size})",
                        subtitle = "العروض المتاحة في ${store.name}"
                    )
                }

                if (adRows.isEmpty() && store.id != "store_jash_official") {
                    item {
                        Text(
                            text = "لا توجد إعلانات مضافة في هذا المتجر بعد.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(adRows, key = { row -> "st_ad_" + row.joinToString("_") { it.id } }) { rowAds ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowAds.forEach { ad ->
                                AdListingCard(
                                    ad = ad,
                                    isFavorite = favoriteAdIds.contains(ad.id),
                                    onClick = { onAdClick(ad) },
                                    onToggleFavorite = { onToggleFavoriteAd(ad.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowAds.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }

                if (store.id == "store_jash_official") {
                    item {
                        SectionHeaderRow(
                            title = "كتالوج متجر جياش الفوري (${officialProducts.size})",
                            subtitle = "تُطلب مباشرة عبر سلة المشتريات"
                        )
                    }
                    items(officialRows, key = { row -> "st_prod_" + row.joinToString("_") { it.id } }) { rowProds ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowProds.forEach { prod ->
                                JashLuxuryProductCard(
                                    product = prod,
                                    isFavorite = favoriteProductIds.contains(prod.id),
                                    onClick = { onProductClick(prod) },
                                    onToggleFavorite = { onToggleFavoriteProduct(prod.id) },
                                    onAddToCart = { onAddToCart(prod) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowProds.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        ReportOrSupportDialog(
            title = "الإبلاغ عن متجر",
            hint = "اذكر سبب البلاغ لمراجعة الإدارة",
            onDismiss = { showReportDialog = false },
            onSubmit = { reason ->
                onSubmitReport("STORE", store.id, store.name, reason) {
                    showReportDialog = false
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateOrManageStoreScreen(
    existingStore: StoreProfile?,
    isAuthenticated: Boolean,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onRequireSignIn: () -> Unit,
    onSaveStore: (
        editingStoreId: String?,
        name: String,
        tagline: String,
        description: String,
        categoryId: String,
        governorate: String,
        city: String,
        phone: String,
        logoUri: String
    ) -> Unit
) {
    val context = LocalContext.current
    var name by remember(existingStore?.id) { mutableStateOf(existingStore?.name.orEmpty()) }
    var tagline by remember(existingStore?.id) { mutableStateOf(existingStore?.tagline.orEmpty()) }
    var description by remember(existingStore?.id) { mutableStateOf(existingStore?.description.orEmpty()) }
    var selectedCategory by remember(existingStore?.id) {
        mutableStateOf(
            existingStore?.let { MarketplaceCategory.fromId(it.categoryId) }
                ?: MarketplaceCategory.GENERAL
        )
    }
    var governorate by remember(existingStore?.id) { mutableStateOf(existingStore?.governorate ?: "حضرموت") }
    var city by remember(existingStore?.id) { mutableStateOf(existingStore?.city ?: "المكلا") }
    var phone by remember(existingStore?.id) { mutableStateOf(existingStore?.phone.orEmpty()) }
    var logoUri by remember(existingStore?.id) { mutableStateOf(existingStore?.logoUri.orEmpty()) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            logoUri = uri.toString()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            JashPurpleSubTopBar(
                title = if (existingStore == null) "إنشاء متجر جديد" else "إدارة وتعديل متجري",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!isAuthenticated) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("سجّل الدخول بحساب Google لإنشاء وإدارة متجرك", fontWeight = FontWeight.Bold)
                            Button(onClick = onRequireSignIn) {
                                Text("تسجيل الدخول الآن", color = PureWhite)
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    MarketplacePhoto(
                        uri = logoUri.takeIf { it.isNotBlank() },
                        fallbackRes = fallbackDrawableForCategory(selectedCategory.id),
                        contentDescription = "شعار المتجر",
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    )
                    OutlinedButton(
                        onClick = {
                            logoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("اختيار شعار المتجر")
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; validationError = null },
                    label = { Text("اسم المتجر *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("store_name_input")
                )

                OutlinedTextField(
                    value = tagline,
                    onValueChange = { tagline = it; validationError = null },
                    label = { Text("العبارة التعريفية / التخصص *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("store_tagline_input")
                )

                Text("تصنيف المتجر الرئيسي", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MarketplaceCategory.listingCategories.forEach { cat ->
                        val selected = selectedCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.titleAr, color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary)
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showLocationDialog = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("موقع المتجر: $governorate • $city")
                }

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم هاتف المتجر") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; validationError = null },
                    label = { Text("وصف المتجر والخدمات *") },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("store_desc_input")
                )

                validationError?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = JashRed)
                }

                Button(
                    onClick = {
                        if (!isAuthenticated) {
                            onRequireSignIn()
                            return@Button
                        }
                        val cName = name.trim()
                        val cTag = tagline.trim()
                        val cDesc = description.trim()
                        when {
                            cName.length < 3 -> validationError = "اسم المتجر يجب أن يكون ٣ أحرف على الأقل"
                            cTag.length < 3 -> validationError = "العبارة التعريفية يجب أن تكون ٣ أحرف على الأقل"
                            cDesc.length < 10 -> validationError = "وصف المتجر يجب أن يكون ١٠ أحرف على الأقل"
                            else -> onSaveStore(
                                existingStore?.id,
                                cName,
                                cTag,
                                cDesc,
                                selectedCategory.id,
                                governorate,
                                city,
                                phone,
                                logoUri
                            )
                        }
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_store_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = PureWhite, strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = if (existingStore == null) "افتتاح المتجر الآن" else "حفظ تعديلات المتجر",
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showLocationDialog) {
        LocationPickerDialog(
            selectedGovernorate = governorate,
            selectedCity = city,
            includeAllOption = false,
            onDismiss = { showLocationDialog = false },
            onConfirm = { g, c ->
                governorate = g
                city = c
                showLocationDialog = false
            }
        )
    }
}
