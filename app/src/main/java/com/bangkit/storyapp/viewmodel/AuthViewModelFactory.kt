package com.bangkit.storyapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.bangkit.storyapp.utils.AppPreferences

class AuthViewModelFactory(private val pref: AppPreferences): ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T = AuthViewModel(pref) as T
}