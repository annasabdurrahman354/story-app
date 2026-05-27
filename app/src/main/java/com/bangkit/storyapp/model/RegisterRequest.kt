package com.bangkit.storyapp.model

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)