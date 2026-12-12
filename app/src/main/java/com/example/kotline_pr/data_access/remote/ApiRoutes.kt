package com.example.kotline_pr.data_access.remote

object ApiRoutes {
    private const val BASE = "/api/v1"
    const val BASE_URL = "http://localhost:8080/"

    // Auth
    const val SIGN_IN = "$BASE/auth/sign-in"
    const val SIGN_UP = "$BASE/auth/register"
    const val SIGN_OUT = "$BASE/auth/signout"

    // Surveys
    const val SURVEYS = "$BASE/surveys"
    const val SURVEY_STATUS = "$SURVEYS/{id}/status"
    const val SURVEY_LIST_ADMIN = "$SURVEYS/list"
    const val SURVEY_BY_ID = "$SURVEYS/{id}"

    // Users
    const val USERS_ME = "$BASE/users/me"

    // Votes
    const val VOTES = "$BASE/votes"
    const val VOTE_BY_ID = "$VOTES/{id}"
}