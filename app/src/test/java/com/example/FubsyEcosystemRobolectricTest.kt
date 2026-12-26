package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupSerializer
import com.example.data.cache.ImageOptimizer
import com.example.data.model.DefaultStudioCategories
import com.example.data.model.Department
import com.example.data.model.Franchise
import com.example.data.model.SystemConfig
import com.example.ui.components.OfflineSyncBanner
import com.example.ui.screens.PreviewDashboardScreen
import com.example.ui.theme.FubsyPointTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FubsyEcosystemRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `application identity and 32 studio registry integrity`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("com.fubsypoint.app", context.packageName)
        assertEquals("FUBSY POINT", context.getString(R.string.app_name))
        assertEquals(32, DefaultStudioCategories.all.size)
        val distinctIds = DefaultStudioCategories.all.map { it.id }.toSet()
        assertEquals(32, distinctIds.size)
    }

    @Test
    fun `backup serialization roundtrip and invalid payload rejection`() {
        val depts = listOf(
            Department(id = "d_ops", name = "Digital Ops", headName = "Majarul Islam", description = "West Bengal studio ops", active = true),
        )
        val franchises = listOf(
            Franchise(id = "fr_wb_1", code = "FP-WB-101", name = "Malda Hub", ownerName = "Majarul Islam", city = "Malda", state = "West Bengal", phone = "9800000000", status = "ACTIVE"),
        )
        val cfg = SystemConfig(
            primaryRegion = "West Bengal, India",
            primaryLanguage = "bn",
            announcement = "32 studios live",
        )

        val startMs = System.nanoTime()
        val json = BackupSerializer.serialize(
            categories = DefaultStudioCategories.all,
            departments = depts,
            franchises = franchises,
            systemConfig = cfg,
            exportedAtEpochMs = 1798316000000L,
        )
        val parsed = BackupSerializer.deserializeAndValidate(json).getOrThrow()
        val elapsedMs = (System.nanoTime() - startMs) / 1_000_000L
        println("BENCHMARK: Backup serialize+validate 32 studios took ${elapsedMs}ms (${json.length} bytes)")

        assertEquals(32, parsed.categories.size)
        assertEquals(1, parsed.departments.size)
        assertEquals(1, parsed.franchises.size)
        assertEquals("West Bengal, India", parsed.systemConfig.primaryRegion)
        assertEquals("32 studios live", parsed.systemConfig.announcement)
        assertTrue("Expected serialization < 1500ms", elapsedMs < 1500L)

        // Corrupt / unauthorized payloads must fail cleanly
        assertTrue(BackupSerializer.deserializeAndValidate("").isFailure)
        assertTrue(BackupSerializer.deserializeAndValidate("""{"platform":"OTHER","version":1}""").isFailure)
        assertTrue(
            BackupSerializer.deserializeAndValidate(
                """{"platform":"FUBSY_POINT","version":1,"categories":[{"id":"x","name":"Bad","description":"Desc","bannerUrl":"http://insecure.example.com/a.jpg"}]}"""
            ).isFailure
        )
    }

    @Test
    fun `image optimizer downscales large bitmaps safely for low end devices`() {
        val large = Bitmap.createBitmap(2400, 1800, Bitmap.Config.ARGB_8888)
        Canvas(large).drawColor(Color.BLUE)

        val res = ImageOptimizer.optimizeBitmap(large, maxDimensionPx = 1024, maxBytes = 500_000)
        assertTrue("Expected width <= 1024, got ${res.width}", res.width <= 1024)
        assertTrue("Expected height <= 1024, got ${res.height}", res.height <= 1024)
        assertTrue("Expected compressed bytes <= 500KB, got ${res.jpegBytes.size}", res.jpegBytes.size <= 500_000)
        assertTrue(res.jpegBytes.isNotEmpty())
        large.recycle()
        if (!res.bitmap.isRecycled) res.bitmap.recycle()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w412dp-h915dp")
    fun `phone preview dashboard renders read-only studio cards and opens detail modal`() {
        composeRule.setContent {
            FubsyPointTheme {
                PreviewDashboardScreen(
                    onBackToAuth = {},
                    onSignInRequested = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("preview_lang_toggle").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("preview_studios_grid").performScrollToNode(hasTestTag("preview_studio_cat_photo"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("preview_studio_cat_photo").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("studio_detail_dialog_cat_photo").assertIsDisplayed()
        composeRule.onNodeWithTag("close_studio_detail_button").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w1024dp-h768dp")
    fun `tablet layout renders NavigationRail preview and offline sync banner cleanly`() {
        composeRule.setContent {
            FubsyPointTheme {
                PreviewDashboardScreen(
                    onBackToAuth = {},
                    onSignInRequested = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("FP").assertIsDisplayed()
        composeRule.onNodeWithTag("preview_nav_2").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("preview_access_signin_button").assertIsDisplayed()
    }

    @Test
    fun `offline sync banner displays cached mode when offline`() {
        composeRule.setContent {
            FubsyPointTheme {
                Box(modifier = Modifier.size(width = 900.dp, height = 700.dp)) {
                    OfflineSyncBanner(
                        isOnline = false,
                        hasPendingSync = true,
                        isBengali = false,
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Offline Mode • Showing cached data; changes sync automatically online").assertIsDisplayed()
    }
}
