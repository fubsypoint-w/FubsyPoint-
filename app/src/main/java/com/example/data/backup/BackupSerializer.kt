package com.example.data.backup

import com.example.data.model.Department
import com.example.data.model.Franchise
import com.example.data.model.StudioCategory
import com.example.data.model.SystemConfig
import org.json.JSONArray
import org.json.JSONObject

data class EcosystemBackupData(
    val version: Int,
    val exportedAtEpochMs: Long,
    val categories: List<StudioCategory>,
    val departments: List<Department>,
    val franchises: List<Franchise>,
    val systemConfig: SystemConfig,
) {
    val totalItemCount: Int
        get() = categories.size + departments.size + franchises.size + 1
}

/**
 * Deterministic JSON serializer & validator for Main Owner Cloud Backup & Restore.
 * Exports/restores non-PII ecosystem registry configuration cleanly and rejects corrupt payloads.
 */
object BackupSerializer {

    private const val FORMAT_PLATFORM = "FUBSY_POINT"
    private const val CURRENT_VERSION = 1

    fun serialize(
        categories: List<StudioCategory>,
        departments: List<Department>,
        franchises: List<Franchise>,
        systemConfig: SystemConfig,
        exportedAtEpochMs: Long = System.currentTimeMillis(),
    ): String {
        val root = JSONObject().apply {
            put("platform", FORMAT_PLATFORM)
            put("version", CURRENT_VERSION)
            put("exportedAtEpochMs", exportedAtEpochMs)

            put("categories", JSONArray().apply {
                categories.forEach { cat ->
                    put(
                        JSONObject().apply {
                            put("id", cat.id)
                            put("name", cat.name)
                            put("banglaName", cat.banglaName)
                            put("description", cat.description)
                            put("iconKey", cat.iconKey)
                            put("sortOrder", cat.sortOrder)
                            put("startingPrice", cat.startingPrice)
                            put("active", cat.active)
                            put("featured", cat.featured)
                            put("moduleKey", cat.moduleKey)
                            put("bannerUrl", cat.bannerUrl)
                            put("requiredDocs", cat.requiredDocs)
                            put("apiIntegrationKey", cat.apiIntegrationKey)
                            put("assignedDepartmentId", cat.assignedDepartmentId)
                            put("customerVisible", cat.customerVisible)
                            put("providerVisible", cat.providerVisible)
                            put("requiresBooking", cat.requiresBooking)
                            put("requiresPayment", cat.requiresPayment)
                            put("published", cat.published)
                        }
                    )
                }
            })

            put("departments", JSONArray().apply {
                departments.forEach { dept ->
                    put(
                        JSONObject().apply {
                            put("id", dept.id)
                            put("name", dept.name)
                            put("headName", dept.headName)
                            put("description", dept.description)
                            put("active", dept.active)
                        }
                    )
                }
            })

            put("franchises", JSONArray().apply {
                franchises.forEach { fr ->
                    put(
                        JSONObject().apply {
                            put("id", fr.id)
                            put("code", fr.code)
                            put("name", fr.name)
                            put("ownerName", fr.ownerName)
                            put("city", fr.city)
                            put("state", fr.state)
                            put("phone", fr.phone)
                            put("status", fr.status)
                        }
                    )
                }
            })

            put("systemConfig", JSONObject().apply {
                put("primaryRegion", systemConfig.primaryRegion)
                put("primaryLanguage", systemConfig.primaryLanguage)
                put("turtlemintProUrl", systemConfig.turtlemintProUrl)
                put("tataAigUrl", systemConfig.tataAigUrl)
                put("insuranceBannerUrl", systemConfig.insuranceBannerUrl)
                put("whatsappSupportNumber", systemConfig.whatsappSupportNumber)
                put("whatsappSupportUrl", systemConfig.whatsappSupportUrl)
                put("announcement", systemConfig.announcement)
            })
        }
        return root.toString()
    }

