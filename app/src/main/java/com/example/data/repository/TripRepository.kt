package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.entities.BookingEntity
import com.example.data.local.entities.SavedPlaceEntity
import com.example.data.local.entities.TripEntity
import com.example.data.model.ActivityItem
import com.example.data.model.BookingRecord
import com.example.data.model.BudgetAllocation
import com.example.data.model.DayPlan
import com.example.data.model.DestinationInfo
import com.example.data.model.HotelInfo
import com.example.data.model.TransportInfo
import com.example.data.model.TripPlan
import com.example.data.model.WeatherInfo
import com.example.data.remote.BookingService
import com.example.data.remote.GeminiService
import com.example.data.remote.WeatherService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class TripRepository(context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val tripDao = db.tripDao()
    private val savedPlaceDao = db.savedPlaceDao()
    private val bookingDao = db.bookingDao()

    private val geminiService = GeminiService()
    private val weatherService = WeatherService()
    private val bookingService = BookingService()

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val tripAdapter = moshi.adapter(TripPlan::class.java)

    val allTrips: Flow<List<TripPlan>> = tripDao.getAllTrips().map { entities ->
        entities.mapNotNull { entity ->
            try {
                tripAdapter.fromJson(entity.tripJson)
            } catch (e: Exception) {
                null
            }
        }
    }

    val savedPlaces: Flow<List<SavedPlaceEntity>> = savedPlaceDao.getAllSavedPlaces()
    val allBookings: Flow<List<BookingRecord>> = bookingDao.getAllBookings().map { entities ->
        entities.map { entity ->
            BookingRecord(
                id = entity.id,
                tripId = entity.tripId,
                itemType = entity.itemType,
                title = entity.title,
                dateRange = entity.dateRange,
                amountPaid = entity.amountPaid,
                paymentGateway = entity.paymentGateway,
                transactionId = entity.transactionId,
                timestamp = entity.timestamp,
                status = entity.status
            )
        }
    }

    suspend fun saveTripToLocalDb(trip: TripPlan) {
        val json = tripAdapter.toJson(trip)
        val entity = TripEntity(
            id = trip.id,
            title = trip.title,
            origin = trip.origin,
            destination = trip.destination,
            daysCount = trip.daysCount,
            travelDates = trip.travelDates,
            totalBudget = trip.totalBudget,
            estimatedCost = trip.estimatedCost,
            travelersCount = trip.travelersCount,
            travelType = trip.travelType,
            tripJson = json,
            status = trip.status,
            createdAtTimestamp = trip.createdAtTimestamp
        )
        tripDao.insertTrip(entity)
    }

    suspend fun deleteTrip(tripId: String) {
        tripDao.deleteTrip(tripId)
    }

    suspend fun parseNaturalLanguagePrompt(text: String): Map<String, Any> {
        return geminiService.parseNaturalLanguagePrompt(text)
    }

    suspend fun generateCompleteTrip(
        origin: String,
        destination: String,
        daysCount: Int,
        totalBudget: Double,
        travelersCount: Int,
        travelType: String,
        interests: List<String>
    ): TripPlan {
        val weather = weatherService.getWeatherForDestination(destination)
        val hotels = bookingService.getSampleHotelsForDestination(destination, totalBudget)
        val transports = bookingService.getSampleTransports(origin, destination)

        val selectedHotel = hotels.firstOrNull()
        val selectedTransport = transports.firstOrNull()

        // Budget Optimization: Distribute budget proportionally
        val hotelTotal = (selectedHotel?.pricePerNight ?: ((totalBudget * 0.35) / daysCount)) * daysCount
        val transportTotal = (selectedTransport?.price ?: (totalBudget * 0.25)) * travelersCount
        val remainingForDaily = (totalBudget - hotelTotal - transportTotal).coerceAtLeast(totalBudget * 0.30)

        val foodCost = remainingForDaily * 0.40
        val activityCost = remainingForDaily * 0.35
        val localTravel = remainingForDaily * 0.15
        val emergency = remainingForDaily * 0.10

        val budgetAllocation = BudgetAllocation(
            totalBudget = totalBudget,
            transport = transportTotal,
            hotel = hotelTotal,
            food = foodCost,
            activities = activityCost,
            localTravel = localTravel,
            emergency = emergency
        )

        // Generate day-wise itinerary optimized geographically
        val dayPlans = (1..daysCount).map { dayNum ->
            val activities = generateSampleDayActivities(destination, dayNum, interests, weather)
            DayPlan(
                dayNumber = dayNum,
                dateString = "Day $dayNum",
                theme = when (dayNum) {
                    1 -> "Arrival & Coastal Heritage Exploration"
                    2 -> "Thrilling Outdoor Adventure & Sightseeing"
                    3 -> "Cultural Landmark Tour & Sunset Views"
                    else -> "Local Cuisine & Relaxation"
                },
                activities = activities
            )
        }

        val recommendations = listOf(
            "Try local delicacies at recommended heritage eateries.",
            "Book adventure sports 1 day in advance for best slots.",
            "Weather is ${weather.condition} (${weather.temperatureC}°C); pack light breathable attire."
        )

        val tripId = "TRIP_${UUID.randomUUID().toString().take(6).uppercase()}"

        val tripPlan = TripPlan(
            id = tripId,
            title = "$destination $daysCount-Day $travelType Escape",
            origin = origin,
            destination = destination,
            daysCount = daysCount,
            travelDates = "Dates: Upcoming Weekend",
            totalBudget = totalBudget,
            estimatedCost = budgetAllocation.estimatedTotal,
            travelersCount = travelersCount,
            travelType = travelType,
            interests = interests,
            budgetAllocation = budgetAllocation,
            selectedHotel = selectedHotel,
            selectedTransport = selectedTransport,
            weather = weather,
            itinerary = dayPlans,
            recommendations = recommendations,
            status = "Planned"
        )

        saveTripToLocalDb(tripPlan)
        return tripPlan
    }

    suspend fun generateSuddenTrip(currentLocation: String, budget: Double, availableDays: Int): TripPlan {
        val destination = when {
            currentLocation.contains("Pune", ignoreCase = true) -> "Lonavala & Khandala"
            currentLocation.contains("Mumbai", ignoreCase = true) -> "Alibaug & Kashid"
            currentLocation.contains("Delhi", ignoreCase = true) -> "Agra & Taj Mahal"
            currentLocation.contains("Bangalore", ignoreCase = true) -> "Coorg Hills"
            else -> "Goa Coastal Getaway"
        }

        return generateCompleteTrip(
            origin = currentLocation,
            destination = destination,
            daysCount = availableDays,
            totalBudget = budget,
            travelersCount = 2,
            travelType = "Sudden Escape",
            interests = listOf("Quick Getaway", "Nature", "Relaxation")
        )
    }

    fun getExploreDestinations(): List<DestinationInfo> {
        return listOf(
            DestinationInfo(
                id = "d_goa",
                name = "Goa",
                stateCountry = "India",
                description = "Golden beaches, vibrant nightlife, Portuguese heritage architecture, and exhilarating water sports.",
                imageUrl = "https://images.unsplash.com/photo-1512343879784-a960bf40e7f2?w=600",
                estimatedCostPerDay = 4500.0,
                distanceKm = 440.0,
                weatherSummary = "28°C • Sunny & Breezy",
                bestTimeToVisit = "Nov - Mar",
                recommendedDurationDays = 4,
                activities = listOf("Scuba Diving", "Parasailing", "Fort Aguada Walk", "Beach Shacks"),
                aiScore = 9.8f,
                latitude = 15.2993,
                longitude = 74.1240
            ),
            DestinationInfo(
                id = "d_manali",
                name = "Manali",
                stateCountry = "Himachal Pradesh, India",
                description = "Snow-capped Himalayan peaks, Solang Valley adventures, lush pine forests, and serene river rafts.",
                imageUrl = "https://images.unsplash.com/photo-1626621341517-bbf3d9990a23?w=600",
                estimatedCostPerDay = 3800.0,
                distanceKm = 530.0,
                weatherSummary = "16°C • Cool & Clear",
                bestTimeToVisit = "Oct - May",
                recommendedDurationDays = 5,
                activities = listOf("Paragliding", "Rohtang Pass Snow Tour", "Old Manali Cafes", "Trekking"),
                aiScore = 9.6f,
                latitude = 32.2432,
                longitude = 77.1892
            ),
            DestinationInfo(
                id = "d_jaipur",
                name = "Jaipur",
                stateCountry = "Rajasthan, India",
                description = "The Royal Pink City featuring majestic Amber Fort, Hawa Mahal, vibrant bazaars, and traditional palaces.",
                imageUrl = "https://images.unsplash.com/photo-1477587458883-47145ed94245?w=600",
                estimatedCostPerDay = 3200.0,
                distanceKm = 260.0,
                weatherSummary = "26°C • Pleasant",
                bestTimeToVisit = "Oct - Mar",
                recommendedDurationDays = 3,
                activities = listOf("Amber Fort Light Show", "Hot Air Balloon", "Bazaar Shopping", "Palace Tour"),
                aiScore = 9.4f,
                latitude = 26.9124,
                longitude = 75.7873
            ),
            DestinationInfo(
                id = "d_kerala",
                name = "Kerala Backwaters",
                stateCountry = "India",
                description = "Tranquil houseboat cruises, lush tea gardens in Munnar, Ayurvedic wellness, and pristine greenery.",
                imageUrl = "https://images.unsplash.com/photo-1602216056096-3b40cc0c9944?w=600",
                estimatedCostPerDay = 4200.0,
                distanceKm = 680.0,
                weatherSummary = "27°C • Humid & Tropical",
                bestTimeToVisit = "Sep - Mar",
                recommendedDurationDays = 4,
                activities = listOf("Houseboat Stay", "Munnar Tea Plantation", "Ayurvedic Spa", "Kathakali Dance"),
                aiScore = 9.7f,
                latitude = 9.4981,
                longitude = 76.3388
            )
        )
    }

    suspend fun savePlace(place: DestinationInfo) {
        val entity = SavedPlaceEntity(
            id = place.id,
            name = place.name,
            category = "Destination",
            location = place.stateCountry,
            rating = place.aiScore,
            estimatedCost = place.estimatedCostPerDay,
            imageUrl = place.imageUrl,
            savedTimestamp = System.currentTimeMillis()
        )
        savedPlaceDao.insertSavedPlace(entity)
    }

    suspend fun removeSavedPlace(placeId: String) {
        savedPlaceDao.deleteSavedPlace(placeId)
    }

    suspend fun processBooking(tripId: String, itemType: String, title: String, amount: Double, gateway: String): BookingRecord {
        val record = bookingService.processPaymentGatewayCheckout(tripId, itemType, title, amount, gateway)
        val entity = BookingEntity(
            id = record.id,
            tripId = record.tripId,
            itemType = record.itemType,
            title = record.title,
            dateRange = record.dateRange,
            amountPaid = record.amountPaid,
            paymentGateway = record.paymentGateway,
            transactionId = record.transactionId,
            timestamp = record.timestamp,
            status = record.status
        )
        bookingDao.insertBooking(entity)
        return record
    }

    suspend fun askAIAssistant(userQuery: String, activeTrip: TripPlan?): String {
        return geminiService.generateAssistantResponse(userQuery, activeTrip)
    }

    private fun generateSampleDayActivities(
        destination: String,
        dayNum: Int,
        interests: List<String>,
        weather: WeatherInfo
    ): List<ActivityItem> {
        val isRainy = weather.rainProbabilityPercent > 60

        return if (dayNum == 1) {
            listOf(
                ActivityItem(
                    id = "act_101",
                    title = "Hotel Check-in & Morning Briefing",
                    description = "Arrival at stay, freshen up, and enjoy complimentary welcome drink.",
                    location = "$destination Central Stay",
                    startTime = "09:00 AM",
                    endTime = "10:30 AM",
                    estimatedCost = 0.0,
                    distanceKm = 0.0,
                    travelTimeMins = 0,
                    recommendedTransport = "Walk",
                    category = "Check-in"
                ),
                ActivityItem(
                    id = "act_102",
                    title = if (isRainy) "Heritage Museum & Art Gallery Tour" else "Scenic Landmark Sightseeing",
                    description = if (isRainy) "Indoor guided tour of regional history and royal exhibits." else "Explore popular iconic view points and scenic photographic spots.",
                    location = "$destination City Center",
                    startTime = "11:00 AM",
                    endTime = "01:00 PM",
                    estimatedCost = 350.0,
                    distanceKm = 4.2,
                    travelTimeMins = 12,
                    recommendedTransport = "Cab / Auto",
                    category = "Sightseeing"
                ),
                ActivityItem(
                    id = "act_103",
                    title = "Traditional Cuisine Lunch",
                    description = "Savor authentic regional dishes at a top-rated local dining hall.",
                    location = "$destination Food Street",
                    startTime = "01:15 PM",
                    endTime = "02:30 PM",
                    estimatedCost = 600.0,
                    distanceKm = 1.1,
                    travelTimeMins = 5,
                    recommendedTransport = "Walk",
                    category = "Food"
                ),
                ActivityItem(
                    id = "act_104",
                    title = "Sunset Point Walk & Night Market",
                    description = "Relax as the sun dips below the horizon, followed by vibrant souvenir shopping.",
                    location = "$destination Sunset Promenade",
                    startTime = "05:00 PM",
                    endTime = "08:00 PM",
                    estimatedCost = 400.0,
                    distanceKm = 3.5,
                    travelTimeMins = 10,
                    recommendedTransport = "Rent Scooter / Cab",
                    category = "Leisure"
                )
            )
        } else {
            listOf(
                ActivityItem(
                    id = "act_201",
                    title = "Breakfast & Adventure Briefing",
                    description = "Energizing local breakfast before outdoor thrill activities.",
                    location = "$destination Cafe",
                    startTime = "08:30 AM",
                    endTime = "09:30 AM",
                    estimatedCost = 300.0,
                    distanceKm = 0.8,
                    travelTimeMins = 4,
                    recommendedTransport = "Walk",
                    category = "Food"
                ),
                ActivityItem(
                    id = "act_202",
                    title = if (interests.contains("Adventure")) "Water Sports / Mountain Zipline" else "Botanical Garden & Temple Walk",
                    description = "Unleash your thrill with certified instructors and high-quality safety gear.",
                    location = "$destination Adventure Zone",
                    startTime = "10:00 AM",
                    endTime = "01:00 PM",
                    estimatedCost = 1500.0,
                    distanceKm = 8.5,
                    travelTimeMins = 20,
                    recommendedTransport = "Private Cab",
                    category = "Adventure"
                ),
                ActivityItem(
                    id = "act_203",
                    title = "Seafood / Gourmet Delight Dinner",
                    description = "Memorable evening dinner with live music and candlelit ambiance.",
                    location = "$destination Beachside Lounge",
                    startTime = "07:30 PM",
                    endTime = "09:30 PM",
                    estimatedCost = 850.0,
                    distanceKm = 2.0,
                    travelTimeMins = 8,
                    recommendedTransport = "Auto",
                    category = "Food"
                )
            )
        }
    }
}
