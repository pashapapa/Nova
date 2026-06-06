package com.nova.data.repository

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

actual fun getCurrentIsoDate(): String =
    LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
