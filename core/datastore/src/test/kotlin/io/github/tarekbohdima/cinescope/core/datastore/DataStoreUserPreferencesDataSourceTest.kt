package io.github.tarekbohdima.cinescope.core.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.tarekbohdima.cinescope.core.model.GridDensity
import io.github.tarekbohdima.cinescope.core.model.ThemeMode
import io.github.tarekbohdima.cinescope.core.model.UserPreferences
import java.io.File
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class DataStoreUserPreferencesDataSourceTest {
    @get:Rule
    val folder = TemporaryFolder()

    // The DataStore runs in the test's background scope, cancelled when each test ends.
    private val scope = TestScope(UnconfinedTestDispatcher())
    private val dataStore = PreferenceDataStoreFactory.create(scope = scope.backgroundScope) {
        File(folder.root, "test.preferences_pb")
    }
    private val dataSource = DataStoreUserPreferencesDataSource(dataStore)

    @Test
    fun nothingStored_givesTheDefaults() = scope.runTest {
        assertEquals(UserPreferences(), dataSource.preferences.first())
    }

    @Test
    fun everySetting_isStoredAndReadBack() = scope.runTest {
        dataSource.setThemeMode(ThemeMode.SYSTEM)
        dataSource.setDynamicColor(true)
        dataSource.setGridDensity(GridDensity.COMPACT)
        dataSource.setWatchRegion("DE")
        dataSource.setIncludeAdult(true)

        assertEquals(
            UserPreferences(
                themeMode = ThemeMode.SYSTEM,
                dynamicColor = true,
                gridDensity = GridDensity.COMPACT,
                watchRegion = "DE",
                includeAdult = true,
            ),
            dataSource.preferences.first(),
        )
    }

    @Test
    fun clearingTheRegion_followsTheDeviceAgain() = scope.runTest {
        dataSource.setWatchRegion("FR")
        dataSource.setWatchRegion(null)

        assertEquals(null, dataSource.preferences.first().watchRegion)
    }

    @Test(expected = IllegalArgumentException::class)
    fun aRegionThatIsNotACountryCode_isRejected() = scope.runTest {
        dataSource.setWatchRegion("Germany")
    }

    @Test
    fun valuesWrittenByANewerVersion_readAsTheDefaults() = scope.runTest {
        dataStore.edit {
            it[stringPreferencesKey("theme_mode")] = "SEPIA"
            it[stringPreferencesKey("grid_density")] = "HUGE"
            it[stringPreferencesKey("watch_region")] = "europe"
        }

        assertEquals(UserPreferences(), dataSource.preferences.first())
    }
}
