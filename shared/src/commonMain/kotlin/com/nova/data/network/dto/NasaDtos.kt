package com.nova.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApodDto(
    val date: String,
    val title: String,
    val explanation: String,
    val url: String,
    @SerialName("hdurl") val hdUrl: String? = null,
    @SerialName("media_type") val mediaType: String,
    val copyright: String? = null
)

@Serializable
data class MarsFeedResponseDto(
    val images: List<MarsImageDto> = emptyList()
)

@Serializable
data class MarsImageDto(
    val sol: Int = 0,
    @SerialName("imageid") val imageId: String = "",
    @SerialName("image_files") val imageFiles: MarsImageFilesDto = MarsImageFilesDto(),
    val camera: MarsCameraDto = MarsCameraDto(),
    @SerialName("date_taken_utc") val dateTakenUtc: String = ""
)

@Serializable
data class MarsImageFilesDto(
    val small: String = "",
    val medium: String = "",
    val large: String = "",
    @SerialName("full_res") val fullRes: String = ""
)

@Serializable
data class MarsCameraDto(
    val instrument: String = ""
)

@Serializable
data class NeoFeedResponseDto(
    @SerialName("near_earth_objects") val nearEarthObjects: Map<String, List<NeoDto>>
)

@Serializable
data class NeoDto(
    val id: String,
    val name: String,
    @SerialName("absolute_magnitude_h") val absoluteMagnitude: Double,
    @SerialName("estimated_diameter") val estimatedDiameter: EstimatedDiameterDto,
    @SerialName("is_potentially_hazardous_asteroid") val isPotentiallyHazardous: Boolean,
    @SerialName("close_approach_data") val closeApproachData: List<CloseApproachDto>
)

@Serializable
data class EstimatedDiameterDto(
    val kilometers: DiameterRangeDto
)

@Serializable
data class DiameterRangeDto(
    @SerialName("estimated_diameter_min") val min: Double,
    @SerialName("estimated_diameter_max") val max: Double
)

@Serializable
data class CloseApproachDto(
    @SerialName("close_approach_date") val date: String,
    @SerialName("relative_velocity") val velocity: VelocityDto,
    @SerialName("miss_distance") val missDistance: MissDistanceDto
)

@Serializable
data class VelocityDto(
    @SerialName("kilometers_per_second") val kmPerSec: String
)

@Serializable
data class MissDistanceDto(
    val kilometers: String
)
