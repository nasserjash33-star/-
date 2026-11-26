package com.example.model

import androidx.annotation.DrawableRes

enum class ProductCategory(val titleAr: String) {
    ALL("الكل"),
    WATCHES("الساعات"),
    PERFUMES("العطور"),
    BAGS("الحقائب"),
    JEWELRY("المجوهرات"),
    ACCESSORIES("الإكسسوارات")
}

enum class SortOption(val labelAr: String) {
    FEATURED("الموصى به"),
    PRICE_LOW("الأقل سعراً"),
    PRICE_HIGH("الأعلى سعراً"),
    TOP_RATED("الأعلى تقييماً"),
    OFFERS_ONLY("العروض فقط")
}

data class Product(
    val id: String,
    val nameAr: String,
    val subtitleAr: String,
    val descriptionAr: String,
    val category: ProductCategory,
    val priceSar: Double,
    val originalPriceSar: Double? = null,
    val rating: Double,
    val reviewCount: Int,
    val isBestSeller: Boolean = false,
    val isFeaturedOffer: Boolean = false,
    val badgeAr: String? = null,
    val variants: List<String>,
    val specs: List<Pair<String, String>>,
    @DrawableRes val imageRes: Int
) {
    val discountPercent: Int?
        get() = originalPriceSar?.let { orig ->
            if (orig > priceSar) (((orig - priceSar) / orig) * 100).toInt() else null
        }
}
