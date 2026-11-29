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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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

private enum class EstateDestination(
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  OVERVIEW(R.string.nav_overview, Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_overview"),
  PROPERTIES(
    R.string.nav_properties,
    Icons.Filled.Apartment,
    Icons.Outlined.Apartment,
    "nav_properties",
  ),
  CLIENTS(R.string.nav_clients, Icons.Filled.People, Icons.Outlined.People, "nav_clients"),
  DEALS(R.string.nav_deals, Icons.Filled.Handshake, Icons.Outlined.Handshake, "nav_deals"),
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
fun EstateProApp(viewModel: EstateViewModel) {
  var selectedTab by rememberSaveable { mutableStateOf(EstateDestination.OVERVIEW) }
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

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useNavigationRail) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          EstateDestination.entries.forEach { destination ->
            val selected = selectedTab == destination
            NavigationRailItem(
              selected = selected,
              onClick = { selectedTab = destination },
              icon = {
                Icon(
                  imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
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
                text = when (selectedTab) {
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
                val selected = selectedTab == destination
                NavigationBarItem(
                  selected = selected,
                  onClick = { selectedTab = destination },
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
          if (selectedTab != EstateDestination.OVERVIEW) {
            FloatingActionButton(
              onClick = {
                activeEditor = when (selectedTab) {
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
        val contentModifier = Modifier.padding(innerPadding)
        when (selectedTab) {
          EstateDestination.OVERVIEW ->
            OverviewScreen(
              metrics = metrics,
              recentProperties = allProperties,
              recentDeals = filteredDeals,
              onAddProperty = { activeEditor = ActiveEditor.Property(null) },
              onAddClient = { activeEditor = ActiveEditor.Client(null) },
              onAddDeal = { activeEditor = ActiveEditor.Deal(null) },
              onNavigateProperties = { selectedTab = EstateDestination.PROPERTIES },
              onNavigateDeals = { selectedTab = EstateDestination.DEALS },
              onEditProperty = { activeEditor = ActiveEditor.Property(it) },
              onDeleteProperty = { deleteTarget = DeleteTarget.Property(it) },
              onEditDeal = { activeEditor = ActiveEditor.Deal(it) },
              onDeleteDeal = { deleteTarget = DeleteTarget.Deal(it) },
              modifier = contentModifier,
            )

          EstateDestination.PROPERTIES ->
            PropertiesScreen(
              properties = filteredProperties,
              searchQuery = propertySearch,
              selectedStatus = selectedPropertyStatus,
              onSearchQueryChange = viewModel::setPropertySearchQuery,
              onStatusSelected = viewModel::setSelectedPropertyStatus,
              onAddProperty = { activeEditor = ActiveEditor.Property(null) },
              onEditProperty = { activeEditor = ActiveEditor.Property(it) },
              onDeleteProperty = { deleteTarget = DeleteTarget.Property(it) },
              modifier = contentModifier,
            )

          EstateDestination.CLIENTS ->
            ClientsScreen(
              clients = filteredClients,
              searchQuery = clientSearch,
              selectedClientType = selectedClientType,
              onSearchQueryChange = viewModel::setClientSearchQuery,
              onClientTypeSelected = viewModel::setSelectedClientType,
              onAddClient = { activeEditor = ActiveEditor.Client(null) },
              onEditClient = { activeEditor = ActiveEditor.Client(it) },
              onDeleteClient = { deleteTarget = DeleteTarget.Client(it) },
              modifier = contentModifier,
            )

          EstateDestination.DEALS ->
            DealsScreen(
              deals = filteredDeals,
              searchQuery = dealSearch,
              selectedStage = selectedDealStage,
              onSearchQueryChange = viewModel::setDealSearchQuery,
              onStageSelected = viewModel::setSelectedDealStage,
              onAddDeal = { activeEditor = ActiveEditor.Deal(null) },
              onEditDeal = { activeEditor = ActiveEditor.Deal(it) },
              onDeleteDeal = { deleteTarget = DeleteTarget.Deal(it) },
              modifier = contentModifier,
            )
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
