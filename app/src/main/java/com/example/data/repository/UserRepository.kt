package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.entities.UserEntity
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class UserRepository(context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val userDao = db.userDao()

    private val _currentUser = MutableStateFlow(
        UserProfile(
            id = "user_01",
            name = "Pranav N",
            email = "pranav@example.com",
            preferredBudget = "Medium (₹20,000 - ₹50,000)",
            preferredTravelStyle = "Balanced Adventure & Leisure",
            preferredDestinations = listOf("Goa", "Manali", "Jaipur", "Kerala", "Leh"),
            preferredActivities = listOf("Adventure", "Nature", "Beaches", "Food", "Culture")
        )
    )
    val currentUser = _currentUser.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(true)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    suspend fun login(email: String, pass: String): Boolean {
        _isLoggedIn.value = true
        _currentUser.value = _currentUser.value.copy(email = email)
        return true
    }

    suspend fun signUp(name: String, email: String, pass: String): Boolean {
        _isLoggedIn.value = true
        _currentUser.value = UserProfile(name = name, email = email)
        return true
    }

    suspend fun googleSignIn(): Boolean {
        _isLoggedIn.value = true
        _currentUser.value = UserProfile(name = "Pranav (Google)", email = "pranav.google@gmail.com")
        return true
    }

    suspend fun logout() {
        _isLoggedIn.value = false
    }

    suspend fun updateProfile(updated: UserProfile) {
        _currentUser.value = updated
        userDao.insertUser(
            UserEntity(
                id = updated.id,
                name = updated.name,
                email = updated.email,
                preferredBudget = updated.preferredBudget,
                preferredTravelStyle = updated.preferredTravelStyle,
                preferredDestinationsJson = updated.preferredDestinations.joinToString(","),
                preferredActivitiesJson = updated.preferredActivities.joinToString(",")
            )
        )
    }
}
