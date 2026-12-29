package com.example

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.CatTrainingRepository
import com.example.ui.CatTrainingViewModel
import com.example.ui.theme.CatAcademyTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Train My Cat", appName)
  }

  @Test
  fun `test database and viewModel initialization`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = AppDatabase.getDatabase(context)
    val repository = CatTrainingRepository(
        catDao = database.catProfileDao(),
        milestoneDao = database.milestoneDao(),
        noteDao = database.veterinaryNoteDao(),
        chatDao = database.chatMessageDao()
    )
    val app = context.applicationContext as android.app.Application
    val viewModel = CatTrainingViewModel(app, repository)
    assertNotNull(viewModel)
  }

  @Test
  fun `test main activity launch`() {
    androidx.test.core.app.ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      scenario.onActivity { activity ->
        assertNotNull(activity)
      }
    }
  }

  @Test
  fun `test full app tab switching and rendering`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    // Use in-memory SQLite database to avoid files interference
    val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
        .allowMainThreadQueries()
        .build()

    val repository = CatTrainingRepository(
        catDao = database.catProfileDao(),
        milestoneDao = database.milestoneDao(),
        noteDao = database.veterinaryNoteDao(),
        chatDao = database.chatMessageDao()
    )
    val app = context.applicationContext as android.app.Application
    val viewModel = CatTrainingViewModel(app, repository)

    composeTestRule.setContent {
      CatAcademyTheme {
        MainScreen(viewModel)
      }
    }

    // Verify main scaffold is present
    composeTestRule.onNodeWithTag("main_scaffold").assertExists()
    
    // Switch to tab: Ask Vet
    composeTestRule.onNodeWithTag("tab_chart").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ask_vet_screen").assertExists()

    // Switch to tab: Profile
    composeTestRule.onNodeWithTag("tab_profile").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_screen").assertExists()

    // Switch to tab: Logs & Tips
    composeTestRule.onNodeWithTag("tab_tips").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("notes_screen").assertExists()

    database.close()
  }
}
