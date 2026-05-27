package com.bangkit.storyapp.utils.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.bangkit.storyapp.model.Story
import com.bangkit.storyapp.utils.retrofit.ApiConfig

class StoryPagingSource(private val userToken: String) : PagingSource<Int, Story>() {

    private companion object {
        const val INITIAL_PAGE_INDEX = 1
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Story> {
        return try {
            val page = params.key ?: INITIAL_PAGE_INDEX
            val responseData = ApiConfig.getApiService(userToken).getStoriesWithQuery(page, params.loadSize, null)
            val listStory = responseData.listStory ?: emptyList()
            if (!responseData.error){
                LoadResult.Page(
                    data = listStory,
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (listStory.isNullOrEmpty()) null else page + 1
                )
            }
            else{
                val errorMessage = Exception(responseData.message)
                LoadResult.Error(errorMessage)
            }
        } catch (exception: Exception) {
            return LoadResult.Error(exception)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Story>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }
}