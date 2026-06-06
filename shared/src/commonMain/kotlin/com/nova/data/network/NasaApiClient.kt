package com.nova.data.network

import com.nova.data.network.dto.ApodDto
import com.nova.data.network.dto.MarsFeedResponseDto
import com.nova.data.network.dto.NeoFeedResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class NasaApiClient {

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(Logging) { level = LogLevel.BODY }
    }

    companion object {
        private const val BASE_URL = "https://api.nasa.gov"
        // NASA archived the mars-photos API; use the live JPL raw-images feed (no key needed)
        private const val MARS_BASE_URL = "https://mars.nasa.gov"
        const val API_KEY = "2Wncj4uqhqjaAhwD9d53zUiSUF4d7I5Vyu5efAUo"
    }

    // APOD — Astronomy Picture of the Day
    suspend fun getApod(date: String? = null): ApodDto {
        return client.get("$BASE_URL/planetary/apod") {
            parameter("api_key", API_KEY)
            date?.let { parameter("date", it) }
        }.body()
    }

    suspend fun getApodRange(startDate: String, endDate: String): List<ApodDto> {
        return client.get("$BASE_URL/planetary/apod") {
            parameter("api_key", API_KEY)
            parameter("start_date", startDate)
            parameter("end_date", endDate)
        }.body()
    }

    // Mars (Perseverance) raw-images feed — JPL (mars.nasa.gov). Optional camera filter via `search`.
    suspend fun getMarsPhotos(
        search: String? = null,
        page: Int = 0,
        num: Int = 25
    ): MarsFeedResponseDto {
        return client.get("$MARS_BASE_URL/rss/api/") {
            parameter("feed", "raw_images")
            parameter("category", "mars2020")
            parameter("feedtype", "json")
            parameter("num", num)
            parameter("page", page)
            search?.let { parameter("search", it) }
        }.body()
    }

    // Near Earth Objects
    suspend fun getNeoFeed(startDate: String, endDate: String): NeoFeedResponseDto {
        return client.get("$BASE_URL/neo/rest/v1/feed") {
            parameter("api_key", API_KEY)
            parameter("start_date", startDate)
            parameter("end_date", endDate)
        }.body()
    }
}
