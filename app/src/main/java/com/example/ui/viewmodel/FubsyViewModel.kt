package com.example.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiChatMessage
import com.example.data.ai.FubsyAiService
import com.example.data.firebase.UiState
import com.example.data.firebase.friendlyFirestoreMessage
import com.example.data.model.AppErrorLog
import com.example.data.model.AuditLog
import com.example.data.model.BookingStatus
import com.example.data.model.DefaultStudioCategories
import com.example.data.model.Department
import com.example.data.model.Franchise
import com.example.data.model.NotificationItem
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentRecord
import com.example.data.model.ProcessedFileRecord
import com.example.data.model.ProviderApplication
import com.example.data.model.StudioBooking
import com.example.data.model.StudioCategory
import com.example.data.model.StudioService
import com.example.data.model.SupportTicket
import com.example.data.model.SystemBackupRecord
import com.example.data.model.SystemConfig
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.WorkspaceMode
import com.example.ui.i18n.AppLanguage
import com.example.data.repository.FubsyRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FubsyViewModel(
    private val repository: FubsyRepository,
    val currentUserId: String,
    private val aiService: FubsyAiService = FubsyAiService(),
) : ViewModel() {

    private val _selectedMode = MutableStateFlow<WorkspaceMode?>(null)
    val selectedMode: StateFlow<WorkspaceMode?> = _selectedMode.asStateFlow()

    // Primary language: Bengali (West Bengal, India); Secondary: English
    private val _language = MutableStateFlow(AppLanguage.BENGALI)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    fun toggleLanguage() {
        _language.value = if (_language.value == AppLanguage.BENGALI) AppLanguage.ENGLISH else AppLanguage.BENGALI
    }

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private fun <T> Flow<T>.toUiStateFlow(
        initial: UiState<T> = UiState.Loading,
        fallbackError: String,
    ): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                emit(UiState.Error(friendlyFirestoreMessage(error, fallbackError)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = initial,
            )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiStateFlow(fallbackError = "Unable to load profile.")

    val categories: StateFlow<List<StudioCategory>> =
        repository.observeCategories(currentUserId)
            .map { remote -> if (remote.isEmpty()) DefaultStudioCategories.all else remote }
            .catch { emit(DefaultStudioCategories.all) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DefaultStudioCategories.all)

    val activeServices: StateFlow<UiState<List<StudioService>>> =
        repository.observeActiveServices(currentUserId)
            .toUiStateFlow(fallbackError = "Unable to load studios.")

    val providerServices: StateFlow<UiState<List<StudioService>>> =
        repository.observeProviderServices(currentUserId)
            .toUiStateFlow(fallbackError = "Unable to load your studio services.")

    val customerBookings: StateFlow<UiState<List<StudioBooking>>> =
        repository.observeCustomerBookings(currentUserId)
            .toUiStateFlow(fallbackError = "Unable to load your bookings.")

    val providerBookings: StateFlow<UiState<List<StudioBooking>>> =
        repository.observeProviderBookings(currentUserId)
            .toUiStateFlow(fallbackError = "Unable to load studio bookings.")

    val customerPayments: StateFlow<UiState<List<PaymentRecord>>> =
        repository.observeCustomerPayments(currentUserId)
            .toUiStateFlow(fallbackError = "Unable to load payment history.")

    val providerPayments: StateFlow<UiState<List<PaymentRecord>>> =
        repository.observeProviderPayments(currentUserId)
            .toUiStateFlow(fallbackError = "Unable to load earnings.")

    val notifications: StateFlow<UiState<List<NotificationItem>>> =
        repository.observeNotifications(currentUserId)
            .toUiStateFlow(fallbackError = "Unable to load notifications.")

    val ownApplication: StateFlow<ProviderApplication?> =
        repository.observeOwnApplication(currentUserId)
            .catch { emit(null) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    // Admin-only reactive streams: only attach once profile confirms privileged admin
    private val isAdminFlow: Flow<Boolean> = userProfile.map { state ->
        (state as? UiState.Success)?.data?.isPrivilegedAdmin == true
    }

    val adminUsers: StateFlow<UiState<List<UserProfile>>> =
        isAdminFlow.flatMapLatest { isAdmin ->
            if (isAdmin) repository.observeAllUsers(currentUserId) else flowOf(emptyList())
        }.toUiStateFlow(fallbackError = "Unable to load users.")

    val adminApplications: StateFlow<UiState<List<ProviderApplication>>> =
        isAdminFlow.flatMapLatest { isAdmin ->
            if (isAdmin) repository.observeProviderApplications(currentUserId) else flowOf(emptyList())
        }.toUiStateFlow(fallbackError = "Unable to load provider applications.")

    val adminServices: StateFlow<UiState<List<StudioService>>> =
        isAdminFlow.flatMapLatest { isAdmin ->
            if (isAdmin) repository.observeAllServices(currentUserId) else flowOf(emptyList())
        }.toUiStateFlow(fallbackError = "Unable to load all services.")

    val adminBookings: StateFlow<UiState<List<StudioBooking>>> =
        isAdminFlow.flatMapLatest { isAdmin ->
            if (isAdmin) repository.observeAllBookings(currentUserId) else flowOf(emptyList())
        }.toUiStateFlow(fallbackError = "Unable to load all bookings.")

    val adminPayments: StateFlow<UiState<List<PaymentRecord>>> =
        isAdminFlow.flatMapLatest { isAdmin ->
            if (isAdmin) repository.observeAllPayments(currentUserId) else flowOf(emptyList())
        }.toUiStateFlow(fallbackError = "Unable to load platform payments.")

    val adminDepartments: StateFlow<UiState<List<Department>>> =
        isAdminFlow.flatMapLatest { isAdmin ->
            if (isAdmin) repository.observeDepartments(currentUserId) else flowOf(emptyList())
        }.toUiStateFlow(fallbackError = "Unable to load departments.")

    val adminFranchises: StateFlow<UiState<List<Franchise>>> =
        isAdminFlow.flatMapLatest { isAdmin ->
            if (isAdmin) repository.observeFranchises(currentUserId) else flowOf(emptyList())
        }.toUiStateFlow(fallbackError = "Unable to load franchises.")

    val systemConfig: StateFlow<SystemConfig> =
        repository.observeSystemConfig(currentUserId)
            .catch { emit(SystemConfig()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SystemConfig())

    val adminAuditLogs: StateFlow<UiState<List<AuditLog>>> =
        isAdminFlow.flatMapLatest { isAdmin ->
            if (isAdmin) repository.observeAuditLogs(currentUserId) else flowOf(emptyList())
        }.toUiStateFlow(fallbackError = "Unable to load audit logs.")

    val supportTickets: StateFlow<UiState<List<SupportTicket>>> =
        isAdminFlow.flatMapLatest { isAdmin ->
            repository.observeSupportTickets(currentUserId, isAdmin)
        }.toUiStateFlow(fallbackError = "Unable to load support tickets.")

    val processedFiles: StateFlow<UiState<List<ProcessedFileRecord>>> =
        repository.observeProcessedFiles(currentUserId)
            .toUiStateFlow(fallbackError = "Unable to load processed files.")

    val adminBackups: StateFlow<UiState<List<SystemBackupRecord>>> =
        isAdminFlow.flatMapLatest { isAdmin ->
            if (isAdmin) repository.observeSystemBackups(currentUserId) else flowOf(emptyList())
        }.toUiStateFlow(fallbackError = "Unable to load backups.")

    val adminErrorLogs: StateFlow<UiState<List<AppErrorLog>>> =
        isAdminFlow.flatMapLatest { isAdmin ->
            if (isAdmin) repository.observeErrorLogs(currentUserId) else flowOf(emptyList())
        }.toUiStateFlow(fallbackError = "Unable to load system error logs.")

    val hasPendingSync: StateFlow<Boolean> =
        repository.observePendingSync(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    // ==================== AI ECOSYSTEM STATES ====================

    private val _aiMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    private val _aiChatStreaming = MutableStateFlow(false)
    val aiChatStreaming: StateFlow<Boolean> = _aiChatStreaming.asStateFlow()

    private val _aiChatError = MutableStateFlow<String?>(null)
    val aiChatError: StateFlow<String?> = _aiChatError.asStateFlow()

    private val _ocrState = MutableStateFlow<UiState<String>?>(null)
    val ocrState: StateFlow<UiState<String>?> = _ocrState.asStateFlow()

    private val _photoAiState = MutableStateFlow<UiState<Bitmap>?>(null)
    val photoAiState: StateFlow<UiState<Bitmap>?> = _photoAiState.asStateFlow()

    private val _supportAiState = MutableStateFlow<UiState<String>?>(null)
    val supportAiState: StateFlow<UiState<String>?> = _supportAiState.asStateFlow()

    private val _reportAiState = MutableStateFlow<UiState<String>?>(null)
    val reportAiState: StateFlow<UiState<String>?> = _reportAiState.asStateFlow()

    private val _smartSearchIds = MutableStateFlow<List<String>?>(null)
    val smartSearchIds: StateFlow<List<String>?> = _smartSearchIds.asStateFlow()

    private val _smartSearchExplanation = MutableStateFlow("")
    val smartSearchExplanation: StateFlow<String> = _smartSearchExplanation.asStateFlow()

    private val _smartSearchLoading = MutableStateFlow(false)
    val smartSearchLoading: StateFlow<Boolean> = _smartSearchLoading.asStateFlow()

    private val _smartSearchError = MutableStateFlow<String?>(null)
    val smartSearchError: StateFlow<String?> = _smartSearchError.asStateFlow()

    private var chatJob: Job? = null
    private var ocrJob: Job? = null
    private var photoJob: Job? = null
    private var supportJob: Job? = null
    private var reportJob: Job? = null

    fun selectMode(mode: WorkspaceMode) {
        _selectedMode.value = mode
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    private fun runMutation(
        successMsg: String,
        fallbackError: String,
        block: suspend () -> Result<*>,
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = block()
            _busy.value = false
            result.onSuccess {
                _snackbarMessage.value = successMsg
            }.onFailure { err ->
                _snackbarMessage.value = friendlyFirestoreMessage(err, err.message ?: fallbackError)
            }
        }
    }

    fun registerProfile(
        fullName: String,
        phone: String,
        city: String,
        requestedRole: UserRole,
        businessName: String,
        categorySummary: String,
        portfolioNote: String,
    ) {
        runMutation(
            successMsg = if (requestedRole == UserRole.PROVIDER) {
                "Account created! Application sent for Owner approval."
            } else {
                "Welcome to Fubsy Point!"
            },
            fallbackError = "Failed to complete registration.",
        ) {
            repository.registerUserProfile(
                fullName = fullName,
                phone = phone,
                city = city,
                requestedRole = requestedRole,
                businessName = businessName,
                categorySummary = categorySummary,
                portfolioNote = portfolioNote,
            )
        }
    }

    fun updateProfile(
        fullName: String,
        phone: String,
        city: String,
        businessName: String,
        bio: String,
    ) {
        runMutation(
            successMsg = "Profile updated.",
            fallbackError = "Failed to update profile.",
        ) {
            repository.updateProfile(fullName, phone, city, businessName, bio)
        }
    }

    fun applyAsProvider(
        applicantName: String,
        businessName: String,
        city: String,
        phone: String,
        categorySummary: String,
        portfolioNote: String,
        isResubmission: Boolean,
    ) {
        runMutation(
            successMsg = "Provider application submitted for review.",
            fallbackError = "Failed to submit provider application.",
        ) {
            repository.applyAsProvider(
                applicantName, businessName, city, phone, categorySummary, portfolioNote, isResubmission
            )
        }
    }

    fun reviewProviderApplication(
        providerId: String,
        businessName: String,
        approve: Boolean,
        reviewNote: String,
    ) {
        runMutation(
            successMsg = if (approve) "$businessName approved!" else "$businessName marked for revision.",
            fallbackError = "Failed to update application status.",
        ) {
            repository.reviewProviderApplication(providerId, businessName, approve, reviewNote)
        }
    }

    fun seedDefaultCategories() {
        runMutation(
            successMsg = "All ${DefaultStudioCategories.all.size} Fubsy Point studios synced.",
            fallbackError = "Failed to sync studios.",
        ) {
            repository.seedDefaultCategories()
        }
    }

    fun saveCategory(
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
    ) {
        runMutation(
            successMsg = if (published) "Studio published live!" else "Studio saved as draft.",
            fallbackError = "Failed to save studio.",
        ) {
            repository.saveCategory(
                categoryId = categoryId,
                name = name,
                description = description,
                iconKey = iconKey,
                startingPrice = startingPrice,
                sortOrder = sortOrder,
                active = active,
                featured = featured,
                banglaName = banglaName,
                moduleKey = moduleKey,
                bannerUrl = bannerUrl,
                requiredDocs = requiredDocs,
                apiIntegrationKey = apiIntegrationKey,
                assignedDepartmentId = assignedDepartmentId,
                customerVisible = customerVisible,
                providerVisible = providerVisible,
                requiresBooking = requiresBooking,
                requiresPayment = requiresPayment,
                published = published,
            )
        }
    }

    fun saveService(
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
    ) {
        runMutation(
            successMsg = if (serviceId == null) "Studio service published!" else "Service updated.",
            fallbackError = "Failed to save service.",
        ) {
            repository.saveService(
                serviceId, providerName, categoryId, categoryName, title, description,
                pricePerHour, capacity, location, amenities, imageUrl, active
            )
        }
    }

    fun toggleServiceModeration(serviceId: String, active: Boolean, featured: Boolean) {
        runMutation(
            successMsg = "Service visibility updated.",
            fallbackError = "Failed to update service.",
        ) {
            repository.toggleServiceModeration(serviceId, active, featured)
        }
    }

    fun deleteService(serviceId: String) {
        runMutation(
            successMsg = "Service removed.",
            fallbackError = "Failed to remove service.",
        ) {
            repository.deleteService(serviceId)
        }
    }

    fun createBooking(
        customerName: String,
        service: StudioService,
        bookingDate: String,
        timeSlot: String,
        hours: Long,
        paymentMethod: PaymentMethod,
        payNow: Boolean,
        notes: String,
        onCreated: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.createBooking(
                customerName, service, bookingDate, timeSlot, hours, paymentMethod, payNow, notes
            )
            _busy.value = false
            result.onSuccess { code ->
                _snackbarMessage.value = "Booking $code confirmed!"
                onCreated()
            }.onFailure { err ->
                _snackbarMessage.value = friendlyFirestoreMessage(err, err.message ?: "Failed to create booking.")
            }
        }
    }

    fun payBooking(booking: StudioBooking, method: PaymentMethod) {
        runMutation(
            successMsg = "Payment recorded for ${booking.bookingCode}.",
            fallbackError = "Failed to record payment.",
        ) {
            repository.recordPaymentForBooking(booking, method)
        }
    }

    fun updateBookingStatus(booking: StudioBooking, status: BookingStatus) {
        runMutation(
            successMsg = "Booking ${booking.bookingCode} marked ${status.name.lowercase()}.",
            fallbackError = "Failed to update booking.",
        ) {
            repository.updateBookingStatus(booking, status)
        }
    }

    fun refundPayment(payment: PaymentRecord) {
        runMutation(
            successMsg = "Refund issued for ${payment.referenceCode}.",
            fallbackError = "Failed to refund payment.",
        ) {
            repository.refundPayment(payment)
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun markAllNotificationsRead(list: List<NotificationItem>) {
        runMutation(
            successMsg = "All notifications marked read.",
            fallbackError = "Failed to update notifications.",
        ) {
            repository.markAllNotificationsRead(list)
        }
    }

    fun saveDepartment(id: String?, name: String, headName: String, description: String, active: Boolean) {
        runMutation(
            successMsg = if (id == null) "Department created." else "Department updated.",
            fallbackError = "Failed to save department.",
        ) {
            repository.saveDepartment(id, name, headName, description, active)
        }
    }

    fun deleteDepartment(id: String) {
        runMutation(
            successMsg = "Department deleted.",
            fallbackError = "Failed to delete department.",
        ) {
            repository.deleteDepartment(id)
        }
    }

    fun saveFranchise(
        id: String?,
        code: String,
        name: String,
        ownerName: String,
        city: String,
        state: String,
        phone: String,
        status: String,
    ) {
        runMutation(
            successMsg = if (id == null) "Franchise added." else "Franchise updated.",
            fallbackError = "Failed to save franchise.",
        ) {
            repository.saveFranchise(id, code, name, ownerName, city, state, phone, status)
        }
    }

    fun deleteFranchise(id: String) {
        runMutation(
            successMsg = "Franchise removed.",
            fallbackError = "Failed to remove franchise.",
        ) {
            repository.deleteFranchise(id)
        }
    }

    fun saveSystemConfig(config: SystemConfig) {
        runMutation(
            successMsg = "System & authorized portal settings saved.",
            fallbackError = "Failed to save system config.",
        ) {
            repository.saveSystemConfig(config)
        }
    }

    fun createSupportTicket(userName: String, subject: String, message: String, priority: String, relatedBookingId: String = "") {
        runMutation(
            successMsg = "Support ticket submitted.",
            fallbackError = "Failed to submit support ticket.",
        ) {
            repository.createSupportTicket(userName, subject, message, priority, relatedBookingId)
        }
    }

    fun updateSupportTicket(ticketId: String, status: String, adminReply: String) {
        runMutation(
            successMsg = "Support ticket updated.",
            fallbackError = "Failed to update ticket.",
        ) {
            repository.updateSupportTicket(ticketId, status, adminReply)
        }
    }

    fun deleteProcessedFile(fileId: String) {
        runMutation(
            successMsg = "Processed file record removed.",
            fallbackError = "Failed to remove file record.",
        ) {
            repository.deleteProcessedFile(fileId)
        }
    }

    // ==================== CLOUD BACKUP, RESTORE & ERROR TELEMETRY ====================

    fun createCloudBackup(customSummary: String = "") {
        val depts = (adminDepartments.value as? UiState.Success)?.data.orEmpty()
        val franchises = (adminFranchises.value as? UiState.Success)?.data.orEmpty()
        runMutation(
            successMsg = "Cloud ecosystem backup saved.",
            fallbackError = "Failed to create backup.",
        ) {
            repository.createCloudBackup(
                categories = categories.value,
                departments = depts,
                franchises = franchises,
                systemConfig = systemConfig.value,
                customSummary = customSummary,
            )
        }
    }

    fun restoreCloudBackup(payloadJson: String) {
        runMutation(
            successMsg = "Ecosystem backup restored successfully.",
            fallbackError = "Failed to restore backup.",
        ) {
            repository.restoreCloudBackup(payloadJson)
        }
    }

    fun deleteCloudBackup(backupId: String) {
        runMutation(
            successMsg = "Backup snapshot deleted.",
            fallbackError = "Failed to delete backup.",
        ) {
            repository.deleteCloudBackup(backupId)
        }
    }

    fun logClientError(source: String, message: String, context: String = "") {
        viewModelScope.launch {
            repository.logAppError(source = source, severity = "ERROR", message = message, context = context)
        }
    }

    // ==================== REAL FIREBASE AI LOGIC ACTIONS ====================

    fun sendAiChat(prompt: String) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isBlank() || _aiChatStreaming.value) return
        val userMsg = AiChatMessage("u_${System.currentTimeMillis()}", isUser = true, text = cleanPrompt)
        val botId = "a_${System.currentTimeMillis()}"
        val historySnapshot = _aiMessages.value
        _aiMessages.value = historySnapshot + userMsg + AiChatMessage(botId, isUser = false, text = "")
        _aiChatError.value = null
        _aiChatStreaming.value = true

        chatJob?.cancel()
        chatJob = viewModelScope.launch {
            val acc = StringBuilder()
            try {
                aiService.streamBusinessAssistant(
                    prompt = cleanPrompt,
                    recentHistory = historySnapshot,
                    language = _language.value,
                    studioContext = categories.value,
                ).collect { chunk ->
                    acc.append(chunk)
                    _aiMessages.value = _aiMessages.value.map { msg ->
                        if (msg.id == botId) msg.copy(text = acc.toString()) else msg
                    }
                }
                if (acc.isEmpty()) {
                    _aiChatError.value = "Empty response from AI assistant. Please try again."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                val errMsg = FubsyAiService.friendlyAiError(e)
                _aiChatError.value = errMsg
                repository.logAppError("AiAssistant", "ERROR", errMsg)
                if (acc.isEmpty()) {
                    _aiMessages.value = _aiMessages.value.filterNot { it.id == botId }
                }
            } finally {
                _aiChatStreaming.value = false
            }
        }
    }

    fun clearAiChat() {
        chatJob?.cancel()
        _aiChatStreaming.value = false
        _aiChatError.value = null
        _aiMessages.value = emptyList()
    }

    fun runDocumentOcr(bitmap: Bitmap) {
        ocrJob?.cancel()
        _ocrState.value = UiState.Loading
        ocrJob = viewModelScope.launch {
            val acc = StringBuilder()
            try {
                aiService.streamDocumentOcr(bitmap, _language.value).collect { chunk ->
                    acc.append(chunk)
                    _ocrState.value = UiState.Success(acc.toString())
                }
                if (acc.isEmpty()) {
                    _ocrState.value = UiState.Error("No text detected in the selected document.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                val errMsg = FubsyAiService.friendlyAiError(e)
                _ocrState.value = UiState.Error(errMsg)
                repository.logAppError("AiOcr", "ERROR", errMsg)
            }
        }
    }

    fun runPhotoEnhance(bitmap: Bitmap, instruction: String) {
        photoJob?.cancel()
        _photoAiState.value = UiState.Loading
        photoJob = viewModelScope.launch {
            val res = aiService.enhanceStudioPhoto(bitmap, instruction)
            res.onSuccess { outBmp ->
                _photoAiState.value = UiState.Success(outBmp)
            }.onFailure { err ->
                val msg = err.message ?: "Photo enhancement failed."
                _photoAiState.value = UiState.Error(msg)
                repository.logAppError("AiPhotoEnhance", "WARN", msg)
            }
        }
    }

    fun generateSupportAssistance(subject: String, issueMessage: String, roleLabel: String) {
        if (issueMessage.trim().length < 3) {
            _supportAiState.value = UiState.Error("Please enter your support question first.")
            return
        }
        supportJob?.cancel()
        _supportAiState.value = UiState.Loading
        supportJob = viewModelScope.launch {
            val acc = StringBuilder()
            try {
                aiService.streamSupportDraft(
                    subject = subject.ifBlank { "General Fubsy Point Inquiry" },
                    issueMessage = issueMessage,
                    roleLabel = roleLabel,
                    language = _language.value,
                ).collect { chunk ->
                    acc.append(chunk)
                    _supportAiState.value = UiState.Success(acc.toString())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                val errMsg = FubsyAiService.friendlyAiError(e)
                _supportAiState.value = UiState.Error(errMsg)
                repository.logAppError("AiSupport", "ERROR", errMsg)
            }
        }
    }

    fun generateInvoiceReport(isOwner: Boolean) {
        val bookings = if (isOwner) {
            (adminBookings.value as? UiState.Success)?.data.orEmpty()
        } else {
            (customerBookings.value as? UiState.Success)?.data.orEmpty()
        }
        val payments = if (isOwner) {
            (adminPayments.value as? UiState.Success)?.data.orEmpty()
        } else {
            (customerPayments.value as? UiState.Success)?.data.orEmpty()
        }
        reportJob?.cancel()
        _reportAiState.value = UiState.Loading
        reportJob = viewModelScope.launch {
            val acc = StringBuilder()
            try {
                aiService.streamLedgerReport(bookings, payments, _language.value).collect { chunk ->
                    acc.append(chunk)
                    _reportAiState.value = UiState.Success(acc.toString())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                val errMsg = FubsyAiService.friendlyAiError(e)
                _reportAiState.value = UiState.Error(errMsg)
                repository.logAppError("AiReport", "ERROR", errMsg)
            }
        }
    }

    fun runSmartStudioSearch(query: String) {
        val clean = query.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            _smartSearchLoading.value = true
            _smartSearchError.value = null
            val res = aiService.smartStudioSearch(clean, categories.value, _language.value)
            _smartSearchLoading.value = false
            res.onSuccess { match ->
                _smartSearchIds.value = match.matchedStudioIds
                _smartSearchExplanation.value = match.explanation
            }.onFailure { err ->
                val msg = err.message ?: "Smart search failed."
                _smartSearchError.value = msg
                repository.logAppError("AiSmartSearch", "WARN", msg)
            }
        }
    }

    fun clearSmartSearch() {
        _smartSearchIds.value = null
        _smartSearchExplanation.value = ""
        _smartSearchError.value = null
    }
}
