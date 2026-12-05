package io.github.tarekbohdima.cinescope.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import io.github.tarekbohdima.cinescope.core.model.Movie

/**
 * One back stack per top-level destination, so switching tabs keeps each tab's place. The stack
 * NavDisplay shows is Home's, with the current tab's stacked on top: back from another tab's root
 * returns to Home (the Nav3 "multiple back stacks" recipe).
 */
@Stable
class AppNavigationState internal constructor(
    current: TopLevelDestination,
    private val stacks: Map<TopLevelDestination, SnapshotStateList<Route>>,
) {
    var current: TopLevelDestination by mutableStateOf(current)
        private set

    /** The next [MovieDetailRoute.instance]: above every one already on a stack (restored too). */
    private var nextInstance = stacks.values.flatten()
        .filterIsInstance<MovieDetailRoute>()
        .maxOfOrNull { it.instance + 1 } ?: 0

    /** The tabs whose stacks NavDisplay renders, bottom to top: Home, then the current tab. */
    val visibleTabs: List<TopLevelDestination>
        get() = listOfNotNull(
            TopLevelDestination.HOME,
            current.takeIf {
                it !=
                    TopLevelDestination.HOME
            },
        )

    /** What NavDisplay renders, bottom to top. */
    val backStack: List<Route>
        get() = visibleTabs.flatMap { stacks.getValue(it) }

    /** One tab's own back stack, root first, whether or not it is on screen. */
    fun stack(tab: TopLevelDestination): List<Route> = stacks.getValue(tab)

    /** Switches tab; selecting the current tab again pops it to its root. */
    fun select(destination: TopLevelDestination) {
        if (destination == current) {
            val stack = stacks.getValue(destination)
            while (stack.size > 1) stack.removeAt(stack.lastIndex)
        } else {
            current = destination
        }
    }

    fun navigate(route: Route) {
        stacks.getValue(current).add(route)
    }

    /** Opens a movie from the home feed: a full screen. */
    fun openMovie(movie: Movie) = navigate(detail(movie, listTab = null))

    /**
     * Opens a movie from the current tab's grid. Picking another movie replaces the movies already
     * beside the grid (the one opened from it and any related ones stacked on it) instead of
     * stacking details on top of each other.
     */
    fun openMovieFromList(movie: Movie) {
        val stack = stacks.getValue(current)
        while ((stack.lastOrNull() as? MovieDetailRoute)?.listTab != null) {
            stack.removeAt(stack.lastIndex)
        }
        navigate(detail(movie, listTab = current))
    }

    /**
     * Opens a movie from the detail screen's related rows. It stacks on the open movie, in the
     * same pane (beside the grid, or full screen), so back returns to the movie before it.
     */
    fun openRelatedMovie(movie: Movie) {
        val listTab = (stacks.getValue(current).lastOrNull() as? MovieDetailRoute)?.listTab
        navigate(detail(movie, listTab))
    }

    private fun detail(movie: Movie, listTab: TopLevelDestination?) =
        MovieDetailRoute(movie, listTab, instance = nextInstance++)

    /** Pops the current tab; at another tab's root, goes back to Home. */
    fun back() {
        val stack = stacks.getValue(current)
        when {
            stack.size > 1 -> stack.removeAt(stack.lastIndex)
            current != TopLevelDestination.HOME -> current = TopLevelDestination.HOME
        }
    }

    /**
     * The current tab's name, then each tab's name followed by its stack. Keyed by name, so a
     * build that adds, removes or reorders tabs can still read it.
     */
    internal fun save(): List<Any> = buildList {
        add(current.name)
        TopLevelDestination.entries.forEach { tab ->
            add(tab.name)
            add(ArrayList(stacks.getValue(tab)))
        }
    }

    companion object {
        /**
         * Reads [save]'s list, or the positional one builds before #64 wrote (the current tab,
         * then one stack per tab in declaration order). Saved state can come from another build
         * (one installed over the running app), so a tab it doesn't name, or a stack that isn't
         * one, starts at its root, and an unknown current tab means Home.
         */
        internal fun restore(saved: List<Any>): AppNavigationState {
            val stacksByName: Map<String, Any?> = if (saved.getOrNull(1) is String) {
                saved.drop(1).chunked(2).filter { it.size == 2 }.associate { (name, stack) ->
                    name.toString() to stack
                }
            } else {
                saved.drop(1).withIndex().mapNotNull { (index, stack) ->
                    TopLevelDestination.entries.getOrNull(index)?.let { it.name to stack }
                }.toMap()
            }
            return AppNavigationState(
                current = TopLevelDestination.entries.firstOrNull { it.name == saved.firstOrNull() }
                    ?: TopLevelDestination.HOME,
                stacks = TopLevelDestination.entries.associateWith { tab ->
                    val stack = (stacksByName[tab.name] as? List<*>)?.filterIsInstance<Route>()
                    // A stack always starts at its tab's root.
                    if (stack?.firstOrNull() == tab.root) {
                        stack.toMutableStateList()
                    } else {
                        mutableStateListOf(tab.root)
                    }
                },
            )
        }

        internal fun initial(): AppNavigationState = AppNavigationState(
            current = TopLevelDestination.HOME,
            stacks = TopLevelDestination.entries.associateWith { mutableStateListOf(it.root) },
        )
    }
}

/** Survives configuration change and process death (every [Route] is Parcelable). */
@Composable
fun rememberAppNavigationState(): AppNavigationState = rememberSaveable(
    saver = listSaver(save = { it.save() }, restore = AppNavigationState::restore),
) {
    AppNavigationState.initial()
}
