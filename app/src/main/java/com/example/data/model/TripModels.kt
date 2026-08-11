package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class UserProfile(
    val id: String = "user_01",
    val name: String = "Pranav N",
    val email: String = "pranav@example.com",
    val photoUrl: String? = null,
    val preferredBudget: String = "Medium (₹20,000 - ₹50,000)",
    val preferredTravelStyle: String = "Balanced Adventure & Leisure",
    val preferredDestinations: List<String> = listOf("Goa", "Manali", "Jaipur", "Kerala", "Leh"),
    val preferredActivities: List<String> = listOf("Adventure", "Nature", "Beaches", "Food", "Culture")
)

data class BudgetAllocation(
    val totalBudget: Double,
    val transport: Double,
    val hotel: Double,
    val food: Double,
    val activities: Double,
    val localTravel: Double,
    val emergency: Double
) {
    val estimatedTotal: Double get() = transport + hotel + food + activities + localTravel + emergency
    val remainingBudget: Double get() = totalBudget - estimatedTotal
    fun costPerPerson(travelersCount: Int): Double = estimatedTotal / travelersCount.coerceAtLeast(1)
}

data class ActivityItem(
    val id: String,
    val title: String,
    val description: String,
    val location: String,
    val startTime: String,
    val endTime: String,
    val estimatedCost: Double,
    val distanceKm: Double,
    val travelTimeMins: Int,
    val recommendedTransport: String,
    val category: String, // e.g., Adventure, Beach, Food, Culture
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)

data class DayPlan(
    val dayNumber: Int,
    val dateString: String,
    val theme: String,
    val activities: List<ActivityItem>
)

data class WeatherInfo(
    val locationName: String,
    val temperatureC: Int,
    val condition: String,
    val rainProbabilityPercent: Int,
    val windKmh: Int,
    val humidityPercent: Int,
    val forecastSummary: String
)

data class DestinationInfo(
    val id: String,
    val name: String,
    val stateCountry: String,
    val description: String,
    val imageUrl: String,
    val estimatedCostPerDay: Double,
    val distanceKm: Double,
    val weatherSummary: String,
    val bestTimeToVisit: String,
    val recommendedDurationDays: Int,
    val activities: List<String>,
    val aiScore: Float,
    val latitude: Double,
    val longitude: Double,
    val isSaved: Boolean = false
)

data class HotelInfo(
    val id: String,
    val name: String,
    val location: String,
    val rating: Float,
    val pricePerNight: Double,
    val distanceKm: Double,
    val amenities: List<String>,
    val imageUrl: String,
    val isAvailable: Boolean = true
)

data class TransportInfo(
    val id: String,
    val type: String, // Flight, Train, Bus, Private Cab
    val provider: String,
    val departureTime: String,
    val arrivalTime: String,
    val duration: String,
    val price: Double,
    val isAvailable: Boolean = true
)

data class TripPlan(
    val id: String,
    val title: String,
    val origin: String,
    val destination: String,
    val daysCount: Int,
    val travelDates: String,
    val totalBudget: Double,
    val estimatedCost: Double,
    val travelersCount: Int,
    val travelType: String, // Solo, Couple, Family, Friends, Business
    val interests: List<String>,
    val budgetAllocation: BudgetAllocation,
    val selectedHotel: HotelInfo?,
    val selectedTransport: TransportInfo?,
    val weather: WeatherInfo,
    val itinerary: List<DayPlan>,
    val recommendations: List<String>,
    val createdAtTimestamp: Long = System.currentTimeMillis(),
    val status: String = "Planned" // Planned, Booked, Completed
)

data class BookingRecord(
    val id: String,
    val tripId: String,
    val itemType: String, // Hotel, Transport, Complete Package
    val title: String,
    val dateRange: String,
    val amountPaid: Double,
    val paymentGateway: String, // Razorpay, Stripe
    val transactionId: String,
    val timestamp: Long,
    val status: String = "CONFIRMED"
)

data class ChatMessage(
    val id: String,
    val sender: String, // "USER" or "AI"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val actionSuggested: String? = null
)
