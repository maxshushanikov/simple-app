package org.simpleapp.presentation.appdetails

sealed interface InstallState {
    data object NotInstalled : InstallState

    /** [progress] в диапазоне 0..100. */
    data class Installing(val progress: Int) : InstallState

    data object Installed : InstallState
}
