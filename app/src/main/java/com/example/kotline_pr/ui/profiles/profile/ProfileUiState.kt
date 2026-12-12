package com.example.kotline_pr.ui.profiles.profile

import com.example.kotline_pr.data_access.remote.dto.UserDto

data class ProfileUiState(
    val isLoading: Boolean = true,
    val user: UserDto? = null,
    val errorMessage: String? = null,

    // For handling delete / logout actions
    val isActionLoading: Boolean = false

)
