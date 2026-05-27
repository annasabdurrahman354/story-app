package com.bangkit.storyapp.utils

enum class State(val Value: Int){
    Loading(0), Error(1), Success(2), Idle(4)
}

enum class Language(val Value: String){
    English("en"), Indonesian("id")
}
