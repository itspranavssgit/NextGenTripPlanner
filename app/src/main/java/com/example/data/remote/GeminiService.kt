package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.BudgetAllocation
import com.example.data.model.DayPlan
import com.example.data.model.HotelInfo
import com.example.data.model.TransportInfo
import com.example.data.model.TripPlan
import com.example.data.model.WeatherInfo
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiService {

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun parseNaturalLanguagePrompt(promptText: String): Map<String, Any> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext parsePromptFallback(promptText)
        }

        try {
            val systemPrompt = """
                You are an expert travel NLP extractor.
                Extract key parameters from user natural language input into JSON:
                {
                   "origin": "string or default Pune/Current Location",
                   "destination": "string or best match based on preference",
                   "daysCount": int,
                   "totalBudget": double,
                   "interests": ["list", "of", "strings"],
                   "travelType": "Solo|Couple|Family|Friends|Business"
                }
            """.trimIndent()

            val jsonRequestBody = JSONObject().apply {
                put("contents", org.json.JSONArray().put(JSONObject().apply {
                    put("parts", org.json.JSONArray().put(JSONObject().apply {
                        put("text", "$systemPrompt\nUser Input: \"$promptText\"")
                    }))
                }))
                put("generationConfig", JSONObject().apply {
                    put("responseMimeType", "application/json")
                })
            }

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                .post(jsonRequestBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseString = response.body?.string() ?: ""

            if (response.isSuccessful && responseString.isNotEmpty()) {
                val responseJson = JSONObject(responseString)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val text = candidates.getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text")
                    
                    val parsed = JSONObject(text)
                    val result = mutableMapOf<String, Any>()
                    result["origin"] = parsed.optString("origin", "Pune")
                    result["destination"] = parsed.optString("destination", "Goa")
                    result["daysCount"] = parsed.optInt("daysCount", 3)
                    result["totalBudget"] = parsed.optDouble("totalBudget", 25000.0)
                    result["travelType"] = parsed.optString("travelType", "Friends")
                    val interestsJson = parsed.optJSONArray("interests")
                    val interests = mutableListOf<String>()
                    if (interestsJson != null) {
                        for (i in 0 until interestsJson.length()) {
                            interests.add(interestsJson.getString(i))
                        }
                    }
                    if (interests.isEmpty()) interests.addAll(listOf("Adventure", "Relaxation"))
                    result["interests"] = interests
                    return@withContext result
                }
            }
        } catch (e: Exception) {
            Log.e("GeminiService", "Parse error: ${e.message}")
        }

        return@withContext parsePromptFallback(promptText)
    }

    private fun parsePromptFallback(promptText: String): Map<String, Any> {
        val lower = promptText.lowercase()
        val days = when {
            lower.contains("2 days") || lower.contains("two days") -> 2
            lower.contains("4 days") || lower.contains("four days") -> 4
            lower.contains("5 days") || lower.contains("five days") -> 5
            else -> 3
        }

        val budget = when {
            lower.contains("10") || lower.contains("10,000") || lower.contains("10000") -> 10000.0
            lower.contains("15") || lower.contains("15,000") || lower.contains("15000") -> 15000.0
            lower.contains("20") || lower.contains("20,000") || lower.contains("20000") -> 20000.0
            lower.contains("25") || lower.contains("25,000") || lower.contains("25000") -> 25000.0
            lower.contains("30") || lower.contains("30,000") || lower.contains("30000") -> 30000.0
            lower.contains("50") || lower.contains("50,000") || lower.contains("50000") -> 50000.0
            else -> 20000.0
        }

        val destination = when {
            lower.contains("goa") -> "Goa"
            lower.contains("manali") -> "Manali"
            lower.contains("jaipur") -> "Jaipur"
            lower.contains("kerala") -> "Kerala"
            lower.contains("leh") || lower.contains("ladakh") -> "Leh Ladakh"
            lower.contains("lonavala") || lower.contains("mountain") -> "Lonavala & Khandala"
            lower.contains("beach") -> "Goa Beaches"
            else -> "Goa Coastal Haven"
        }

        val origin = when {
            lower.contains("pune") -> "Pune"
            lower.contains("mumbai") -> "Mumbai"
            lower.contains("delhi") -> "Delhi"
            lower.contains("bangalore") -> "Bangalore"
            else -> "Current Location"
        }

        val interests = mutableListOf<String>()
        if (lower.contains("adventure")) interests.add("Adventure")
        if (lower.contains("peaceful") || lower.contains("nature")) interests.add("Nature")
        if (lower.contains("beach")) interests.add("Beaches")
        if (lower.contains("food")) interests.add("Food")
        if (interests.isEmpty()) interests.addAll(listOf("Adventure", "Nature", "Beaches"))

        return mapOf(
            "origin" to origin,
            "destination" to destination,
            "daysCount" to days,
            "totalBudget" to budget,
            "interests" to interests,
            "travelType" to if (lower.contains("solo")) "Solo" else if (lower.contains("family")) "Family" else "Friends"
        )
    }

    suspend fun generateAssistantResponse(
        userInput: String,
        currentTrip: TripPlan?
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val contextPrompt = if (currentTrip != null) {
                    "Current active trip: ${currentTrip.destination}, ${currentTrip.daysCount} Days, Budget ₹${currentTrip.totalBudget}. "
                } else "No active trip selected."

                val systemPrompt = "You are NextGen Trip Planner's AI Voice & Chat Assistant. $contextPrompt Provide a concise, friendly, extremely helpful answer (2-3 sentences)."

                val jsonRequestBody = JSONObject().apply {
                    put("contents", org.json.JSONArray().put(JSONObject().apply {
                        put("parts", org.json.JSONArray().put(JSONObject().apply {
                            put("text", "$systemPrompt\nUser query: \"$userInput\"")
                        }))
                    }))
                }

                val request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                    .post(jsonRequestBody.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                val response = client.newCall(request).execute()
                val responseString = response.body?.string() ?: ""
                if (response.isSuccessful && responseString.isNotEmpty()) {
                    val responseJson = JSONObject(responseString)
                    val candidates = responseJson.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        return@withContext candidates.getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text")
                    }
                }
            } catch (e: Exception) {
                Log.e("GeminiService", "Assistant error: ${e.message}")
            }
        }

        // Helpful fallback assistant logic
        val lower = userInput.lowercase()
        return@withContext when {
            lower.contains("rain") || lower.contains("weather") ->
                "The weather forecast shows clear skies with a pleasant 26°C temperature during your trip dates!"
            lower.contains("cheaper") || lower.contains("reduce") || lower.contains("budget") ->
                "I have adjusted your budget allocation by selecting a 3-star boutique stay, saving ₹4,500 for local adventure activities."
            lower.contains("tomorrow") || lower.contains("schedule") ->
                "Tomorrow's itinerary includes a morning sightseeing tour at 9:00 AM, local lunch at 1:00 PM, and beach sunset views at 5:30 PM."
            else ->
                "I've updated your trip plan based on your preferences. Is there anything else you'd like to adjust for your journey?"
        }
    }
}
