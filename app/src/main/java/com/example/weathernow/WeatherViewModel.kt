package com.example.weathernow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathernow.data.Network
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface UiState {
    data object Idle : UiState
    data object Loading : UiState
    data class Success(val city: String, val temp: Double, val wind: Double) : UiState
    data class Error(val message: String) : UiState
}

class WeatherViewModel : ViewModel() {
    private val _state = MutableStateFlow<UiState>(UiState.Idle)
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun search(city: String) {
        if (city.isBlank()) return
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                val place = Network.api.geocode(city.trim(), 1).results?.firstOrNull()
                if (place == null) {
                    _state.value = UiState.Error("City not found")
                    return@launch
                }
                val w = Network.api.forecast(place.latitude, place.longitude, "temperature_2m,wind_speed_10m").current
                _state.value = UiState.Success(
                    city = "${place.name}${place.country?.let { ", $it" } ?: ""}",
                    temp = w.temperature,
                    wind = w.windSpeed
                )
            } catch (e: Exception) {
                _state.value = UiState.Error("Network error. Check your connection.")
            }
        }
    }
}
