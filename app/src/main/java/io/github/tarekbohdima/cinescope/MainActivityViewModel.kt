package io.github.tarekbohdima.cinescope

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tarekbohdima.cinescope.core.data.UserPreferencesRepository
import io.github.tarekbohdima.cinescope.core.model.UserPreferences
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** The settings the whole window follows: theme, dynamic color and grid density. */
@HiltViewModel
class MainActivityViewModel @Inject constructor(preferences: UserPreferencesRepository) :
    ViewModel() {
    /**
     * Null until the settings have been read, so the app never draws in the wrong theme first.
     * Read eagerly: the read starts with the activity, before the first frame asks for it.
     */
    val preferences: StateFlow<UserPreferences?> =
        preferences.preferences.stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
