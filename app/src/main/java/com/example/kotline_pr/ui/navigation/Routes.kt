package com.example.kotline_pr.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val SIGN_IN = "sign_in"
    const val SIGN_UP = "sign_up"
    const val SURVEY_LIST = "survey_list"
    const val SURVEY_CREATE = "survey_create"

    // Notice the {surveyId} placeholder here
    const val SURVEY_DETAIL = "survey_detail/{surveyId}"
    const val SURVEY_UPDATE = "survey_update/{surveyId}"

    const val STATISTICS = "statistics"
    const val PROFILE = "profile"
    const val PROFILE_UPDATE = "profile_update"
    const val NOT_FOUND = "not_found/{missingRoute}"
    const val FORGOT_PASSWORD = "forgot_password"
    fun notFound(route: String) = "not_found/${android.net.Uri.encode(route)}"


    // Helper functions to build the actual URL
    fun surveyDetail(id: String) = "survey_detail/$id"
    fun surveyUpdate(id: String) = "survey_update/$id"

}