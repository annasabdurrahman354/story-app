package com.bangkit.storyapp.viewmodel

import androidx.lifecycle.*
import com.bangkit.storyapp.utils.AppPreferences
import com.bangkit.storyapp.utils.State
import kotlinx.coroutines.launch

open class BaseViewModel(private val pref: AppPreferences) : ViewModel() {
    protected val mutableState = MutableLiveData<Int>()
    val state: LiveData<Int> = mutableState

    protected val mutableMessage = MutableLiveData<String>()
    val message: LiveData<String> = mutableMessage

    fun clearState(){
        mutableState.postValue(State.Idle.Value)
        mutableMessage.postValue("")
    }

    fun logout() {
        viewModelScope.launch {
            pref.saveUserToken("")
        }
        viewModelScope.launch {
            pref.saveUserName("")
        }
    }

    fun getUserToken(): LiveData<String> {
        return pref.getUserToken().asLiveData()
    }

    fun saveUserToken(token: String) {
        viewModelScope.launch {
            pref.saveUserToken(token)
        }
    }

    fun saveUserName(userName: String) {
        viewModelScope.launch {
            pref.saveUserName(userName)
        }
    }
}