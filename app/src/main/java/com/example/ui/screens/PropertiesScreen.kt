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
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.PropertyEntity
import com.example.data.local.model.PropertyStatus
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.EstateSearchBar
import com.example.ui.components.PropertyCard

@Composable
fun PropertiesScreen(
  properties: List<PropertyEntity>,
  searchQuery: String,
  selectedStatus: PropertyStatus?,
  onSearchQueryChange: (String) -> Unit,
  onStatusSelected: (PropertyStatus?) -> Unit,
  onAddProperty: () -> Unit,
  onEditProperty: (PropertyEntity) -> Unit,
  onDeleteProperty: (PropertyEntity) -> Unit,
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
        placeholder = "Search properties by title, address, or city",
        testTag = "properties_search_input",
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = selectedStatus == null,
            onClick = { onStatusSelected(null) },
            label = { Text("All") },
          )
        }
        items(PropertyStatus.entries) { status ->
          FilterChip(
            selected = selectedStatus == status,
            onClick = { onStatusSelected(if (selectedStatus == status) null else status) },
            label = { Text(status.displayName) },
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
      if (properties.isEmpty()) {
        item {
          EmptyLedgerState(
            icon = Icons.Outlined.Apartment,
            title = stringResource(R.string.empty_properties_title),
            subtitle = stringResource(R.string.empty_properties_subtitle),
            actionLabel = "Add Property",
            onAction = onAddProperty,
            testTag = "properties_empty_cta",
            modifier = Modifier.widthIn(max = 760.dp),
          )
        }
      } else {
        items(properties, key = { it.id }) { property ->
          PropertyCard(
            property = property,
            onEdit = { onEditProperty(property) },
            onDelete = { onDeleteProperty(property) },
            modifier = Modifier.widthIn(max = 760.dp),
          )
        }
      }
      item { Spacer(modifier = Modifier.height(72.dp)) }
    }
  }
}
