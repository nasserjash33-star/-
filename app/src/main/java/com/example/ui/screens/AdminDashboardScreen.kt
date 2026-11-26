package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AdListing
import com.example.model.MarketplaceCategory
import com.example.model.PublicUser
import com.example.model.ReportDoc
import com.example.model.StoreProfile
import com.example.model.formatPriceWithCurrency
import com.example.ui.MarketplaceUiState
import com.example.ui.components.JashPurpleSubTopBar
import com.example.ui.theme.JashGold
import com.example.ui.theme.JashRed

@Composable
fun AdminDashboardScreen(
    uiState: MarketplaceUiState,
    onBack: () -> Unit,
    onToggleFeaturedAd: (AdListing) -> Unit,
    onSetAdStatus: (AdListing, String) -> Unit,
    onDeleteAd: (String) -> Unit,
    onToggleVerifyStore: (StoreProfile) -> Unit,
    onToggleSuspendStore: (StoreProfile) -> Unit,
    onToggleBanUser: (PublicUser) -> Unit,
    onResolveReport: (reportId: String, status: String) -> Unit,
    onToggleCategory: (MarketplaceCategory, currentlyActive: Boolean, order: Long) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("الإعلانات", "المتاجر", "المستخدمون", "البلاغات", "الأقسام")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                JashPurpleSubTopBar(
                    title = "لوحة تحكم الإدارة",
                    onBack = onBack
                )
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    edgePadding = 12.dp
                ) {
                    tabs.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(label, fontWeight = FontWeight.Bold) }
                        )
                    }
                }
            }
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminStatChip("إعلانات", uiState.adminAllAds.size, Modifier.weight(1f))
                    AdminStatChip("متاجر", uiState.adminAllStores.size, Modifier.weight(1f))
                    AdminStatChip("مستخدمون", uiState.adminAllUsers.size, Modifier.weight(1f))
                    AdminStatChip("بلاغات", uiState.adminAllReports.count { it.status == "PENDING" }, Modifier.weight(1f))
                }
            }

            when (selectedTab) {
                0 -> {
                    items(uiState.adminAllAds, key = { "adm_ad_${it.id}" }) { ad ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(ad.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${ad.ownerName} • ${formatPriceWithCurrency(ad.price, ad.currency)} • الحالة: ${ad.status}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { onToggleFeaturedAd(ad) }) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = JashGold)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (ad.featured) "إلغاء التمييز" else "تمييز")
                                    }
                                    val nextStatus = if (ad.status == "HIDDEN") "ACTIVE" else "HIDDEN"
                                    OutlinedButton(onClick = { onSetAdStatus(ad, nextStatus) }) {
                                        Icon(Icons.Filled.VisibilityOff, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (ad.status == "HIDDEN") "إظهار" else "إخفاء")
                                    }
                                    IconButton(onClick = { onDeleteAd(ad.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف", tint = JashRed)
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    items(uiState.adminAllStores, key = { "adm_st_${it.id}" }) { store ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(store.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "المالك: ${store.ownerName} • ${store.governorate} • الحالة: ${store.status}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { onToggleVerifyStore(store) }) {
                                        Icon(Icons.Filled.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (store.verified) "إلغاء التوثيق" else "توثيق المتجر")
                                    }
                                    OutlinedButton(onClick = { onToggleSuspendStore(store) }) {
                                        Icon(Icons.Filled.Block, contentDescription = null, tint = JashRed)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (store.status == "ACTIVE") "تعليق" else "تفعيل")
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    items(uiState.adminAllUsers, key = { "adm_usr_${it.userId}" }) { usr ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(usr.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${usr.accountRole} • ${usr.governorate} • ${if (usr.banned) "محظور" else "نشط"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(onClick = { onToggleBanUser(usr) }) {
                                    Text(if (usr.banned) "فك الحظر" else "حظر", color = JashRed)
                                }
                            }
                        }
                    }
                }
                3 -> {
                    items(uiState.adminAllReports, key = { "adm_rep_${it.id}" }) { rep ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    "${rep.targetType}: ${rep.targetTitle} (${rep.status})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("المرسل: ${rep.reporterName}", style = MaterialTheme.typography.labelSmall)
                                Text(rep.reason, style = MaterialTheme.typography.bodyMedium)
                                if (rep.status == "PENDING") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { onResolveReport(rep.id, "RESOLVED") }) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("تمت المعالجة")
                                        }
                                        OutlinedButton(onClick = { onResolveReport(rep.id, "DISMISSED") }) {
                                            Text("رفض")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                4 -> {
                    items(MarketplaceCategory.listingCategories.withIndex().toList(), key = { it.value.id }) { (idx, cat) ->
                        val cfg = uiState.adminAllCategories.firstOrNull { it.id == cat.id }
                        val isActive = cfg?.active ?: true
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(cat.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(if (isActive) "مفعّل" else "معطّل", style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(
                                    checked = isActive,
                                    onCheckedChange = { onToggleCategory(cat, isActive, idx.toLong()) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatChip(label: String, count: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(count.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
