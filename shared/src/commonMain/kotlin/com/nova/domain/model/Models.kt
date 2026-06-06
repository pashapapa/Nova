package com.nova.domain.model

data class Apod(
    val date: String,
    val title: String,
    val explanation: String,
    val url: String,
    val hdUrl: String?,
    val mediaType: String,
    val copyright: String?
)

data class MarsPhoto(
    val id: String,
    val sol: Int,
    val imgSrc: String,
    val earthDate: String,
    val roverName: String,
    val cameraName: String,
    val cameraFullName: String
)

data class NearEarthObject(
    val id: String,
    val name: String,
    val absoluteMagnitude: Double,
    val estimatedDiameterMinKm: Double,
    val estimatedDiameterMaxKm: Double,
    val isPotentiallyHazardous: Boolean,
    val closeApproachDate: String,
    val relativeVelocityKmPerSec: String,
    val missDistanceKm: String
)

data class User(
    val id: Long,
    val username: String,
    val createdAt: String
)

data class JournalEntry(
    val id: Long,
    val userId: Long,
    val title: String,
    val content: String,
    val date: String,
    val imageUrl: String?,
    val latitude: Double?,
    val longitude: Double?
)
