package com.bangkit.storyapp

import android.app.Application
import com.yariksoffice.lingver.Lingver
import java.util.*

class App: Application() {
    override fun onCreate() {
        super.onCreate()
        val lingver = Lingver.init(this, Locale.getDefault())
    }
}