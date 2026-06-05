package com.example.ui_emoney.data

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

data class InAppNotification(
    val title: String,
    val message: String
)

object NotificationEventBus {
    private val _events = MutableSharedFlow<InAppNotification>(
        extraBufferCapacity = 1
    )
    val events = _events.asSharedFlow()

    fun show(title: String, message: String) {
        _events.tryEmit(InAppNotification(title = title, message = message))
    }
}
