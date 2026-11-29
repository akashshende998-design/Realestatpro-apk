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
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.DealEntity
import com.example.data.local.entity.DealWithDetails
import com.example.data.local.model.DealStage
import com.example.ui.components.DealCard
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.EstateSearchBar

@Composable
fun DealsScreen(
  deals: List<DealWithDetails>,
  searchQuery: String,
  selectedStage: DealStage?,
  onSearchQueryChange: (String) -> Unit,
  onStageSelected: (DealStage?) -> Unit,
  onAddDeal: () -> Unit,
  onEditDeal: (DealEntity) -> Unit,
  onDeleteDeal: (DealEntity) -> Unit,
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
        placeholder = "Search deals, linked properties, or clients",
        testTag = "deals_search_input",
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = selectedStage == null,
            onClick = { onStageSelected(null) },
            label = { Text("All") },
          )
        }
        items(DealStage.entries) { stage ->
          FilterChip(
            selected = selectedStage == stage,
            onClick = { onStageSelected(if (selectedStage == stage) null else stage) },
            label = { Text(stage.displayName) },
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
      if (deals.isEmpty()) {
        item {
          EmptyLedgerState(
            icon = Icons.Outlined.Handshake,
            title = stringResource(R.string.empty_deals_title),
            subtitle = stringResource(R.string.empty_deals_subtitle),
            actionLabel = "Create Deal",
            onAction = onAddDeal,
            testTag = "deals_empty_cta",
            modifier = Modifier.widthIn(max = 760.dp),
          )
        }
      } else {
        items(deals, key = { it.deal.id }) { dealWithDetails ->
          DealCard(
            dealWithDetails = dealWithDetails,
            onEdit = { onEditDeal(dealWithDetails.deal) },
            onDelete = { onDeleteDeal(dealWithDetails.deal) },
            modifier = Modifier.widthIn(max = 760.dp),
          )
        }
      }
      item { Spacer(modifier = Modifier.height(72.dp)) }
    }
  }
}
