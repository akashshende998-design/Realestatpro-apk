package com.example.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.data.local.model.DealStage
import com.example.data.local.model.DealType

@Entity(
  tableName = "deals",
  foreignKeys = [
    ForeignKey(
      entity = PropertyEntity::class,
      parentColumns = ["id"],
      childColumns = ["propertyId"],
      onDelete = ForeignKey.SET_NULL,
    ),
    ForeignKey(
      entity = ClientEntity::class,
      parentColumns = ["id"],
      childColumns = ["clientId"],
      onDelete = ForeignKey.SET_NULL,
    ),
  ],
  indices = [
    Index(value = ["propertyId"]),
    Index(value = ["clientId"]),
    Index(value = ["stage"]),
  ],
)
data class DealEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val propertyId: Long? = null,
  val clientId: Long? = null,
  val dealType: DealType = DealType.BUY,
  val stage: DealStage = DealStage.LEAD,
  val dealValue: Double,
  val commissionRate: Double = 2.0,
  val expectedCloseDate: String = "",
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

data class DealWithDetails(
  @Embedded val deal: DealEntity,
  @Relation(parentColumn = "propertyId", entityColumn = "id")
  val property: PropertyEntity? = null,
  @Relation(parentColumn = "clientId", entityColumn = "id")
  val client: ClientEntity? = null,
)
