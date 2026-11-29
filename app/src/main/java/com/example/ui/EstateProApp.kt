package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.DealEntity
import com.example.data.local.entity.PropertyEntity
import com.example.ui.components.ClientEditorSheet
import com.example.ui.components.DealEditorSheet
import com.example.ui.components.PropertyEditorSheet
import com.example.ui.screens.ClientsScreen
import com.example.ui.screens.DealsScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.PropertiesScreen
import com.example.ui.viewmodel.EstateViewModel

object EstateRoutes {
  const val ROUTE_OVERVIEW = "overview"
  const val ROUTE_PROPERTIES = "properties"
  const val ROUTE_CLIENTS = "clients"
  const val ROUTE_DEALS = "deals"
}

private enum class EstateDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  OVERVIEW(
    route = EstateRoutes.ROUTE_OVERVIEW,
    labelRes = R.string.nav_overview,
    selectedIcon = Icons.Filled.Dashboard,
    unselectedIcon = Icons.Outlined.Dashboard,
    testTag = "nav_overview",
  ),
  PROPERTIES(
    route = EstateRoutes.ROUTE_PROPERTIES,
    labelRes = R.string.nav_properties,
    selectedIcon = Icons.Filled.Apartment,
    unselectedIcon = Icons.Outlined.Apartment,
    testTag = "nav_properties",
  ),
  CLIENTS(
    route = EstateRoutes.ROUTE_CLIENTS,
    labelRes = R.string.nav_clients,
    selectedIcon = Icons.Filled.People,
    unselectedIcon = Icons.Outlined.People,
    testTag = "nav_clients",
  ),
  DEALS(
    route = EstateRoutes.ROUTE_DEALS,
    labelRes = R.string.nav_deals,
    selectedIcon = Icons.Filled.Handshake,
    unselectedIcon = Icons.Outlined.Handshake,
    testTag = "nav_deals",
  ),
}

private sealed interface ActiveEditor {
  data class Property(val item: PropertyEntity?) : ActiveEditor
  data class Client(val item: ClientEntity?) : ActiveEditor
  data class Deal(val item: DealEntity?) : ActiveEditor
}

