package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.util.Locale

enum class MarketplaceCategory(val id: String, val titleAr: String) {
    ALL("ALL", "الكل"),
    CARS("CARS", "السيارات والمركبات"),
    REAL_ESTATE("REAL_ESTATE", "العقارات والأراضي"),
    ELECTRONICS("ELECTRONICS", "الأجهزة الإلكترونية"),
    PHONES("PHONES", "الهواتف"),
    FURNITURE("FURNITURE", "الأثاث"),
    JOBS("JOBS", "الوظائف"),
    SERVICES("SERVICES", "الخدمات"),
    GENERAL("GENERAL", "المنتجات المتنوعة");

    companion object {
        val listingCategories: List<MarketplaceCategory>
            get() = entries.filter { it != ALL }

        fun fromId(raw: String?): MarketplaceCategory =
            entries.firstOrNull { it.id == raw } ?: GENERAL
    }
}

enum class AdCurrency(val code: String, val symbolAr: String) {
    YER("YER", "ر.ي"),
    SAR("SAR", "ر.س"),
    USD("USD", "$");

    companion object {
        fun fromCode(raw: String?): AdCurrency =
            entries.firstOrNull { it.code == raw } ?: YER
    }
}

enum class AdSortOption(val labelAr: String) {
    NEWEST("الأحدث"),
    FEATURED("المميزة"),
    PRICE_LOW("الأقل سعراً"),
    PRICE_HIGH("الأعلى سعراً")
}

object YemenLocations {
    const val ALL_GOV = "كل المحافظات"
    const val ALL_CITIES = "كل المدن"

    val governorates: Map<String, List<String>> = linkedMapOf(
        ALL_GOV to listOf(ALL_CITIES),
        "حضرموت" to listOf(ALL_CITIES, "المكلا", "سيئون", "تريم", "الشحر", "القطن", "شبام"),
        "صنعاء" to listOf(ALL_CITIES, "أمانة العاصمة", "حدة", "شملان", "سعوان"),
        "عدن" to listOf(ALL_CITIES, "كريتر", "المنصورة", "الشيخ عثمان", "خور مكسر", "المعلا"),
        "تعز" to listOf(ALL_CITIES, "المدينة", "التربة", "المخا", "الحوبان"),
        "إب" to listOf(ALL_CITIES, "مدينة إب", "جبلة", "يريم", "القاعدة"),
        "مأرب" to listOf(ALL_CITIES, "مدينة مأرب", "الوادي"),
        "الحديدة" to listOf(ALL_CITIES, "الحديدة", "باجل", "زبيد"),
        "شبوة" to listOf(ALL_CITIES, "عتق", "بيحان"),
        "المهرة" to listOf(ALL_CITIES, "الغيضة", "شحن")
    )

    val selectableGovernorates: List<String> =
        governorates.keys.filter { it != ALL_GOV }

    fun citiesFor(governorate: String, includeAll: Boolean = true): List<String> {
        val list = governorates[governorate] ?: listOf(ALL_CITIES)
        return if (includeAll) list else list.filter { it != ALL_CITIES }
    }
}

fun formatPriceWithCurrency(price: Double, currencyCode: String): String {
    if (price <= 0.0) return "حسب الاتفاق"
    val nf = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }
    val curr = AdCurrency.fromCode(currencyCode)
    return "${nf.format(price)} ${curr.symbolAr}"
}

@DrawableRes
fun fallbackDrawableForCategory(categoryId: String): Int = when (categoryId) {
    MarketplaceCategory.CARS.id -> R.drawable.img_car_suv_1795289693178
    MarketplaceCategory.REAL_ESTATE.id -> R.drawable.img_villa_estate_1795289692816
    MarketplaceCategory.ELECTRONICS.id -> R.drawable.img_prod_sunglasses
    MarketplaceCategory.PHONES.id -> R.drawable.img_prod_pen
    MarketplaceCategory.FURNITURE.id -> R.drawable.img_prod_bag
    MarketplaceCategory.JOBS.id -> R.drawable.img_prod_pen
    MarketplaceCategory.SERVICES.id -> R.drawable.img_prod_scarf
    else -> R.drawable.img_prod_perfume
}

@Keep
@IgnoreExtraProperties
data class PublicUser(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val governorate: String = "حضرموت",
    val city: String = "المكلا",
    val bio: String = "",
    val accountRole: String = "USER",
    val banned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrivateUser(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val phone: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdListing(
    @DocumentId val id: String = "",
    val userId: String = "",
    val ownerName: String = "",
    val title: String = "",
    val description: String = "",
    val categoryId: String = MarketplaceCategory.GENERAL.id,
    val price: Double = 0.0,
    val currency: String = AdCurrency.YER.code,
    val governorate: String = "حضرموت",
    val city: String = "المكلا",
    val contactPhone: String = "",
    val storeId: String = "",
    val storeName: String = "",
    val imageUris: List<String> = emptyList(),
    val featured: Boolean = false,
    val status: String = "ACTIVE",
    val viewsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val localDrawableRes: Int? = null
) {
    val category: MarketplaceCategory
        get() = MarketplaceCategory.fromId(categoryId)
}

@Keep
@IgnoreExtraProperties
data class StoreProfile(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val name: String = "",
    val tagline: String = "",
    val description: String = "",
    val categoryId: String = MarketplaceCategory.GENERAL.id,
    val governorate: String = "حضرموت",
    val city: String = "المكلا",
    val phone: String = "",
    val logoUri: String = "",
    val verified: Boolean = false,
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val localDrawableRes: Int? = null
) {
    val category: MarketplaceCategory
        get() = MarketplaceCategory.fromId(categoryId)
}

@Keep
@IgnoreExtraProperties
data class ConversationDoc(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val adId: String = "",
    val adTitle: String = "",
    val lastMessage: String = "",
    val lastSenderId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MessageDoc(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val participantIds: List<String> = emptyList(),
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "INFO",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReportDoc(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val targetType: String = "AD",
    val targetId: String = "",
    val targetTitle: String = "",
    val reason: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CategoryConfigDoc(
    @DocumentId val id: String = "",
    val titleAr: String = "",
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
