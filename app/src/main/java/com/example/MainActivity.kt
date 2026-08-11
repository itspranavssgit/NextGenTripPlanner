package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.data.repository.UserRepository
import com.example.ui.navigation.AppNavigation
import com.example.ui.theme.NextGenTripPlannerTheme
import com.example.viewmodel.TripViewModel
import com.example.viewmodel.VoiceViewModel

class MainActivity : ComponentActivity() {

    private val tripViewModel: TripViewModel by viewModels()
    private val voiceViewModel: VoiceViewModel by viewModels()
    private lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        userRepository = UserRepository(applicationContext)

        setContent {
            NextGenTripPlannerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(
                        tripViewModel = tripViewModel,
                        voiceViewModel = voiceViewModel,
                        userRepository = userRepository
                    )
                }
            }
        }
    }
}

