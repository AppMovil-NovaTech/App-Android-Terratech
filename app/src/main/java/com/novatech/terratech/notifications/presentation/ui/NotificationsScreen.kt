package com.novatech.terratech.notifications.presentation.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novatech.terratech.notifications.presentation.viewmodel.NotificationsViewModel

@Composable
fun NotificationsScreen(
    userId: Int,
    profileId: Int?,
    viewModel: NotificationsViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userId, profileId) {
        viewModel.load(userId, profileId)
    }

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            NotificationsContent(
                state = state,
                onFilterSelected = viewModel::setFilter,
                onNotificationClick = { item ->
                    if (!item.isRead) {
                        viewModel.markAsRead(item.id)
                    }
                },
            )
        }
    }
}
