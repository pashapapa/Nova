package com.nova.data.repository

import com.nova.data.network.NasaApiClient
import com.nova.domain.model.Apod

class ApodRepository(private val api: NasaApiClient) {

    suspend fun getTodayApod(): Result<Apod> = runCatching {
        api.getApod().toDomain()
    }

    suspend fun getApodByDate(date: String): Result<Apod> = runCatching {
        api.getApod(date).toDomain()
    }

    suspend fun getApodHistory(startDate: String, endDate: String): Result<List<Apod>> = runCatching {
        api.getApodRange(startDate, endDate).map { it.toDomain() }
    }

    private fun com.nova.data.network.dto.ApodDto.toDomain() = Apod(
        date = date,
        title = title,
        explanation = explanation,
        url = url,
        hdUrl = hdUrl,
        mediaType = mediaType,
        copyright = copyright
    )
}
