package com.example.mosquefinder

import android.app.Application
import android.content.Context
import org.osmdroid.config.Configuration

class MosqueApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // osmdroid needs a user agent and a place to cache tiles.
        Configuration.getInstance().apply {
            load(this@MosqueApp, getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
            userAgentValue = packageName
        }
    }
}
