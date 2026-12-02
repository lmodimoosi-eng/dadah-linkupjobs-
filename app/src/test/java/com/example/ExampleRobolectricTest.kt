package com.example

import android.content.Context
import android.net.Uri
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiCvRepository
import com.example.data.DadahDatabase
import com.example.data.DadahRepository
import com.example.data.ListingCategory
import com.example.data.StatusBadge
import com.example.data.VisualTheme
import com.example.ui.DadahAppScreen
import com.example.ui.DadahViewModel
import com.example.ui.LogoSplashScreen
import com.example.ui.theme.DadahLinkupTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createTempPhotoUri(name: String): String {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = File(context.filesDir, "$name.jpg").apply {
            writeBytes(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xD9.toByte()))
        }
        return Uri.fromFile(file).toString()
    }

    private fun createRepo(context: Context): DadahRepository {
        val db = Room.inMemoryDatabaseBuilder(context, DadahDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        return DadahRepository(db.listingDao(), db.userProfileDao(), db.chatMessageDao())
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("DADAH LinkupJobs", appName)
    }

    @Test
    fun `app opens on JOBS tab and loads Electrician and all boards without login`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = DadahDatabase.getInstance(context)
        val repo = DadahRepository(db.listingDao(), db.userProfileDao(), db.chatMessageDao())
        val vm = DadahViewModel(repo, AiCvRepository())

        composeRule.setContent {
            DadahLinkupTheme {
                DadahAppScreen(viewModel = vm)
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Electrician").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("No jobs yet").assertDoesNotExist()
        composeRule.onNodeWithText("Electrician").assertIsDisplayed()
        composeRule.onNodeWithText("Lyndon Modimoosi").assertIsDisplayed()
        composeRule.onNodeWithText("SEEKING JOB").assertIsDisplayed()
        composeRule.onNodeWithText("Site Supervisor Needed").assertIsDisplayed()

        composeRule.onNodeWithTag("top_tab_markets").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("No market posts yet").assertDoesNotExist()
        composeRule.onNodeWithText("Tomatoes").assertIsDisplayed()

        composeRule.onNodeWithTag("top_tab_linkup").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("linkup_camera_button").assertIsDisplayed()
        composeRule.onNodeWithTag("linkup_gallery_button").assertIsDisplayed()
        composeRule.onAllNodesWithText("Download").assertCountEquals(1)
    }

    @Test
    fun `splash screen shows only logo and opens app on tap`() {
        var tapped = false
        composeRule.setContent {
            DadahLinkupTheme {
                LogoSplashScreen(onLogoTapped = { tapped = true })
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("splash_logo_button").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("DADAH LinkupJobs and Markets logo").assertIsDisplayed()
        composeRule.onNodeWithText("Sign in with Google").assertDoesNotExist()
        composeRule.onNodeWithText("Account Required").assertDoesNotExist()

        composeRule.onNodeWithTag("splash_logo_button").performClick()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()
        assertTrue(tapped)
    }

    @Test
    fun `jobs board hides action buttons on feed and shows full action stack inside opened post detail`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = createRepo(context)
        val profileUri = createTempPhotoUri("job_profile")
        val workPhoto1 = createTempPhotoUri("work_1")
        val workPhoto2 = createTempPhotoUri("work_2")
        val workPhoto3 = createTempPhotoUri("work_3")
        val workPhoto4 = createTempPhotoUri("work_4")

        runBlocking {
            val noPhotoResult = repo.createListing(
                category = ListingCategory.JOB,
                statusBadge = StatusBadge.SEEKING_JOB,
                title = "Electrician",
                subtitlePill = "1-3 Years",
                priceText = "P 4,500",
                quantity = "",
                description = "Electrical NCC and PRDP P4 ready.",
                town = "Gaborone",
                authorName = "Lyndon Modimoosi",
                contactPhone = "74105073",
                profilePhotoUri = "",
                photoUris = listOf(workPhoto1),
                visualTheme = VisualTheme.ELECTRICAL
            )
            assertTrue(noPhotoResult.isFailure)

            val okResult = repo.createListing(
                category = ListingCategory.JOB,
                statusBadge = StatusBadge.SEEKING_JOB,
                title = "Electrician",
                subtitlePill = "1-3 Years",
                priceText = "P 4,500",
                quantity = "",
                description = "Electrical NCC and PRDP P4 ready.",
                town = "Gaborone",
                authorName = "Lyndon Modimoosi",
                contactPhone = "74105073",
                profilePhotoUri = profileUri,
                photoUris = listOf(workPhoto1, workPhoto2, workPhoto3, workPhoto4),
                visualTheme = VisualTheme.ELECTRICAL
            )
            assertTrue(okResult.isSuccess)
        }

        val vm = DadahViewModel(repo, AiCvRepository())
        composeRule.setContent {
            DadahLinkupTheme {
                DadahAppScreen(viewModel = vm)
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("DADAH").assertIsDisplayed()
        composeRule.onNodeWithText("LinkupJobs").assertIsDisplayed()
        composeRule.onNodeWithText("AND MARKETS 🇧🇼").assertIsDisplayed()
        composeRule.onNodeWithText("• SHARED").assertIsDisplayed()
        composeRule.onNodeWithText("Search jobs, products, people...").assertIsDisplayed()

        composeRule.onNodeWithTag("open_settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_profile_card").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_close_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("top_tab_jobs").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Lyndon Modimoosi").assertIsDisplayed()
        composeRule.onNodeWithText("Electrician").assertIsDisplayed()
        composeRule.onNodeWithText("P 4,500").assertIsDisplayed()
        composeRule.onNodeWithText("Verified").assertIsDisplayed()

        // Home/Jobs feed list MUST NOT display action buttons directly.
        composeRule.onNodeWithTag("detail_call_button").assertDoesNotExist()
        composeRule.onNodeWithTag("detail_chat_button").assertDoesNotExist()
        composeRule.onNodeWithTag("detail_whatsapp_button").assertDoesNotExist()
        composeRule.onNodeWithTag("detail_ai_cv_button").assertDoesNotExist()

        // Open Job Post Detail View
        composeRule.onNodeWithText("Electrician").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("detail_call_button").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_edit_button").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_boost_button").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_delete_button").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_chat_button").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_whatsapp_button").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_ai_cv_button").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_yellow_fab").assertIsDisplayed()

        // Open in-app Chat and send a message
        composeRule.onNodeWithTag("detail_chat_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("chat_message_input").performTextInput("Hi Lyndon, available tomorrow?")
        composeRule.onNodeWithTag("chat_send_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Hi Lyndon, available tomorrow?").assertIsDisplayed()
        composeRule.onNodeWithTag("chat_close_button").performClick()
        composeRule.waitForIdle()

        // Open AI CV & Cover Letter modal (Jobs only)
        composeRule.onNodeWithTag("detail_ai_cv_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ai_cv_generate_button").assertIsDisplayed()
    }

    @Test
    fun `markets board tomatoes template opens detail view with buttons and NO AI CV button`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = createRepo(context)
        val profileUri = createTempPhotoUri("market_profile")

        runBlocking {
            repo.saveUserProfile(
                displayName = "Mpho Kgosi",
                contactPhone = "72345678",
                town = "Gaborone",
                profilePhotoUri = profileUri,
                headline = "Farmer",
                bio = "Fresh produce"
            )
        }

        val vm = DadahViewModel(repo, AiCvRepository())
        composeRule.setContent {
            DadahLinkupTheme {
                DadahAppScreen(viewModel = vm)
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("top_tab_markets").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("create_listing_fab").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Sign in with Google").assertDoesNotExist()
        composeRule.onNodeWithText("Photos of Work (0 • Unlimited)").assertDoesNotExist()
        composeRule.onNodeWithText("Tomatoes Template").assertDoesNotExist()
        composeRule.onNodeWithText("Electrician Template").assertDoesNotExist()
        composeRule.onNodeWithTag("profile_camera_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("profile_gallery_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("listing_title_input").performScrollTo().performTextInput("Tomatoes")
        composeRule.onNodeWithTag("listing_price_input").performScrollTo().performTextInput("P 85")
        composeRule.onNodeWithTag("listing_quantity_input").performScrollTo().performTextInput("10 kg crate")
        composeRule.onNodeWithTag("listing_description_input").performScrollTo().performTextInput("Fresh ripe Grade A produce.")
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("post_camera_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("post_gallery_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("submit_listing_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Tomatoes").assertIsDisplayed()
        composeRule.onNodeWithText("P 85").assertIsDisplayed()
        composeRule.onNodeWithText("10 kg crate").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_call_button").assertDoesNotExist()

        // Open Market Product Detail View
        composeRule.onNodeWithText("Tomatoes").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("detail_call_button").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_edit_button").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_boost_button").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_delete_button").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_chat_button").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_whatsapp_button").assertIsDisplayed()
        composeRule.onNodeWithTag("detail_yellow_fab").assertIsDisplayed()
        // AI CV button MUST NOT exist on Markets
        composeRule.onNodeWithTag("detail_ai_cv_button").assertDoesNotExist()
    }

    @Test
    fun `linkup board is only camera and gallery with photo download buttons and zero action buttons`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = createRepo(context)
        val linkupPhoto1 = createTempPhotoUri("linkup_1")
        val linkupPhoto2 = createTempPhotoUri("linkup_2")

        val vm = DadahViewModel(repo, AiCvRepository())
        runBlocking {
            val res = repo.createListing(
                category = ListingCategory.LINKUP,
                statusBadge = StatusBadge.LINKUP_OPEN,
                title = "",
                subtitlePill = "",
                priceText = "",
                quantity = "",
                description = "",
                town = "",
                authorName = "",
                contactPhone = "",
                profilePhotoUri = "",
                photoUris = listOf(linkupPhoto1, linkupPhoto2),
                visualTheme = VisualTheme.GENERAL
            )
            assertTrue(res.isSuccess)
        }

        composeRule.setContent {
            DadahLinkupTheme {
                DadahAppScreen(viewModel = vm)
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("top_tab_linkup").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("linkup_camera_button").assertIsDisplayed()
        composeRule.onNodeWithTag("linkup_gallery_button").assertIsDisplayed()
        composeRule.onNodeWithTag("create_listing_fab").assertDoesNotExist()
        composeRule.onNodeWithTag("search_input").assertDoesNotExist()
        composeRule.onNodeWithTag("detail_call_button").assertDoesNotExist()
        composeRule.onNodeWithTag("detail_chat_button").assertDoesNotExist()
        composeRule.onNodeWithTag("detail_whatsapp_button").assertDoesNotExist()
        composeRule.onNodeWithTag("detail_ai_cv_button").assertDoesNotExist()
        composeRule.onNodeWithText("Community Member").assertDoesNotExist()
        composeRule.onAllNodesWithText("Download").assertCountEquals(2)
    }
}
