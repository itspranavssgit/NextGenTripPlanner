package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TripPlan
import com.example.viewmodel.TripViewModel
import com.example.viewmodel.VoiceViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AITripPlannerScreen(
    tripViewModel: TripViewModel,
    voiceViewModel: VoiceViewModel,
    onTripGenerated: (TripPlan) -> Unit,
    modifier: Modifier = Modifier
) {
    var nlpInput by remember { mutableStateOf("") }
    var origin by remember { mutableStateOf("Pune") }
    var destination by remember { mutableStateOf("Goa") }
    var daysCount by remember { mutableIntStateOf(3) }
    var totalBudget by remember { mutableDoubleStateOf(25000.0) }
    var travelersCount by remember { mutableIntStateOf(2) }
    var selectedTravelType by remember { mutableStateOf("Friends") }

    val selectedInterests = remember {
        mutableStateListOf("Adventure", "Nature", "Beaches", "Food")
    }

    val isGenerating by tripViewModel.isGenerating.collectAsState()
    val isListening by voiceViewModel.isListening.collectAsState()
    val spokenText by voiceViewModel.spokenText.collectAsState()

    // Sync spoken text into natural language input field
    LaunchedEffect(spokenText) {
        if (spokenText.isNotBlank()) {
            nlpInput = spokenText
        }
    }

    val travelTypes = listOf("Solo", "Couple", "Family", "Friends", "Business")
    val allInterests = listOf(
        "Adventure", "Nature", "Beaches", "Mountains",
        "Historical places", "Religious places", "Food",
        "Shopping", "Nightlife", "Photography", "Wildlife", "Culture"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "AI Trip Engine",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Specify details or speak in natural language",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = { voiceViewModel.speak("I am ready to help plan your perfect trip. You can type or tap the microphone to speak your request.") },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primaryContainer, shape = CircleShape)
                    .testTag("tts_announce_planner_button")
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Speak Instructions",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Natural Language Voice & Text Query Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Voice & Natural Language Request",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(
                        onClick = {
                            if (isListening) voiceViewModel.stopListening() else voiceViewModel.startListening()
                        },
                        modifier = Modifier
                            .background(
                                color = if (isListening) Color(0xFFFF6B6B) else MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            )
                            .size(38.dp)
                            .testTag("planner_voice_mic_button")
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = "Voice Input",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = nlpInput,
                    onValueChange = { nlpInput = it },
                    placeholder = {
                        Text(text = "e.g. “I have ₹25,000 and 4 days. I am currently in Pune. I want a peaceful mountain trip with adventure activities.”")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .testTag("natural_language_request_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Example Prompts
                Text(
                    text = "Try Example Prompt:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "“Plan a 3-day trip from Pune to Goa under ₹20,000”",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { nlpInput = "Plan a 3-day trip from Pune to Goa under ₹20,000" }
                        .padding(vertical = 4.dp)
                )

                Button(
                    onClick = {
                        tripViewModel.parseAndGenerateTrip(nlpInput, onTripGenerated)
                    },
                    enabled = !isGenerating && nlpInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .testTag("parse_nlp_and_generate_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "GENERATE WITH AI NLP")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Or Configure Parameters Manually:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = origin,
                onValueChange = { origin = it },
                label = { Text("Starting Location") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("starting_location_input")
            )

            OutlinedTextField(
                value = destination,
                onValueChange = { destination = it },
                label = { Text("Destination") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("destination_location_input")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Days & Budget Sliders
        Text(
            text = "Trip Duration: $daysCount Days",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
        Slider(
            value = daysCount.toFloat(),
            onValueChange = { daysCount = it.toInt() },
            valueRange = 1f..10f,
            steps = 8,
            modifier = Modifier.testTag("duration_days_slider")
        )

        Text(
            text = "Total Budget: ₹${totalBudget.toInt()}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
        Slider(
            value = totalBudget.toFloat(),
            onValueChange = { totalBudget = it.toDouble() },
            valueRange = 5000f..100000f,
            steps = 18,
            modifier = Modifier.testTag("total_budget_slider")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Travel Type Selection
        Text(
            text = "Travel Type:",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            travelTypes.forEach { type ->
                FilterChip(
                    selected = (selectedTravelType == type),
                    onClick = { selectedTravelType = type },
                    label = { Text(type) },
                    modifier = Modifier.testTag("travel_type_chip_$type")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Interests Checkboxes / Chips
        Text(
            text = "Select Interests:",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            allInterests.forEach { interest ->
                val isSelected = selectedInterests.contains(interest)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        if (isSelected) selectedInterests.remove(interest) else selectedInterests.add(interest)
                    },
                    label = { Text(interest) },
                    leadingIcon = if (isSelected) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    } else null,
                    modifier = Modifier.testTag("interest_chip_$interest")
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Generate Trip Main Button
        Button(
            onClick = {
                tripViewModel.planNewTrip(
                    origin = origin,
                    destination = destination,
                    daysCount = daysCount,
                    budget = totalBudget,
                    travelersCount = travelersCount,
                    travelType = selectedTravelType,
                    interests = selectedInterests.toList(),
                    onComplete = onTripGenerated
                )
            },
            enabled = !isGenerating,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("generate_manual_trip_button")
        ) {
            if (isGenerating) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generating Optimized Itinerary...")
            } else {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "GENERATE COMPLETE TRIP PLAN",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
