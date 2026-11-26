package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.JashCatalog
import com.example.data.JashRepository
import com.example.data.local.CartEntity
import com.example.data.local.JashDatabase
import com.example.data.local.OrderEntity
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.SortOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class CartDisplayItem(
    val cartKey: String,
    val product: Product,
    val variant: String,
    val quantity: Int
) {
    val lineTotalSar: Double get() = product.priceSar * quantity
}

data class StoreFilterState(
    val homeCategory: ProductCategory = ProductCategory.ALL,
    val searchQuery: String = "",
    val searchCategory: ProductCategory = ProductCategory.ALL,
    val sortOption: SortOption = SortOption.FEATURED,
    val promoCode: String = "",
    val appliedPromoPercent: Int = 0,
    val promoFeedback: String? = null
)

data class JashUiState(
    val allProducts: List<Product> = JashCatalog.products,
    val offerProducts: List<Product> = JashCatalog.products.filter { it.isFeaturedOffer },
    val bestSellerProducts: List<Product> = JashCatalog.products.filter { it.isBestSeller },
    val homeFilteredProducts: List<Product> = JashCatalog.products,
    val searchResults: List<Product> = JashCatalog.products,
    val filter: StoreFilterState = StoreFilterState(),
    val cartItems: List<CartDisplayItem> = emptyList(),
    val cartItemCount: Int = 0,
    val subtotalSar: Double = 0.0,
    val promoDiscountSar: Double = 0.0,
    val totalSar: Double = 0.0,
    val favoriteIds: Set<String> = emptySet(),
    val favoriteProducts: List<Product> = emptyList(),
    val orders: List<OrderEntity> = emptyList(),
    val latestOrder: OrderEntity? = null
)

class JashStoreViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = JashRepository(
        JashDatabase.getInstance(application).jashDao()
    )

    private val filterState = MutableStateFlow(StoreFilterState())
    private val latestOrderState = MutableStateFlow<OrderEntity?>(null)

    val uiState: StateFlow<JashUiState> = combine(
        filterState,
        repository.observeCart(),
        repository.observeFavoriteIds(),
        repository.observeOrders(),
        latestOrderState
    ) { filter, cartEntities, favIdsList, orders, latestOrder ->
        val products = repository.allProducts
        val favSet = favIdsList.toSet()

        val homeFiltered = if (filter.homeCategory == ProductCategory.ALL) {
            products
        } else {
            products.filter { it.category == filter.homeCategory }
        }

        val searchQueryTrimmed = filter.searchQuery.trim()
        val searched = products.filter { product ->
            val matchesCategory = filter.searchCategory == ProductCategory.ALL ||
                product.category == filter.searchCategory
            val matchesQuery = searchQueryTrimmed.isEmpty() ||
                product.nameAr.contains(searchQueryTrimmed, ignoreCase = true) ||
                product.subtitleAr.contains(searchQueryTrimmed, ignoreCase = true) ||
                product.descriptionAr.contains(searchQueryTrimmed, ignoreCase = true) ||
                product.category.titleAr.contains(searchQueryTrimmed, ignoreCase = true)
            val matchesOffer = filter.sortOption != SortOption.OFFERS_ONLY || product.isFeaturedOffer
            matchesCategory && matchesQuery && matchesOffer
        }.let { list ->
            when (filter.sortOption) {
                SortOption.FEATURED -> list
                SortOption.PRICE_LOW -> list.sortedBy { it.priceSar }
                SortOption.PRICE_HIGH -> list.sortedByDescending { it.priceSar }
                SortOption.TOP_RATED -> list.sortedByDescending { it.rating }
                SortOption.OFFERS_ONLY -> list.sortedByDescending { it.discountPercent ?: 0 }
            }
        }

        val cartDisplay = cartEntities.mapNotNull { entity: CartEntity ->
            JashCatalog.findById(entity.productId)?.let { product ->
                CartDisplayItem(
                    cartKey = entity.cartKey,
                    product = product,
                    variant = entity.variant,
                    quantity = entity.quantity
                )
            }
        }

        val subtotal = cartDisplay.sumOf { it.lineTotalSar }
        val discount = if (filter.appliedPromoPercent > 0) {
            subtotal * (filter.appliedPromoPercent / 100.0)
        } else 0.0
        val total = (subtotal - discount).coerceAtLeast(0.0)

        JashUiState(
            allProducts = products,
            offerProducts = products.filter { it.isFeaturedOffer },
            bestSellerProducts = products.filter { it.isBestSeller },
            homeFilteredProducts = homeFiltered,
            searchResults = searched,
            filter = filter,
            cartItems = cartDisplay,
            cartItemCount = cartDisplay.sumOf { it.quantity },
            subtotalSar = subtotal,
            promoDiscountSar = discount,
            totalSar = total,
            favoriteIds = favSet,
            favoriteProducts = products.filter { favSet.contains(it.id) },
            orders = orders,
            latestOrder = latestOrder
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = JashUiState()
    )

    fun selectHomeCategory(category: ProductCategory) {
        filterState.update { it.copy(homeCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun selectSearchCategory(category: ProductCategory) {
        filterState.update { it.copy(searchCategory = category) }
    }

    fun selectSortOption(option: SortOption) {
        filterState.update { it.copy(sortOption = option) }
    }

    fun updatePromoCodeInput(code: String) {
        filterState.update { it.copy(promoCode = code, promoFeedback = null) }
    }

    fun applyPromoCode() {
        val code = filterState.value.promoCode.trim().uppercase()
        when (code) {
            "JASH10" -> filterState.update {
                it.copy(
                    appliedPromoPercent = 10,
                    promoFeedback = "تم تطبيق كود JASH10 بنجاح (خصم ١٠٪)"
                )
            }
            "VIP20" -> filterState.update {
                it.copy(
                    appliedPromoPercent = 20,
                    promoFeedback = "تم تطبيق كود VIP20 بنجاح (خصم ٢٠٪)"
                )
            }
            "" -> filterState.update {
                it.copy(
                    appliedPromoPercent = 0,
                    promoFeedback = "أدخل رمز الخصم مثل JASH10 أو VIP20"
                )
            }
            else -> filterState.update {
                it.copy(
                    appliedPromoPercent = 0,
                    promoFeedback = "رمز غير صالح — جرّب JASH10 لخصم ١٠٪"
                )
            }
        }
    }

    fun addToCart(product: Product, variant: String = product.variants.first(), quantityToAdd: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(product.id, variant, quantityToAdd)
        }
    }

    fun updateCartQuantity(cartKey: String, newQuantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartKey, newQuantity)
        }
    }

    fun removeFromCart(cartKey: String) {
        viewModelScope.launch {
            repository.removeFromCart(cartKey)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(productId)
        }
    }

    fun submitOrder(
        customerName: String,
        phone: String,
        city: String,
        address: String,
        paymentMethod: String
    ) {
        val snapshot = uiState.value
        if (snapshot.cartItems.isEmpty()) return

        val orderNum = "JASH-${Random.nextInt(100000, 999999)}"
        val summary = snapshot.cartItems.joinToString(" • ") {
            "${it.product.nameAr} (×${it.quantity})"
        }
        val order = OrderEntity(
            orderNumber = orderNum,
            customerName = customerName.trim(),
            phone = phone.trim(),
            city = city.trim(),
            address = address.trim(),
            paymentMethod = paymentMethod,
            subtotalSar = snapshot.subtotalSar,
            discountSar = snapshot.promoDiscountSar,
            totalSar = snapshot.totalSar,
            itemCount = snapshot.cartItemCount,
            itemsSummary = summary
        )
        viewModelScope.launch {
            repository.placeOrder(order)
            latestOrderState.value = order
            filterState.update {
                it.copy(promoCode = "", appliedPromoPercent = 0, promoFeedback = null)
            }
        }
    }

    fun clearLatestOrder() {
        latestOrderState.value = null
    }
}
