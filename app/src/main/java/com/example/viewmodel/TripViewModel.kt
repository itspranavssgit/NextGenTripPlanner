package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entities.SavedPlaceEntity
import com.example.data.model.BookingRecord
import com.example.data.model.ChatMessage
import com.example.data.model.DestinationInfo
import com.example.data.model.HotelInfo
import com.example.data.model.TransportInfo
import com.example.data.model.TripPlan
import com.example.data.repository.TripRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TripViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TripRepository(application)

    val allTrips: StateFlow<List<TripPlan>> = repository.allTrips.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val savedPlaces: StateFlow<List<SavedPlaceEntity>> = repository.savedPlaces.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allBookings: StateFlow<List<BookingRecord>> = repository.allBookings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _exploreDestinations = MutableStateFlow(repository.getExploreDestinations())
    val exploreDestinations = _exploreDestinations.asStateFlow()

    private val _currentTrip = MutableStateFlow<TripPlan?>(null)
    val currentTrip = _currentTrip.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating = _isGenerating.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                id = "c1",
                sender = "AI",
                text = "Hello Pranav! I am your AI Travel Assistant. How can I help customize your journey today?"
            )
        )
    )
    val chatMessages = _chatMessages.asStateFlow()

    private val _lastBookingRecord = MutableStateFlow<BookingRecord?>(null)
    val lastBookingRecord = _lastBookingRecord.asStateFlow()

    init {
        // Automatically set initial sample trip if database empty
        viewModelScope.launch {
            if (allTrips.value.isEmpty()) {
                val sample = repository.generateCompleteTrip(
                    origin = "Pune",
                    destination = "Goa",
                    daysCount = 3,
                    totalBudget = 25000.0,
                    travelersCount = 2,
                    travelType = "Friends",
                    interests = listOf("Adventure", "Beaches", "Food")
                )
                _currentTrip.value = sample
            }
        }
    }

    fun selectTrip(trip: TripPlan) {
        _currentTrip.value = trip
    }

    fun parseAndGenerateTrip(nlpPrompt: String, onComplete: (TripPlan) -> Unit) {
        viewModelScope.launch {
            _isGenerating.value = true
            try {
                val parsed = repository.parseNaturalLanguagePrompt(nlpPrompt)
                val trip = repository.generateCompleteTrip(
                    origin = parsed["origin"] as? String ?: "Pune",
                    destination = parsed["destination"] as? String ?: "Goa",
                    daysCount = (parsed["daysCount"] as? Number)?.toInt() ?: 3,
                    totalBudget = (parsed["totalBudget"] as? Number)?.toDouble() ?: 25000.0,
                    travelersCount = 2,
                    travelType = parsed["travelType"] as? String ?: "Friends",
                    interests = (parsed["interests"] as? List<*>)?.filterIsInstance<String>() ?: listOf("Adventure")
                )
                _currentTrip.value = trip
                onComplete(trip)
            } catch (e: Exception) {
                // Fallback safe generation
                val fallbackTrip = repository.generateSuddenTrip("Pune", 20000.0, 3)
                _currentTrip.value = fallbackTrip
                onComplete(fallbackTrip)
            } finally {
                _isGenerating.value = false
            }
        }
    }

    fun planNewTrip(
        origin: String,
        destination: String,
        daysCount: Int,
        budget: Double,
        travelersCount: Int,
        travelType: String,
        interests: List<String>,
        onComplete: (TripPlan) -> Unit
    ) {
        viewModelScope.launch {
            _isGenerating.value = true
            val trip = repository.generateCompleteTrip(
                origin = origin.ifBlank { "Current Location" },
                destination = destination.ifBlank { "Goa" },
                daysCount = daysCount,
                totalBudget = budget,
                travelersCount = travelersCount,
                travelType = travelType,
                interests = interests
            )
            _currentTrip.value = trip
            _isGenerating.value = false
            onComplete(trip)
        }
    }

    fun planSuddenTrip(origin: String, budget: Double, days: Int, onComplete: (TripPlan) -> Unit) {
        viewModelScope.launch {
            _isGenerating.value = true
            val trip = repository.generateSuddenTrip(origin, budget, days)
            _currentTrip.value = trip
            _isGenerating.value = false
            onComplete(trip)
        }
    }

    fun adjustBudgetPriority(reduceHotel: Boolean, increaseActivities: Boolean) {
        val trip = _currentTrip.value ?: return
        val currentAlloc = trip.budgetAllocation

        val newHotel = if (reduceHotel) (currentAlloc.hotel * 0.8) else currentAlloc.hotel
        val newActivities = if (increaseActivities) (currentAlloc.activities * 1.3) else currentAlloc.activities

        val newAllocation = currentAlloc.copy(
            hotel = newHotel,
            activities = newActivities
        )

        val updatedTrip = trip.copy(
            budgetAllocation = newAllocation,
            estimatedCost = newAllocation.estimatedTotal
        )

        _currentTrip.value = updatedTrip
        viewModelScope.launch {
            repository.saveTripToLocalDb(updatedTrip)
        }
    }

    fun removeSavedPlace(placeId: String) {
        viewModelScope.launch {
            repository.removeSavedPlace(placeId)
        }
    }

    fun toggleSaveDestination(destination: DestinationInfo) {
        viewModelScope.launch {
            val isAlreadySaved = savedPlaces.value.any { it.id == destination.id }
            if (isAlreadySaved) {
                repository.removeSavedPlace(destination.id)
            } else {
                repository.savePlace(destination)
            }
        }
    }

    fun sendAssistantMessage(userText: String, onAiReply: (String) -> Unit) {
        val msgList = _chatMessages.value.toMutableList()
        val userMsg = ChatMessage(id = System.currentTimeMillis().toString(), sender = "USER", text = userText)
        msgList.add(userMsg)
        _chatMessages.value = msgList

        viewModelScope.launch {
            val aiReplyText = repository.askAIAssistant(userText, _currentTrip.value)
            val aiMsg = ChatMessage(id = (System.currentTimeMillis() + 1).toString(), sender = "AI", text = aiReplyText)
            val updatedList = _chatMessages.value.toMutableList()
            updatedList.add(aiMsg)
            _chatMessages.value = updatedList
            onAiReply(aiReplyText)
        }
    }

    fun processPayment(itemType: String, title: String, amount: Double, gateway: String, onComplete: (BookingRecord) -> Unit) {
        val activeTrip = _currentTrip.value ?: return
        viewModelScope.launch {
            val record = repository.processBooking(
                tripId = activeTrip.id,
                itemType = itemType,
                title = title,
                amount = amount,
                gateway = gateway
            )
            _lastBookingRecord.value = record
            val updatedTrip = activeTrip.copy(status = "Booked & Confirmed")
            _currentTrip.value = updatedTrip
            repository.saveTripToLocalDb(updatedTrip)
            onComplete(record)
        }
    }
}
