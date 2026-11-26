package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MarketplaceSeedData
import com.example.data.local.JashDao
import com.example.data.local.LocalFavoriteAdEntity
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.FirestoreMarketplaceRepository
import com.example.data.remote.unwrapFirestoreMessage
import com.example.model.AdListing
import com.example.model.AdSortOption
import com.example.model.CategoryConfigDoc
import com.example.model.ConversationDoc
import com.example.model.MarketplaceCategory
import com.example.model.MessageDoc
import com.example.model.NotificationDoc
import com.example.model.PrivateUser
import com.example.model.PublicUser
import com.example.model.ReportDoc
import com.example.model.StoreProfile
import com.example.model.YemenLocations
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MarketplaceFilterState(
    val governorate: String = YemenLocations.ALL_GOV,
    val city: String = YemenLocations.ALL_CITIES,
    val category: MarketplaceCategory = MarketplaceCategory.ALL,
    val searchQuery: String = "",
    val sortOption: AdSortOption = AdSortOption.NEWEST
)

data class MarketplaceUiState(
    val isAuthenticated: Boolean = false,
    val isGuest: Boolean = false,
    val currentUserId: String = "",
    val currentUserEmail: String = "",
    val isAdmin: Boolean = false,
    val publicUser: PublicUser? = null,
    val privateUser: PrivateUser? = null,
    val darkMode: Boolean = false,
    val filter: MarketplaceFilterState = MarketplaceFilterState(),
    val allAds: List<AdListing> = MarketplaceSeedData.sampleAds,
    val featuredAds: List<AdListing> = MarketplaceSeedData.sampleAds.filter { it.featured },
    val filteredAds: List<AdListing> = MarketplaceSeedData.sampleAds,
    val myAds: List<AdListing> = emptyList(),
    val stores: List<StoreProfile> = MarketplaceSeedData.sampleStores,
    val myStore: StoreProfile? = null,
    val favoriteAdIds: Set<String> = emptySet(),
    val disabledCategoryIds: Set<String> = emptySet(),
    val categoryConfigs: List<CategoryConfigDoc> = emptyList(),
    val conversations: List<ConversationDoc> = emptyList(),
    val notifications: List<NotificationDoc> = MarketplaceSeedData.sampleNotifications,
    val unreadNotificationsCount: Int = MarketplaceSeedData.sampleNotifications.count { !it.read },
    val myReports: List<ReportDoc> = emptyList(),
    val adminAllAds: List<AdListing> = emptyList(),
    val adminAllStores: List<StoreProfile> = emptyList(),
    val adminAllUsers: List<PublicUser> = emptyList(),
    val adminAllReports: List<ReportDoc> = emptyList(),
    val adminAllCategories: List<CategoryConfigDoc> = emptyList(),
    val isSubmitting: Boolean = false,
    val actionFeedback: String? = null,
    val streamError: String? = null
)

private data class SessionSnapshot(
    val prefs: UserPreferences = UserPreferences(),
    val isAdmin: Boolean = false,
    val publicUser: PublicUser? = null,
    val privateUser: PrivateUser? = null,
    val categoryConfigs: List<CategoryConfigDoc> = emptyList()
)

private data class ListingsSnapshot(
    val liveAds: List<AdListing> = emptyList(),
    val myAds: List<AdListing> = emptyList(),
    val liveStores: List<StoreProfile> = emptyList(),
    val myStores: List<StoreProfile> = emptyList(),
    val favAdIds: Set<String> = emptySet()
)

private data class CommsSnapshot(
    val conversations: List<ConversationDoc> = emptyList(),
    val notifications: List<NotificationDoc> = emptyList(),
    val myReports: List<ReportDoc> = emptyList()
)

private data class AdminSnapshot(
    val ads: List<AdListing> = emptyList(),
    val stores: List<StoreProfile> = emptyList(),
    val users: List<PublicUser> = emptyList(),
    val reports: List<ReportDoc> = emptyList(),
    val categories: List<CategoryConfigDoc> = emptyList()
)

private data class LocalInteractionState(
    val category: MarketplaceCategory = MarketplaceCategory.ALL,
    val searchQuery: String = "",
    val sortOption: AdSortOption = AdSortOption.NEWEST,
    val isSubmitting: Boolean = false,
    val actionFeedback: String? = null,
    val streamError: String? = null
)

