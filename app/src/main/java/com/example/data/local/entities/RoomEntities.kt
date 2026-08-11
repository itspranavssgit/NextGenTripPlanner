package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val preferredBudget: String,
    val preferredTravelStyle: String,
    val preferredDestinationsJson: String,
    val preferredActivitiesJson: String
)

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey val id: String,
    val title: String,
    val origin: String,
    val destination: String,
    val daysCount: Int,
    val travelDates: String,
    val totalBudget: Double,
    val estimatedCost: Double,
    val travelersCount: Int,
    val travelType: String,
    val tripJson: String, // Complete serialized JSON for offline view
    val status: String,
    val createdAtTimestamp: Long
)

@Entity(tableName = "saved_places")
data class SavedPlaceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // Destination, Hotel, Activity
    val location: String,
    val rating: Float,
    val estimatedCost: Double,
    val imageUrl: String,
    val savedTimestamp: Long
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    val tripId: String,
    val itemType: String,
    val title: String,
    val dateRange: String,
    val amountPaid: Double,
    val paymentGateway: String,
    val transactionId: String,
    val timestamp: Long,
    val status: String
)
