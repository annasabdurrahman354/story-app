package com.bangkit.storyapp.viewmodel

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.*
import com.bangkit.storyapp.model.Result
import com.bangkit.storyapp.model.Story
import com.bangkit.storyapp.utils.AppPreferences
import com.bangkit.storyapp.utils.State
import com.bangkit.storyapp.utils.paging.StoryPagingSource
import com.bangkit.storyapp.utils.reduceFileImage
import com.bangkit.storyapp.utils.retrofit.ApiConfig
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

class MainViewModel(pref: AppPreferences) : BaseViewModel(pref) {
    private lateinit var storyPagingSource: StoryPagingSource
    var storyPagingData = MutableLiveData<PagingData<Story>>()
    var storyList = emptyList<Story>()
    var userToken = ""

    fun refresh(){
        storyPagingSource.invalidate()
    }

    fun getStories(){
        storyPagingSource = StoryPagingSource(userToken)
        storyPagingData = Pager(
            config = PagingConfig(
                pageSize = 5
            ),
            pagingSourceFactory = {
                StoryPagingSource(userToken)
            }
        ).liveData.cachedIn(viewModelScope) as MutableLiveData<PagingData<Story>>
    }

    fun uploadStory(image: File, desc: String, lat: Double?, long: Double?) {
        mutableState.postValue(State.Loading.Value)
        val file = reduceFileImage(image)
        val description = desc.toRequestBody("text/plain".toMediaType())
        val latitude = lat?.toBigDecimal()?.toPlainString()?.toRequestBody("text/plain".toMediaType())
        val longitude = long?.toBigDecimal()?.toPlainString()?.toRequestBody("text/plain".toMediaType())
        val requestImageFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        val imageMultipart: MultipartBody.Part = MultipartBody.Part.createFormData(
            "photo",
            file.name,
            requestImageFile
        )
        val client = ApiConfig.getApiService(userToken).uploadStory(imageMultipart, description, latitude, longitude)
        client.enqueue(object : Callback<Result> {
            override fun onResponse(
                call: Call<Result>,
                response: Response<Result>
            ) {
                if (response.isSuccessful) {
                    val responseBody = response.body()
                    if (responseBody != null && !responseBody.error) {
                        mutableMessage.postValue(responseBody.message)
                        mutableState.postValue(State.Success.Value)
                        Log.i(TAG, "onSuccessUpload: ${responseBody.message}")
                    }
                } else {
                    val errorResponse = Gson().fromJson(response.errorBody()?.string(), Result::class.java)
                    mutableMessage.postValue(errorResponse.message)
                    mutableState.postValue(State.Error.Value)
                    Log.e(TAG, "onFailureUpload: ${errorResponse.message}")
                }
            }
            override fun onFailure(call: Call<Result>, t: Throwable) {
                mutableMessage.postValue(t.message.toString())
                mutableState.postValue(State.Error.Value)
                Log.e(TAG, "onFailure: ${t.message.toString()}")
            }
        })
    }

    init{
        mutableState.postValue(State.Idle.Value)
    }

    companion object {
        private val TAG = MainViewModel::class.java.simpleName
    }
}
