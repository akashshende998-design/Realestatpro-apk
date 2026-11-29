package com.example.data.local.converter

import androidx.room.TypeConverter
import com.example.data.local.model.ClientType
import com.example.data.local.model.DealStage
import com.example.data.local.model.DealType
import com.example.data.local.model.ListingType
import com.example.data.local.model.PropertyStatus
import com.example.data.local.model.PropertyType

class EstateTypeConverters {

  @TypeConverter
  fun fromPropertyType(value: PropertyType): String = value.name

  @TypeConverter
  fun toPropertyType(value: String): PropertyType =
    enumValues<PropertyType>().firstOrNull { it.name == value } ?: PropertyType.RESIDENTIAL

  @TypeConverter
  fun fromListingType(value: ListingType): String = value.name

  @TypeConverter
  fun toListingType(value: String): ListingType =
    enumValues<ListingType>().firstOrNull { it.name == value } ?: ListingType.SALE

  @TypeConverter
  fun fromPropertyStatus(value: PropertyStatus): String = value.name

  @TypeConverter
  fun toPropertyStatus(value: String): PropertyStatus =
    enumValues<PropertyStatus>().firstOrNull { it.name == value } ?: PropertyStatus.AVAILABLE

  @TypeConverter
  fun fromClientType(value: ClientType): String = value.name

  @TypeConverter
  fun toClientType(value: String): ClientType =
    enumValues<ClientType>().firstOrNull { it.name == value } ?: ClientType.BUYER

  @TypeConverter
  fun fromDealType(value: DealType): String = value.name

  @TypeConverter
  fun toDealType(value: String): DealType =
    enumValues<DealType>().firstOrNull { it.name == value } ?: DealType.BUY

  @TypeConverter
  fun fromDealStage(value: DealStage): String = value.name

  @TypeConverter
  fun toDealStage(value: String): DealStage =
    enumValues<DealStage>().firstOrNull { it.name == value } ?: DealStage.LEAD
}
