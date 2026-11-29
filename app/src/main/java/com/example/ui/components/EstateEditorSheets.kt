package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.DealEntity
import com.example.data.local.entity.PropertyEntity
import com.example.data.local.model.ClientType
import com.example.data.local.model.DealStage
import com.example.data.local.model.DealType
import com.example.data.local.model.ListingType
import com.example.data.local.model.PropertyStatus
import com.example.data.local.model.PropertyType

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PropertyEditorSheet(
  initialProperty: PropertyEntity?,
  onDismiss: () -> Unit,
  onSave: (PropertyEntity) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var title by remember(initialProperty) { mutableStateOf(initialProperty?.title.orEmpty()) }
  var address by remember(initialProperty) { mutableStateOf(initialProperty?.address.orEmpty()) }
  var city by remember(initialProperty) { mutableStateOf(initialProperty?.city.orEmpty()) }
  var priceText by remember(initialProperty) {
    mutableStateOf(initialProperty?.price?.let { if (it > 0) it.toLong().toString() else "" }.orEmpty())
  }
  var areaText by remember(initialProperty) {
    mutableStateOf(initialProperty?.areaSqFt?.let { if (it > 0) it.toString() else "" }.orEmpty())
  }
  var bedsText by remember(initialProperty) {
    mutableStateOf(initialProperty?.bedrooms?.let { if (it > 0) it.toString() else "" }.orEmpty())
  }
  var bathsText by remember(initialProperty) {
    mutableStateOf(initialProperty?.bathrooms?.let { if (it > 0) it.toString() else "" }.orEmpty())
  }
  var propertyType by remember(initialProperty) {
    mutableStateOf(initialProperty?.propertyType ?: PropertyType.RESIDENTIAL)
  }
  var listingType by remember(initialProperty) {
    mutableStateOf(initialProperty?.listingType ?: ListingType.SALE)
  }
  var status by remember(initialProperty) {
    mutableStateOf(initialProperty?.status ?: PropertyStatus.AVAILABLE)
  }
  var notes by remember(initialProperty) { mutableStateOf(initialProperty?.notes.orEmpty()) }
  var showError by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp)
        .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = if (initialProperty == null) "Add Property" else "Edit Property",
        style = MaterialTheme.typography.headlineSmall,
      )

      OutlinedTextField(
        value = title,
        onValueChange = {
          title = it
          showError = false
        },
        label = { Text("Property Title *") },
        placeholder = { Text("e.g., Sunset Ridge Villa") },
        isError = showError && title.isBlank(),
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("property_title_input"),
      )

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = address,
          onValueChange = { address = it },
          label = { Text("Street Address") },
          singleLine = true,
          modifier = Modifier
            .weight(1.2f)
            .testTag("property_address_input"),
        )
        OutlinedTextField(
          value = city,
          onValueChange = { city = it },
          label = { Text("City") },
          singleLine = true,
          modifier = Modifier
            .weight(0.8f)
            .testTag("property_city_input"),
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = priceText,
          onValueChange = {
            priceText = it.filter { ch -> ch.isDigit() || ch == '.' }
            showError = false
          },
          label = { Text("Price (USD) *") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          isError = showError && (priceText.toDoubleOrNull() == null),
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .testTag("property_price_input"),
        )
        OutlinedTextField(
          value = areaText,
          onValueChange = { areaText = it.filter(Char::isDigit) },
          label = { Text("Area (sq ft)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .testTag("property_area_input"),
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = bedsText,
          onValueChange = { bedsText = it.filter(Char::isDigit) },
          label = { Text("Bedrooms") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = bathsText,
          onValueChange = { bathsText = it.filter(Char::isDigit) },
          label = { Text("Bathrooms") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }

      Text(text = "Listing Type", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ListingType.entries.forEach { item ->
          FilterChip(
            selected = listingType == item,
            onClick = { listingType = item },
            label = { Text(item.displayName) },
          )
        }
      }

      Text(text = "Property Category", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PropertyType.entries.forEach { item ->
          FilterChip(
            selected = propertyType == item,
            onClick = { propertyType = item },
            label = { Text(item.displayName) },
          )
        }
      }

      Text(text = "Status", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PropertyStatus.entries.forEach { item ->
          FilterChip(
            selected = status == item,
            onClick = { status = item },
            label = { Text(item.displayName) },
          )
        }
      }

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        label = { Text("Notes") },
        minLines = 2,
        maxLines = 3,
        modifier = Modifier.fillMaxWidth(),
      )

      if (showError) {
        Text(
          text = "Please provide a property title and a valid price.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Spacer(modifier = Modifier.height(4.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize(),
        ) {
          Text("Cancel")
        }
        Button(
          onClick = {
            val parsedPrice = priceText.toDoubleOrNull()
            if (title.isBlank() || parsedPrice == null || parsedPrice < 0) {
              showError = true
            } else {
              onSave(
                PropertyEntity(
                  id = initialProperty?.id ?: 0L,
                  title = title.trim(),
                  address = address.trim(),
                  city = city.trim(),
                  propertyType = propertyType,
                  listingType = listingType,
                  price = parsedPrice,
                  areaSqFt = areaText.toIntOrNull() ?: 0,
                  bedrooms = bedsText.toIntOrNull() ?: 0,
                  bathrooms = bathsText.toIntOrNull() ?: 0,
                  status = status,
                  notes = notes.trim(),
                  createdAt = initialProperty?.createdAt ?: System.currentTimeMillis(),
                )
              )
            }
          },
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("save_property_button"),
        ) {
          Text(if (initialProperty == null) "Save Property" else "Update")
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ClientEditorSheet(
  initialClient: ClientEntity?,
  onDismiss: () -> Unit,
  onSave: (ClientEntity) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var fullName by remember(initialClient) { mutableStateOf(initialClient?.fullName.orEmpty()) }
  var phone by remember(initialClient) { mutableStateOf(initialClient?.phone.orEmpty()) }
  var email by remember(initialClient) { mutableStateOf(initialClient?.email.orEmpty()) }
  var clientType by remember(initialClient) {
    mutableStateOf(initialClient?.clientType ?: ClientType.BUYER)
  }
  var budgetMinText by remember(initialClient) {
    mutableStateOf(
      initialClient?.budgetMin?.let { if (it > 0) it.toLong().toString() else "" }.orEmpty()
    )
  }
  var budgetMaxText by remember(initialClient) {
    mutableStateOf(
      initialClient?.budgetMax?.let { if (it > 0) it.toLong().toString() else "" }.orEmpty()
    )
  }
  var preferredLocation by remember(initialClient) {
    mutableStateOf(initialClient?.preferredLocation.orEmpty())
  }
  var notes by remember(initialClient) { mutableStateOf(initialClient?.notes.orEmpty()) }
  var showError by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp)
        .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = if (initialClient == null) "Add Client" else "Edit Client",
        style = MaterialTheme.typography.headlineSmall,
      )

      OutlinedTextField(
        value = fullName,
        onValueChange = {
          fullName = it
          showError = false
        },
        label = { Text("Full Name *") },
        placeholder = { Text("e.g., Elena Vance") },
        isError = showError && fullName.isBlank(),
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("client_name_input"),
      )

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = phone,
          onValueChange = {
            phone = it
            showError = false
          },
          label = { Text("Phone *") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          isError = showError && phone.isBlank(),
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .testTag("client_phone_input"),
        )
        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          label = { Text("Email") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .testTag("client_email_input"),
        )
      }

      Text(text = "Client Role", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ClientType.entries.forEach { item ->
          FilterChip(
            selected = clientType == item,
            onClick = { clientType = item },
            label = { Text(item.displayName) },
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = budgetMinText,
          onValueChange = { budgetMinText = it.filter { ch -> ch.isDigit() || ch == '.' } },
          label = { Text("Min Budget") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = budgetMaxText,
          onValueChange = { budgetMaxText = it.filter { ch -> ch.isDigit() || ch == '.' } },
          label = { Text("Max Budget") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }

      OutlinedTextField(
        value = preferredLocation,
        onValueChange = { preferredLocation = it },
        label = { Text("Preferred Area / City") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        label = { Text("Notes") },
        minLines = 2,
        maxLines = 3,
        modifier = Modifier.fillMaxWidth(),
      )

      if (showError) {
        Text(
          text = "Please provide the client's name and phone number.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Spacer(modifier = Modifier.height(4.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize(),
        ) {
          Text("Cancel")
        }
        Button(
          onClick = {
            if (fullName.isBlank() || phone.isBlank()) {
              showError = true
            } else {
              onSave(
                ClientEntity(
                  id = initialClient?.id ?: 0L,
                  fullName = fullName.trim(),
                  phone = phone.trim(),
                  email = email.trim(),
                  clientType = clientType,
                  budgetMin = budgetMinText.toDoubleOrNull() ?: 0.0,
                  budgetMax = budgetMaxText.toDoubleOrNull() ?: 0.0,
                  preferredLocation = preferredLocation.trim(),
                  notes = notes.trim(),
                  createdAt = initialClient?.createdAt ?: System.currentTimeMillis(),
                )
              )
            }
          },
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("save_client_button"),
        ) {
          Text(if (initialClient == null) "Save Client" else "Update")
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DealEditorSheet(
  initialDeal: DealEntity?,
  properties: List<PropertyEntity>,
  clients: List<ClientEntity>,
  onDismiss: () -> Unit,
  onSave: (DealEntity) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var title by remember(initialDeal) { mutableStateOf(initialDeal?.title.orEmpty()) }
  var selectedPropertyId by remember(initialDeal) { mutableStateOf(initialDeal?.propertyId) }
  var selectedClientId by remember(initialDeal) { mutableStateOf(initialDeal?.clientId) }
  var dealType by remember(initialDeal) { mutableStateOf(initialDeal?.dealType ?: DealType.BUY) }
  var stage by remember(initialDeal) { mutableStateOf(initialDeal?.stage ?: DealStage.LEAD) }
  var dealValueText by remember(initialDeal) {
    mutableStateOf(
      initialDeal?.dealValue?.let { if (it > 0) it.toLong().toString() else "" }.orEmpty()
    )
  }
  var commissionRateText by remember(initialDeal) {
    mutableStateOf((initialDeal?.commissionRate ?: 2.0).toString())
  }
  var expectedCloseDate by remember(initialDeal) {
    mutableStateOf(initialDeal?.expectedCloseDate.orEmpty())
  }
  var notes by remember(initialDeal) { mutableStateOf(initialDeal?.notes.orEmpty()) }
  var propertyDropdownExpanded by remember { mutableStateOf(false) }
  var clientDropdownExpanded by remember { mutableStateOf(false) }
  var showError by remember { mutableStateOf(false) }

  val selectedPropertyName =
    properties.firstOrNull { it.id == selectedPropertyId }?.title ?: "None linked"
  val selectedClientName =
    clients.firstOrNull { it.id == selectedClientId }?.fullName ?: "None linked"

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp)
        .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = if (initialDeal == null) "Create Deal" else "Edit Deal",
        style = MaterialTheme.typography.headlineSmall,
      )

      OutlinedTextField(
        value = title,
        onValueChange = {
          title = it
          showError = false
        },
        label = { Text("Deal Title *") },
        placeholder = { Text("e.g., Oakwood Villa Purchase") },
        isError = showError && title.isBlank(),
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("deal_title_input"),
      )

      ExposedDropdownMenuBox(
        expanded = propertyDropdownExpanded,
        onExpandedChange = { propertyDropdownExpanded = !propertyDropdownExpanded },
      ) {
        OutlinedTextField(
          value = selectedPropertyName,
          onValueChange = {},
          readOnly = true,
          label = { Text("Linked Property") },
          trailingIcon = {
            ExposedDropdownMenuDefaults.TrailingIcon(expanded = propertyDropdownExpanded)
          },
          modifier = Modifier
            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
            .fillMaxWidth()
            .testTag("deal_property_picker"),
        )
        ExposedDropdownMenu(
          expanded = propertyDropdownExpanded,
          onDismissRequest = { propertyDropdownExpanded = false },
        ) {
          DropdownMenuItem(
            text = { Text("None linked") },
            onClick = {
              selectedPropertyId = null
              propertyDropdownExpanded = false
            },
          )
          properties.forEach { prop ->
            DropdownMenuItem(
              text = { Text("${prop.title} (${prop.city.ifBlank { prop.propertyType.displayName }})") },
              onClick = {
                selectedPropertyId = prop.id
                if (dealValueText.isBlank()) {
                  dealValueText = prop.price.toLong().toString()
                }
                propertyDropdownExpanded = false
              },
            )
          }
        }
      }

      ExposedDropdownMenuBox(
        expanded = clientDropdownExpanded,
        onExpandedChange = { clientDropdownExpanded = !clientDropdownExpanded },
      ) {
        OutlinedTextField(
          value = selectedClientName,
          onValueChange = {},
          readOnly = true,
          label = { Text("Linked Client") },
          trailingIcon = {
            ExposedDropdownMenuDefaults.TrailingIcon(expanded = clientDropdownExpanded)
          },
          modifier = Modifier
            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
            .fillMaxWidth()
            .testTag("deal_client_picker"),
        )
        ExposedDropdownMenu(
          expanded = clientDropdownExpanded,
          onDismissRequest = { clientDropdownExpanded = false },
        ) {
          DropdownMenuItem(
            text = { Text("None linked") },
            onClick = {
              selectedClientId = null
              clientDropdownExpanded = false
            },
          )
          clients.forEach { client ->
            DropdownMenuItem(
              text = { Text("${client.fullName} (${client.clientType.displayName})") },
              onClick = {
                selectedClientId = client.id
                clientDropdownExpanded = false
              },
            )
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = dealValueText,
          onValueChange = {
            dealValueText = it.filter { ch -> ch.isDigit() || ch == '.' }
            showError = false
          },
          label = { Text("Deal Value (USD) *") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          isError = showError && (dealValueText.toDoubleOrNull() == null),
          singleLine = true,
          modifier = Modifier
            .weight(1.2f)
            .testTag("deal_value_input"),
        )
        OutlinedTextField(
          value = commissionRateText,
          onValueChange = { commissionRateText = it.filter { ch -> ch.isDigit() || ch == '.' } },
          label = { Text("Fee %") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.weight(0.8f),
        )
      }

      OutlinedTextField(
        value = expectedCloseDate,
        onValueChange = { expectedCloseDate = it },
        label = { Text("Expected Close Date") },
        placeholder = { Text("e.g., 2026-12-15") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      Text(text = "Deal Type", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DealType.entries.forEach { item ->
          FilterChip(
            selected = dealType == item,
            onClick = { dealType = item },
            label = { Text(item.displayName) },
          )
        }
      }

      Text(text = "Pipeline Stage", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DealStage.entries.forEach { item ->
          FilterChip(
            selected = stage == item,
            onClick = { stage = item },
            label = { Text(item.displayName) },
          )
        }
      }

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        label = { Text("Deal Notes") },
        minLines = 2,
        maxLines = 3,
        modifier = Modifier.fillMaxWidth(),
      )

      if (showError) {
        Text(
          text = "Please provide a deal title and a valid deal value.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Spacer(modifier = Modifier.height(4.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize(),
        ) {
          Text("Cancel")
        }
        Button(
          onClick = {
            val parsedValue = dealValueText.toDoubleOrNull()
            if (title.isBlank() || parsedValue == null || parsedValue < 0) {
              showError = true
            } else {
              onSave(
                DealEntity(
                  id = initialDeal?.id ?: 0L,
                  title = title.trim(),
                  propertyId = selectedPropertyId,
                  clientId = selectedClientId,
                  dealType = dealType,
                  stage = stage,
                  dealValue = parsedValue,
                  commissionRate = commissionRateText.toDoubleOrNull() ?: 2.0,
                  expectedCloseDate = expectedCloseDate.trim(),
                  notes = notes.trim(),
                  createdAt = initialDeal?.createdAt ?: System.currentTimeMillis(),
                )
              )
            }
          },
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("save_deal_button"),
        ) {
          Text(if (initialDeal == null) "Save Deal" else "Update")
        }
      }
    }
  }
}
