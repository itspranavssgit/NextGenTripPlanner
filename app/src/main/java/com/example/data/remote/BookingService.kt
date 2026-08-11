package com.example.data.remote

import com.example.data.model.BookingRecord
import com.example.data.model.HotelInfo
import com.example.data.model.TransportInfo
import java.util.UUID

class BookingService {

    fun getSampleHotelsForDestination(destination: String, budget: Double): List<HotelInfo> {
        val basePrice = (budget * 0.35) / 3.0
        val roundedPrice = basePrice.coerceAtLeast(1500.0)

        return listOf(
            HotelInfo(
                id = "h1",
                name = "Grand Resort & Spa $destination",
                location = "Beachfront / Central Avenue",
                rating = 4.8f,
                pricePerNight = roundedPrice * 1.2,
                distanceKm = 1.2,
                amenities = listOf("Free WiFi", "Swimming Pool", "Spa & Wellness", "Buffet Breakfast", "AC Rooms"),
                imageUrl = "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=500",
                isAvailable = true
            ),
            HotelInfo(
                id = "h2",
                name = "Heritage Boutique Stay $destination",
                location = "Old City Heritage Walk",
                rating = 4.6f,
                pricePerNight = roundedPrice,
                distanceKm = 2.5,
                amenities = listOf("Free WiFi", "Rooftop Restaurant", "Air Conditioning", "Free Parking"),
                imageUrl = "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=500",
                isAvailable = true
            ),
            HotelInfo(
                id = "h3",
                name = "Eco Adventure Retreat $destination",
                location = "Scenic Valley View Point",
                rating = 4.5f,
                pricePerNight = roundedPrice * 0.8,
                distanceKm = 4.0,
                amenities = listOf("Free WiFi", "Mountain Trails", "Bonfire Dinners", "Garden Lounge"),
                imageUrl = "https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=500",
                isAvailable = true
            )
        )
    }

    fun getSampleTransports(origin: String, destination: String): List<TransportInfo> {
        return listOf(
            TransportInfo(
                id = "t1",
                type = "Flight",
                provider = "IndiGo Express 6E-204",
                departureTime = "07:30 AM ($origin)",
                arrivalTime = "09:00 AM ($destination)",
                duration = "1h 30m Direct",
                price = 4500.0,
                isAvailable = true
            ),
            TransportInfo(
                id = "t2",
                type = "Express Train",
                provider = "Vande Bharat Express (Train #22435)",
                departureTime = "06:15 AM ($origin)",
                arrivalTime = "11:45 AM ($destination)",
                duration = "5h 30m Executive",
                price = 1850.0,
                isAvailable = true
            ),
            TransportInfo(
                id = "t3",
                type = "Luxury Sleeper Bus",
                provider = "Volvo Multi-Axle AC Sleeper",
                departureTime = "10:30 PM ($origin)",
                arrivalTime = "06:30 AM ($destination)",
                duration = "8h 00m Overnight",
                price = 1200.0,
                isAvailable = true
            )
        )
    }

    suspend fun processPaymentGatewayCheckout(
        tripId: String,
        itemType: String,
        title: String,
        amount: Double,
        gateway: String // "Razorpay" or "Stripe"
    ): BookingRecord {
        // Simulates secure payment checkout handshake
        kotlinx.coroutines.delay(1200)
        val txnId = "TXN_${gateway.uppercase()}_${UUID.randomUUID().toString().take(8).uppercase()}"
        return BookingRecord(
            id = "BK_${UUID.randomUUID().toString().take(6)}",
            tripId = tripId,
            itemType = itemType,
            title = title,
            dateRange = "Upcoming Trip",
            amountPaid = amount,
            paymentGateway = gateway,
            transactionId = txnId,
            timestamp = System.currentTimeMillis(),
            status = "CONFIRMED"
        )
    }
}
