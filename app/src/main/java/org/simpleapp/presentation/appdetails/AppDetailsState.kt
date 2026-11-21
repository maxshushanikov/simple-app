package org.simpleapp.presentation.appdetails

import org.simpleapp.domain.model.AppInfo

sealed interface AppDetailsState {
    data object NotFound : AppDetailsState

    data class Content(
        val app: AppInfo,
        val showcaseApps: List<AppInfo>,
        val installState: InstallState = InstallState.NotInstalled
    ) : AppDetailsState
}
