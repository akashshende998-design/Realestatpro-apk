package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.EstateDatabase
import com.example.data.repository.EstateRepository
import com.example.ui.EstateProApp
import com.example.ui.EstateRoutes
import com.example.ui.theme.EstateProTheme
import com.example.ui.viewmodel.EstateViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EstateNavigationTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var database: EstateDatabase
  private lateinit var viewModel: EstateViewModel

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, EstateDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    val repository = EstateRepository(
      propertyDao = database.propertyDao(),
      clientDao = database.clientDao(),
      dealDao = database.dealDao(),
    )
    viewModel = EstateViewModel(repository)
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun `bottom navigation switches between overview properties clients and deals`() {
    lateinit var navController: NavHostController

    composeTestRule.setContent {
      navController = rememberNavController()
      EstateProTheme {
        EstateProApp(
          viewModel = viewModel,
          navController = navController,
        )
      }
    }

    composeTestRule.waitForIdle()
    assertEquals(EstateRoutes.ROUTE_OVERVIEW, navController.currentBackStackEntry?.destination?.route)

    composeTestRule.onNodeWithTag("nav_properties").performClick()
    composeTestRule.waitForIdle()
    assertEquals(EstateRoutes.ROUTE_PROPERTIES, navController.currentBackStackEntry?.destination?.route)
    composeTestRule.onNodeWithTag("properties_search_input").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_clients").performClick()
    composeTestRule.waitForIdle()
    assertEquals(EstateRoutes.ROUTE_CLIENTS, navController.currentBackStackEntry?.destination?.route)
    composeTestRule.onNodeWithTag("clients_search_input").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_deals").performClick()
    composeTestRule.waitForIdle()
    assertEquals(EstateRoutes.ROUTE_DEALS, navController.currentBackStackEntry?.destination?.route)
    composeTestRule.onNodeWithTag("deals_search_input").assertIsDisplayed()
  }
}