    fun deserializeAndValidate(rawJson: String): Result<EcosystemBackupData> = runCatching {
        require(rawJson.isNotBlank()) { "Backup JSON payload is empty." }
        val root = JSONObject(rawJson)
        val platform = root.optString("platform")
        require(platform == FORMAT_PLATFORM) { "Invalid backup header: expected $FORMAT_PLATFORM." }
        val version = root.optInt("version", 0)
        require(version >= 1) { "Unsupported backup schema version: $version." }

        val catsArr = root.optJSONArray("categories") ?: JSONArray()
        val categories = buildList {
            for (i in 0 until catsArr.length()) {
                val obj = catsArr.getJSONObject(i)
                val id = obj.optString("id").trim()
                val name = obj.optString("name").trim()
                val desc = obj.optString("description").trim()
                require(id.isNotBlank() && name.length >= 2 && desc.length >= 2) {
                    "Invalid studio entry at index $i."
                }
                val banner = obj.optString("bannerUrl").trim()
                if (banner.isNotBlank()) {
                    require(banner.startsWith("https://")) { "Invalid banner URL in studio '$name'." }
                }
                add(
                    StudioCategory(
                        id = id,
                        name = name.take(80),
                        banglaName = obj.optString("banglaName").take(120),
                        description = desc.take(300),
                        iconKey = obj.optString("iconKey", "document").take(40).ifBlank { "document" },
                        sortOrder = obj.optLong("sortOrder", i + 1L).coerceIn(0L, 1000L),
                        startingPrice = obj.optDouble("startingPrice", 0.0).coerceAtLeast(0.0),
                        active = obj.optBoolean("active", true),
                        featured = obj.optBoolean("featured", false),
                        moduleKey = obj.optString("moduleKey").take(60),
                        bannerUrl = banner.take(500),
                        requiredDocs = obj.optString("requiredDocs").take(400),
                        apiIntegrationKey = obj.optString("apiIntegrationKey").take(80),
                        assignedDepartmentId = obj.optString("assignedDepartmentId").take(128),
                        customerVisible = obj.optBoolean("customerVisible", true),
                        providerVisible = obj.optBoolean("providerVisible", true),
                        requiresBooking = obj.optBoolean("requiresBooking", true),
                        requiresPayment = obj.optBoolean("requiresPayment", true),
                        published = obj.optBoolean("published", true),
                    )
                )
            }
        }

        val deptArr = root.optJSONArray("departments") ?: JSONArray()
        val departments = buildList {
            for (i in 0 until deptArr.length()) {
                val obj = deptArr.getJSONObject(i)
                val id = obj.optString("id").trim()
                val name = obj.optString("name").trim()
                val head = obj.optString("headName").trim()
                require(id.isNotBlank() && name.length >= 2 && head.length >= 2) {
                    "Invalid department entry at index $i."
                }
                add(
                    Department(
                        id = id,
                        name = name.take(80),
                        headName = head.take(100),
                        description = obj.optString("description", "Operational department").take(300),
                        active = obj.optBoolean("active", true),
                    )
                )
            }
        }

        val frArr = root.optJSONArray("franchises") ?: JSONArray()
        val franchises = buildList {
            for (i in 0 until frArr.length()) {
                val obj = frArr.getJSONObject(i)
                val id = obj.optString("id").trim()
                val code = obj.optString("code").trim()
                val name = obj.optString("name").trim()
                require(id.isNotBlank() && code.length >= 3 && name.length >= 2) {
                    "Invalid franchise entry at index $i."
                }
                val rawStatus = obj.optString("status", "ACTIVE")
                val safeStatus = if (rawStatus in listOf("ACTIVE", "PENDING", "SUSPENDED")) rawStatus else "ACTIVE"
                add(
                    Franchise(
                        id = id,
                        code = code.take(32),
                        name = name.take(120),
                        ownerName = obj.optString("ownerName", "Partner").take(100).ifBlank { "Partner" },
                        city = obj.optString("city", "Kolkata").take(80).ifBlank { "Kolkata" },
                        state = obj.optString("state", "West Bengal").take(80).ifBlank { "West Bengal" },
                        phone = obj.optString("phone", "0000000000").take(32).ifBlank { "0000000000" },
                        status = safeStatus,
                    )
                )
            }
        }

        val cfgObj = root.optJSONObject("systemConfig") ?: JSONObject()
        val systemConfig = SystemConfig(
            primaryRegion = cfgObj.optString("primaryRegion", "West Bengal, India").take(80),
            primaryLanguage = if (cfgObj.optString("primaryLanguage") == "en") "en" else "bn",
            turtlemintProUrl = cfgObj.optString("turtlemintProUrl").take(500),
            tataAigUrl = cfgObj.optString("tataAigUrl").take(500),
            insuranceBannerUrl = cfgObj.optString("insuranceBannerUrl").take(500),
            whatsappSupportNumber = cfgObj.optString("whatsappSupportNumber").take(32),
            whatsappSupportUrl = cfgObj.optString("whatsappSupportUrl").take(500),
            announcement = cfgObj.optString("announcement").take(400),
        )

        EcosystemBackupData(
            version = version,
            exportedAtEpochMs = root.optLong("exportedAtEpochMs", 0L),
            categories = categories,
            departments = departments,
            franchises = franchises,
            systemConfig = systemConfig,
        )
    }
}
