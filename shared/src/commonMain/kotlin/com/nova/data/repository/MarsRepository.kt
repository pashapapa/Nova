package com.nova.data.repository

import com.nova.data.network.NasaApiClient
import com.nova.domain.model.MarsPhoto

class MarsRepository(private val api: NasaApiClient) {

    suspend fun getPhotos(
        cameraKey: String = "all",
        page: Int = 0
    ): Result<List<MarsPhoto>> = runCatching {
        val search = when (cameraKey) {
            "navcam"   -> "|NAVCAM_LEFT|NAVCAM_RIGHT"
            "mastcam"  -> "|MCZ_LEFT|MCZ_RIGHT"
            "hazcam"   -> "|FRONT_HAZCAM_LEFT_A|FRONT_HAZCAM_RIGHT_A|REAR_HAZCAM_LEFT|REAR_HAZCAM_RIGHT"
            "supercam" -> "|SUPERCAM_RMI"
            else       -> null
        }
        api.getMarsPhotos(search = search, page = page).images.map { dto ->
            MarsPhoto(
                id = dto.imageId,
                sol = dto.sol,
                imgSrc = dto.imageFiles.large.ifEmpty { dto.imageFiles.medium },
                earthDate = dto.dateTakenUtc.take(10),
                roverName = "Perseverance",
                cameraName = dto.camera.instrument,
                cameraFullName = dto.camera.instrument
            )
        }
    }
}
