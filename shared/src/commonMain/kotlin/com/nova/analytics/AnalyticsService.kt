package com.nova.analytics

interface AnalyticsService {
    fun logScreenView(screenName: String)
    fun logEvent(name: String, params: Map<String, String> = emptyMap())
}

object ScreenNames {
    const val LAUNCH_AUTH    = "launch_auth"
    const val LAUNCH_HOME    = "launch_home"
    const val LAUNCH_APOD    = "launch_apod"
    const val LAUNCH_MARS    = "launch_mars"
    const val LAUNCH_NEO     = "launch_neo"
    const val LAUNCH_JOURNAL = "launch_journal"
    const val LAUNCH_PROFILE = "launch_profile"
}
