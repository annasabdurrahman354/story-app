package com.bangkit.storyapp.model

import com.google.gson.annotations.SerializedName

data class LoginResult(
	@field:SerializedName("loginResult")
	val login: Login,

	@field:SerializedName("error")
	val error: Boolean,

	@field:SerializedName("message")
	val message: String
)