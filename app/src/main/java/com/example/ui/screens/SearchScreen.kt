package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AdListing
import com.example.model.AdSortOption
import com.example.model.MarketplaceCategory
import com.example.model.Product
import com.example.model.YemenLocations
import com.example.ui.JashUiState
import com.example.ui.MarketplaceUiState
import com.example.ui.components.AdListingCard
import com.example.ui.components.JashLuxuryProductCard
import com.example.ui.components.JashPurpleSubTopBar
import com.example.ui.components.LocationPickerDialog
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.JashPurple
import com.example.ui.theme.PureWhite

@Composable
fun SearchScreen(
    marketplaceState: MarketplaceUiState,
    storeState: JashUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (MarketplaceCategory) -> Unit,
    onSelectSort: (AdSortOption) -> Unit,
    onSelectLocation: (governorate: String, city: String) -> Unit,
    onAdClick: (AdListing) -> Unit,
    onToggleFavoriteAd: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleFavoriteProduct: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val quickTags = remember { listOf("ساعة", "سماعات", "هاتف", "هايلوكس", "فيلا", "عطر") }
    var showLocationDialog by remember { mutableStateOf(false) }

    val matchingProducts = remember(storeState.allProducts, marketplaceState.filter.searchQuery) {
        val q = marketplaceState.filter.searchQuery.trim()
        if (q.isEmpty()) storeState.allProducts
        else storeState.allProducts.filter {
            it.nameAr.contains(q, true) ||
                it.subtitleAr.contains(q, true) ||
                it.category.titleAr.contains(q, true)
        }
    }

    val availableCategories = remember(marketplaceState.disabledCategoryIds) {
        MarketplaceCategory.entries.filter {
            it == MarketplaceCategory.ALL || it.id !in marketplaceState.disabledCategoryIds
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            JashPurpleSubTopBar(title = "البحث والتصفية", onBack = onBack)
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            val columns = if (maxWidth >= 840.dp) 3 else 2
            val adRows = remember(marketplaceState.filteredAds, columns) {
                marketplaceState.filteredAds.chunked(columns)
            }
            val prodRows = remember(matchingProducts, columns) {
                matchingProducts.chunked(columns)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 980.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "search_input_box") {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = marketplaceState.filter.searchQuery,
                            onValueChange = onQueryChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            placeholder = {
                                Text("ابحث عن سيارة، عقار، هاتف، خدمة أو منتج...")
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            trailingIcon = {
                                if (marketplaceState.filter.searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onQueryChange("") },
                                        modifier = Modifier.testTag("clear_search_button")
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = "مسح")
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { showLocationDialog = true },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    if (marketplaceState.filter.governorate == YemenLocations.ALL_GOV) "كل المحافظات"
                                    else "${marketplaceState.filter.governorate} • ${marketplaceState.filter.city}"
                                )
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(quickTags) { tag ->
                                    Surface(
                                        onClick = { onQueryChange(tag) },
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "search_categories") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(availableCategories, key = { it.id }) { category ->
                            val selected = marketplaceState.filter.category == category
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(category) },
                                label = {
                                    Text(
                                        text = category.titleAr,
                                        color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        }
                    }
                }

                item(key = "search_sort") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(AdSortOption.entries) { option ->
                            val selected = marketplaceState.filter.sortOption == option
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectSort(option) },
                                label = {
                                    Text(
                                        text = option.labelAr,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        }
                    }
                }

                item(key = "ads_results_header") {
                    SectionHeaderRow(
                        title = "إعلانات السوق (${marketplaceState.filteredAds.size})",
                        subtitle = "النتائج المطابقة للفلاتر الحالية",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                if (adRows.isEmpty()) {
                    item(key = "empty_ads_search") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SearchOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "لا توجد إعلانات مطابقة لبحثك",
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            TextButton(
                                onClick = {
                                    onQueryChange("")
                                    onSelectCategory(MarketplaceCategory.ALL)
                                    onSelectLocation(YemenLocations.ALL_GOV, YemenLocations.ALL_CITIES)
                                }
                            ) {
                                Text("إعادة ضبط جميع الفلاتر")
                            }
                        }
                    }
                } else {
                    items(adRows, key = { row -> "s_ad_" + row.joinToString("_") { it.id } }) { rowAds ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowAds.forEach { ad ->
                                AdListingCard(
                                    ad = ad,
                                    isFavorite = marketplaceState.favoriteAdIds.contains(ad.id),
                                    onClick = { onAdClick(ad) },
                                    onToggleFavorite = { onToggleFavoriteAd(ad.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowAds.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (matchingProducts.isNotEmpty()) {
                    item(key = "store_products_search_header") {
                        SectionHeaderRow(
                            title = "منتجات متجر جياش الرسمي (${matchingProducts.size})",
                            subtitle = "جاهزة للطلب المباشر عبر السلة",
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    items(prodRows, key = { row -> "s_prod_" + row.joinToString("_") { it.id } }) { rowProducts ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowProducts.forEach { product ->
                                JashLuxuryProductCard(
                                    product = product,
                                    isFavorite = storeState.favoriteIds.contains(product.id),
                                    onClick = { onProductClick(product) },
                                    onToggleFavorite = { onToggleFavoriteProduct(product.id) },
                                    onAddToCart = { onAddToCart(product) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowProducts.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLocationDialog) {
        LocationPickerDialog(
            selectedGovernorate = marketplaceState.filter.governorate,
            selectedCity = marketplaceState.filter.city,
            includeAllOption = true,
            onDismiss = { showLocationDialog = false },
            onConfirm = { gov, city ->
                onSelectLocation(gov, city)
                showLocationDialog = false
            }
        )
    }
}
