package com.bangkit.storyapp.viewmodel

import android.util.Log
import com.bangkit.storyapp.model.*
import com.bangkit.storyapp.utils.AppPreferences
import com.bangkit.storyapp.utils.State
import com.bangkit.storyapp.utils.retrofit.ApiConfig
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AuthViewModel(pref: AppPreferences) : BaseViewModel(pref) {
    fun login(loginRequest: LoginRequest) {
        mutableState.postValue(State.Loading.Value)
        val client = ApiConfig.getApiService(null).login(loginRequest)
        client.enqueue(object : Callback<LoginResult> {
            override fun onResponse(
                call: Call<LoginResult>,
                response: Response<LoginResult>
            ) {
                if (response.isSuccessful) {
                    val responseBody = response.body()
                    if (responseBody != null && !responseBody.error) {
                        mutableMessage.postValue(responseBody.message)
                        mutableState.postValue(State.Success.Value)
                        Log.i(TAG, "onSuccessLogin: ${mutableState.value}")
                        Log.i(TAG, "onSuccessLogin: ${responseBody.message}")
                        saveUserName(responseBody.login.name)
                        saveUserToken(responseBody.login.token)
                    }
                } else {
                    val errorResponse = Gson().fromJson(response.errorBody()?.string(), Result::class.java)
                    mutableMessage.postValue(errorResponse.message)
                    mutableState.postValue(State.Error.Value)
                    Log.e(TAG, "onFailureLogin: ${mutableState.value}")
                    Log.e(TAG, "onFailureLogin: ${errorResponse.message}")
                }
            }
            override fun onFailure(call: Call<LoginResult>, t: Throwable) {
                mutableMessage.postValue(t.message.toString())
                mutableState.postValue(State.Error.Value)
                Log.e(TAG, "onFailure: ${mutableState.value}")
                Log.e(TAG, "onFailure: ${t.message.toString()}")
            }
        })
    }

    fun register(registerRequest: RegisterRequest) {
        mutableState.postValue(State.Loading.Value)
        val client = ApiConfig.getApiService(null).register(registerRequest)
        client.enqueue(object : Callback<Result> {
            override fun onResponse(
                call: Call<Result>,
                response: Response<Result>
            ) {
                if (response.isSuccessful) {
                    mutableMessage.postValue(response.body()?.message)
                    mutableState.postValue(State.Success.Value)
                    Log.i(TAG, "onSuccessRegister: ${mutableState.value}")
                    Log.i(TAG, "onSuccessRegister: ${response.body()?.message}")
                } else {
                    val errorResponse = Gson().fromJson(response.errorBody()?.string(), Result::class.java)
                    mutableMessage.postValue(errorResponse.message)
                    mutableState.postValue(State.Error.Value)
                    Log.e(TAG, "onFailureRegister: ${mutableState.value}")
                    Log.e(TAG, "onFailureRegister: ${errorResponse.message}")
                }
            }
            override fun onFailure(call: Call<Result>, t: Throwable) {
                mutableMessage.postValue(t.message.toString())
                mutableState.postValue(State.Error.Value)
                Log.e(TAG, "onFailure: ${mutableState.value}")
                Log.e(TAG, "onFailure: ${t.message.toString()}")
            }
        })
    }

    companion object {
        private val TAG = AuthViewModel::class.java.simpleName
    }
}