class MarketplaceViewModel(
    private val userId: String?,
    private val userEmail: String?,
    private val userDisplayName: String?,
    private val remoteRepo: FirestoreMarketplaceRepository?,
    private val jashDao: JashDao,
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    private val isAdminFlow = MutableStateFlow(false)
    private val localState = MutableStateFlow(LocalInteractionState())

    private fun <T> Flow<T>.safeStream(defaultValue: T): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val msg = unwrapFirestoreMessage(firestoreError ?: error)
        localState.update { it.copy(streamError = msg) }
        emit(defaultValue)
    }

    init {
        if (userId != null && remoteRepo != null) {
            viewModelScope.launch {
                val firebaseUser = Firebase.auth.currentUser
                if (firebaseUser != null && firebaseUser.uid == userId) {
                    remoteRepo.ensureUserProfileExists(firebaseUser)
                    isAdminFlow.value = remoteRepo.checkIsAdmin(firebaseUser)
                }
            }
        }
    }

    private val sessionFlow: Flow<SessionSnapshot> = combine(
        prefsRepo.preferencesFlow,
        isAdminFlow,
        if (userId != null && remoteRepo != null) remoteRepo.observePublicUser(userId).safeStream(null) else flowOf(null),
        if (userId != null && remoteRepo != null) remoteRepo.observePrivateUser(userId).safeStream(null) else flowOf(null),
        if (userId != null && remoteRepo != null) remoteRepo.observeActiveCategories(userId).safeStream(emptyList()) else flowOf(emptyList())
    ) { prefs, isAdmin, pubUser, privUser, categories ->
        SessionSnapshot(prefs, isAdmin, pubUser, privUser, categories)
    }

    private val listingsFlow: Flow<ListingsSnapshot> = combine(
        if (userId != null && remoteRepo != null) remoteRepo.observeActiveAds(userId).safeStream(emptyList()) else flowOf(emptyList()),
        if (userId != null && remoteRepo != null) remoteRepo.observeMyAds(userId).safeStream(emptyList()) else flowOf(emptyList()),
        if (userId != null && remoteRepo != null) remoteRepo.observeActiveStores(userId).safeStream(emptyList()) else flowOf(emptyList()),
        if (userId != null && remoteRepo != null) remoteRepo.observeMyStores(userId).safeStream(emptyList()) else flowOf(emptyList()),
        if (userId != null && remoteRepo != null) {
            remoteRepo.observeFavoriteAdIds(userId).safeStream(emptySet())
        } else {
            jashDao.observeLocalFavoriteAdIds().map { it.toSet() }
        }
    ) { liveAds, myAds, liveStores, myStores, favIds ->
        ListingsSnapshot(liveAds, myAds, liveStores, myStores, favIds)
    }

    private val commsFlow: Flow<CommsSnapshot> = combine(
        if (userId != null && remoteRepo != null) remoteRepo.observeConversations(userId).safeStream(emptyList()) else flowOf(emptyList()),
        if (userId != null && remoteRepo != null) {
            remoteRepo.observeNotifications(userId).safeStream(emptyList())
        } else {
            flowOf(MarketplaceSeedData.sampleNotifications)
        },
        if (userId != null && remoteRepo != null) remoteRepo.observeMyReports(userId).safeStream(emptyList()) else flowOf(emptyList())
    ) { convs, notifs, reports ->
        CommsSnapshot(convs, notifs, reports)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val adminFlow: Flow<AdminSnapshot> = isAdminFlow.flatMapLatest { isAdmin ->
        if (!isAdmin || userId == null || remoteRepo == null) {
            flowOf(AdminSnapshot())
        } else {
            combine(
                remoteRepo.observeAllAdsForAdmin(userId).safeStream(emptyList()),
                remoteRepo.observeAllStoresForAdmin(userId).safeStream(emptyList()),
                remoteRepo.observeAllUsersForAdmin(userId).safeStream(emptyList()),
                remoteRepo.observeAllReportsForAdmin(userId).safeStream(emptyList()),
                remoteRepo.observeAllCategoriesForAdmin(userId).safeStream(emptyList())
            ) { ads, stores, users, reports, cats ->
                AdminSnapshot(ads, stores, users, reports, cats)
            }
        }
    }

    val uiState: StateFlow<MarketplaceUiState> = combine(
        sessionFlow,
        listingsFlow,
        commsFlow,
        adminFlow,
        localState
    ) { session, listings, comms, admin, local ->
        val activeCatIds = session.categoryConfigs.filter { it.active }.map { it.id }.toSet()
        val disabledCats = if (session.categoryConfigs.isEmpty()) {
            emptySet()
        } else {
            MarketplaceCategory.listingCategories
                .map { it.id }
                .filter { it !in activeCatIds }
                .toSet()
        }

        val mergedAds = (listings.liveAds + MarketplaceSeedData.sampleAds)
            .distinctBy { it.id }
            .filter { it.categoryId !in disabledCats }

        val mergedStores = (listings.liveStores + MarketplaceSeedData.sampleStores)
            .distinctBy { it.id }

        val filter = MarketplaceFilterState(
            governorate = session.prefs.selectedGovernorate,
            city = session.prefs.selectedCity,
            category = local.category,
            searchQuery = local.searchQuery,
            sortOption = local.sortOption
        )

        val query = filter.searchQuery.trim()
        val filtered = mergedAds.filter { ad ->
            val matchesGov = filter.governorate == YemenLocations.ALL_GOV ||
                ad.governorate == filter.governorate
            val matchesCity = filter.city == YemenLocations.ALL_CITIES ||
                ad.city == filter.city
            val matchesCat = filter.category == MarketplaceCategory.ALL ||
                ad.categoryId == filter.category.id
            val matchesQuery = query.isEmpty() ||
                ad.title.contains(query, ignoreCase = true) ||
                ad.description.contains(query, ignoreCase = true) ||
                ad.ownerName.contains(query, ignoreCase = true) ||
                ad.city.contains(query, ignoreCase = true) ||
                ad.governorate.contains(query, ignoreCase = true) ||
                ad.category.titleAr.contains(query, ignoreCase = true)
            matchesGov && matchesCity && matchesCat && matchesQuery
        }.let { list ->
            when (filter.sortOption) {
                AdSortOption.NEWEST -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                AdSortOption.FEATURED -> list.sortedWith(
                    compareByDescending<AdListing> { it.featured }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
                AdSortOption.PRICE_LOW -> list.sortedBy { if (it.price <= 0.0) Double.MAX_VALUE else it.price }
                AdSortOption.PRICE_HIGH -> list.sortedByDescending { it.price }
            }
        }

        val mergedNotifications = if (userId != null) {
            if (comms.notifications.isEmpty()) MarketplaceSeedData.sampleNotifications else comms.notifications
        } else {
            comms.notifications
        }

        MarketplaceUiState(
            isAuthenticated = userId != null,
            isGuest = userId == null && session.prefs.guestMode,
            currentUserId = userId.orEmpty(),
            currentUserEmail = userEmail.orEmpty(),
            isAdmin = session.isAdmin,
            publicUser = session.publicUser,
            privateUser = session.privateUser,
            darkMode = session.prefs.darkMode,
            filter = filter,
            allAds = mergedAds,
            featuredAds = mergedAds.filter { it.featured },
            filteredAds = filtered,
            myAds = listings.myAds,
            stores = mergedStores,
            myStore = listings.myStores.firstOrNull(),
            favoriteAdIds = listings.favAdIds,
            disabledCategoryIds = disabledCats,
            categoryConfigs = session.categoryConfigs,
            conversations = comms.conversations,
            notifications = mergedNotifications,
            unreadNotificationsCount = mergedNotifications.count { !it.read },
            myReports = comms.myReports,
            adminAllAds = admin.ads,
            adminAllStores = admin.stores,
            adminAllUsers = admin.users,
            adminAllReports = admin.reports,
            adminAllCategories = admin.categories,
            isSubmitting = local.isSubmitting,
            actionFeedback = local.actionFeedback,
            streamError = local.streamError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MarketplaceUiState(
            isAuthenticated = userId != null,
            isGuest = userId == null,
            currentUserId = userId.orEmpty(),
            currentUserEmail = userEmail.orEmpty()
        )
    )

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkMode(enabled) }
    }

    fun setLocationFilter(governorate: String, city: String) {
        viewModelScope.launch { prefsRepo.setLocationFilter(governorate, city) }
    }

    fun selectCategory(category: MarketplaceCategory) {
        localState.update { it.copy(category = category) }
    }

    fun updateSearchQuery(query: String) {
        localState.update { it.copy(searchQuery = query) }
    }

    fun selectSortOption(sortOption: AdSortOption) {
        localState.update { it.copy(sortOption = sortOption) }
    }

    fun clearFeedback() {
        localState.update { it.copy(actionFeedback = null, streamError = null) }
    }

    fun toggleFavoriteAd(adId: String) {
        val currentFav = uiState.value.favoriteAdIds.contains(adId)
        viewModelScope.launch {
            if (userId != null && remoteRepo != null) {
                remoteRepo.toggleFavoriteAd(adId, currentFav).onFailure { err ->
                    localState.update { it.copy(actionFeedback = unwrapFirestoreMessage(err)) }
                }
            } else {
                if (currentFav) jashDao.removeLocalFavoriteAd(adId)
                else jashDao.addLocalFavoriteAd(LocalFavoriteAdEntity(adId = adId))
            }
        }
    }

    fun updateProfile(
        displayName: String,
        governorate: String,
        city: String,
        bio: String,
        phone: String,
        isMerchant: Boolean,
        onSuccess: () -> Unit
    ) {
        val repo = remoteRepo ?: run {
            localState.update { it.copy(actionFeedback = "يرجى تسجيل الدخول بحساب Google لتعديل الملف الشخصي") }
            return
        }
        viewModelScope.launch {
            localState.update { it.copy(isSubmitting = true, actionFeedback = null) }
            val role = if (isMerchant) "MERCHANT" else "USER"
            repo.updateProfile(displayName, governorate, city, bio, phone, role)
                .onSuccess {
                    localState.update { it.copy(isSubmitting = false, actionFeedback = "تم تحديث بيانات الحساب بنجاح") }
                    onSuccess()
                }
                .onFailure { err ->
                    localState.update {
                        it.copy(
                            isSubmitting = false,
                            actionFeedback = err.localizedMessage ?: unwrapFirestoreMessage(err)
                        )
                    }
                }
        }
    }

    fun saveAd(
        editingAdId: String?,
        title: String,
        description: String,
        categoryId: String,
        price: Double,
        currency: String,
        governorate: String,
        city: String,
        contactPhone: String,
        linkToMyStore: Boolean,
        imageUris: List<String>,
        status: String,
        onSuccess: (String) -> Unit
    ) {
        val repo = remoteRepo ?: run {
            localState.update { it.copy(actionFeedback = "يرجى تسجيل الدخول بحساب Google لنشر الإعلانات") }
            return
        }
        val state = uiState.value
        val ownerName = state.publicUser?.displayName ?: userDisplayName ?: "مستخدم جياش"
        val myStore = if (linkToMyStore) state.myStore else null

        viewModelScope.launch {
            localState.update { it.copy(isSubmitting = true, actionFeedback = null) }
            if (editingAdId == null) {
                repo.createAd(
                    ownerName = ownerName,
                    title = title,
                    description = description,
                    categoryId = categoryId,
                    price = price,
                    currency = currency,
                    governorate = governorate,
                    city = city,
                    contactPhone = contactPhone,
                    storeId = myStore?.id,
                    storeName = myStore?.name,
                    imageUris = imageUris
                ).onSuccess { newId ->
                    repo.createSelfNotification(
                        title = "تم نشر إعلانك بنجاح",
                        body = "أصبح إعلان «${title.trim()}» متاحاً الآن لجميع زوار جياش.",
                        type = "AD"
                    )
                    localState.update { it.copy(isSubmitting = false, actionFeedback = "تم نشر الإعلان بنجاح") }
                    onSuccess(newId)
                }.onFailure { err ->
                    localState.update {
                        it.copy(
                            isSubmitting = false,
                            actionFeedback = err.localizedMessage ?: unwrapFirestoreMessage(err)
                        )
                    }
                }
            } else {
                repo.updateAd(
                    adId = editingAdId,
                    title = title,
                    description = description,
                    categoryId = categoryId,
                    price = price,
                    currency = currency,
                    governorate = governorate,
                    city = city,
                    contactPhone = contactPhone,
                    storeId = myStore?.id,
                    storeName = myStore?.name,
                    imageUris = imageUris,
                    status = status
                ).onSuccess {
                    localState.update { it.copy(isSubmitting = false, actionFeedback = "تم تحديث الإعلان بنجاح") }
                    onSuccess(editingAdId)
                }.onFailure { err ->
                    localState.update {
                        it.copy(
                            isSubmitting = false,
                            actionFeedback = err.localizedMessage ?: unwrapFirestoreMessage(err)
                        )
                    }
                }
            }
        }
    }

    fun deleteAd(adId: String, onSuccess: () -> Unit = {}) {
        val repo = remoteRepo ?: return
        viewModelScope.launch {
            localState.update { it.copy(isSubmitting = true) }
            repo.deleteAd(adId)
                .onSuccess {
                    localState.update { it.copy(isSubmitting = false, actionFeedback = "تم حذف الإعلان") }
                    onSuccess()
                }
                .onFailure { err ->
                    localState.update { it.copy(isSubmitting = false, actionFeedback = unwrapFirestoreMessage(err)) }
                }
        }
    }

    fun saveStore(
        editingStoreId: String?,
        name: String,
        tagline: String,
        description: String,
        categoryId: String,
        governorate: String,
        city: String,
        phone: String,
        logoUri: String,
        onSuccess: (String) -> Unit
    ) {
        val repo = remoteRepo ?: run {
            localState.update { it.copy(actionFeedback = "يرجى تسجيل الدخول بحساب Google لفتح متجر") }
            return
        }
        val ownerName = uiState.value.publicUser?.displayName ?: userDisplayName ?: "تاجر جياش"
        viewModelScope.launch {
            localState.update { it.copy(isSubmitting = true, actionFeedback = null) }
            if (editingStoreId == null) {
                repo.createStore(ownerName, name, tagline, description, categoryId, governorate, city, phone, logoUri)
                    .onSuccess { storeId ->
                        repo.createSelfNotification(
                            title = "تم افتتاح متجرك في جياش",
                            body = "متجر «${name.trim()}» جاهز الآن لاستقبال إعلاناتك ومنتجاتك.",
                            type = "STORE"
                        )
                        localState.update { it.copy(isSubmitting = false, actionFeedback = "تم إنشاء متجرك بنجاح!") }
                        onSuccess(storeId)
                    }
                    .onFailure { err ->
                        localState.update {
                            it.copy(isSubmitting = false, actionFeedback = err.localizedMessage ?: unwrapFirestoreMessage(err))
                        }
                    }
            } else {
                repo.updateStore(editingStoreId, name, tagline, description, categoryId, governorate, city, phone, logoUri)
                    .onSuccess {
                        localState.update { it.copy(isSubmitting = false, actionFeedback = "تم تحديث بيانات المتجر") }
                        onSuccess(editingStoreId)
                    }
                    .onFailure { err ->
                        localState.update {
                            it.copy(isSubmitting = false, actionFeedback = err.localizedMessage ?: unwrapFirestoreMessage(err))
                        }
                    }
            }
        }
    }

    fun observeConversationMessages(convId: String): Flow<List<MessageDoc>> {
        val uid = userId
        val repo = remoteRepo
        if (uid.isNullOrBlank() || repo == null) return flowOf(emptyList())
        return repo.observeMessages(convId, uid).safeStream(emptyList())
    }

    fun startConversation(
        otherUserId: String,
        otherUserName: String,
        adId: String,
        adTitle: String,
        initialMessage: String,
        onConversationReady: (String) -> Unit
    ) {
        val repo = remoteRepo ?: run {
            localState.update { it.copy(actionFeedback = "يرجى تسجيل الدخول بحساب Google لمراسلة المعلنين") }
            return
        }
        if (otherUserId.startsWith("seed_")) {
            localState.update { it.copy(actionFeedback = "هذا إعلان عرض تعريفي — تواصل عبر الهاتف أو أنشئ إعلاناً حقيقياً لتجربة الدردشة الفورية") }
            return
        }
        val existing = uiState.value.conversations.firstOrNull { conv ->
            otherUserId in conv.participantIds && (adId.isBlank() || conv.adId == adId)
        }
        val myName = uiState.value.publicUser?.displayName ?: userDisplayName ?: "مستخدم جياش"
        viewModelScope.launch {
            localState.update { it.copy(isSubmitting = true) }
            repo.startConversationAndSendMessage(
                existingConvId = existing?.id,
                myName = myName,
                otherUserId = otherUserId,
                otherUserName = otherUserName,
                adId = adId,
                adTitle = adTitle,
                messageText = initialMessage
            ).onSuccess { convId ->
                localState.update { it.copy(isSubmitting = false) }
                onConversationReady(convId)
            }.onFailure { err ->
                localState.update {
                    it.copy(isSubmitting = false, actionFeedback = err.localizedMessage ?: unwrapFirestoreMessage(err))
                }
            }
        }
    }

    fun sendMessage(conv: ConversationDoc, text: String) {
        val repo = remoteRepo ?: return
        val myName = uiState.value.publicUser?.displayName ?: userDisplayName ?: "مستخدم جياش"
        viewModelScope.launch {
            repo.sendMessageInConversation(conv, myName, text)
                .onFailure { err ->
                    localState.update { it.copy(actionFeedback = unwrapFirestoreMessage(err)) }
                }
        }
    }

    fun markNotificationRead(notifId: String) {
        val repo = remoteRepo ?: return
        if (notifId.startsWith("notif_")) return
        viewModelScope.launch { repo.markNotificationRead(notifId) }
    }

    fun submitReportOrSupport(
        targetType: String,
        targetId: String,
        targetTitle: String,
        reason: String,
        onSuccess: () -> Unit = {}
    ) {
        val repo = remoteRepo ?: run {
            localState.update { it.copy(actionFeedback = "يرجى تسجيل الدخول بحساب Google لإرسال البلاغات أو الدعم") }
            return
        }
        val reporterName = uiState.value.publicUser?.displayName ?: userDisplayName ?: "مستخدم جياش"
        viewModelScope.launch {
            localState.update { it.copy(isSubmitting = true) }
            repo.submitReportOrSupport(reporterName, targetType, targetId, targetTitle, reason)
                .onSuccess {
                    localState.update { it.copy(isSubmitting = false, actionFeedback = "تم استلام رسالتك بنجاح وسيتابعها فريق جياش") }
                    onSuccess()
                }
                .onFailure { err ->
                    localState.update {
                        it.copy(isSubmitting = false, actionFeedback = err.localizedMessage ?: unwrapFirestoreMessage(err))
                    }
                }
        }
    }

    // --- Admin Actions ---

    fun adminToggleFeaturedAd(ad: AdListing) {
        val repo = remoteRepo ?: return
        viewModelScope.launch {
            repo.adminUpdateAd(ad.id, !ad.featured, ad.status, ad.categoryId)
                .onFailure { err -> localState.update { it.copy(actionFeedback = unwrapFirestoreMessage(err)) } }
        }
    }

    fun adminSetAdStatus(ad: AdListing, status: String) {
        val repo = remoteRepo ?: return
        viewModelScope.launch {
            repo.adminUpdateAd(ad.id, ad.featured, status, ad.categoryId)
                .onFailure { err -> localState.update { it.copy(actionFeedback = unwrapFirestoreMessage(err)) } }
        }
    }

    fun adminDeleteAd(adId: String) {
        deleteAd(adId)
    }

    fun adminToggleVerifyStore(store: StoreProfile) {
        val repo = remoteRepo ?: return
        viewModelScope.launch {
            repo.adminUpdateStore(store.id, !store.verified, store.status)
                .onFailure { err -> localState.update { it.copy(actionFeedback = unwrapFirestoreMessage(err)) } }
        }
    }

    fun adminToggleSuspendStore(store: StoreProfile) {
        val repo = remoteRepo ?: return
        val nextStatus = if (store.status == "ACTIVE") "SUSPENDED" else "ACTIVE"
        viewModelScope.launch {
            repo.adminUpdateStore(store.id, store.verified, nextStatus)
                .onFailure { err -> localState.update { it.copy(actionFeedback = unwrapFirestoreMessage(err)) } }
        }
    }

    fun adminToggleBanUser(user: PublicUser) {
        val repo = remoteRepo ?: return
        viewModelScope.launch {
            repo.adminUpdateUser(user.userId, !user.banned, user.accountRole)
                .onFailure { err -> localState.update { it.copy(actionFeedback = unwrapFirestoreMessage(err)) } }
        }
    }

    fun adminResolveReport(reportId: String, status: String) {
        val repo = remoteRepo ?: return
        viewModelScope.launch {
            repo.adminUpdateReportStatus(reportId, status)
                .onFailure { err -> localState.update { it.copy(actionFeedback = unwrapFirestoreMessage(err)) } }
        }
    }

    fun adminToggleCategory(category: MarketplaceCategory, currentlyActive: Boolean, order: Long) {
        val repo = remoteRepo ?: return
        val existingIds = uiState.value.adminAllCategories.map { it.id }.toSet()
        viewModelScope.launch {
            repo.adminUpsertCategory(category.id, category.titleAr, !currentlyActive, order, existingIds)
                .onFailure { err -> localState.update { it.copy(actionFeedback = unwrapFirestoreMessage(err)) } }
        }
    }
}
