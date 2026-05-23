package com.example

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.TodoDatabase
import com.example.data.TodoItem
import com.example.data.TodoRepository
import com.example.ui.TodoApp
import com.example.ui.TodoViewModel
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

    @get:Rule val composeTestRule = createComposeRule()

    private lateinit var database: TodoDatabase
    private lateinit var repository: TodoRepository
    private lateinit var viewModel: TodoViewModel

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, TodoDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TodoRepository(database.todoDao())
        viewModel = TodoViewModel(repository)

        // Prepopulate with a few aesthetic modern items
        runBlocking {
            repository.insert(
                TodoItem(
                    title = "Launch New Product Campaign 🚀",
                    notes = "Finalize copy, publish to beta group",
                    category = "Work",
                    priority = "High"
                )
            )
            repository.insert(
                TodoItem(
                    title = "Groceries & Meal Prep 🥦",
                    notes = "Buy avocado, almond milk, and broccoli",
                    category = "Shopping",
                    priority = "Medium"
                )
            )
            repository.insert(
                TodoItem(
                    title = "Complete morning stretching",
                    notes = "15 minutes yoga flow",
                    category = "Health",
                    priority = "Low",
                    isCompleted = true
                )
            )
        }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun greeting_screenshot() {
        composeTestRule.setContent {
            MyApplicationTheme {
                TodoApp(viewModel = viewModel)
            }
        }

        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
    }
}
