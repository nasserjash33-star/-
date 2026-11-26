package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Product
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.JashIndigoDark
import com.example.ui.theme.JashMutedPurple
import com.example.ui.theme.JashPurple
import com.example.ui.theme.JashPurpleBright
import com.example.ui.theme.JashPurpleDeep
import com.example.ui.theme.JashRed
import com.example.ui.theme.JashRedBright
import com.example.ui.theme.JashStarAmber
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleCardBorderBrush
import com.example.ui.theme.PurpleSectionAccentBrush
import com.example.ui.theme.RedDiscountGradient
import com.example.ui.theme.SoftBorderLavender
import com.example.ui.theme.SoftPurpleContainer
import com.example.ui.theme.SoftRedTint
import java.text.NumberFormat
import java.util.Locale

fun formatSar(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }
    return "${nf.format(amount)} ر.س"
}

/**
 * Smiling Royal Purple Shopping Bag Logo matching the JASH.COM reference mockup.
 */
@Composable
fun JashBrandEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Top bag handle arch
        val handlePath = Path().apply {
            moveTo(w * 0.34f, h * 0.31f)
            cubicTo(
                w * 0.34f, h * 0.06f,
                w * 0.66f, h * 0.06f,
                w * 0.66f, h * 0.31f
            )
        }
        drawPath(
            path = handlePath,
            color = JashPurple,
            style = Stroke(width = w * 0.095f, cap = StrokeCap.Round)
        )

        // Tapered smiling purple shopping bag silhouette
        val bagPath = Path().apply {
            moveTo(w * 0.17f, h * 0.28f)
            lineTo(w * 0.83f, h * 0.28f)
            lineTo(w * 0.89f, h * 0.78f)
            quadraticTo(w * 0.90f, h * 0.93f, w * 0.75f, h * 0.93f)
            lineTo(w * 0.25f, h * 0.93f)
            quadraticTo(w * 0.10f, h * 0.93f, w * 0.11f, h * 0.78f)
            close()
        }
        drawPath(
            path = bagPath,
            brush = Brush.verticalGradient(
                colors = listOf(JashPurpleBright, JashPurple, JashPurpleDeep)
            )
        )

        // Two smiling eyes (handle eyelets)
        drawCircle(
            color = PureWhite,
            radius = w * 0.048f,
            center = Offset(w * 0.36f, h * 0.43f)
        )
        drawCircle(
            color = PureWhite,
            radius = w * 0.048f,
            center = Offset(w * 0.64f, h * 0.43f)
        )

        // Crisp white smile curve
        val smilePath = Path().apply {
            moveTo(w * 0.34f, h * 0.56f)
            quadraticTo(w * 0.50f, h * 0.76f, w * 0.66f, h * 0.56f)
        }
        drawPath(
            path = smilePath,
            color = PureWhite,
            style = Stroke(width = w * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun JashTopHeader(
    unreadNotificationsCount: Int,
    onOpenMenu: () -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onOpenMenu,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("header_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = "القائمة",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JashBrandEmblem(size = 42.dp)
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "JASH.COM",
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            letterSpacing = 0.5.sp,
                            color = MaterialTheme.colorScheme.secondary
                        ),
                        modifier = Modifier.testTag("brand_logo_title")
                    )
                    Text(
                        text = "جياش .. للتسوق الذكي",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("header_notifications_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadNotificationsCount > 0) {
                            Badge(
                                containerColor = JashRed,
                                contentColor = PureWhite
                            ) {
                                Text(
                                    text = unreadNotificationsCount.toString(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "الإشعارات",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(27.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun JashPurpleSubTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(JashPurple)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 6.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "رجوع",
                    tint = PureWhite
                )
            }

            if (title.isNotBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 52.dp)
                )
            }

            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                content = actions
            )
        }
    }
}

