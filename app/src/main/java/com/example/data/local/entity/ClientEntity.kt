package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.local.model.ClientType

@Entity(
  tableName = "clients",
  indices = [
    Index(value = ["clientType"]),
    Index(value = ["fullName"]),
  ],
)
data class ClientEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val fullName: String,
  val phone: String,
  val email: String = "",
  val clientType: ClientType = ClientType.BUYER,
  val budgetMin: Double = 0.0,
  val budgetMax: Double = 0.0,
  val preferredLocation: String = "",
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)
