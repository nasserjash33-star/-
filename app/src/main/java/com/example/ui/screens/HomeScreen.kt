package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AdListing
import com.example.model.MarketplaceCategory
import com.example.model.Product
import com.example.model.StoreProfile
import com.example.model.YemenLocations
import com.example.model.fallbackDrawableForCategory
import com.example.ui.JashUiState
import com.example.ui.MarketplaceUiState
import com.example.ui.components.AdListingCard
import com.example.ui.components.FeaturedAdCard
import com.example.ui.components.JashLuxuryProductCard
import com.example.ui.components.JashReferenceOfferCard
import com.example.ui.components.LocationPickerDialog
import com.example.ui.components.MarketplacePhoto
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.categoryIcon
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.HeroPurpleGradient
import com.example.ui.theme.JashGold
import com.example.ui.theme.JashIndigoDark
import com.example.ui.theme.JashPurple
import com.example.ui.theme.JashRed
import com.example.ui.theme.JashStockGreen
import com.example.ui.theme.PastelCream
import com.example.ui.theme.PastelCyan
import com.example.ui.theme.PastelLavender
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PastelSky
import com.example.ui.theme.PastelSlate
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleCardBorderBrush
import com.example.ui.theme.SearchBarSurface
import com.example.ui.theme.SoftBorderLavender
import com.example.ui.theme.SoftGreenTint
import com.example.ui.theme.SoftLavenderSurface

private data class HomeStoreCategory(
    val title: String,
    @DrawableRes val imageRes: Int,
    val bgTint: Color,
    val category: MarketplaceCategory
)

