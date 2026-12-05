package io.github.tarekbohdima.cinescope.core.data

import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData

private val Complete = LoadState.NotLoading(endOfPaginationReached = true)
private val CompleteLoadStates = LoadStates(Complete, Complete, Complete)

/**
 * A list that is already fully loaded (such as the favorites), as paged data. The load states must
 * be given: without them `PagingData.from` leaves a paged list in its initial "loading" state, so
 * an empty list would show a spinner forever.
 */
fun <T : Any> completePagingData(items: List<T> = emptyList()): PagingData<T> =
    PagingData.from(items, sourceLoadStates = CompleteLoadStates)
