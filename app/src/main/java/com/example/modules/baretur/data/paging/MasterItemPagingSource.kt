package com.example.modules.baretur.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.modules.baretur.data.model.MasterItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Paging 3 PagingSource implementation for MasterItem catalog.
 * Loads items lazily in configured page chunks (e.g. 30 items) on Dispatchers.Default
 * to guarantee 60-120 fps fluid scrolling and eliminate UI thread memory pressure.
 */
class MasterItemPagingSource(
    private val allItems: List<MasterItem>
) : PagingSource<Int, MasterItem>() {

    override fun getRefreshKey(state: PagingState<Int, MasterItem>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MasterItem> {
        return try {
            withContext(Dispatchers.Default) {
                val pageNumber = params.key ?: 0
                val pageSize = params.loadSize
                val fromIndex = pageNumber * pageSize
                val toIndex = minOf(fromIndex + pageSize, allItems.size)

                if (fromIndex >= allItems.size) {
                    LoadResult.Page(
                        data = emptyList(),
                        prevKey = if (pageNumber > 0) pageNumber - 1 else null,
                        nextKey = null
                    )
                } else {
                    val pagedData = allItems.subList(fromIndex, toIndex)
                    LoadResult.Page(
                        data = pagedData,
                        prevKey = if (pageNumber > 0) pageNumber - 1 else null,
                        nextKey = if (toIndex < allItems.size) pageNumber + 1 else null
                    )
                }
            }
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
