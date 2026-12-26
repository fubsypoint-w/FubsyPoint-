package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val BOOTSTRAP_OWNER_EMAIL = "fubsypoint@gmail.com"
const val PLATFORM_FEE_RATE = 0.10 // 10% platform commission
const val DEFAULT_PRIMARY_REGION = "West Bengal, India"

enum class UserRole {
    CUSTOMER,
    PROVIDER,
    FRANCHISE,
    DEPARTMENT,
    ADMIN,
    OWNER;

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.name == raw } ?: CUSTOMER
    }
}

enum class ProviderStatus {
    NONE,
    PENDING,
    APPROVED,
    REJECTED;

    companion object {
        fun fromRaw(raw: String?): ProviderStatus =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class BookingStatus {
    PENDING,
    CONFIRMED,
    COMPLETED,
    CANCELLED,
    REJECTED;

    companion object {
        fun fromRaw(raw: String?): BookingStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class PaymentStatus {
    UNPAID,
    PAID,
    REFUNDED;

    companion object {
        fun fromRaw(raw: String?): PaymentStatus =
            entries.firstOrNull { it.name == raw } ?: UNPAID
    }
}

enum class PaymentMethod(val label: String) {
    UPI("UPI Instant"),
    CARD("Credit / Debit Card"),
    BANK_TRANSFER("Bank Transfer"),
    CASH("Pay at Studio");

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: UPI
    }
}

enum class NotificationType {
    BOOKING,
    APPROVAL,
    PAYMENT,
    SYSTEM;

    companion object {
        fun fromRaw(raw: String?): NotificationType =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

enum class WorkspaceMode(val label: String) {
    CUSTOMER("Customer"),
    PROVIDER("Provider"),
    OWNER_ADMIN("Owner Admin")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val city: String = "",
    val role: String = UserRole.CUSTOMER.name,
    val providerStatus: String = ProviderStatus.NONE.name,
    val businessName: String = "",
    val photoUrl: String = "",
    val bio: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedRole: UserRole get() = UserRole.fromRaw(role)
    val parsedProviderStatus: ProviderStatus get() = ProviderStatus.fromRaw(providerStatus)
    val isPrivilegedAdmin: Boolean
        get() = parsedRole == UserRole.OWNER || parsedRole == UserRole.ADMIN ||
            parsedRole == UserRole.DEPARTMENT ||
            email.equals(BOOTSTRAP_OWNER_EMAIL, ignoreCase = true)
}

/**
 * Configurable Studio Registry item (Main Owner Studio Builder).
 * Backward-compatible with existing 16-studio Firestore docs via default values.
 */
@Keep
@IgnoreExtraProperties
data class StudioCategory(
    @DocumentId val id: String = "",
    val name: String = "",
    val banglaName: String = "",
    val description: String = "",
    val iconKey: String = "photo",
    val sortOrder: Long = 0L,
    val startingPrice: Double = 0.0,
    val active: Boolean = true,
    val featured: Boolean = false,
    val moduleKey: String = "",
    val bannerUrl: String = "",
    val requiredDocs: String = "",
    val apiIntegrationKey: String = "",
    val assignedDepartmentId: String = "",
    val customerVisible: Boolean = true,
    val providerVisible: Boolean = true,
    val requiresBooking: Boolean = true,
    val requiresPayment: Boolean = true,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StudioService(
    @DocumentId val id: String = "",
    val providerId: String = "",
    val providerName: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val title: String = "",
    val description: String = "",
    val pricePerHour: Double = 0.0,
    val capacity: Long = 1L,
    val location: String = "",
    val amenities: String = "",
    val imageUrl: String = "",
    val active: Boolean = true,
    val featured: Boolean = false,
    val rating: Double = 4.8,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ProviderApplication(
    @DocumentId val id: String = "",
    val providerId: String = "",
    val applicantName: String = "",
    val businessName: String = "",
    val city: String = "",
    val phone: String = "",
    val categorySummary: String = "",
    val portfolioNote: String = "",
    val status: String = ProviderStatus.PENDING.name,
    val reviewNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedStatus: ProviderStatus get() = ProviderStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class StudioBooking(
    @DocumentId val id: String = "",
    val bookingCode: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val providerId: String = "",
    val providerName: String = "",
    val serviceId: String = "",
    val serviceTitle: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val bookingDate: String = "",
    val timeSlot: String = "",
    val hours: Long = 1L,
    val totalAmount: Double = 0.0,
    val status: String = BookingStatus.PENDING.name,
    val paymentStatus: String = PaymentStatus.UNPAID.name,
    val paymentMethod: String = PaymentMethod.UPI.name,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedStatus: BookingStatus get() = BookingStatus.fromRaw(status)
    val parsedPaymentStatus: PaymentStatus get() = PaymentStatus.fromRaw(paymentStatus)
    val parsedPaymentMethod: PaymentMethod get() = PaymentMethod.fromRaw(paymentMethod)
    val isTerminal: Boolean
        get() = parsedStatus == BookingStatus.COMPLETED ||
            parsedStatus == BookingStatus.CANCELLED ||
            parsedStatus == BookingStatus.REJECTED
}

@Keep
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val bookingId: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val providerId: String = "",
    val providerName: String = "",
    val serviceTitle: String = "",
    val amount: Double = 0.0,
    val platformFee: Double = 0.0,
    val providerNet: Double = 0.0,
    val method: String = PaymentMethod.UPI.name,
    val status: String = "COMPLETED",
    val referenceCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedMethod: PaymentMethod get() = PaymentMethod.fromRaw(method)
}

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = NotificationType.SYSTEM.name,
    val read: Boolean = false,
    val relatedId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    val parsedType: NotificationType get() = NotificationType.fromRaw(type)
}

@Keep
@IgnoreExtraProperties
data class Department(
    @DocumentId val id: String = "",
    val name: String = "",
    val headName: String = "",
    val description: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Franchise(
    @DocumentId val id: String = "",
    val code: String = "",
    val name: String = "",
    val ownerName: String = "",
    val city: String = "",
    val state: String = "West Bengal",
    val phone: String = "",
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

/**
 * Non-secret global platform config managed by Main Owner.
 * Never store private API keys, passwords, or service account tokens here.
 */
@Keep
@IgnoreExtraProperties
data class SystemConfig(
    @DocumentId val id: String = "global",
    val primaryRegion: String = DEFAULT_PRIMARY_REGION,
    val primaryLanguage: String = "bn",
    val turtlemintProUrl: String = "",
    val tataAigUrl: String = "",
    val insuranceBannerUrl: String = "",
    val whatsappSupportNumber: String = "",
    val whatsappSupportUrl: String = "",
    val announcement: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

/**
 * Immutable audit trail record for Main Owner governance and security monitoring.
 */
@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val targetType: String = "",
    val targetId: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val subject: String = "",
    val message: String = "",
    val status: String = "OPEN",
    val priority: String = "NORMAL",
    val relatedBookingId: String = "",
    val adminReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

/**
 * Metadata registry for "My Processed Files" (non-secret file metadata; binary uploads require Firebase Storage).
 */
@Keep
@IgnoreExtraProperties
data class ProcessedFileRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fileName: String = "",
    val toolType: String = "PHOTO",
    val mimeType: String = "image/jpeg",
    val sizeBytes: Long = 0L,
    val localUri: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SystemBackupRecord(
    @DocumentId val id: String = "",
    val createdByUid: String = "",
    val createdByEmail: String = "",
    val summary: String = "",
    val itemCount: Long = 0L,
    val payloadJson: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppErrorLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val source: String = "",
    val severity: String = "ERROR",
    val message: String = "",
    val context: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

/**
 * Canonical 32 Fubsy Point Studios — Universal Business Ecosystem.
 */
object DefaultStudioCategories {
    val all: List<StudioCategory> = listOf(
        StudioCategory(id = "cat_photo", name = "Photo Studio", banglaName = "ফটো স্টুডিও", description = "Manual crop, zoom, passport photo, presets & compression.", iconKey = "photo", sortOrder = 1, startingPrice = 50.0, active = true, featured = true, moduleKey = "photo_studio", requiredDocs = "Source Photo"),
        StudioCategory(id = "cat_signature", name = "Signature Studio", banglaName = "সিগনেচার স্টুডিও", description = "Digital signature scan, clean crop & portal resizing.", iconKey = "signature", sortOrder = 2, startingPrice = 30.0, active = true, featured = true, moduleKey = "signature_studio", requiredDocs = "Signature Scan"),
        StudioCategory(id = "cat_pdf", name = "PDF Studio", banglaName = "পিডিএফ স্টুডিও", description = "Merge, split, compress, rotate & image-to-PDF tools.", iconKey = "pdf", sortOrder = 3, startingPrice = 40.0, active = true, featured = true, moduleKey = "pdf_studio", requiredDocs = "PDF / Images"),
        StudioCategory(id = "cat_gov_app", name = "Government Application Studio", banglaName = "সরকারি আবেদন স্টুডিও", description = "Citizen portals, WB schemes & online form assistance.", iconKey = "gov", sortOrder = 4, startingPrice = 150.0, active = true, featured = true, moduleKey = "gov_app_studio", requiredDocs = "ID & Supporting Docs"),
        StudioCategory(id = "cat_document", name = "Document Studio", banglaName = "ডকুমেন্ট স্টুডিও", description = "Typing, affidavits, preview & processed file history.", iconKey = "document", sortOrder = 5, startingPrice = 100.0, active = true, featured = true, moduleKey = "document_studio", requiredDocs = "Draft / ID"),
        StudioCategory(id = "cat_resizer", name = "Official Size Resizer", banglaName = "অফিসিয়াল সাইজ রিসাইজার", description = "Exact KB/DPI/pixel presets for exam & portal uploads.", iconKey = "resizer", sortOrder = 6, startingPrice = 25.0, active = true, featured = false, moduleKey = "size_resizer"),
        StudioCategory(id = "cat_printing", name = "Printing Studio", banglaName = "প্রিন্টিং স্টুডিও", description = "Color, B&W, lamination, ID cards & spiral binding.", iconKey = "print", sortOrder = 7, startingPrice = 20.0, active = true, featured = false, moduleKey = "printing_studio"),
        StudioCategory(id = "cat_booking", name = "Booking Studio", banglaName = "বুকিং স্টুডিও", description = "Train, flight, bus, hotel & appointment reservations.", iconKey = "booking", sortOrder = 8, startingPrice = 100.0, active = true, featured = true, moduleKey = "booking_studio"),
        StudioCategory(id = "cat_ecommerce", name = "E-Commerce Studio", banglaName = "ই-কমার্স স্টুডিও", description = "Seller onboarding, product catalog & order support.", iconKey = "ecommerce", sortOrder = 9, startingPrice = 250.0, active = true, featured = false, moduleKey = "ecommerce_studio"),
        StudioCategory(id = "cat_nsdl_uti", name = "NSDL / UTI Studio", banglaName = "এনএসডিএল / ইউটিআই স্টুডিও", description = "PAN application, correction & reprint assistance desk.", iconKey = "nsdl", sortOrder = 10, startingPrice = 120.0, active = true, featured = true, moduleKey = "nsdl_uti_studio", apiIntegrationKey = "nsdl_uti_psa"),
        StudioCategory(id = "cat_education", name = "Education & Career Studio", banglaName = "শিক্ষা ও ক্যারিয়ার স্টুডিও", description = "Exam forms, resumes, scholarships & career guidance.", iconKey = "education", sortOrder = 11, startingPrice = 120.0, active = true, featured = false, moduleKey = "education_studio"),
        StudioCategory(id = "cat_business", name = "Business & Accounting Studio", banglaName = "ব্যবসা ও অ্যাকাউন্টিং স্টুডিও", description = "GST, Udyam MSME, ITR assistance & income/expense ledger.", iconKey = "business", sortOrder = 12, startingPrice = 350.0, active = true, featured = true, moduleKey = "business_accounting"),
        StudioCategory(id = "cat_language", name = "Language Studio", banglaName = "ভাষা স্টুডিও", description = "Bengali/English translation, typing & DTP formatting.", iconKey = "language", sortOrder = 13, startingPrice = 100.0, active = true, featured = false, moduleKey = "language_studio"),
        StudioCategory(id = "cat_insurance", name = "Insurance Studio", banglaName = "ইন্স্যুরেন্স স্টুডিও", description = "Car, bike & other insurance via Turtlemint Pro / Tata AIG.", iconKey = "insurance", sortOrder = 14, startingPrice = 200.0, active = true, featured = true, moduleKey = "insurance_studio", apiIntegrationKey = "insurance_portals"),
        StudioCategory(id = "cat_instantpay", name = "InstantPay Studio", banglaName = "ইনস্ট্যান্টপে স্টুডিও", description = "AePS, Bill Payment, DMT, MATM & CMS authorized desk.", iconKey = "instantpay", sortOrder = 15, startingPrice = 20.0, active = true, featured = true, moduleKey = "instantpay_studio", apiIntegrationKey = "instantpay_api"),
        StudioCategory(id = "cat_whatsapp", name = "WhatsApp Studio", banglaName = "হোয়াটসঅ্যাপ স্টুডিও", description = "Support chat, prefilled templates & authorized Business API.", iconKey = "whatsapp", sortOrder = 16, startingPrice = 0.0, active = true, featured = true, moduleKey = "whatsapp_studio", apiIntegrationKey = "whatsapp_business_api"),
        StudioCategory(id = "cat_ai_photo", name = "AI Photo Studio", banglaName = "এআই ফটো স্টুডিও", description = "AI enhancement & smart edits (requires Firebase AI Logic).", iconKey = "ai_photo", sortOrder = 17, startingPrice = 60.0, active = true, featured = false, moduleKey = "ai_photo_studio", apiIntegrationKey = "firebase_ai_logic"),
        StudioCategory(id = "cat_video", name = "Video Studio", banglaName = "ভিডিও স্টুডিও", description = "Video orders, trims, reels & editing workflow desk.", iconKey = "video", sortOrder = 18, startingPrice = 300.0, active = true, featured = false, moduleKey = "video_studio"),
        StudioCategory(id = "cat_graphic", name = "Graphic Design Studio", banglaName = "গ্রাফিক ডিজাইন স্টুডিও", description = "Banners, ID cards, posters, flyers & social creatives.", iconKey = "graphic", sortOrder = 19, startingPrice = 150.0, active = true, featured = false, moduleKey = "graphic_design_studio"),
        StudioCategory(id = "cat_audio", name = "Audio Studio", banglaName = "অডিও স্টুডিও", description = "Voiceover, recording orders & TTS preparation desk.", iconKey = "audio", sortOrder = 20, startingPrice = 150.0, active = true, featured = false, moduleKey = "audio_studio"),
        StudioCategory(id = "cat_learning", name = "Learning Studio", banglaName = "লার্নিং স্টুডিও", description = "Courses, guides, quizzes & skill completion tracking.", iconKey = "learning", sortOrder = 21, startingPrice = 199.0, active = true, featured = false, moduleKey = "learning_studio"),
        StudioCategory(id = "cat_crm", name = "CRM Studio", banglaName = "সিআরএম স্টুডিও", description = "Customer leads, follow-ups, pipeline & service notes.", iconKey = "crm", sortOrder = 22, startingPrice = 0.0, active = true, featured = false, customerVisible = false, moduleKey = "crm_studio"),
        StudioCategory(id = "cat_inventory", name = "Inventory Studio", banglaName = "ইনভেন্টরি স্টুডিও", description = "Stock items, suppliers, low-stock alerts & audit logs.", iconKey = "inventory", sortOrder = 23, startingPrice = 0.0, active = true, featured = false, customerVisible = false, moduleKey = "inventory_studio"),
        StudioCategory(id = "cat_pos", name = "POS & Billing Studio", banglaName = "পিওএস ও বিলিং স্টুডিও", description = "Counter billing, GST receipts & digital invoice ledger.", iconKey = "pos", sortOrder = 24, startingPrice = 0.0, active = true, featured = false, customerVisible = false, moduleKey = "pos_billing_studio"),
        StudioCategory(id = "cat_hr", name = "HR & Employee Studio", banglaName = "এইচআর ও কর্মী স্টুডিও", description = "Staff directory, attendance, leaves & payroll records.", iconKey = "hr", sortOrder = 25, startingPrice = 0.0, active = true, featured = false, customerVisible = false, moduleKey = "hr_studio"),
        StudioCategory(id = "cat_delivery", name = "Delivery Studio", banglaName = "ডেলিভারি স্টুডিও", description = "Dispatch orders, rider assignment & delivery tracking.", iconKey = "delivery", sortOrder = 26, startingPrice = 40.0, active = true, featured = false, moduleKey = "delivery_studio"),
        StudioCategory(id = "cat_appointment", name = "Appointment Studio", banglaName = "অ্যাপয়েন্টমেন্ট স্টুডিও", description = "Calendar slots, staff assignment & queue rescheduling.", iconKey = "appointment", sortOrder = 27, startingPrice = 0.0, active = true, featured = false, moduleKey = "appointment_studio"),
        StudioCategory(id = "cat_marketing", name = "Marketing Studio", banglaName = "মার্কেটিং স্টুডিও", description = "Campaigns, coupons, announcements & local promotions.", iconKey = "marketing", sortOrder = 28, startingPrice = 0.0, active = true, featured = false, customerVisible = false, moduleKey = "marketing_studio"),
        StudioCategory(id = "cat_analytics", name = "Analytics Studio", banglaName = "অ্যানালিটিক্স স্টুডিও", description = "Revenue, bookings, commission & franchise KPI charts.", iconKey = "analytics", sortOrder = 29, startingPrice = 0.0, active = true, featured = false, customerVisible = false, moduleKey = "analytics_studio"),
        StudioCategory(id = "cat_ai_assistant", name = "AI Business Assistant", banglaName = "এআই বিজনেস অ্যাসিস্ট্যান্ট", description = "Bengali/English AI support, drafting & business insights.", iconKey = "ai_assistant", sortOrder = 30, startingPrice = 0.0, active = true, featured = true, moduleKey = "ai_assistant", apiIntegrationKey = "firebase_ai_logic"),
        StudioCategory(id = "cat_ai_ocr", name = "AI Document OCR", banglaName = "এআই ডকুমেন্ট ওসিআর", description = "Smart text extraction & form field assist from images.", iconKey = "ai_ocr", sortOrder = 31, startingPrice = 40.0, active = true, featured = false, moduleKey = "ai_document_ocr", apiIntegrationKey = "firebase_ai_logic"),
        StudioCategory(id = "cat_reserved", name = "Reserved New Studio", banglaName = "সংরক্ষিত নতুন স্টুডিও", description = "Reserved expansion slot configurable via Studio Builder.", iconKey = "reserved", sortOrder = 32, startingPrice = 0.0, active = false, featured = false, published = false, moduleKey = "reserved_slot"),
    )

    val availableIconKeys: List<String> = listOf(
        "photo", "signature", "pdf", "gov", "document", "resizer", "print", "booking",
        "ecommerce", "nsdl", "education", "business", "language", "insurance", "instantpay",
        "whatsapp", "ai_photo", "video", "graphic", "audio", "learning", "crm", "inventory",
        "pos", "hr", "delivery", "appointment", "marketing", "analytics", "ai_assistant",
        "ai_ocr", "reserved"
    )

    val timeSlots: List<String> = listOf(
        "09:00 AM - 10:00 AM",
        "10:00 AM - 11:00 AM",
        "11:00 AM - 12:00 PM",
        "12:00 PM - 01:00 PM",
        "02:00 PM - 03:00 PM",
        "03:00 PM - 04:00 PM",
        "04:00 PM - 05:00 PM",
        "05:00 PM - 06:00 PM",
    )
}
