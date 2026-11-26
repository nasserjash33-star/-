package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.model.AdCurrency
import com.example.model.AdListing
import com.example.model.CategoryConfigDoc
import com.example.model.ConversationDoc
import com.example.model.MarketplaceCategory
import com.example.model.MessageDoc
import com.example.model.NotificationDoc
import com.example.model.PrivateUser
import com.example.model.PublicUser
import com.example.model.ReportDoc
import com.example.model.StoreProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val BOOTSTRAP_ADMIN_EMAIL = "nasserjash33@gmail.com"
private val VALID_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")

class FirestoreMarketplaceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "يجب تسجيل الدخول بحساب Google لإتمام العملية." }
        return uid
    }

    private fun sanitizeName(raw: String?, fallback: String = "مستخدم جياش"): String {
        val cleaned = raw?.trim().orEmpty()
        return when {
            cleaned.length < 2 -> fallback
            cleaned.length > 80 -> cleaned.take(80)
            else -> cleaned
        }
    }

    private fun sanitizeLocationPart(raw: String?, fallback: String): String {
        val cleaned = raw?.trim().orEmpty()
        return when {
            cleaned.length < 2 -> fallback
            cleaned.length > 60 -> cleaned.take(60)
            else -> cleaned
        }
    }

    private fun <T> Flow<List<T>>.catchAndLog(
        op: OperationType,
        path: String,
        scopedUid: String?
    ): Flow<List<T>> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && (scopedUid == null || auth.currentUser?.uid == scopedUid)) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw (firestoreError ?: error)
    }

    suspend fun checkIsAdmin(user: FirebaseUser): Boolean {
        val emailMatch = user.isEmailVerified &&
            user.email?.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = false) == true
        if (emailMatch) return true
        return try {
            val doc = db.collection("admins").document(user.uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/${user.uid}")
            false
        }
    }

    suspend fun ensureUserProfileExists(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        if (uid.isBlank() || !VALID_ID_REGEX.matches(uid)) {
            return Result.failure(IllegalArgumentException("Invalid user ID"))
        }
        return try {
            val pubRef = db.collection("users_public").document(uid)
            val pubSnap = pubRef.get().await()
            if (!pubSnap.exists()) {
                val displayName = sanitizeName(user.displayName ?: user.email?.substringBefore("@"))
                val publicPayload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "governorate" to "حضرموت",
                    "city" to "المكلا",
                    "bio" to "",
                    "accountRole" to "USER",
                    "banned" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                pubRef.set(publicPayload).await()
            }

            val privRef = db.collection("users_private").document(uid)
            val privSnap = privRef.get().await()
            if (!privSnap.exists()) {
                val privatePayload = mapOf(
                    "userId" to uid,
                    "email" to (user.email?.take(150) ?: ""),
                    "phone" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                privRef.set(privatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users_public/$uid")
            Result.failure(e)
        }
    }

    fun observePublicUser(userId: String): Flow<PublicUser?> {
        val path = "users_public/$userId"
        return db.collection("users_public").document(userId)
            .snapshots()
            .map { it.toObject(PublicUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                }
                throw (firestoreError ?: error)
            }
    }

    fun observePrivateUser(userId: String): Flow<PrivateUser?> {
        val path = "users_private/$userId"
        return db.collection("users_private").document(userId)
            .snapshots()
            .map { it.toObject(PrivateUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                }
                throw (firestoreError ?: error)
            }
    }

    suspend fun updateProfile(
        displayName: String,
        governorate: String,
        city: String,
        bio: String,
        phone: String,
        accountRole: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً."))
        return try {
            val cleanName = displayName.trim()
            require(cleanName.length in 2..80) { "يجب أن يكون الاسم بين ٢ و ٨٠ حرفاً" }
            val cleanGov = sanitizeLocationPart(governorate, "حضرموت")
            val cleanCity = sanitizeLocationPart(city, "المكلا")
            val cleanBio = bio.trim().take(300)
            val cleanPhone = phone.trim().take(25)
            val safeRole = if (accountRole == "MERCHANT") "MERCHANT" else "USER"

            db.collection("users_public").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "governorate" to cleanGov,
                    "city" to cleanCity,
                    "bio" to cleanBio,
                    "accountRole" to safeRole,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val email = auth.currentUser?.email?.take(150) ?: ""
            db.collection("users_private").document(uid).update(
                mapOf(
                    "email" to email,
                    "phone" to cleanPhone,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users_public/$uid")
            Result.failure(e)
        }
    }

    // --- Ads ---

    fun observeActiveAds(scopedUid: String): Flow<List<AdListing>> =
        db.collection("ads")
            .whereEqualTo("status", "ACTIVE")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(AdListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catchAndLog(OperationType.LIST, "ads", scopedUid)

    fun observeMyAds(userId: String): Flow<List<AdListing>> =
        db.collection("ads")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(AdListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catchAndLog(OperationType.LIST, "ads", userId)

    fun observeAllAdsForAdmin(adminUid: String): Flow<List<AdListing>> =
        db.collection("ads")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(AdListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catchAndLog(OperationType.LIST, "ads", adminUid)

    suspend fun createAd(
        ownerName: String,
        title: String,
        description: String,
        categoryId: String,
        price: Double,
        currency: String,
        governorate: String,
        city: String,
        contactPhone: String,
        storeId: String?,
        storeName: String?,
        imageUris: List<String>
    ): Result<String> {
        var path = "ads"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanDesc = description.trim()
            require(cleanTitle.length in 4..120) { "عنوان الإعلان يجب أن يكون بين ٤ و ١٢٠ حرفاً" }
            require(cleanDesc.length in 10..2000) { "وصف الإعلان يجب أن يكون بين ١٠ و ٢٠٠٠ حرف" }
            val safePrice = price.coerceIn(0.0, 1_000_000_000.0)
            val safeCat = MarketplaceCategory.fromId(categoryId)
                .let { if (it == MarketplaceCategory.ALL) MarketplaceCategory.GENERAL else it }.id
            val safeCurr = AdCurrency.fromCode(currency).code
            val safeUris = imageUris.map { it.trim() }.filter { it.isNotEmpty() && it.length <= 500 }.take(5)

            val docRef = db.collection("ads").document()
            path = docRef.path

            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "ownerName" to sanitizeName(ownerName),
                "title" to cleanTitle,
                "description" to cleanDesc,
                "categoryId" to safeCat,
                "price" to safePrice,
                "currency" to safeCurr,
                "governorate" to sanitizeLocationPart(governorate, "حضرموت"),
                "city" to sanitizeLocationPart(city, "المكلا"),
                "imageUris" to safeUris,
                "featured" to false,
                "status" to "ACTIVE",
                "viewsCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val cleanPhone = contactPhone.trim().take(25)
            if (cleanPhone.isNotEmpty()) payload["contactPhone"] = cleanPhone
            val cleanStoreId = storeId?.trim().orEmpty()
            val cleanStoreName = storeName?.trim().orEmpty()
            if (cleanStoreId.isNotEmpty() && VALID_ID_REGEX.matches(cleanStoreId)) {
                payload["storeId"] = cleanStoreId.take(128)
                if (cleanStoreName.isNotEmpty()) {
                    payload["storeName"] = cleanStoreName.take(80)
                }
            }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAd(
        adId: String,
        title: String,
        description: String,
        categoryId: String,
        price: Double,
        currency: String,
        governorate: String,
        city: String,
        contactPhone: String,
        storeId: String?,
        storeName: String?,
        imageUris: List<String>,
        status: String
    ): Result<Unit> {
        val path = "ads/$adId"
        return try {
            requireUserId()
            require(adId.isNotBlank() && VALID_ID_REGEX.matches(adId)) { "معرّف الإعلان غير صالح" }
            val cleanTitle = title.trim()
            val cleanDesc = description.trim()
            require(cleanTitle.length in 4..120) { "عنوان الإعلان يجب أن يكون بين ٤ و ١٢٠ حرفاً" }
            require(cleanDesc.length in 10..2000) { "وصف الإعلان يجب أن يكون بين ١٠ و ٢٠٠٠ حرف" }
            val safeCat = MarketplaceCategory.fromId(categoryId)
                .let { if (it == MarketplaceCategory.ALL) MarketplaceCategory.GENERAL else it }.id
            val safeCurr = AdCurrency.fromCode(currency).code
            val safeStatus = if (status == "SOLD") "SOLD" else "ACTIVE"
            val safeUris = imageUris.map { it.trim() }.filter { it.isNotEmpty() && it.length <= 500 }.take(5)
            val cleanStoreId = storeId?.trim().orEmpty()
            val cleanStoreName = storeName?.trim().orEmpty()

            val updatePayload = mapOf<String, Any>(
                "title" to cleanTitle,
                "description" to cleanDesc,
                "categoryId" to safeCat,
                "price" to price.coerceIn(0.0, 1_000_000_000.0),
                "currency" to safeCurr,
                "governorate" to sanitizeLocationPart(governorate, "حضرموت"),
                "city" to sanitizeLocationPart(city, "المكلا"),
                "contactPhone" to contactPhone.trim().take(25),
                "storeId" to (if (cleanStoreId.isNotEmpty() && VALID_ID_REGEX.matches(cleanStoreId)) cleanStoreId.take(128) else FieldValue.delete()),
                "storeName" to (if (cleanStoreId.isNotEmpty() && cleanStoreName.isNotEmpty()) cleanStoreName.take(80) else FieldValue.delete()),
                "imageUris" to safeUris,
                "status" to safeStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("ads").document(adId).update(updatePayload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAd(adId: String): Result<Unit> {
        val path = "ads/$adId"
        return try {
            requireUserId()
            require(adId.isNotBlank())
            db.collection("ads").document(adId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Stores ---

    fun observeActiveStores(scopedUid: String): Flow<List<StoreProfile>> =
        db.collection("stores")
            .whereEqualTo("status", "ACTIVE")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(StoreProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catchAndLog(OperationType.LIST, "stores", scopedUid)

    fun observeMyStores(ownerId: String): Flow<List<StoreProfile>> =
        db.collection("stores")
            .whereEqualTo("ownerId", ownerId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(StoreProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catchAndLog(OperationType.LIST, "stores", ownerId)

    fun observeAllStoresForAdmin(adminUid: String): Flow<List<StoreProfile>> =
        db.collection("stores")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(StoreProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catchAndLog(OperationType.LIST, "stores", adminUid)

    suspend fun createStore(
        ownerName: String,
        name: String,
        tagline: String,
        description: String,
        categoryId: String,
        governorate: String,
        city: String,
        phone: String,
        logoUri: String
    ): Result<String> {
        var path = "stores"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            val cleanTagline = tagline.trim()
            val cleanDesc = description.trim()
            require(cleanName.length in 3..80) { "اسم المتجر يجب أن يكون بين ٣ و ٨٠ حرفاً" }
            require(cleanTagline.length in 3..120) { "الشعار الترويجي يجب أن يكون بين ٣ و ١٢٠ حرفاً" }
            require(cleanDesc.length in 10..1200) { "وصف المتجر يجب أن يكون بين ١٠ و ١٢٠٠ حرف" }
            val safeCat = MarketplaceCategory.fromId(categoryId)
                .let { if (it == MarketplaceCategory.ALL) MarketplaceCategory.GENERAL else it }.id

            val docRef = db.collection("stores").document()
            path = docRef.path

            val payload = mutableMapOf<String, Any>(
                "ownerId" to uid,
                "ownerName" to sanitizeName(ownerName),
                "name" to cleanName,
                "tagline" to cleanTagline,
                "description" to cleanDesc,
                "categoryId" to safeCat,
                "governorate" to sanitizeLocationPart(governorate, "حضرموت"),
                "city" to sanitizeLocationPart(city, "المكلا"),
                "verified" to false,
                "status" to "ACTIVE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val cleanPhone = phone.trim().take(25)
            if (cleanPhone.isNotEmpty()) payload["phone"] = cleanPhone
            val cleanLogo = logoUri.trim()
            if (cleanLogo.isNotEmpty() && cleanLogo.length <= 500) payload["logoUri"] = cleanLogo

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateStore(
        storeId: String,
        name: String,
        tagline: String,
        description: String,
        categoryId: String,
        governorate: String,
        city: String,
        phone: String,
        logoUri: String
    ): Result<Unit> {
        val path = "stores/$storeId"
        return try {
            requireUserId()
            require(storeId.isNotBlank() && VALID_ID_REGEX.matches(storeId))
            val cleanName = name.trim()
            val cleanTagline = tagline.trim()
            val cleanDesc = description.trim()
            require(cleanName.length in 3..80) { "اسم المتجر يجب أن يكون بين ٣ و ٨٠ حرفاً" }
            require(cleanTagline.length in 3..120) { "الشعار الترويجي يجب أن يكون بين ٣ و ١٢٠ حرفاً" }
            require(cleanDesc.length in 10..1200) { "وصف المتجر يجب أن يكون بين ١٠ و ١٢٠٠ حرف" }
            val safeCat = MarketplaceCategory.fromId(categoryId)
                .let { if (it == MarketplaceCategory.ALL) MarketplaceCategory.GENERAL else it }.id

            val cleanLogo = logoUri.trim()
            db.collection("stores").document(storeId).update(
                mapOf(
                    "name" to cleanName,
                    "tagline" to cleanTagline,
                    "description" to cleanDesc,
                    "categoryId" to safeCat,
                    "governorate" to sanitizeLocationPart(governorate, "حضرموت"),
                    "city" to sanitizeLocationPart(city, "المكلا"),
                    "phone" to phone.trim().take(25),
                    "logoUri" to (if (cleanLogo.isNotEmpty() && cleanLogo.length <= 500) cleanLogo else ""),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStore(storeId: String): Result<Unit> {
        val path = "stores/$storeId"
        return try {
            requireUserId()
            require(storeId.isNotBlank())
            db.collection("stores").document(storeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Conversations & Messages ---

    fun observeConversations(userId: String): Flow<List<ConversationDoc>> =
        db.collection("conversations")
            .whereArrayContains("participantIds", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(ConversationDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }
            .catchAndLog(OperationType.LIST, "conversations", userId)

    fun observeMessages(convId: String, userId: String): Flow<List<MessageDoc>> = flow {
        require(convId.isNotBlank())
        val path = "conversations/$convId/messages"
        db.collection("conversations").document(convId).collection("messages")
            .whereArrayContains("participantIds", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(MessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
            }
            .catchAndLog(OperationType.LIST, path, userId)
            .collect { emit(it) }
    }

    suspend fun startConversationAndSendMessage(
        existingConvId: String?,
        myName: String,
        otherUserId: String,
        otherUserName: String,
        adId: String,
        adTitle: String,
        messageText: String
    ): Result<String> {
        var path = "conversations"
        return try {
            val uid = requireUserId()
            require(otherUserId.isNotBlank() && otherUserId != uid) { "لا يمكنك مراسلة نفسك" }
            val cleanText = messageText.trim()
            require(cleanText.length in 1..1000) { "الرسالة يجب أن تكون بين ١ و ١٠٠٠ حرف" }

            val convRef = if (!existingConvId.isNullOrBlank()) {
                db.collection("conversations").document(existingConvId)
            } else {
                db.collection("conversations").document()
            }
            path = convRef.path

            val participants = listOf(uid, otherUserId)
            if (existingConvId.isNullOrBlank()) {
                val convPayload = mutableMapOf<String, Any>(
                    "participantIds" to participants,
                    "participantNames" to mapOf(
                        uid to sanitizeName(myName),
                        otherUserId to sanitizeName(otherUserName, "مستخدم")
                    ),
                    "adTitle" to adTitle.trim().ifBlank { "استفسار في جياش" }.take(120),
                    "lastMessage" to cleanText,
                    "lastSenderId" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val cleanAdId = adId.trim().take(128)
                if (cleanAdId.isNotEmpty()) convPayload["adId"] = cleanAdId
                convRef.set(convPayload).await()
            } else {
                convRef.update(
                    mapOf(
                        "lastMessage" to cleanText,
                        "lastSenderId" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val msgRef = convRef.collection("messages").document()
            path = msgRef.path
            val msgPayload = mapOf(
                "senderId" to uid,
                "senderName" to sanitizeName(myName),
                "participantIds" to participants,
                "text" to cleanText,
                "createdAt" to FieldValue.serverTimestamp()
            )
            msgRef.set(msgPayload).await()
            Result.success(convRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun sendMessageInConversation(
        conv: ConversationDoc,
        myName: String,
        messageText: String
    ): Result<Unit> {
        val convRef = db.collection("conversations").document(conv.id)
        var path = convRef.path
        return try {
            val uid = requireUserId()
            val cleanText = messageText.trim()
            require(cleanText.length in 1..1000) { "الرسالة يجب أن تكون بين ١ و ١٠٠٠ حرف" }
            require(uid in conv.participantIds && conv.participantIds.size == 2)

            convRef.update(
                mapOf(
                    "lastMessage" to cleanText,
                    "lastSenderId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val msgRef = convRef.collection("messages").document()
            path = msgRef.path
            msgRef.set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to sanitizeName(myName),
                    "participantIds" to conv.participantIds,
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Notifications ---

    fun observeNotifications(userId: String): Flow<List<NotificationDoc>> =
        db.collection("users").document(userId).collection("notifications")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(NotificationDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catchAndLog(OperationType.LIST, "users/$userId/notifications", userId)

    suspend fun createSelfNotification(title: String, body: String, type: String = "SYSTEM"): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val ref = db.collection("users").document(uid).collection("notifications").document()
        return try {
            ref.set(
                mapOf(
                    "title" to title.trim().take(120).padEnd(2, '.'),
                    "body" to body.trim().take(500).padEnd(2, '.'),
                    "type" to type.trim().take(40).ifBlank { "INFO" },
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notifId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val path = "users/$uid/notifications/$notifId"
        return try {
            db.collection("users").document(uid).collection("notifications").document(notifId)
                .update(mapOf("read" to true))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Cloud Ad Favorites ---

    fun observeFavoriteAdIds(userId: String): Flow<Set<String>> =
        db.collection("users").document(userId).collection("favorites")
            .snapshots()
            .map { snapshot -> snapshot.documents.map { it.id }.toSet() }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, "users/$userId/favorites")
                }
                throw (firestoreError ?: error)
            }

    suspend fun toggleFavoriteAd(adId: String, currentlyFavorite: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        if (!VALID_ID_REGEX.matches(adId)) return Result.failure(IllegalArgumentException("Invalid adId"))
        val ref = db.collection("users").document(uid).collection("favorites").document(adId)
        return try {
            if (currentlyFavorite) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "adId" to adId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            Result.failure(e)
        }
    }

    // --- Reports & Support ---

    fun observeMyReports(userId: String): Flow<List<ReportDoc>> =
        db.collection("reports")
            .whereEqualTo("reporterId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(ReportDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catchAndLog(OperationType.LIST, "reports", userId)

    fun observeAllReportsForAdmin(adminUid: String): Flow<List<ReportDoc>> =
        db.collection("reports")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(ReportDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catchAndLog(OperationType.LIST, "reports", adminUid)

    suspend fun submitReportOrSupport(
        reporterName: String,
        targetType: String,
        targetId: String,
        targetTitle: String,
        reason: String
    ): Result<Unit> {
        var path = "reports"
        return try {
            val uid = requireUserId()
            val cleanReason = reason.trim()
            require(cleanReason.length in 5..1000) { "يجب كتابة التفاصيل بين ٥ و ١٠٠٠ حرف" }
            val safeType = when (targetType) {
                "AD", "STORE", "SUPPORT" -> targetType
                else -> "SUPPORT"
            }
            val ref = db.collection("reports").document()
            path = ref.path
            ref.set(
                mapOf(
                    "reporterId" to uid,
                    "reporterName" to sanitizeName(reporterName),
                    "targetType" to safeType,
                    "targetId" to targetId.trim().ifBlank { "support_ticket" }.take(128),
                    "targetTitle" to targetTitle.trim().ifBlank { "تذكرة دعم فني" }.take(120),
                    "reason" to cleanReason,
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Categories ---

    fun observeActiveCategories(scopedUid: String): Flow<List<CategoryConfigDoc>> =
        db.collection("categories")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CategoryConfigDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .catchAndLog(OperationType.LIST, "categories", scopedUid)

    fun observeAllCategoriesForAdmin(adminUid: String): Flow<List<CategoryConfigDoc>> =
        db.collection("categories")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CategoryConfigDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .catchAndLog(OperationType.LIST, "categories", adminUid)

    // --- Admin Actions ---

    fun observeAllUsersForAdmin(adminUid: String): Flow<List<PublicUser>> =
        db.collection("users_public")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(PublicUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catchAndLog(OperationType.LIST, "users_public", adminUid)

    suspend fun adminUpdateAd(adId: String, featured: Boolean, status: String, categoryId: String): Result<Unit> {
        val path = "ads/$adId"
        return try {
            requireUserId()
            val safeStatus = when (status) {
                "ACTIVE", "SOLD", "HIDDEN" -> status
                else -> "ACTIVE"
            }
            val safeCat = MarketplaceCategory.fromId(categoryId)
                .let { if (it == MarketplaceCategory.ALL) MarketplaceCategory.GENERAL else it }.id
            db.collection("ads").document(adId).update(
                mapOf(
                    "featured" to featured,
                    "status" to safeStatus,
                    "categoryId" to safeCat,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateStore(storeId: String, verified: Boolean, status: String): Result<Unit> {
        val path = "stores/$storeId"
        return try {
            requireUserId()
            val safeStatus = if (status == "SUSPENDED") "SUSPENDED" else "ACTIVE"
            db.collection("stores").document(storeId).update(
                mapOf(
                    "verified" to verified,
                    "status" to safeStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateUser(userId: String, banned: Boolean, accountRole: String): Result<Unit> {
        val path = "users_public/$userId"
        return try {
            requireUserId()
            val safeRole = when (accountRole) {
                "USER", "MERCHANT", "ADMIN" -> accountRole
                else -> "USER"
            }
            db.collection("users_public").document(userId).update(
                mapOf(
                    "banned" to banned,
                    "accountRole" to safeRole,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateReportStatus(reportId: String, newStatus: String): Result<Unit> {
        val path = "reports/$reportId"
        return try {
            requireUserId()
            val safeStatus = if (newStatus == "DISMISSED") "DISMISSED" else "RESOLVED"
            db.collection("reports").document(reportId).update(
                mapOf(
                    "status" to safeStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpsertCategory(
        categoryId: String,
        titleAr: String,
        active: Boolean,
        sortOrder: Long,
        existingCategoryIds: Set<String> = emptySet()
    ): Result<Unit> {
        val path = "categories/$categoryId"
        return try {
            requireUserId()
            require(VALID_ID_REGEX.matches(categoryId))
            val batch = db.batch()
            MarketplaceCategory.listingCategories.forEachIndexed { idx, cat ->
                if (cat.id == categoryId) {
                    batch.set(
                        db.collection("categories").document(cat.id),
                        mapOf(
                            "titleAr" to titleAr.trim().take(60),
                            "active" to active,
                            "sortOrder" to sortOrder.coerceIn(0L, 100L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else if (cat.id !in existingCategoryIds) {
                    batch.set(
                        db.collection("categories").document(cat.id),
                        mapOf(
                            "titleAr" to cat.titleAr,
                            "active" to true,
                            "sortOrder" to idx.toLong(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
