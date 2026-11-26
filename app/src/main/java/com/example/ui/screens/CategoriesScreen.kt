package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.MarketplaceCategory
import com.example.ui.components.JashPurpleSubTopBar
import com.example.ui.theme.PastelCyan
import com.example.ui.theme.PastelLavender
import com.example.ui.theme.PastelPeach
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PastelSky
import com.example.ui.theme.PastelSlate
import com.example.ui.theme.PureWhite

private data class CategoryTileData(
    val id: String,
    val title: String,
    @DrawableRes val imageRes: Int,
    val cardTint: Color,
    val targetCategory: MarketplaceCategory?,
    val searchQueryHint: String? = null,
    val isStoresShortcut: Boolean = false
)

@Composable
fun CategoriesScreen(
    onBack: () -> Unit,
    onOpenSearch: (MarketplaceCategory?, String?) -> Unit,
    onOpenStores: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryTiles = remember {
        listOf(
            CategoryTileData(
                id = "cat_electronics",
                title = "إلكترونيات",
                imageRes = R.drawable.img_cat_laptop,
                cardTint = PastelSlate,
                targetCategory = MarketplaceCategory.ELECTRONICS
            ),
            CategoryTileData(
                id = "cat_clothes",
                title = "ملابس",
                imageRes = R.drawable.img_cat_polo,
                cardTint = PastelCyan,
                targetCategory = MarketplaceCategory.GENERAL,
                searchQueryHint = "ملابس"
            ),
            CategoryTileData(
                id = "cat_appliances",
                title = "أدوات منزلية",
                imageRes = R.drawable.img_cat_appliances,
                cardTint = PastelSlate,
                targetCategory = MarketplaceCategory.FURNITURE
            ),
            CategoryTileData(
                id = "cat_phones",
                title = "هواتف",
                imageRes = R.drawable.img_prod_smartphone,
                cardTint = PastelSky,
                targetCategory = MarketplaceCategory.PHONES
            ),
            CategoryTileData(
                id = "cat_kids",
                title = "ألعاب أطفال",
                imageRes = R.drawable.img_cat_teddy,
                cardTint = PastelPeach.copy(alpha = 0.55f),
                targetCategory = MarketplaceCategory.GENERAL,
                searchQueryHint = "ألعاب"
            ),
            CategoryTileData(
                id = "cat_cosmetics",
                title = "مستحضرات تجميل",
                imageRes = R.drawable.img_cat_cosmetics,
                cardTint = PastelPink.copy(alpha = 0.55f),
                targetCategory = MarketplaceCategory.GENERAL,
                searchQueryHint = "عطر"
            ),
            CategoryTileData(
                id = "cat_cars",
                title = "السيارات والمركبات",
                imageRes = R.drawable.img_prod_sunglasses,
                cardTint = PastelSky,
                targetCategory = MarketplaceCategory.CARS
            ),
            CategoryTileData(
                id = "cat_real_estate",
                title = "العقارات والأراضي",
                imageRes = R.drawable.img_prod_giftbox,
                cardTint = PastelLavender.copy(alpha = 0.65f),
                targetCategory = MarketplaceCategory.REAL_ESTATE
            ),
            CategoryTileData(
                id = "cat_watches",
                title = "ساعات وإكسسوارات",
                imageRes = R.drawable.img_prod_smartwatch,
                cardTint = PastelSlate,
                targetCategory = MarketplaceCategory.ALL,
                searchQueryHint = "ساعة"
            ),
            CategoryTileData(
                id = "cat_stores",
                title = "المتاجر الإلكترونية",
                imageRes = R.drawable.img_hero_cart_bags,
                cardTint = PastelLavender.copy(alpha = 0.65f),
                targetCategory = null,
                isStoresShortcut = true
            )
        )
    }

    val rows = remember(categoryTiles) { categoryTiles.chunked(2) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            JashPurpleSubTopBar(
                title = "الأقسام",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { onOpenSearch(MarketplaceCategory.ALL, "") },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("categories_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "بحث",
                            tint = PureWhite
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 920.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(rows, key = { row -> row.joinToString("_") { it.id } }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        pair.forEach { item ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(166.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        if (item.isStoresShortcut) {
                                            onOpenStores()
                                        } else {
                                            onOpenSearch(item.targetCategory, item.searchQueryHint)
                                        }
                                    }
                                    .testTag("category_grid_${item.id}"),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                shadowElevation = 1.dp
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(item.cardTint.copy(alpha = 0.45f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(id = item.imageRes),
                                            contentDescription = item.title,
                                            modifier = Modifier
                                                .size(92.dp)
                                                .padding(4.dp),
                                            contentScale = ContentScale.Fit
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
