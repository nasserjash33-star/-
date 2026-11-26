package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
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
import androidx.compose.material3.Switch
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
import com.example.model.AdCurrency
import com.example.model.AdListing
import com.example.model.MarketplaceCategory
import com.example.model.StoreProfile
import com.example.model.YemenLocations
import com.example.model.fallbackDrawableForCategory
import com.example.ui.components.JashPurpleSubTopBar
import com.example.ui.components.LocationPickerDialog
import com.example.ui.components.MarketplacePhoto
import com.example.ui.theme.JashRed
import com.example.ui.theme.PureWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostAdScreen(
    editingAd: AdListing?,
    myStore: StoreProfile?,
    isAuthenticated: Boolean,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onRequireSignIn: () -> Unit,
    onSubmitAd: (
        editingAdId: String?,
        title: String,
        description: String,
        categoryId: String,
        price: Double,
        currency: String,
        governorate: String,
        city: String,
        contactPhone: String,
        linkToMyStore: Boolean,
        imageUris: List<String>,
        status: String
    ) -> Unit
) {
    val context = LocalContext.current

    var title by remember(editingAd?.id) { mutableStateOf(editingAd?.title.orEmpty()) }
    var description by remember(editingAd?.id) { mutableStateOf(editingAd?.description.orEmpty()) }
    var selectedCategory by remember(editingAd?.id) {
        mutableStateOf(
            editingAd?.let { MarketplaceCategory.fromId(it.categoryId) }
                ?: MarketplaceCategory.CARS
        )
    }
    var priceText by remember(editingAd?.id) {
        mutableStateOf(if (editingAd != null && editingAd.price > 0) editingAd.price.toLong().toString() else "")
    }
    var selectedCurrency by remember(editingAd?.id) {
        mutableStateOf(editingAd?.let { AdCurrency.fromCode(it.currency) } ?: AdCurrency.YER)
    }
    var governorate by remember(editingAd?.id) { mutableStateOf(editingAd?.governorate ?: "حضرموت") }
    var city by remember(editingAd?.id) { mutableStateOf(editingAd?.city ?: "المكلا") }
    var contactPhone by remember(editingAd?.id) { mutableStateOf(editingAd?.contactPhone.orEmpty()) }
    var linkToStore by remember(editingAd?.id) {
        mutableStateOf(editingAd?.storeId?.isNotBlank() == true || myStore != null)
    }
    var status by remember(editingAd?.id) { mutableStateOf(editingAd?.status ?: "ACTIVE") }
    var imageUris by remember(editingAd?.id) { mutableStateOf(editingAd?.imageUris.orEmpty()) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val merged = (imageUris + uris.map { uri ->
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {
                }
                uri.toString()
            }).distinct().take(5)
            imageUris = merged
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            JashPurpleSubTopBar(
                title = if (editingAd == null) "إضافة إعلان جديد" else "تعديل الإعلان",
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "مطلوب تسجيل الدخول بحساب Google لنشر الإعلانات",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Button(onClick = onRequireSignIn) {
                                Text("تسجيل الدخول الآن", color = PureWhite)
                            }
                        }
                    }
                }

                // Photos Picker (up to 5 photos via zero-permission Photo Picker)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "صور الإعلان (${imageUris.size} / 5)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                enabled = imageUris.size < 5,
                                modifier = Modifier.testTag("pick_ad_photos_button")
                            ) {
                                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("اختر صور")
                            }
                        }

                        if (imageUris.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                itemsIndexed(imageUris) { idx, uri ->
                                    Box(modifier = Modifier.size(92.dp)) {
                                        MarketplacePhoto(
                                            uri = uri,
                                            fallbackRes = fallbackDrawableForCategory(selectedCategory.id),
                                            contentDescription = "صورة الإعلان ${idx + 1}",
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        IconButton(
                                            onClick = {
                                                imageUris = imageUris.filterIndexed { i, _ -> i != idx }
                                            },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(JashRed)
                                        ) {
                                            Icon(
                                                Icons.Filled.Close,
                                                contentDescription = "إزالة الصورة",
                                                tint = PureWhite,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "يمكنك إضافة حتى ٥ صور واضحة للسلعة من جهازك.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; validationError = null },
                    label = { Text("عنوان الإعلان *") },
                    placeholder = { Text("مثال: تويوتا كامري 2022 نظيفة أو شقة تمليك في المكلا") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("post_ad_title_input")
                )

                Text(
                    text = "القسم والتصنيف",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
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
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = {
                            if (it.all { ch -> ch.isDigit() || ch == '.' }) {
                                priceText = it
                                validationError = null
                            }
                        },
                        label = { Text("السعر (اتركه 0 للاتفاق)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("post_ad_price_input")
                    )

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AdCurrency.entries.forEach { curr ->
                            val selected = selectedCurrency == curr
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCurrency = curr },
                                label = { Text(curr.symbolAr) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = PureWhite
                                )
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = { showLocationDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("الموقع: $governorate • $city", fontWeight = FontWeight.Bold)
                }

                OutlinedTextField(
                    value = contactPhone,
                    onValueChange = { contactPhone = it },
                    label = { Text("رقم التواصل (اختياري)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (myStore != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("نشر ضمن متجري: ${myStore.name}", fontWeight = FontWeight.Bold)
                                Text("سيظهر رابط متجرك في تفاصيل هذا الإعلان", style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(checked = linkToStore, onCheckedChange = { linkToStore = it })
                        }
                    }
                }

                if (editingAd != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("حالة الإعلان:", fontWeight = FontWeight.Bold)
                        FilterChip(
                            selected = status == "ACTIVE",
                            onClick = { status = "ACTIVE" },
                            label = { Text("متاح للبيع") }
                        )
                        FilterChip(
                            selected = status == "SOLD",
                            onClick = { status = "SOLD" },
                            label = { Text("تم البيع") }
                        )
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; validationError = null },
                    label = { Text("وصف الإعلان والتفاصيل *") },
                    placeholder = { Text("اكتب مواصفات السلعة، حالتها، وأي تفاصيل تهم المشتري (١٠ أحرف على الأقل)") },
                    minLines = 4,
                    maxLines = 8,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("post_ad_description_input")
                )

                validationError?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = JashRed)
                }

                Button(
                    onClick = {
                        if (!isAuthenticated) {
                            onRequireSignIn()
                            return@Button
                        }
                        val cleanTitle = title.trim()
                        val cleanDesc = description.trim()
                        val parsedPrice = priceText.trim().toDoubleOrNull() ?: 0.0
                        when {
                            cleanTitle.length < 4 -> validationError = "يرجى كتابة عنوان واضح من ٤ أحرف على الأقل"
                            cleanDesc.length < 10 -> validationError = "يرجى كتابة وصف مفصل من ١٠ أحرف على الأقل"
                            else -> {
                                onSubmitAd(
                                    editingAd?.id,
                                    cleanTitle,
                                    cleanDesc,
                                    selectedCategory.id,
                                    parsedPrice,
                                    selectedCurrency.code,
                                    governorate,
                                    city,
                                    contactPhone,
                                    linkToStore && myStore != null,
                                    imageUris,
                                    status
                                )
                            }
                        }
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("submit_ad_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = PureWhite
                    )
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = PureWhite, strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = if (editingAd == null) "نشر الإعلان الآن" else "حفظ تعديلات الإعلان",
                            style = MaterialTheme.typography.titleMedium,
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
            onConfirm = { gov, c ->
                governorate = gov
                city = c
                showLocationDialog = false
            }
        )
    }
}
