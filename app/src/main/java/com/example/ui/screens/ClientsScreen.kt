package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.ClientEntity
import com.example.data.local.model.ClientType
import com.example.ui.components.ClientCard
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.EstateSearchBar

@Composable
fun ClientsScreen(
  clients: List<ClientEntity>,
  searchQuery: String,
  selectedClientType: ClientType?,
  onSearchQueryChange: (String) -> Unit,
  onClientTypeSelected: (ClientType?) -> Unit,
  onAddClient: () -> Unit,
  onEditClient: (ClientEntity) -> Unit,
  onDeleteClient: (ClientEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 760.dp)
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      EstateSearchBar(
        query = searchQuery,
        onQueryChange = onSearchQueryChange,
        placeholder = "Search clients by name, phone, or area",
        testTag = "clients_search_input",
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = selectedClientType == null,
            onClick = { onClientTypeSelected(null) },
            label = { Text("All") },
          )
        }
        items(ClientType.entries) { clientType ->
          FilterChip(
            selected = selectedClientType == clientType,
            onClick = {
              onClientTypeSelected(if (selectedClientType == clientType) null else clientType)
            },
            label = { Text(clientType.displayName) },
          )
        }
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      if (clients.isEmpty()) {
        item {
          EmptyLedgerState(
            icon = Icons.Outlined.PeopleOutline,
            title = stringResource(R.string.empty_clients_title),
            subtitle = stringResource(R.string.empty_clients_subtitle),
            actionLabel = "Add Client",
            onAction = onAddClient,
            testTag = "clients_empty_cta",
            modifier = Modifier.widthIn(max = 760.dp),
          )
        }
      } else {
        items(clients, key = { it.id }) { client ->
          ClientCard(
            client = client,
            onEdit = { onEditClient(client) },
            onDelete = { onDeleteClient(client) },
            modifier = Modifier.widthIn(max = 760.dp),
          )
        }
      }
      item { Spacer(modifier = Modifier.height(72.dp)) }
    }
  }
}
