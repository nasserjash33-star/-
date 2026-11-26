package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AdListing
import com.example.model.Product
import com.example.ui.components.AdListingCard
import com.example.ui.components.JashPurpleSubTopBar
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.formatSar
import com.example.ui.theme.JashPurple
import com.example.ui.theme.JashRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBorderLavender

@Composable
fun FavoritesScreen(
    favoriteAds: List<AdListing>,
    favoriteProducts: List<Product>,
    onBack: () -> Unit,
    onAdClick: (AdListing) -> Unit,
    onRemoveFavoriteAd: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onRemoveFavoriteProduct: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onBrowseStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            JashPurpleSubTopBar(
                title = "المفضلة",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        if (favoriteAds.isEmpty() && favoriteProducts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.FavoriteBorder,
                    contentDescription = null,
                    tint = JashPurple.copy(alpha = 0.65f),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "قائمة المفضلة فارغة",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "احفظ الإعلانات والمنتجات التي نالت إعجابك في متجر جياش لتعود إليها بسهولة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onBrowseStore,
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JashPurple,
                        contentColor = PureWhite
                    )
                ) {
                    Text("استكشف منتجات JASH.COM", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (favoriteProducts.isNotEmpty()) {
                    item {
                        SectionHeaderRow(
                            title = "منتجات متجر جياش (${favoriteProducts.size})",
                            subtitle = "جاهزة للإضافة إلى سلة المشتريات"
                        )
                    }
                    items(favoriteProducts, key = { "fav_prod_${it.id}" }) { product ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.9.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onProductClick(product) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = product.imageRes),
                                    contentDescription = product.nameAr,
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(PureWhite)
                                        .border(0.8.dp, SoftBorderLavender, RoundedCornerShape(14.dp))
                                        .padding(6.dp),
                                    contentScale = ContentScale.Fit
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = product.nameAr,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = formatSar(product.priceSar),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = JashPurple,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = { onAddToCart(product) },
                                            modifier = Modifier.height(38.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = JashPurple,
                                                contentColor = PureWhite
                                            )
                                        ) {
                                            Icon(Icons.Outlined.AddShoppingCart, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("أضف للسلة", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        }

                                        IconButton(
                                            onClick = { onRemoveFavoriteProduct(product.id) },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("remove_fav_${product.id}")
                                        ) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف", tint = JashRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (favoriteAds.isNotEmpty()) {
                    item {
                        SectionHeaderRow(
                            title = "الإعلانات المحفوظة (${favoriteAds.size})",
                            subtitle = "إعلانات قمت بحفظها للمتابعة"
                        )
                    }
                    items(favoriteAds, key = { "fav_ad_${it.id}" }) { ad ->
                        AdListingCard(
                            ad = ad,
                            isFavorite = true,
                            onClick = { onAdClick(ad) },
                            onToggleFavorite = { onRemoveFavoriteAd(ad.id) }
                        )
                    }
                }
            }
        }
    }
}
