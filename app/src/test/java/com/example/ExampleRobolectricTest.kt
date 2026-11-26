package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.JashCatalog
import com.example.data.MarketplaceSeedData
import com.example.data.local.CartEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.JashDatabase
import com.example.data.local.LocalFavoriteAdEntity
import com.example.data.local.OrderEntity
import com.example.model.AdCurrency
import com.example.model.MarketplaceCategory
import com.example.model.YemenLocations
import com.example.model.formatPriceWithCurrency
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: JashDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, JashDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `read string from context matches JASH brand`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("JASH.COM", appName)
        assertTrue(context.getString(R.string.brand_tagline).contains("كل ما تحتاجه"))
    }

    @Test
    fun `all 8 marketplace categories and currency formatting work`() {
        val categories = MarketplaceCategory.listingCategories
        assertEquals(8, categories.size)
        assertTrue(categories.contains(MarketplaceCategory.CARS))
        assertTrue(categories.contains(MarketplaceCategory.REAL_ESTATE))
        assertTrue(categories.contains(MarketplaceCategory.ELECTRONICS))
        assertTrue(categories.contains(MarketplaceCategory.PHONES))
        assertTrue(categories.contains(MarketplaceCategory.FURNITURE))
        assertTrue(categories.contains(MarketplaceCategory.JOBS))
        assertTrue(categories.contains(MarketplaceCategory.SERVICES))
        assertTrue(categories.contains(MarketplaceCategory.GENERAL))

        assertEquals("حسب الاتفاق", formatPriceWithCurrency(0.0, AdCurrency.YER.code))
        assertTrue(formatPriceWithCurrency(2500.0, AdCurrency.SAR.code).contains("ر.س"))
        assertTrue(formatPriceWithCurrency(1200.0, AdCurrency.USD.code).contains("$"))
    }

    @Test
    fun `yemen locations and seed marketplace data cover categories and official store`() {
        assertTrue(YemenLocations.selectableGovernorates.contains("حضرموت"))
        assertTrue(YemenLocations.citiesFor("حضرموت", includeAll = false).contains("المكلا"))
        assertTrue(YemenLocations.citiesFor("حضرموت", includeAll = false).contains("سيئون"))
        assertTrue(YemenLocations.selectableGovernorates.contains("صنعاء"))
        assertTrue(YemenLocations.selectableGovernorates.contains("عدن"))

        assertTrue(MarketplaceSeedData.sampleStores.any { it.id == "store_jash_official" && it.verified })
        val seededCategories = MarketplaceSeedData.sampleAds.map { it.category }.toSet()
        assertEquals(MarketplaceCategory.listingCategories.toSet(), seededCategories)
        assertTrue(JashCatalog.products.isNotEmpty())
    }

    @Test
    fun `room v2 dao persists cart favorite orders and local favorite ads`() = runTest {
        val dao = db.jashDao()

        dao.upsertCartItem(CartEntity(cartKey = "watch|42", productId = "watch", variant = "42", quantity = 2))
        val cart = dao.observeCart().first()
        assertEquals(1, cart.size)
        assertEquals(2, cart.first().quantity)

        dao.addFavorite(FavoriteEntity(productId = "watch"))
        assertTrue(dao.isFavorite("watch"))
        dao.removeFavorite("watch")
        assertFalse(dao.isFavorite("watch"))

        dao.insertOrder(
            OrderEntity(
                orderNumber = "JASH-1001",
                customerName = "ناصر",
                phone = "777000100",
                city = "المكلا",
                address = "الستين",
                paymentMethod = "عند الاستلام",
                subtotalSar = 3450.0,
                discountSar = 0.0,
                totalSar = 3450.0,
                itemCount = 1,
                itemsSummary = "ساعة جياش × 1"
            )
        )
        assertEquals(1, dao.observeOrders().first().size)

        dao.addLocalFavoriteAd(LocalFavoriteAdEntity(adId = "seed_ad_1"))
        assertTrue(dao.isLocalFavoriteAd("seed_ad_1"))
        assertEquals(listOf("seed_ad_1"), dao.observeLocalFavoriteAdIds().first())
        dao.removeLocalFavoriteAd("seed_ad_1")
        assertFalse(dao.isLocalFavoriteAd("seed_ad_1"))
    }
}
