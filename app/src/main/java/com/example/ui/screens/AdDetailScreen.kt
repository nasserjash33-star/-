package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.example.model.AdListing
import com.example.model.fallbackDrawableForCategory
import com.example.model.formatPriceWithCurrency
import com.example.ui.components.AdListingCard
import com.example.ui.components.JashPurpleSubTopBar
import com.example.ui.components.MarketplacePhoto
import com.example.ui.components.ReportOrSupportDialog
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.JashPurple
import com.example.ui.theme.JashRed
import com.example.ui.theme.JashRedBright
import com.example.ui.theme.PureWhite

@Composable
fun AdDetailScreen(
    ad: AdListing,
    similarAds: List<AdListing>,
    favoriteAdIds: Set<String>,
    currentUserId: String,
    isAuthenticated: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenSimilarAd: (AdListing) -> Unit,
    onOpenStore: (String) -> Unit,
    onEditAd: (AdListing) -> Unit,
    onDeleteAd: (String) -> Unit,
    onStartChat: (otherUserId: String, otherName: String, adId: String, adTitle: String, initialMsg: String) -> Unit,
    onSubmitReport: (targetType: String, targetId: String, targetTitle: String, reason: String, onDone: () -> Unit) -> Unit,
    onRequireSignIn: () -> Unit
) {
    val context = LocalContext.current
    val isOwner = isAuthenticated && currentUserId == ad.userId
    val isFavorite = favoriteAdIds.contains(ad.id)
    val fallbackRes = ad.localDrawableRes ?: fallbackDrawableForCategory(ad.categoryId)
    val galleryItems = remember(ad.id, ad.imageUris) {
        if (ad.imageUris.isNotEmpty()) ad.imageUris else listOf("")
    }
    val pagerState = rememberPagerState(pageCount = { galleryItems.size })

    var showReportDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            JashPurpleSubTopBar(
                title = ad.category.titleAr,
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = {
                            if (!isAuthenticated) onRequireSignIn()
                            else showReportDialog = true
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Flag,
                            contentDescription = "إبلاغ عن الإعلان",
                            tint = PureWhite
                        )
                    }
                    IconButton(
                        onClick = { onToggleFavorite(ad.id) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "حفظ الإعلان",
                            tint = if (isFavorite) JashRedBright else PureWhite
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (!isOwner) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (ad.contactPhone.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL).apply {
                                            data = Uri.parse("tel:${ad.contactPhone}")
                                        }
                                        context.startActivity(intent)
                                    },
                                    modifier = Modifier
                                        .height(50.dp)
                                        .testTag("ad_call_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.2.dp, JashPurple)
                                ) {
                                    Icon(
                                        Icons.Filled.Call,
                                        contentDescription = "اتصال",
                                        tint = JashPurple
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("اتصال", color = JashPurple, fontWeight = FontWeight.Bold)
                                }
                            }

                            Button(
                                onClick = {
                                    if (!isAuthenticated) {
                                        onRequireSignIn()
                                    } else {
                                        onStartChat(
                                            ad.userId,
                                            ad.ownerName,
                                            ad.id,
                                            ad.title,
                                            "السلام عليكم، أستفسر عن إعلانك: ${ad.title}"
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("ad_chat_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = JashPurple,
                                    contentColor = PureWhite
                                )
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("مراسلة المعلن", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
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
                    .widthIn(max = 840.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Multi-photo Gallery
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp)
                        .background(PureWhite)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        MarketplacePhoto(
                            uri = galleryItems[page].takeIf { it.isNotBlank() },
                            fallbackRes = fallbackRes,
                            contentDescription = ad.title,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (galleryItems.size > 1) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            repeat(galleryItems.size) { index ->
                                Box(
                                    modifier = Modifier
                                        .size(if (pagerState.currentPage == index) 9.dp else 7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (pagerState.currentPage == index) JashPurple
                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                        )
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = ad.category.titleAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        if (ad.featured) {
                            Surface(
                                color = JashPurple,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "إعلان مميز",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = ad.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = formatPriceWithCurrency(ad.price, ad.currency),
                        style = MaterialTheme.typography.headlineMedium,
                        color = JashPurple,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${ad.governorate} • ${ad.city}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (isOwner) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onEditAd(ad) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تعديل الإعلان")
                            }
                            OutlinedButton(
                                onClick = { onDeleteAd(ad.id) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, JashRed)
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = JashRed, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("حذف", color = JashRed)
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                            .then(
                                if (ad.storeId.isNotBlank()) Modifier.clickable { onOpenStore(ad.storeId) }
                                else Modifier
                            ),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (ad.storeId.isNotBlank()) Icons.Filled.Storefront else Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = JashPurple
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ad.storeName.ifBlank { ad.ownerName },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (ad.storeId.isNotBlank()) "متجر إلكتروني • اضغط لعرض صفحة المتجر" else "معلن في منصة جياش",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "وصف وتفاصيل الإعلان",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = ad.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (similarAds.isNotEmpty()) {
                    SectionHeaderRow(
                        title = "إعلانات مشابهة",
                        subtitle = "من نفس القسم في جياش",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(similarAds, key = { "sim_${it.id}" }) { simAd ->
                            AdListingCard(
                                ad = simAd,
                                isFavorite = favoriteAdIds.contains(simAd.id),
                                onClick = { onOpenSimilarAd(simAd) },
                                onToggleFavorite = { onToggleFavorite(simAd.id) },
                                modifier = Modifier.width(196.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        ReportOrSupportDialog(
            title = "الإبلاغ عن هذا الإعلان",
            hint = "اذكر سبب البلاغ ليتم مراجعته من الإدارة",
            onDismiss = { showReportDialog = false },
            onSubmit = { reason ->
                onSubmitReport("AD", ad.id, ad.title, reason) {
                    showReportDialog = false
                }
            }
        )
    }
}
