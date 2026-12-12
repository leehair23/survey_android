package com.example.kotline_pr.global

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventManager @Inject constructor() {
    private val _forceLogout = MutableSharedFlow<Unit>()
    val forceLogout = _forceLogout.asSharedFlow()
    private val _snackbarMessage = Channel<String>()
    val snackbarMessage = _snackbarMessage.receiveAsFlow()

    fun showSnackbar(message: String) {
        _snackbarMessage.trySend(message)
    }

    fun triggerForceLogout() {
        // Use tryEmit to avoid blocking the network thread
        _forceLogout.tryEmit(Unit)
    }

}