package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.DealEntity
import com.example.data.local.entity.DealWithDetails
import com.example.data.local.entity.PropertyEntity
import com.example.data.repository.EstateMetrics
import com.example.ui.components.DealCard
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.PropertyCard
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMedium
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.util.EstateFormatters

@Composable
fun OverviewScreen(
  metrics: EstateMetrics,
  recentProperties: List<PropertyEntity>,
  recentDeals: List<DealWithDetails>,
  onAddProperty: () -> Unit,
  onAddClient: () -> Unit,
  onAddDeal: () -> Unit,
  onNavigateProperties: () -> Unit,
  onNavigateDeals: () -> Unit,
  onEditProperty: (PropertyEntity) -> Unit,
  onDeleteProperty: (PropertyEntity) -> Unit,
  onEditDeal: (DealEntity) -> Unit,
  onDeleteDeal: (DealEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 760.dp)
          .clip(MaterialTheme.shapes.extraLarge)
          .background(
            brush = Brush.linearGradient(
              colors = listOf(EmeraldDeep, EmeraldPrimary, EmeraldMedium),
            )
          )
          .padding(20.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.portfolio_summary),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
            )
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Storage,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = "Room Local DB",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = EstateFormatters.formatCurrency(metrics.activeListingValue),
              style = MaterialTheme.typography.displaySmall,
              color = MaterialTheme.colorScheme.onPrimary,
            )
            Text(
              text = stringResource(R.string.total_assets),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            HeroKpiBox(
              label = stringResource(R.string.active_pipeline),
              value = EstateFormatters.formatCompactCurrency(metrics.activePipelineValue),
              subValue = "${metrics.activeDealCount} active",
              modifier = Modifier.weight(1f),
            )
            HeroKpiBox(
              label = stringResource(R.string.closed_revenue),
              value = EstateFormatters.formatCompactCurrency(metrics.closedWonValue),
              subValue = "${metrics.propertyCount} props • ${metrics.clientCount} clients",
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 760.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Quick Actions",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          QuickActionCard(
            icon = Icons.Outlined.Apartment,
            label = "Property",
            onClick = onAddProperty,
            testTag = "quick_add_property",
            modifier = Modifier.weight(1f),
          )
          QuickActionCard(
            icon = Icons.Outlined.PersonAdd,
            label = "Client",
            onClick = onAddClient,
            testTag = "quick_add_client",
            modifier = Modifier.weight(1f),
          )
          QuickActionCard(
            icon = Icons.Outlined.Handshake,
            label = "Deal",
            onClick = onAddDeal,
            testTag = "quick_add_deal",
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    item {
      SectionHeader(
        title = "Recent Deals",
        actionLabel = "View all",
        onAction = onNavigateDeals,
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 760.dp),
      )
    }

    if (recentDeals.isEmpty()) {
      item {
        EmptyLedgerState(
          icon = Icons.Outlined.Handshake,
          title = stringResource(R.string.empty_deals_title),
          subtitle = stringResource(R.string.empty_deals_subtitle),
          actionLabel = "Create First Deal",
          onAction = onAddDeal,
          testTag = "overview_empty_deal_cta",
          modifier = Modifier.widthIn(max = 760.dp),
        )
      }
    } else {
      items(recentDeals.take(3), key = { "overview_deal_${it.deal.id}" }) { dealWithDetails ->
        DealCard(
          dealWithDetails = dealWithDetails,
          onEdit = { onEditDeal(dealWithDetails.deal) },
          onDelete = { onDeleteDeal(dealWithDetails.deal) },
          modifier = Modifier.widthIn(max = 760.dp),
        )
      }
    }

    item {
      SectionHeader(
        title = "Recent Properties",
        actionLabel = "View all",
        onAction = onNavigateProperties,
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 760.dp),
      )
    }

    if (recentProperties.isEmpty()) {
      item {
        EmptyLedgerState(
          icon = Icons.Outlined.Apartment,
          title = stringResource(R.string.empty_properties_title),
          subtitle = stringResource(R.string.empty_properties_subtitle),
          actionLabel = "Add First Property",
          onAction = onAddProperty,
          testTag = "overview_empty_property_cta",
          modifier = Modifier.widthIn(max = 760.dp),
        )
      }
    } else {
      items(recentProperties.take(3), key = { "overview_prop_${it.id}" }) { property ->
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

@Composable
private fun HeroKpiBox(
  label: String,
  value: String,
  subValue: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onPrimary,
      )
      Text(
        text = subValue,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
      )
    }
  }
}

@Composable
private fun QuickActionCard(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Card(
    onClick = onClick,
    modifier = modifier
      .minimumInteractiveComponentSize()
      .testTag(testTag),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 14.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(20.dp),
        )
      }
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(14.dp),
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
private fun SectionHeader(
  title: String,
  actionLabel: String,
  onAction: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
    )
    TextButton(
      onClick = onAction,
      modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
      Text(text = actionLabel)
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
        contentDescription = null,
        modifier = Modifier
          .padding(start = 4.dp)
          .size(16.dp),
      )
    }
  }
}