@Composable
fun HomeScreen(
    marketplaceState: MarketplaceUiState,
    storeState: JashUiState,
    columns: Int = 2,
    onOpenSearch: () -> Unit,
    onOpenCategories: () -> Unit,
    onSelectLocation: (governorate: String, city: String) -> Unit,
    onSelectCategory: (MarketplaceCategory) -> Unit,
    onAdClick: (AdListing) -> Unit,
    onToggleFavoriteAd: (String) -> Unit,
    onOpenStores: () -> Unit,
    onStoreClick: (StoreProfile) -> Unit,
    onPostAdClick: () -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleFavoriteProduct: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onOpenOffersSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLocationDialog by remember { mutableStateOf(false) }

    val availableCategories = remember(marketplaceState.disabledCategoryIds) {
        MarketplaceCategory.entries.filter {
            it == MarketplaceCategory.ALL || it.id !in marketplaceState.disabledCategoryIds
        }
    }

    val homeStoreCategories = remember {
        listOf(
            HomeStoreCategory("إلكترونيات", R.drawable.img_cat_headphones, PastelCream, MarketplaceCategory.ELECTRONICS),
            HomeStoreCategory("ملابس", R.drawable.img_cat_polo, PastelCyan, MarketplaceCategory.GENERAL),
            HomeStoreCategory("أدوات منزلية", R.drawable.img_cat_appliances, PastelSlate, MarketplaceCategory.FURNITURE),
            HomeStoreCategory("هواتف", R.drawable.img_prod_smartphone, PastelSky, MarketplaceCategory.PHONES)
        )
    }

    val topThreeOffers = remember(storeState.offerProducts) {
        storeState.offerProducts.take(3)
    }

    val adRows = remember(marketplaceState.filteredAds, columns) {
        marketplaceState.filteredAds.chunked(columns)
    }
    val productRows = remember(storeState.allProducts, columns) {
        storeState.allProducts.take(4).chunked(columns)
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Rounded Pill Search Bar matching Reference Frame 1
            item(key = "home_search_pill") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 6.dp)
                ) {
                    Surface(
                        onClick = onOpenSearch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("home_search_bar"),
                        shape = RoundedCornerShape(28.dp),
                        color = SearchBarSurface
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "ابحث عن منتج ...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "بحث",
                                tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // 2. Royal Purple Hero Banner with Gold Title, Yellow CTA & Cart Illustration
            item(key = "home_hero_banner") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(HeroPurpleGradient)
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1.15f),
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "مرحبا بكم في",
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            )
                            Text(
                                text = "JASH.COM",
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = JashGold,
                                    letterSpacing = 0.5.sp
                                )
                            )
                            Text(
                                text = "تسوق أذكي .. لحياة أجمل",
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PureWhite.copy(alpha = 0.95f)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Surface(
                                onClick = onOpenOffersSearch,
                                color = JashGold,
                                contentColor = JashIndigoDark,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("hero_shop_now_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "تسوق الآن",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = JashIndigoDark,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = JashIndigoDark,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Image(
                            painter = painterResource(id = R.drawable.img_hero_cart_bags),
                            contentDescription = "سلة التسوق جياش",
                            modifier = Modifier
                                .weight(0.95f)
                                .height(126.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }

            // 3. 4-Icon Service Trust Strip matching Frame 1
            item(key = "home_trust_strip") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrustFeatureTile(
                        title = "دعم فني\n24/7",
                        icon = Icons.Filled.HeadsetMic,
                        badgeBg = PastelLavender,
                        iconTint = Color(0xFF38218C),
                        modifier = Modifier.weight(1f)
                    )
                    TrustFeatureTile(
                        title = "شحن سريع\nلكل اليمن",
                        icon = Icons.Filled.LocalShipping,
                        badgeBg = PastelPeach,
                        iconTint = Color(0xFFD94618),
                        modifier = Modifier.weight(1f)
                    )
                    TrustFeatureTile(
                        title = "دفع آمن\n100%",
                        icon = Icons.Filled.VerifiedUser,
                        badgeBg = SoftGreenTint,
                        iconTint = JashStockGreen,
                        modifier = Modifier.weight(1f)
                    )
                    TrustFeatureTile(
                        title = "أفضل\nالأسعار",
                        icon = Icons.Filled.LocalOffer,
                        badgeBg = PastelPink,
                        iconTint = Color(0xFFC7247E),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. Centered Divider Header "─── أقسام المتجر ───" + 4 Pastel Category Cards
            item(key = "home_store_categories") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenCategories),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = 1.dp,
                            color = SoftBorderLavender
                        )
                        Text(
                            text = "أقسام المتجر",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = 1.dp,
                            color = SoftBorderLavender
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        homeStoreCategories.forEach { cat ->
                            Surface(
                                onClick = {
                                    onSelectCategory(cat.category)
                                    onOpenCategories()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(106.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = cat.bgTint,
                                border = BorderStroke(0.8.dp, SoftBorderLavender)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Image(
                                        painter = painterResource(id = cat.imageRes),
                                        contentDescription = cat.title,
                                        modifier = Modifier
                                            .size(62.dp)
                                            .padding(top = 4.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                    Text(
                                        text = cat.title,
                                        style = TextStyle(
                                            fontFamily = CairoFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = JashIndigoDark
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Soft Lavender Container "عروض خاصة 🔥" with 3 Crisp White Offer Cards
            if (topThreeOffers.isNotEmpty()) {
                item(key = "home_special_offers_box") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = SoftLavenderSurface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "عروض خاصة \uD83D\uDD25",
                                style = MaterialTheme.typography.titleMedium,
                                color = JashIndigoDark,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                topThreeOffers.forEach { product ->
                                    JashReferenceOfferCard(
                                        product = product,
                                        onClick = { onProductClick(product) },
                                        onAddToCart = { onAddToCart(product) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat((3 - topThreeOffers.size).coerceAtLeast(0)) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // 6. Below-the-Fold Yemen Marketplace Location Bar & Quick Actions
            item(key = "home_marketplace_controls") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { showLocationDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("home_location_chip"),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = JashRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                val locLabel = if (marketplaceState.filter.governorate == YemenLocations.ALL_GOV) {
                                    "الموقع: كل المحافظات"
                                } else {
                                    "${marketplaceState.filter.governorate} • ${marketplaceState.filter.city}"
                                }
                                Text(
                                    text = locLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.ExpandMore,
                                contentDescription = "تغيير الموقع",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenStores,
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("home_stores_cta"),
                        shape = RoundedCornerShape(12.dp),
                        color = JashPurple,
                        contentColor = PureWhite
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Filled.Storefront, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                            Text("المتاجر", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    Surface(
                        onClick = onPostAdClick,
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("home_post_ad_cta"),
                        shape = RoundedCornerShape(12.dp),
                        color = JashRed,
                        contentColor = PureWhite
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Filled.AddCircleOutline, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                            Text("أضف إعلان", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 7. Marketplace Categories Strip (Cars, Real Estate, Electronics, Phones, Furniture, Jobs...)
            item(key = "home_categories") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeaderRow(
                        title = "تصنيفات الإعلانات",
                        subtitle = "السيارات، العقارات، الهواتف والأجهزة",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(availableCategories, key = { it.id }) { category ->
                            val selected = marketplaceState.filter.category == category
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(category) },
                                modifier = Modifier.testTag("home_cat_${category.id}"),
                                leadingIcon = {
                                    Icon(
                                        imageVector = categoryIcon(category),
                                        contentDescription = null,
                                        tint = if (selected) PureWhite else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = category.titleAr,
                                        color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = JashPurple,
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outline,
                                    selectedBorderColor = JashPurple
                                )
                            )
                        }
                    }
                }
            }

            // 8. Featured Ads Carousel
            if (marketplaceState.featuredAds.isNotEmpty() &&
                marketplaceState.filter.category == MarketplaceCategory.ALL
            ) {
                item(key = "featured_ads_header") {
                    SectionHeaderRow(
                        title = "الإعلانات المميزة",
                        subtitle = "سيارات وعقارات ومنتجات مختارة وموثقة",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                item(key = "featured_ads_row") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(marketplaceState.featuredAds, key = { "feat_${it.id}" }) { ad ->
                            FeaturedAdCard(
                                ad = ad,
                                onClick = { onAdClick(ad) }
                            )
                        }
                    }
                }
            }

            // 9. Verified Stores Strip
            item(key = "stores_strip_header") {
                SectionHeaderRow(
                    title = "المتاجر الإلكترونية",
                    subtitle = "تسوّق مباشرة من متاجر جياش الموثقة",
                    actionLabel = "كل المتاجر",
                    onActionClick = onOpenStores,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item(key = "stores_strip_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(marketplaceState.stores, key = { "home_store_${it.id}" }) { store ->
                        val storeFallback = store.localDrawableRes ?: fallbackDrawableForCategory(store.categoryId)
                        Surface(
                            onClick = { onStoreClick(store) },
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = if (store.verified) BorderStroke(1.dp, PurpleCardBorderBrush) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.width(232.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MarketplacePhoto(
                                    uri = store.logoUri.takeIf { it.isNotBlank() },
                                    fallbackRes = storeFallback,
                                    contentDescription = store.name,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(0.9.dp, PurpleCardBorderBrush, RoundedCornerShape(12.dp))
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = store.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (store.verified) {
                                            Icon(
                                                imageVector = Icons.Filled.Verified,
                                                contentDescription = "متجر موثق",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = store.tagline,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${store.governorate} • ${store.city}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 10. Recent Ads Grid
            item(key = "recent_ads_header") {
                val catLabel = if (marketplaceState.filter.category == MarketplaceCategory.ALL) {
                    "الإعلانات الحديثة"
                } else {
                    "إعلانات ${marketplaceState.filter.category.titleAr}"
                }
                SectionHeaderRow(
                    title = catLabel,
                    subtitle = "${marketplaceState.filteredAds.size} إعلاناً متاحاً",
                    actionLabel = "بحث متقدم",
                    onActionClick = onOpenSearch,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (adRows.isEmpty()) {
                item(key = "empty_ads_hint") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "لا توجد إعلانات مطابقة لهذا القسم أو الموقع حالياً",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "كن أول من يضيف إعلاناً أو اختر كل المحافظات",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(adRows, key = { row -> "adrow_" + row.joinToString("_") { it.id } }) { rowAds ->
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

            // 11. Official JASH Store Bestsellers
            item(key = "official_catalog_header") {
                SectionHeaderRow(
                    title = "الأكثر مبيعاً في متجر جياش",
                    subtitle = "منتجات أصلية جاهزة للإضافة إلى السلة",
                    actionLabel = "كل المنتجات",
                    onActionClick = onOpenOffersSearch,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            items(productRows, key = { row -> "prodrow_" + row.joinToString("_") { it.id } }) { rowProducts ->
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

@Composable
private fun TrustFeatureTile(
    title: String,
    icon: ImageVector,
    badgeBg: Color,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = CairoFontFamily,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
