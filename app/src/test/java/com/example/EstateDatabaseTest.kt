package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.EstateDatabase
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.DealEntity
import com.example.data.local.entity.PropertyEntity
import com.example.data.local.model.ClientType
import com.example.data.local.model.DealStage
import com.example.data.local.model.DealType
import com.example.data.local.model.ListingType
import com.example.data.local.model.PropertyStatus
import com.example.data.local.model.PropertyType
import com.example.data.repository.EstateRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EstateDatabaseTest {

  private lateinit var database: EstateDatabase
  private lateinit var repository: EstateRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, EstateDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    repository = EstateRepository(
      propertyDao = database.propertyDao(),
      clientDao = database.clientDao(),
      dealDao = database.dealDao(),
    )
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun `insert search update and delete property`() = runTest {
    val propertyId = repository.saveProperty(
      PropertyEntity(
        title = "Cedar Heights Villa",
        address = "412 Ridgeview Ave",
        city = "Austin",
        propertyType = PropertyType.VILLA,
        listingType = ListingType.SALE,
        price = 850_000.0,
        areaSqFt = 3200,
        bedrooms = 4,
        bathrooms = 3,
      )
    )

    val allProps = repository.allProperties.first()
    assertEquals(1, allProps.size)
    assertEquals("Cedar Heights Villa", allProps.first().title)

    val searchResults = repository.searchProperties("Austin").first()
    assertEquals(1, searchResults.size)

    repository.updatePropertyStatus(propertyId, PropertyStatus.UNDER_OFFER)
    val updated = repository.getPropertyById(propertyId).first()
    assertNotNull(updated)
    assertEquals(PropertyStatus.UNDER_OFFER, updated?.status)

    repository.deletePropertyById(propertyId)
    assertEquals(0, repository.allProperties.first().size)
  }

  @Test
  fun `deal links property and client and sets null on parent delete`() = runTest {
    val propertyId = repository.saveProperty(
      PropertyEntity(
        title = "Harbor Loft",
        address = "88 Pier St",
        city = "Seattle",
        price = 620_000.0,
      )
    )
    val clientId = repository.saveClient(
      ClientEntity(
        fullName = "Marcus Sterling",
        phone = "555-0148",
        email = "marcus@example.com",
        clientType = ClientType.BUYER,
        budgetMax = 700_000.0,
      )
    )

    val dealId = repository.saveDeal(
      DealEntity(
        title = "Harbor Loft Acquisition",
        propertyId = propertyId,
        clientId = clientId,
        dealType = DealType.BUY,
        stage = DealStage.NEGOTIATION,
        dealValue = 610_000.0,
        commissionRate = 2.5,
      )
    )

    val dealsWithDetails = repository.allDealsWithDetails.first()
    assertEquals(1, dealsWithDetails.size)
    assertEquals("Harbor Loft", dealsWithDetails.first().property?.title)
    assertEquals("Marcus Sterling", dealsWithDetails.first().client?.fullName)

    repository.deletePropertyById(propertyId)
    val afterPropertyDelete = repository.allDealsWithDetails.first().first { it.deal.id == dealId }
    assertNull(afterPropertyDelete.property)
    assertNotNull(afterPropertyDelete.client)
  }

  @Test
  fun `estate metrics aggregate portfolio pipeline and closed won values`() = runTest {
    val propId = repository.saveProperty(
      PropertyEntity(
        title = "Midtown Suite",
        address = "100 Main St",
        city = "Denver",
        price = 500_000.0,
        status = PropertyStatus.AVAILABLE,
      )
    )
    val clientId = repository.saveClient(
      ClientEntity(
        fullName = "Nadia Lin",
        phone = "555-0192",
        clientType = ClientType.INVESTOR,
      )
    )

    repository.saveDeal(
      DealEntity(
        title = "Active Negotiation",
        propertyId = propId,
        clientId = clientId,
        stage = DealStage.CONTRACT,
        dealValue = 490_000.0,
      )
    )
    repository.saveDeal(
      DealEntity(
        title = "Completed Sale",
        propertyId = propId,
        clientId = clientId,
        stage = DealStage.CLOSED_WON,
        dealValue = 300_000.0,
      )
    )

    val metrics = repository.estateMetrics.first()
    assertEquals(1, metrics.propertyCount)
    assertEquals(1, metrics.clientCount)
    assertEquals(1, metrics.activeDealCount)
    assertEquals(500_000.0, metrics.activeListingValue, 0.01)
    assertEquals(490_000.0, metrics.activePipelineValue, 0.01)
    assertEquals(300_000.0, metrics.closedWonValue, 0.01)
  }
}
