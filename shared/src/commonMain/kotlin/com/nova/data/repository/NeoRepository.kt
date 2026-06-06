package com.nova.data.repository

import com.nova.data.network.NasaApiClient
import com.nova.domain.model.NearEarthObject

class NeoRepository(private val api: NasaApiClient) {

    suspend fun getWeeklyFeed(startDate: String, endDate: String): Result<List<NearEarthObject>> =
        runCatching {
            api.getNeoFeed(startDate, endDate)
                .nearEarthObjects
                .values
                .flatten()
                .map { dto ->
                    val approach = dto.closeApproachData.firstOrNull()
                    NearEarthObject(
                        id = dto.id,
                        name = dto.name.removePrefix("(").removeSuffix(")"),
                        absoluteMagnitude = dto.absoluteMagnitude,
                        estimatedDiameterMinKm = dto.estimatedDiameter.kilometers.min,
                        estimatedDiameterMaxKm = dto.estimatedDiameter.kilometers.max,
                        isPotentiallyHazardous = dto.isPotentiallyHazardous,
                        closeApproachDate = approach?.date ?: "",
                        relativeVelocityKmPerSec = approach?.velocity?.kmPerSec ?: "N/A",
                        missDistanceKm = approach?.missDistance?.kilometers ?: "N/A"
                    )
                }
                .sortedBy { it.closeApproachDate }
        }
}
