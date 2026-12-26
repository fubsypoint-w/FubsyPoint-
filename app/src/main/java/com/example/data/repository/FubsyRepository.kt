package com.example.data.repository

import com.example.data.backup.BackupSerializer
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AppErrorLog
import com.example.data.model.BOOTSTRAP_OWNER_EMAIL
import com.example.data.model.AuditLog
import com.example.data.model.BookingStatus
import com.example.data.model.DefaultStudioCategories
import com.example.data.model.Department
import com.example.data.model.Franchise
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationType
import com.example.data.model.ProcessedFileRecord
import com.example.data.model.SupportTicket
import com.example.data.model.SystemBackupRecord
import com.example.data.model.SystemConfig
import com.example.data.model.PLATFORM_FEE_RATE
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentStatus
import com.example.data.model.ProviderApplication
import com.example.data.model.ProviderStatus
import com.example.data.model.StudioBooking
import com.example.data.model.StudioCategory
import com.example.data.model.StudioService
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale
import kotlin.math.roundToLong

private val ESTIMATE = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

class FubsyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun currentUserEmail(): String =
        auth.currentUser?.email.orEmpty()

    private fun isBootstrapOwner(): Boolean =
        auth.currentUser?.email.equals(BOOTSTRAP_OWNER_EMAIL, ignoreCase = true) &&
            auth.currentUser?.isEmailVerified == true

    private fun <T> Flow<T>.logAndRethrow(
        operationType: OperationType,
        path: String,
        expectedUid: String,
    ): Flow<T> = catch { error ->
        val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsErr == null && error is CancellationException) throw error
        val exToLog = fsErr ?: (error as? Exception)
        if (exToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exToLog, operationType, path)
        }
        throw error
    }

    // ==================== OBSERVE STREAMS ====================

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) snapshot.toObject(UserProfile::class.java, ESTIMATE) else null
            }
            .logAndRethrow(OperationType.GET, "users/$userId", userId)

    fun observeAllUsers(adminUid: String): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { it.toObjects(UserProfile::class.java, ESTIMATE) }
            .logAndRethrow(OperationType.LIST, "users", adminUid)

    fun observeCategories(uid: String): Flow<List<StudioCategory>> =
        db.collection("categories")
            .snapshots()
            .map { snap ->
                snap.toObjects(StudioCategory::class.java, ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logAndRethrow(OperationType.LIST, "categories", uid)

    fun observeActiveServices(uid: String): Flow<List<StudioService>> =
        db.collection("services")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(StudioService::class.java, ESTIMATE)
                    .sortedByDescending { it.featured }
            }
            .logAndRethrow(OperationType.LIST, "services?active=true", uid)

    fun observeProviderServices(providerId: String): Flow<List<StudioService>> =
        db.collection("services")
            .whereEqualTo("providerId", providerId)
            .snapshots()
            .map { it.toObjects(StudioService::class.java, ESTIMATE) }
            .logAndRethrow(OperationType.LIST, "services?providerId=$providerId", providerId)

    fun observeAllServices(adminUid: String): Flow<List<StudioService>> =
        db.collection("services")
            .snapshots()
            .map { it.toObjects(StudioService::class.java, ESTIMATE) }
            .logAndRethrow(OperationType.LIST, "services", adminUid)

    fun observeCustomerBookings(customerId: String): Flow<List<StudioBooking>> =
        db.collection("bookings")
            .whereEqualTo("customerId", customerId)
            .snapshots()
            .map { snap ->
                snap.toObjects(StudioBooking::class.java, ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAndRethrow(OperationType.LIST, "bookings?customerId=$customerId", customerId)

    fun observeProviderBookings(providerId: String): Flow<List<StudioBooking>> =
        db.collection("bookings")
            .whereEqualTo("providerId", providerId)
            .snapshots()
            .map { snap ->
                snap.toObjects(StudioBooking::class.java, ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAndRethrow(OperationType.LIST, "bookings?providerId=$providerId", providerId)

    fun observeAllBookings(adminUid: String): Flow<List<StudioBooking>> =
        db.collection("bookings")
            .snapshots()
            .map { snap ->
                snap.toObjects(StudioBooking::class.java, ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAndRethrow(OperationType.LIST, "bookings", adminUid)

    fun observeCustomerPayments(customerId: String): Flow<List<PaymentRecord>> =
        db.collection("payments")
            .whereEqualTo("customerId", customerId)
            .snapshots()
            .map { snap ->
                snap.toObjects(PaymentRecord::class.java, ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAndRethrow(OperationType.LIST, "payments?customerId=$customerId", customerId)

    fun observeProviderPayments(providerId: String): Flow<List<PaymentRecord>> =
        db.collection("payments")
            .whereEqualTo("providerId", providerId)
            .snapshots()
            .map { snap ->
                snap.toObjects(PaymentRecord::class.java, ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAndRethrow(OperationType.LIST, "payments?providerId=$providerId", providerId)

    fun observeAllPayments(adminUid: String): Flow<List<PaymentRecord>> =
        db.collection("payments")
            .snapshots()
            .map { snap ->
                snap.toObjects(PaymentRecord::class.java, ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAndRethrow(OperationType.LIST, "payments", adminUid)

    fun observeNotifications(userId: String): Flow<List<NotificationItem>> =
        db.collection("notifications")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(NotificationItem::class.java, ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAndRethrow(OperationType.LIST, "notifications?userId=$userId", userId)

    fun observeProviderApplications(adminUid: String): Flow<List<ProviderApplication>> =
        db.collection("providerApplications")
            .snapshots()
            .map { snap ->
                snap.toObjects(ProviderApplication::class.java, ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAndRethrow(OperationType.LIST, "providerApplications", adminUid)

    fun observeOwnApplication(providerId: String): Flow<ProviderApplication?> =
        db.collection("providerApplications").document(providerId)
            .snapshots()
            .map { snap ->
                if (snap.exists()) snap.toObject(ProviderApplication::class.java, ESTIMATE) else null
            }
            .logAndRethrow(OperationType.GET, "providerApplications/$providerId", providerId)

    fun observeDepartments(adminUid: String): Flow<List<Department>> =
        db.collection("departments")
            .snapshots()
            .map { snap ->
                snap.toObjects(Department::class.java, ESTIMATE)
                    .sortedBy { it.name.lowercase(Locale.ROOT) }
            }
            .logAndRethrow(OperationType.LIST, "departments", adminUid)

    fun observeFranchises(adminUid: String): Flow<List<Franchise>> =
        db.collection("franchises")
            .snapshots()
            .map { snap ->
                snap.toObjects(Franchise::class.java, ESTIMATE)
                    .sortedBy { it.name.lowercase(Locale.ROOT) }
            }
            .logAndRethrow(OperationType.LIST, "franchises", adminUid)

    fun observeSystemConfig(uid: String): Flow<SystemConfig> =
        db.collection("systemConfig").document("global")
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(SystemConfig::class.java, ESTIMATE) ?: SystemConfig()
                } else {
                    SystemConfig()
                }
            }
            .logAndRethrow(OperationType.GET, "systemConfig/global", uid)

    fun observeAuditLogs(adminUid: String): Flow<List<AuditLog>> =
        db.collection("auditLogs")
            .snapshots()
            .map { snap ->
                snap.toObjects(AuditLog::class.java, ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    .take(100)
            }
            .logAndRethrow(OperationType.LIST, "auditLogs", adminUid)

    fun observeSupportTickets(userId: String, isAdmin: Boolean): Flow<List<SupportTicket>> =
        (if (isAdmin) db.collection("supportTickets") else db.collection("supportTickets").whereEqualTo("userId", userId))
            .snapshots()
            .map { snap ->
                snap.toObjects(SupportTicket::class.java, ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAndRethrow(OperationType.LIST, "supportTickets", userId)

    fun observeProcessedFiles(userId: String): Flow<List<ProcessedFileRecord>> =
        db.collection("processedFiles")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(ProcessedFileRecord::class.java, ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAndRethrow(OperationType.LIST, "processedFiles?userId=$userId", userId)

    fun observeSystemBackups(adminUid: String): Flow<List<SystemBackupRecord>> =
        db.collection("systemBackups")
            .snapshots()
            .map { snap ->
                snap.toObjects(SystemBackupRecord::class.java, ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAndRethrow(OperationType.LIST, "systemBackups", adminUid)

    fun observeErrorLogs(adminUid: String): Flow<List<AppErrorLog>> =
        db.collection("errorLogs")
            .snapshots()
            .map { snap ->
                snap.toObjects(AppErrorLog::class.java, ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    .take(60)
            }
            .logAndRethrow(OperationType.LIST, "errorLogs", adminUid)

    fun observePendingSync(uid: String): Flow<Boolean> =
        db.collection("categories")
            .snapshots()
            .map { snap -> snap.metadata.hasPendingWrites() }
            .catch { emit(false) }

    // ==================== MUTATIONS ====================

    suspend fun registerUserProfile(
        fullName: String,
        phone: String,
        city: String,
        requestedRole: UserRole,
        businessName: String,
        categorySummary: String,
        portfolioNote: String,
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "users/$uid"
        return try {
            val cleanName = fullName.trim().take(100)
            require(cleanName.length >= 2) { "Please enter your full name (min 2 characters)." }
            val email = currentUserEmail().ifBlank { "member@fubsypoint.app" }
            val ownerBootstrap = isBootstrapOwner()
            val effectiveRole = when {
                ownerBootstrap -> UserRole.OWNER
                requestedRole == UserRole.PROVIDER -> UserRole.PROVIDER
                else -> UserRole.CUSTOMER
            }
            val effectiveProviderStatus = when {
                ownerBootstrap -> ProviderStatus.APPROVED
                requestedRole == UserRole.PROVIDER -> ProviderStatus.PENDING
                else -> ProviderStatus.NONE
            }
            val photoUrl = auth.currentUser?.photoUrl?.toString()?.take(500)

            val payload = hashMapOf<String, Any?>(
                "userId" to uid,
                "fullName" to cleanName,
                "email" to email,
                "phone" to phone.trim().take(32).ifBlank { null },
                "city" to city.trim().take(80).ifBlank { null },
                "role" to effectiveRole.name,
                "providerStatus" to effectiveProviderStatus.name,
                "businessName" to businessName.trim().take(120).ifBlank { null },
                "photoUrl" to photoUrl,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }

            db.collection("users").document(uid).set(payload).await()

            if (ownerBootstrap) {
                val adminPayload = mapOf(
                    "userId" to uid,
                    "email" to email,
                    "level" to "OWNER",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
                db.collection("admins").document(uid).set(adminPayload).await()
                seedDefaultCategoriesInternal()
            } else if (requestedRole == UserRole.PROVIDER) {
                val appPayload = hashMapOf<String, Any?>(
                    "providerId" to uid,
                    "applicantName" to cleanName,
                    "businessName" to businessName.trim().ifBlank { "$cleanName Studio" }.take(120),
                    "city" to city.trim().ifBlank { "India" }.take(80),
                    "phone" to phone.trim().ifBlank { "0000000000" }.take(32),
                    "categorySummary" to categorySummary.trim().ifBlank { "Photography Studio" }.take(300),
                    "portfolioNote" to portfolioNote.trim().take(600).ifBlank { null },
                    "status" to ProviderStatus.PENDING.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                db.collection("providerApplications").document(uid).set(appPayload).await()
            }

            sendNotificationInternal(
                targetUserId = uid,
                title = if (ownerBootstrap) "Owner Console Ready" else "Welcome to Fubsy Point",
                body = when {
                    ownerBootstrap -> "Your Main Owner & Admin dashboard is active with ${DefaultStudioCategories.all.size} studio modules."
                    requestedRole == UserRole.PROVIDER -> "Your provider application is submitted and awaiting Owner approval."
                    else -> "Explore ${DefaultStudioCategories.all.size} service studios and book verified spaces."
                },
                type = if (requestedRole == UserRole.PROVIDER) NotificationType.APPROVAL else NotificationType.SYSTEM,
                relatedId = uid,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        fullName: String,
        phone: String,
        city: String,
        businessName: String,
        bio: String,
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "users/$uid"
        return try {
            val cleanName = fullName.trim().take(100)
            require(cleanName.length >= 2) { "Name must be at least 2 characters." }
            val updates = hashMapOf<String, Any?>(
                "fullName" to cleanName,
                "phone" to phone.trim().take(32),
                "city" to city.trim().take(80),
                "businessName" to businessName.trim().take(120),
                "bio" to bio.trim().take(500),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun applyAsProvider(
        applicantName: String,
        businessName: String,
        city: String,
        phone: String,
        categorySummary: String,
        portfolioNote: String,
        isResubmission: Boolean,
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "providerApplications/$uid"
        return try {
            val biz = businessName.trim().take(120)
            val cleanCity = city.trim().take(80)
            val cleanPhone = phone.trim().take(32)
            require(biz.length >= 2) { "Please enter your studio or business name." }
            require(cleanCity.length >= 2) { "Please enter your city." }
            require(cleanPhone.length >= 5) { "Please enter a valid phone number." }

            if (isResubmission) {
                db.collection("providerApplications").document(uid).update(
                    mapOf(
                        "applicantName" to applicantName.trim().take(100),
                        "businessName" to biz,
                        "city" to cleanCity,
                        "phone" to cleanPhone,
                        "categorySummary" to categorySummary.trim().ifBlank { "Multi-category Studio" }.take(300),
                        "portfolioNote" to portfolioNote.trim().take(600),
                        "status" to ProviderStatus.PENDING.name,
                        "reviewNote" to "",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                val appPayload = hashMapOf<String, Any?>(
                    "providerId" to uid,
                    "applicantName" to applicantName.trim().take(100),
                    "businessName" to biz,
                    "city" to cleanCity,
                    "phone" to cleanPhone,
                    "categorySummary" to categorySummary.trim().ifBlank { "Multi-category Studio" }.take(300),
                    "portfolioNote" to portfolioNote.trim().take(600).ifBlank { null },
                    "status" to ProviderStatus.PENDING.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                db.collection("providerApplications").document(uid).set(appPayload).await()

                db.collection("users").document(uid).update(
                    mapOf(
                        "role" to UserRole.PROVIDER.name,
                        "providerStatus" to ProviderStatus.PENDING.name,
                        "businessName" to biz,
                        "phone" to cleanPhone,
                        "city" to cleanCity,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            sendNotificationInternal(
                targetUserId = uid,
                title = "Application Submitted",
                body = "$biz is now pending Owner/Admin approval.",
                type = NotificationType.APPROVAL,
                relatedId = uid,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewProviderApplication(
        providerId: String,
        businessName: String,
        approve: Boolean,
        reviewNote: String,
    ): Result<Unit> {
        val path = "providerApplications/$providerId"
        return try {
            requireUserId()
            val newStatus = if (approve) ProviderStatus.APPROVED.name else ProviderStatus.REJECTED.name
            val note = reviewNote.trim().take(300)

            db.collection("providerApplications").document(providerId).update(
                mapOf(
                    "status" to newStatus,
                    "reviewNote" to note,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            db.collection("users").document(providerId).update(
                mapOf(
                    "role" to UserRole.PROVIDER.name,
                    "providerStatus" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            sendNotificationInternal(
                targetUserId = providerId,
                title = if (approve) "Provider Account Approved" else "Application Needs Update",
                body = if (approve) {
                    "$businessName is now verified! You can list services across all ${DefaultStudioCategories.all.size} Fubsy Point studios."
                } else {
                    "Review note: ${note.ifBlank { "Please update your studio details and resubmit." }}"
                },
                type = NotificationType.APPROVAL,
                relatedId = providerId,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultCategories(): Result<Unit> = try {
        requireUserId()
        seedDefaultCategoriesInternal()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "categories")
        Result.failure(e)
    }

    private suspend fun seedDefaultCategoriesInternal() {
        val batch = db.batch()
        for (cat in DefaultStudioCategories.all) {
            val docRef = db.collection("categories").document(cat.id)
            val payload = hashMapOf<String, Any>(
                "name" to cat.name,
                "banglaName" to cat.banglaName,
                "description" to cat.description,
                "iconKey" to cat.iconKey,
                "sortOrder" to cat.sortOrder,
                "startingPrice" to cat.startingPrice,
                "active" to cat.active,
                "featured" to cat.featured,
                "moduleKey" to cat.moduleKey,
                "bannerUrl" to cat.bannerUrl,
                "requiredDocs" to cat.requiredDocs,
                "apiIntegrationKey" to cat.apiIntegrationKey,
                "assignedDepartmentId" to cat.assignedDepartmentId,
                "customerVisible" to cat.customerVisible,
                "providerVisible" to cat.providerVisible,
                "requiresBooking" to cat.requiresBooking,
                "requiresPayment" to cat.requiresPayment,
                "published" to cat.published,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            batch.set(docRef, payload)
        }
        batch.commit().await()
        appendAuditLogInternal(
            action = "SYNC_STUDIOS",
            targetType = "categories",
            targetId = "all_32",
            summary = "Synced all ${DefaultStudioCategories.all.size} configurable studios to registry.",
        )
    }

    suspend fun saveCategory(
        categoryId: String?,
        name: String,
        description: String,
        iconKey: String,
        startingPrice: Double,
        sortOrder: Long,
        active: Boolean,
        featured: Boolean,
        banglaName: String = "",
        moduleKey: String = "",
        bannerUrl: String = "",
        requiredDocs: String = "",
        apiIntegrationKey: String = "",
        assignedDepartmentId: String = "",
        customerVisible: Boolean = true,
        providerVisible: Boolean = true,
        requiresBooking: Boolean = true,
        requiresPayment: Boolean = true,
        published: Boolean = true,
    ): Result<Unit> {
        val docId = categoryId?.takeIf { it.isNotBlank() }
            ?: "cat_${name.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "_").trim('_').take(32)}"
                .ifBlank { "cat_${System.currentTimeMillis()}" }
        val path = "categories/$docId"
        return try {
            requireUserId()
            require(name.trim().length >= 2) { "Studio name must be at least 2 characters." }
            require(description.trim().length >= 2) { "Please add a short studio description." }
            require(startingPrice >= 0.0) { "Starting price cannot be negative." }

            val cleanBanner = bannerUrl.trim().take(500)
            if (cleanBanner.isNotBlank()) {
                require(cleanBanner.startsWith("https://")) { "Banner URL must start with https://" }
            }

            val cleanName = name.trim().take(80)
            val normalizedName = cleanName.lowercase(Locale.ROOT)
            val docRef = db.collection("categories").document(docId)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val allCats = db.collection("categories").get().await()
                val dupName = allCats.documents.any { doc ->
                    doc.id != docId &&
                        doc.getString("name")?.trim()?.lowercase(Locale.ROOT) == normalizedName
                }
                if (dupName) {
                    throw IllegalArgumentException("A studio named '$cleanName' already exists.")
                }
            }
            val common = mapOf(
                "name" to cleanName,
                "banglaName" to banglaName.trim().take(120),
                "description" to description.trim().take(300),
                "iconKey" to iconKey.take(40).ifBlank { "document" },
                "sortOrder" to sortOrder.coerceIn(0L, 1000L),
                "startingPrice" to startingPrice,
                "active" to active,
                "featured" to featured,
                "moduleKey" to moduleKey.trim().take(60),
                "bannerUrl" to cleanBanner,
                "requiredDocs" to requiredDocs.trim().take(400),
                "apiIntegrationKey" to apiIntegrationKey.trim().take(80),
                "assignedDepartmentId" to assignedDepartmentId.trim().take(128),
                "customerVisible" to customerVisible,
                "providerVisible" to providerVisible,
                "requiresBooking" to requiresBooking,
                "requiresPayment" to requiresPayment,
                "published" to published,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (existing.exists()) {
                docRef.update(common).await()
            } else {
                docRef.set(common + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
            appendAuditLogInternal(
                action = if (existing.exists()) "UPDATE_STUDIO" else "CREATE_STUDIO",
                targetType = "categories",
                targetId = docId,
                summary = "${if (existing.exists()) "Updated" else "Created"} studio '${name.trim()}' (active=$active, published=$published).",
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveService(
        serviceId: String?,
        providerName: String,
        categoryId: String,
        categoryName: String,
        title: String,
        description: String,
        pricePerHour: Double,
        capacity: Long,
        location: String,
        amenities: String,
        imageUrl: String,
        active: Boolean,
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val docRef = if (serviceId.isNullOrBlank()) {
            db.collection("services").document()
        } else {
            db.collection("services").document(serviceId)
        }
        return try {
            val cleanTitle = title.trim().take(120)
            val cleanDesc = description.trim().take(1000)
            val cleanLoc = location.trim().take(160)
            require(cleanTitle.length >= 3) { "Studio title must be at least 3 characters." }
            require(cleanDesc.length >= 5) { "Please add a studio description (min 5 characters)." }
            require(pricePerHour >= 1.0) { "Hourly rate must be at least 1." }
            require(cleanLoc.length >= 2) { "Please enter studio location." }

            if (serviceId.isNullOrBlank()) {
                val normalizedTitle = cleanTitle.lowercase(Locale.ROOT)
                val catServices = db.collection("services")
                    .whereEqualTo("categoryId", categoryId)
                    .get()
                    .await()
                val dupTitle = catServices.documents.any { doc ->
                    doc.getString("title")?.trim()?.lowercase(Locale.ROOT) == normalizedTitle
                }
                if (dupTitle) {
                    throw IllegalArgumentException("A service named '$cleanTitle' already exists in $categoryName.")
                }
                val payload = hashMapOf<String, Any?>(
                    "providerId" to uid,
                    "providerName" to providerName.trim().ifBlank { "Verified Studio" }.take(120),
                    "categoryId" to categoryId,
                    "categoryName" to categoryName.take(80),
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "pricePerHour" to pricePerHour,
                    "capacity" to capacity.coerceIn(1L, 1000L),
                    "location" to cleanLoc,
                    "amenities" to amenities.trim().take(400).ifBlank { null },
                    "imageUrl" to imageUrl.trim().take(500).ifBlank { null },
                    "active" to active,
                    "featured" to false,
                    "rating" to 4.9,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "providerName" to providerName.trim().ifBlank { "Verified Studio" }.take(120),
                        "categoryId" to categoryId,
                        "categoryName" to categoryName.take(80),
                        "title" to cleanTitle,
                        "description" to cleanDesc,
                        "pricePerHour" to pricePerHour,
                        "capacity" to capacity.coerceIn(1L, 1000L),
                        "location" to cleanLoc,
                        "amenities" to amenities.trim().take(400),
                        "imageUrl" to imageUrl.trim().take(500),
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleServiceModeration(
        serviceId: String,
        active: Boolean,
        featured: Boolean,
    ): Result<Unit> = try {
        requireUserId()
        db.collection("services").document(serviceId).update(
            mapOf(
                "active" to active,
                "featured" to featured,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "services/$serviceId")
        Result.failure(e)
    }

    suspend fun deleteService(serviceId: String): Result<Unit> = try {
        requireUserId()
        db.collection("services").document(serviceId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "services/$serviceId")
        Result.failure(e)
    }

    suspend fun createBooking(
        customerName: String,
        service: StudioService,
        bookingDate: String,
        timeSlot: String,
        hours: Long,
        paymentMethod: PaymentMethod,
        payNow: Boolean,
        notes: String,
    ): Result<String> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val docRef = db.collection("bookings").document()
        return try {
            val safeHours = hours.coerceIn(1L, 24L)
            val total = (service.pricePerHour * safeHours * 100.0).roundToLong() / 100.0
            val code = "FP-${(1000..9999).random()}"
            val paymentStatus = if (payNow && paymentMethod != PaymentMethod.CASH) {
                PaymentStatus.PAID.name
            } else {
                PaymentStatus.UNPAID.name
            }

            val payload = hashMapOf<String, Any?>(
                "bookingCode" to code,
                "customerId" to uid,
                "customerName" to customerName.trim().ifBlank { "Customer" }.take(100),
                "providerId" to service.providerId,
                "providerName" to service.providerName.take(120),
                "serviceId" to service.id,
                "serviceTitle" to service.title.take(120),
                "categoryId" to service.categoryId,
                "categoryName" to service.categoryName.take(80),
                "bookingDate" to bookingDate.trim().take(32),
                "timeSlot" to timeSlot.trim().take(40),
                "hours" to safeHours,
                "totalAmount" to total,
                "status" to BookingStatus.PENDING.name,
                "paymentStatus" to paymentStatus,
                "paymentMethod" to paymentMethod.name,
                "notes" to notes.trim().take(500).ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }

            docRef.set(payload).await()

            if (paymentStatus == PaymentStatus.PAID.name) {
                createPaymentRecordInternal(
                    bookingId = docRef.id,
                    customerId = uid,
                    customerName = customerName.ifBlank { "Customer" },
                    providerId = service.providerId,
                    providerName = service.providerName,
                    serviceTitle = service.title,
                    amount = total,
                    method = paymentMethod,
                )
            }

            sendNotificationInternal(
                targetUserId = service.providerId,
                title = "New Booking Request ($code)",
                body = "${customerName.ifBlank { "A customer" }} requested ${service.title} on $bookingDate ($timeSlot).",
                type = NotificationType.BOOKING,
                relatedId = docRef.id,
            )
            sendNotificationInternal(
                targetUserId = uid,
                title = "Booking Submitted ($code)",
                body = "Your reservation for ${service.title} is awaiting provider confirmation.",
                type = NotificationType.BOOKING,
                relatedId = docRef.id,
            )
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordPaymentForBooking(
        booking: StudioBooking,
        method: PaymentMethod,
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        return try {
            db.collection("bookings").document(booking.id).update(
                mapOf(
                    "paymentStatus" to PaymentStatus.PAID.name,
                    "paymentMethod" to method.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            createPaymentRecordInternal(
                bookingId = booking.id,
                customerId = uid,
                customerName = booking.customerName,
                providerId = booking.providerId,
                providerName = booking.providerName,
                serviceTitle = booking.serviceTitle,
                amount = booking.totalAmount,
                method = method,
            )

            sendNotificationInternal(
                targetUserId = booking.providerId,
                title = "Payment Received (${booking.bookingCode})",
                body = "${booking.customerName} completed payment for ${booking.serviceTitle}.",
                type = NotificationType.PAYMENT,
                relatedId = booking.id,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "bookings/${booking.id}")
            Result.failure(e)
        }
    }

    private suspend fun createPaymentRecordInternal(
        bookingId: String,
        customerId: String,
        customerName: String,
        providerId: String,
        providerName: String,
        serviceTitle: String,
        amount: Double,
        method: PaymentMethod,
    ) {
        val fee = (amount * PLATFORM_FEE_RATE * 100.0).roundToLong() / 100.0
        val net = ((amount - fee) * 100.0).roundToLong() / 100.0
        val refCode = "TXN-${System.currentTimeMillis().toString().takeLast(6)}-${(10..99).random()}"
        val payDoc = db.collection("payments").document()
        payDoc.set(
            mapOf(
                "bookingId" to bookingId,
                "customerId" to customerId,
                "customerName" to customerName.take(100),
                "providerId" to providerId,
                "providerName" to providerName.take(120),
                "serviceTitle" to serviceTitle.take(120),
                "amount" to amount,
                "platformFee" to fee,
                "providerNet" to net,
                "method" to method.name,
                "status" to "COMPLETED",
                "referenceCode" to refCode,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun updateBookingStatus(
        booking: StudioBooking,
        newStatus: BookingStatus,
    ): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("bookings").document(booking.id).update(
            mapOf(
                "status" to newStatus.name,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()

        val notifyTarget = if (uid == booking.customerId) booking.providerId else booking.customerId
        sendNotificationInternal(
            targetUserId = notifyTarget,
            title = "Booking ${newStatus.name.lowercase(Locale.ROOT).replaceFirstChar { it.uppercase() }} (${booking.bookingCode})",
            body = "${booking.serviceTitle} on ${booking.bookingDate} is now ${newStatus.name.lowercase(Locale.ROOT)}.",
            type = NotificationType.BOOKING,
            relatedId = booking.id,
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "bookings/${booking.id}")
        Result.failure(e)
    }

    suspend fun refundPayment(payment: PaymentRecord): Result<Unit> = try {
        requireUserId()
        db.collection("payments").document(payment.id).update(
            mapOf(
                "status" to "REFUNDED",
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        db.collection("bookings").document(payment.bookingId).update(
            mapOf(
                "paymentStatus" to PaymentStatus.REFUNDED.name,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        sendNotificationInternal(
            targetUserId = payment.customerId,
            title = "Payment Refunded",
            body = "Refund processed for ${payment.serviceTitle} (${payment.referenceCode}).",
            type = NotificationType.PAYMENT,
            relatedId = payment.bookingId,
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "payments/${payment.id}")
        Result.failure(e)
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> = try {
        requireUserId()
        db.collection("notifications").document(notificationId).update(
            mapOf("read" to true)
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "notifications/$notificationId")
        Result.failure(e)
    }

    suspend fun markAllNotificationsRead(notifications: List<NotificationItem>): Result<Unit> = try {
        requireUserId()
        val unread = notifications.filter { !it.read && it.id.isNotBlank() }
        if (unread.isNotEmpty()) {
            val batch = db.batch()
            for (item in unread) {
                batch.update(db.collection("notifications").document(item.id), "read", true)
            }
            batch.commit().await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "notifications")
        Result.failure(e)
    }

    suspend fun saveDepartment(
        departmentId: String?,
        name: String,
        headName: String,
        description: String,
        active: Boolean,
    ): Result<Unit> {
        val docRef = if (departmentId.isNullOrBlank()) {
            db.collection("departments").document()
        } else {
            db.collection("departments").document(departmentId)
        }
        return try {
            requireUserId()
            require(name.trim().length >= 2) { "Department name must be at least 2 characters." }
            require(headName.trim().length >= 2) { "Department head name is required." }
            if (departmentId.isNullOrBlank()) {
                val cleanName = name.trim().take(80)
                val normalizedName = cleanName.lowercase(Locale.ROOT)
                val allDepts = db.collection("departments").get().await()
                val dupDept = allDepts.documents.any { doc ->
                    doc.getString("name")?.trim()?.lowercase(Locale.ROOT) == normalizedName
                }
                if (dupDept) {
                    throw IllegalArgumentException("Department '$cleanName' already exists.")
                }
                docRef.set(
                    mapOf(
                        "name" to cleanName,
                        "headName" to headName.trim().take(100),
                        "description" to description.trim().ifBlank { "Operational department" }.take(300),
                        "active" to active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to name.trim().take(80),
                        "headName" to headName.trim().take(100),
                        "description" to description.trim().ifBlank { "Operational department" }.take(300),
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteDepartment(departmentId: String): Result<Unit> = try {
        requireUserId()
        db.collection("departments").document(departmentId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "departments/$departmentId")
        Result.failure(e)
    }

    suspend fun saveFranchise(
        franchiseId: String?,
        code: String,
        name: String,
        ownerName: String,
        city: String,
        state: String,
        phone: String,
        status: String,
    ): Result<Unit> {
        val docRef = if (franchiseId.isNullOrBlank()) {
            db.collection("franchises").document()
        } else {
            db.collection("franchises").document(franchiseId)
        }
        return try {
            requireUserId()
            val cleanCode = code.trim().uppercase(Locale.ROOT).take(32).ifBlank { "FP-${(100..999).random()}" }
            require(name.trim().length >= 2) { "Franchise name is required." }
            require(ownerName.trim().length >= 2) { "Owner name is required." }
            require(city.trim().length >= 2 && state.trim().length >= 2) { "City and state are required." }
            require(phone.trim().length >= 5) { "Valid phone number is required." }
            val safeStatus = if (status in listOf("ACTIVE", "PENDING", "SUSPENDED")) status else "ACTIVE"

            if (franchiseId.isNullOrBlank()) {
                val allFranchises = db.collection("franchises").get().await()
                val dupCode = allFranchises.documents.any { doc ->
                    doc.getString("code")?.trim()?.uppercase(Locale.ROOT) == cleanCode
                }
                if (dupCode) {
                    throw IllegalArgumentException("Franchise code '$cleanCode' already exists.")
                }
                docRef.set(
                    mapOf(
                        "code" to cleanCode,
                        "name" to name.trim().take(120),
                        "ownerName" to ownerName.trim().take(100),
                        "city" to city.trim().take(80),
                        "state" to state.trim().take(80),
                        "phone" to phone.trim().take(32),
                        "status" to safeStatus,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to name.trim().take(120),
                        "ownerName" to ownerName.trim().take(100),
                        "city" to city.trim().take(80),
                        "state" to state.trim().take(80),
                        "phone" to phone.trim().take(32),
                        "status" to safeStatus,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteFranchise(franchiseId: String): Result<Unit> = try {
        requireUserId()
        db.collection("franchises").document(franchiseId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "franchises/$franchiseId")
        Result.failure(e)
    }

    suspend fun saveSystemConfig(config: SystemConfig): Result<Unit> = try {
        requireUserId()
        fun safeHttps(raw: String, label: String): String {
            val clean = raw.trim().take(500)
            if (clean.isNotBlank()) require(clean.startsWith("https://")) { "$label must start with https://" }
            return clean
        }
        val payload = mapOf(
            "primaryRegion" to config.primaryRegion.trim().ifBlank { "West Bengal, India" }.take(80),
            "primaryLanguage" to if (config.primaryLanguage == "en") "en" else "bn",
            "turtlemintProUrl" to safeHttps(config.turtlemintProUrl, "Turtlemint Pro URL"),
            "tataAigUrl" to safeHttps(config.tataAigUrl, "Tata AIG URL"),
            "insuranceBannerUrl" to safeHttps(config.insuranceBannerUrl, "Insurance Banner URL"),
            "whatsappSupportNumber" to config.whatsappSupportNumber.trim().take(32),
            "whatsappSupportUrl" to safeHttps(config.whatsappSupportUrl, "WhatsApp Support URL"),
            "announcement" to config.announcement.trim().take(400),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        db.collection("systemConfig").document("global").set(payload).await()
        appendAuditLogInternal(
            action = "UPDATE_CONFIG",
            targetType = "systemConfig",
            targetId = "global",
            summary = "Updated global config (region=${payload["primaryRegion"]}, lang=${payload["primaryLanguage"]}).",
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "systemConfig/global")
        Result.failure(e)
    }

    suspend fun createSupportTicket(
        userName: String,
        subject: String,
        message: String,
        priority: String,
        relatedBookingId: String = "",
    ): Result<Unit> = try {
        val uid = requireUserId()
        require(subject.trim().length >= 2) { "Subject is required." }
        require(message.trim().length >= 2) { "Please describe your issue." }
        val safePriority = if (priority in listOf("LOW", "NORMAL", "HIGH", "URGENT")) priority else "NORMAL"
        val docRef = db.collection("supportTickets").document()
        val payload = hashMapOf<String, Any?>(
            "userId" to uid,
            "userName" to userName.trim().ifBlank { "Member" }.take(100),
            "subject" to subject.trim().take(140),
            "message" to message.trim().take(1000),
            "status" to "OPEN",
            "priority" to safePriority,
            "relatedBookingId" to relatedBookingId.trim().take(128).ifBlank { null },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }
        docRef.set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "supportTickets")
        Result.failure(e)
    }

    suspend fun updateSupportTicket(
        ticketId: String,
        status: String,
        adminReply: String,
    ): Result<Unit> = try {
        requireUserId()
        val safeStatus = if (status in listOf("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED")) status else "IN_PROGRESS"
        db.collection("supportTickets").document(ticketId).update(
            mapOf(
                "status" to safeStatus,
                "adminReply" to adminReply.trim().take(1000),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "supportTickets/$ticketId")
        Result.failure(e)
    }

    suspend fun deleteProcessedFile(fileId: String): Result<Unit> = try {
        requireUserId()
        db.collection("processedFiles").document(fileId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "processedFiles/$fileId")
        Result.failure(e)
    }

    suspend fun createCloudBackup(
        categories: List<StudioCategory>,
        departments: List<Department>,
        franchises: List<Franchise>,
        systemConfig: SystemConfig,
        customSummary: String = "",
    ): Result<Long> = try {
        val uid = requireUserId()
        val email = currentUserEmail().ifBlank { "owner@fubsypoint.app" }
        val json = BackupSerializer.serialize(
            categories = categories,
            departments = departments,
            franchises = franchises,
            systemConfig = systemConfig,
        )
        require(json.length <= 490_000) { "Backup snapshot exceeds maximum payload size." }
        val itemCount = (categories.size + departments.size + franchises.size + 1).toLong()
        val summary = customSummary.trim().ifBlank {
            "${categories.size} studios, ${departments.size} depts, ${franchises.size} franchises"
        }.take(240)

        db.collection("systemBackups").document().set(
            mapOf(
                "createdByUid" to uid,
                "createdByEmail" to email.take(160),
                "summary" to summary,
                "itemCount" to itemCount,
                "payloadJson" to json,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()

        appendAuditLogInternal(
            action = "CREATE_BACKUP",
            targetType = "systemBackups",
            targetId = uid,
            summary = "Created cloud ecosystem backup ($summary).",
        )
        Result.success(itemCount)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "systemBackups")
        logAppError("Backup", "ERROR", e.message ?: "Backup creation failed", "createCloudBackup")
        Result.failure(e)
    }

    suspend fun restoreCloudBackup(payloadJson: String): Result<Int> = try {
        val uid = requireUserId()
        val parsed = BackupSerializer.deserializeAndValidate(payloadJson).getOrThrow()

        // Apply restore cleanly via batched writes (max 450 operations per Firestore batch)
        val ops = mutableListOf<Pair<com.google.firebase.firestore.DocumentReference, Map<String, Any>>>()

        parsed.categories.forEach { cat ->
            val ref = db.collection("categories").document(cat.id)
            ops += ref to mapOf(
                "name" to cat.name,
                "banglaName" to cat.banglaName,
                "description" to cat.description,
                "iconKey" to cat.iconKey,
                "sortOrder" to cat.sortOrder,
                "startingPrice" to cat.startingPrice,
                "active" to cat.active,
                "featured" to cat.featured,
                "moduleKey" to cat.moduleKey,
                "bannerUrl" to cat.bannerUrl,
                "requiredDocs" to cat.requiredDocs,
                "apiIntegrationKey" to cat.apiIntegrationKey,
                "assignedDepartmentId" to cat.assignedDepartmentId,
                "customerVisible" to cat.customerVisible,
                "providerVisible" to cat.providerVisible,
                "requiresBooking" to cat.requiresBooking,
                "requiresPayment" to cat.requiresPayment,
                "published" to cat.published,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        }

        parsed.departments.forEach { dept ->
            val ref = db.collection("departments").document(dept.id)
            ops += ref to mapOf(
                "name" to dept.name,
                "headName" to dept.headName,
                "description" to dept.description.ifBlank { "Operational department" },
                "active" to dept.active,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        }

        parsed.franchises.forEach { fr ->
            val ref = db.collection("franchises").document(fr.id)
            ops += ref to mapOf(
                "code" to fr.code,
                "name" to fr.name,
                "ownerName" to fr.ownerName,
                "city" to fr.city,
                "state" to fr.state,
                "phone" to fr.phone,
                "status" to fr.status,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        }

        ops += db.collection("systemConfig").document("global") to mapOf(
            "primaryRegion" to parsed.systemConfig.primaryRegion.ifBlank { "West Bengal, India" },
            "primaryLanguage" to if (parsed.systemConfig.primaryLanguage == "en") "en" else "bn",
            "turtlemintProUrl" to parsed.systemConfig.turtlemintProUrl,
            "tataAigUrl" to parsed.systemConfig.tataAigUrl,
            "insuranceBannerUrl" to parsed.systemConfig.insuranceBannerUrl,
            "whatsappSupportNumber" to parsed.systemConfig.whatsappSupportNumber,
            "whatsappSupportUrl" to parsed.systemConfig.whatsappSupportUrl,
            "announcement" to parsed.systemConfig.announcement,
            "updatedAt" to FieldValue.serverTimestamp(),
        )

        ops.chunked(400).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { (ref, payload) -> batch.set(ref, payload) }
            batch.commit().await()
        }

        appendAuditLogInternal(
            action = "RESTORE_BACKUP",
            targetType = "systemBackups",
            targetId = uid,
            summary = "Restored ${parsed.categories.size} studios, ${parsed.departments.size} depts, ${parsed.franchises.size} franchises.",
        )
        Result.success(parsed.totalItemCount)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "systemBackups/restore")
        logAppError("BackupRestore", "ERROR", e.message ?: "Restore failed", "restoreCloudBackup")
        Result.failure(e)
    }

    suspend fun deleteCloudBackup(backupId: String): Result<Unit> = try {
        requireUserId()
        db.collection("systemBackups").document(backupId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "systemBackups/$backupId")
        Result.failure(e)
    }

    suspend fun logAppError(
        source: String,
        severity: String = "ERROR",
        message: String,
        context: String = "",
    ) {
        val uid = auth.currentUser?.uid ?: return
        val safeSeverity = if (severity in listOf("INFO", "WARN", "ERROR", "FATAL")) severity else "ERROR"
        try {
            db.collection("errorLogs").document().set(
                mapOf(
                    "userId" to uid,
                    "source" to source.trim().ifBlank { "App" }.take(80),
                    "severity" to safeSeverity,
                    "message" to message.trim().ifBlank { "Unexpected error" }.take(500),
                    "context" to context.trim().take(400),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Never crash or recurse if telemetry fails while offline
        }
    }

    private suspend fun appendAuditLogInternal(
        action: String,
        targetType: String,
        targetId: String,
        summary: String,
    ) {
        val uid = auth.currentUser?.uid ?: return
        val email = auth.currentUser?.email.orEmpty().ifBlank { "owner@fubsypoint.app" }
        try {
            val docRef = db.collection("auditLogs").document()
            docRef.set(
                mapOf(
                    "actorUid" to uid,
                    "actorEmail" to email.take(160),
                    "action" to action.take(60),
                    "targetType" to targetType.take(60),
                    "targetId" to targetId.take(128),
                    "summary" to summary.take(400),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Best-effort governance log should not block primary action
        }
    }

    private suspend fun sendNotificationInternal(
        targetUserId: String,
        title: String,
        body: String,
        type: NotificationType,
        relatedId: String? = null,
    ) {
        if (targetUserId.isBlank()) return
        val docRef = db.collection("notifications").document()
        val payload = hashMapOf<String, Any?>(
            "userId" to targetUserId,
            "title" to title.take(120),
            "body" to body.take(500),
            "type" to type.name,
            "read" to false,
            "relatedId" to relatedId?.take(128)?.ifBlank { null },
            "createdAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }
        docRef.set(payload).await()
    }
}
