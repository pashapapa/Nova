package com.nova.data.repository

import platform.Foundation.NSDate
import platform.Foundation.NSISO8601DateFormatter

actual fun getCurrentIsoDate(): String {
    val formatter = NSISO8601DateFormatter()
    return formatter.stringFromDate(NSDate())
}