private sealed interface DeleteTarget {
  data class Property(val item: PropertyEntity) : DeleteTarget
  data class Client(val item: ClientEntity) : DeleteTarget
  data class Deal(val item: DealEntity) : DeleteTarget
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstateProApp(
  viewModel: EstateViewModel,
  navController: NavHostController = rememberNavController(),
) {
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: EstateRoutes.ROUTE_OVERVIEW
  val currentDestination =
    EstateDestination.entries.firstOrNull { it.route == currentRoute } ?: EstateDestination.OVERVIEW

  var activeEditor by remember { mutableStateOf<ActiveEditor?>(null) }
  var deleteTarget by remember { mutableStateOf<DeleteTarget?>(null) }

  val metrics by viewModel.metrics.collectAsStateWithLifecycle()
  val allProperties by viewModel.allProperties.collectAsStateWithLifecycle()
  val allClients by viewModel.allClients.collectAsStateWithLifecycle()
  val filteredProperties by viewModel.filteredProperties.collectAsStateWithLifecycle()
  val filteredClients by viewModel.filteredClients.collectAsStateWithLifecycle()
  val filteredDeals by viewModel.filteredDeals.collectAsStateWithLifecycle()

  val propertySearch by viewModel.propertySearchQuery.collectAsStateWithLifecycle()
  val selectedPropertyStatus by viewModel.selectedPropertyStatus.collectAsStateWithLifecycle()
  val clientSearch by viewModel.clientSearchQuery.collectAsStateWithLifecycle()
  val selectedClientType by viewModel.selectedClientType.collectAsStateWithLifecycle()
  val dealSearch by viewModel.dealSearchQuery.collectAsStateWithLifecycle()
  val selectedDealStage by viewModel.selectedDealStage.collectAsStateWithLifecycle()

  val navigateToTab: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useNavigationRail) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          EstateDestination.entries.forEach { destination ->
            val selected = currentDestination == destination
            NavigationRailItem(
              selected = selected,
              onClick = { navigateToTab(destination.route) },
              icon = {
                Icon(
                  imageVector =
                    if (selected) destination.selectedIcon else destination.unselectedIcon,
                  contentDescription = stringResource(destination.labelRes),
                )
              },
              label = { Text(stringResource(destination.labelRes)) },
              modifier = Modifier.testTag(destination.testTag),
            )
          }
        }
      }

      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
          TopAppBar(
            title = {
              Text(
                text = when (currentDestination) {
                  EstateDestination.OVERVIEW -> stringResource(R.string.app_name)
                  EstateDestination.PROPERTIES -> stringResource(R.string.nav_properties)
                  EstateDestination.CLIENTS -> stringResource(R.string.nav_clients)
                  EstateDestination.DEALS -> stringResource(R.string.nav_deals)
                },
                style = MaterialTheme.typography.headlineMedium,
              )
            },
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
              titleContentColor = MaterialTheme.colorScheme.onBackground,
            ),
          )
        },
        bottomBar = {
          if (!useNavigationRail) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              windowInsets = WindowInsets.navigationBars,
            ) {
              EstateDestination.entries.forEach { destination ->
                val selected = currentDestination == destination
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateToTab(destination.route) },
                  icon = {
                    Icon(
                      imageVector =
                        if (selected) destination.selectedIcon else destination.unselectedIcon,
                      contentDescription = stringResource(destination.labelRes),
                    )
                  },
                  label = { Text(stringResource(destination.labelRes)) },
                  modifier = Modifier.testTag(destination.testTag),
                )
              }
            }
          }
        },
        floatingActionButton = {
          if (currentDestination != EstateDestination.OVERVIEW) {
            FloatingActionButton(
              onClick = {
                activeEditor = when (currentDestination) {
                  EstateDestination.PROPERTIES -> ActiveEditor.Property(null)
                  EstateDestination.CLIENTS -> ActiveEditor.Client(null)
                  EstateDestination.DEALS -> ActiveEditor.Deal(null)
                  EstateDestination.OVERVIEW -> null
                }
              },
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.testTag("main_fab"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add item",
              )
            }
          }
        },
      ) { innerPadding ->
        NavHost(
          navController = navController,
          startDestination = EstateRoutes.ROUTE_OVERVIEW,
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          composable(route = EstateRoutes.ROUTE_OVERVIEW) {
            OverviewScreen(
              metrics = metrics,
              recentProperties = allProperties,
              recentDeals = filteredDeals,
              onAddProperty = { activeEditor = ActiveEditor.Property(null) },
              onAddClient = { activeEditor = ActiveEditor.Client(null) },
              onAddDeal = { activeEditor = ActiveEditor.Deal(null) },
              onNavigateProperties = { navigateToTab(EstateRoutes.ROUTE_PROPERTIES) },
              onNavigateDeals = { navigateToTab(EstateRoutes.ROUTE_DEALS) },
              onEditProperty = { activeEditor = ActiveEditor.Property(it) },
              onDeleteProperty = { deleteTarget = DeleteTarget.Property(it) },
              onEditDeal = { activeEditor = ActiveEditor.Deal(it) },
              onDeleteDeal = { deleteTarget = DeleteTarget.Deal(it) },
            )
          }

          composable(route = EstateRoutes.ROUTE_PROPERTIES) {
            PropertiesScreen(
              properties = filteredProperties,
              searchQuery = propertySearch,
              selectedStatus = selectedPropertyStatus,
              onSearchQueryChange = viewModel::setPropertySearchQuery,
              onStatusSelected = viewModel::setSelectedPropertyStatus,
              onAddProperty = { activeEditor = ActiveEditor.Property(null) },
              onEditProperty = { activeEditor = ActiveEditor.Property(it) },
              onDeleteProperty = { deleteTarget = DeleteTarget.Property(it) },
            )
          }

          composable(route = EstateRoutes.ROUTE_CLIENTS) {
            ClientsScreen(
              clients = filteredClients,
              searchQuery = clientSearch,
              selectedClientType = selectedClientType,
              onSearchQueryChange = viewModel::setClientSearchQuery,
              onClientTypeSelected = viewModel::setSelectedClientType,
              onAddClient = { activeEditor = ActiveEditor.Client(null) },
              onEditClient = { activeEditor = ActiveEditor.Client(it) },
              onDeleteClient = { deleteTarget = DeleteTarget.Client(it) },
            )
          }

          composable(route = EstateRoutes.ROUTE_DEALS) {
            DealsScreen(
              deals = filteredDeals,
              searchQuery = dealSearch,
              selectedStage = selectedDealStage,
              onSearchQueryChange = viewModel::setDealSearchQuery,
              onStageSelected = viewModel::setSelectedDealStage,
              onAddDeal = { activeEditor = ActiveEditor.Deal(null) },
              onEditDeal = { activeEditor = ActiveEditor.Deal(it) },
              onDeleteDeal = { deleteTarget = DeleteTarget.Deal(it) },
            )
          }
        }
      }
    }
  }

  when (val editor = activeEditor) {
    is ActiveEditor.Property ->
      PropertyEditorSheet(
        initialProperty = editor.item,
        onDismiss = { activeEditor = null },
        onSave = { property ->
          viewModel.saveProperty(property)
          activeEditor = null
        },
      )

    is ActiveEditor.Client ->
      ClientEditorSheet(
        initialClient = editor.item,
        onDismiss = { activeEditor = null },
        onSave = { client ->
          viewModel.saveClient(client)
          activeEditor = null
        },
      )

    is ActiveEditor.Deal ->
      DealEditorSheet(
        initialDeal = editor.item,
        properties = allProperties,
        clients = allClients,
        onDismiss = { activeEditor = null },
        onSave = { deal ->
          viewModel.saveDeal(deal)
          activeEditor = null
        },
      )

    null -> Unit
  }

  deleteTarget?.let { target ->
    val targetLabel = when (target) {
      is DeleteTarget.Property -> target.item.title
      is DeleteTarget.Client -> target.item.fullName
      is DeleteTarget.Deal -> target.item.title
    }
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      title = { Text("Remove Record") },
      text = {
        Text("Delete \"$targetLabel\" from the local Room database? This action cannot be undone.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            when (target) {
              is DeleteTarget.Property -> viewModel.deleteProperty(target.item)
              is DeleteTarget.Client -> viewModel.deleteClient(target.item)
              is DeleteTarget.Deal -> viewModel.deleteDeal(target.item)
            }
            deleteTarget = null
          },
          modifier = Modifier.testTag("confirm_delete_button"),
        ) {
          Text("Delete", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { deleteTarget = null }) {
          Text("Cancel")
        }
      },
    )
  }
}
