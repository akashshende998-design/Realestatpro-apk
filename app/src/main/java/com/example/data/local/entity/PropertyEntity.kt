package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.local.model.ListingType
import com.example.data.local.model.PropertyStatus
import com.example.data.local.model.PropertyType

@Entity(
  tableName = "properties",
  indices = [
    Index(value = ["status"]),
    Index(value = ["city"]),
    Index(value = ["listingType"]),
  ],
)
data class PropertyEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val address: String,
  val city: String,
  val propertyType: PropertyType = PropertyType.RESIDENTIAL,
  val listingType: ListingType = ListingType.SALE,
  val price: Double,
  val areaSqFt: Int = 0,
  val bedrooms: Int = 0,
  val bathrooms: Int = 0,
  val status: PropertyStatus = PropertyStatus.AVAILABLE,
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)
