package com.example.evently.navigation

object Routes {

    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"

    const val MAIN = "main"

    const val TAB_HOME = "tab_home"
    const val TAB_FAVOURITES = "tab_favourites"
    const val TAB_PROFILE = "tab_profile"

    const val ARG_EVENT_ID = "eventId"
    const val EVENT_DETAILS = "event_details/{eventId}"
    const val EVENT_FORM = "event_form?eventId={eventId}"

    fun eventDetails(eventId: String): String = "event_details/$eventId"

    fun eventForm(eventId: String? = null): String =
        if (eventId.isNullOrBlank()) "event_form" else "event_form?$ARG_EVENT_ID=$eventId"
}
