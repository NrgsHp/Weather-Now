package com.example.weathernow.data

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class GeoResponse(val results: List<GeoResult>?)
data class GeoResult(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?
)

data class ForecastResponse(val current: Current)
data class Current(
    @SerializedName("temperature_2m") val temperature: Double,
    @SerializedName("wind_speed_10m") val windSpeed: Double
)

interface WeatherApi {
    @GET("https://geocoding-api.open-meteo.com/v1/search")
    suspend fun geocode(
        @Query("name") city: String,
        @Query("count") count: Int
    ): GeoResponse

    @GET("v1/forecast")
    suspend fun forecast(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current") current: String
    ): ForecastResponse
}

object Network {
    val api: WeatherApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)
    }
}