@Composable
fun JashBottomNavigationBar(
    currentRoute: String,
    cartCount: Int,
    onNavigate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets(0, 0, 0, 0)
        ) {
            val itemColors = NavigationBarItemDefaults.colors(
                selectedIconColor = JashPurple,
                selectedTextColor = JashPurple,
                indicatorColor = Color.Transparent,
                unselectedIconColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f),
                unselectedTextColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f)
            )

            NavigationBarItem(
                selected = currentRoute == "home",
                onClick = { onNavigate("home") },
                colors = itemColors,
                modifier = Modifier.testTag("nav_home"),
                icon = {
                    Icon(
                        imageVector = if (currentRoute == "home") Icons.Filled.Home else Icons.Outlined.Home,
                        contentDescription = "الرئيسية"
                    )
                },
                label = {
                    Text(
                        "الرئيسية",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (currentRoute == "home") FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            )

            NavigationBarItem(
                selected = currentRoute == "categories",
                onClick = { onNavigate("categories") },
                colors = itemColors,
                modifier = Modifier.testTag("nav_categories"),
                icon = {
                    Icon(
                        imageVector = if (currentRoute == "categories") Icons.Filled.GridView else Icons.Outlined.GridView,
                        contentDescription = "الأقسام"
                    )
                },
                label = {
                    Text(
                        "الأقسام",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (currentRoute == "categories") FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            )

            NavigationBarItem(
                selected = currentRoute == "cart",
                onClick = { onNavigate("cart") },
                colors = itemColors,
                modifier = Modifier.testTag("nav_cart"),
                icon = {
                    BadgedBox(
                        badge = {
                            if (cartCount > 0) {
                                Badge(containerColor = JashRed, contentColor = PureWhite) {
                                    Text(cartCount.toString(), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (currentRoute == "cart") Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart,
                            contentDescription = "السلة"
                        )
                    }
                },
                label = {
                    Text(
                        "السلة",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (currentRoute == "cart") FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            )

            NavigationBarItem(
                selected = currentRoute == "favorites",
                onClick = { onNavigate("favorites") },
                colors = itemColors,
                modifier = Modifier.testTag("nav_favorites"),
                icon = {
                    Icon(
                        imageVector = if (currentRoute == "favorites") Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "المفضلة"
                    )
                },
                label = {
                    Text(
                        "المفضلة",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (currentRoute == "favorites") FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            )

            NavigationBarItem(
                selected = currentRoute == "account",
                onClick = { onNavigate("account") },
                colors = itemColors,
                modifier = Modifier.testTag("nav_account"),
                icon = {
                    Icon(
                        imageVector = if (currentRoute == "account") Icons.Filled.Person else Icons.Outlined.Person,
                        contentDescription = "حسابي"
                    )
                },
                label = {
                    Text(
                        "حسابي",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (currentRoute == "account") FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            )
        }
    }
}

/**
 * Exact compact 3-column offer card from the Home reference screenshot ("عروض خاصة 🔥").
 */
@Composable
fun JashReferenceOfferCard(
    product: Product,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("offer_card_${product.id}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
            ) {
                Image(
                    painter = painterResource(id = product.imageRes),
                    contentDescription = product.nameAr,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 6.dp),
                    contentScale = ContentScale.Fit
                )
                product.discountPercent?.let { discount ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(50))
                            .background(RedDiscountGradient)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "خصم\n${discount}%",
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontSize = 9.sp,
                                lineHeight = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = formatSar(product.priceSar),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 1
                )
                product.originalPriceSar?.let { orig ->
                    Text(
                        text = formatSar(orig),
                        style = TextStyle(
                            fontFamily = CairoFontFamily,
                            fontSize = 9.sp,
                            textDecoration = TextDecoration.LineThrough,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        maxLines = 1
                    )
                }
            }

            Button(
                onClick = onAddToCart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .testTag("offer_add_${product.id}"),
                shape = RoundedCornerShape(9.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = JashPurple,
                    contentColor = PureWhite
                )
            ) {
                Text(
                    text = "أضف للسلة",
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.Outlined.AddShoppingCart,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
fun JashLuxuryProductCard(
    product: Product,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val heartTint by animateColorAsState(
        targetValue = if (isFavorite) JashRed else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(220),
        label = "favTint"
    )

    val cardBorderStroke = if (product.isFeaturedOffer || product.isBestSeller) {
        BorderStroke(1.1.dp, PurpleCardBorderBrush)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(16.dp),
        border = cardBorderStroke,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(PureWhite)
            ) {
                Image(
                    painter = painterResource(id = product.imageRes),
                    contentDescription = product.nameAr,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    contentScale = ContentScale.Fit
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    val discount = product.discountPercent
                    if (discount != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(RedDiscountGradient)
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "خصم $discount%",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (product.badgeAr != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(JashPurple)
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = product.badgeAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                            .border(0.8.dp, SoftBorderLavender, CircleShape)
                            .testTag("fav_button_${product.id}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                            tint = heartTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outline)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = JashStarAmber,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${product.rating}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• ${product.category.titleAr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = product.nameAr,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatSar(product.priceSar),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    if (product.originalPriceSar != null) {
                        Text(
                            text = formatSar(product.originalPriceSar),
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = onAddToCart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .testTag("add_cart_${product.id}"),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JashPurple,
                        contentColor = PureWhite
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "أضف للسلة",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun JashOfferHighlightCard(
    product: Product,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(280.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, PurpleCardBorderBrush),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PureWhite)
                    .border(0.9.dp, SoftBorderLavender, RoundedCornerShape(14.dp))
            ) {
                Image(
                    painter = painterResource(id = product.imageRes),
                    contentDescription = product.nameAr,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    contentScale = ContentScale.Fit
                )
                product.discountPercent?.let { discount ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(RedDiscountGradient)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "-$discount%",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    color = SoftRedTint,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.6.dp, JashRed.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = product.badgeAr ?: "عرض خاص",
                        style = MaterialTheme.typography.labelSmall,
                        color = JashRed,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = product.nameAr,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatSar(product.priceSar),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    product.originalPriceSar?.let { orig ->
                        Text(
                            text = formatSar(orig),
                            style = MaterialTheme.typography.labelSmall.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Button(
                    onClick = onAddToCart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JashPurple,
                        contentColor = PureWhite
                    )
                ) {
                    Text(
                        text = "أضف للسلة",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(22.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(PurpleSectionAccentBrush)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Surface(
                onClick = onActionClick,
                color = SoftPurpleContainer,
                shape = RoundedCornerShape(50),
                border = BorderStroke(0.8.dp, JashPurple.copy(alpha = 0.35f))
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = JashPurple,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
fun GoldAccentDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(PurpleCardBorderBrush)
    )
}
