package com.example

import android.app.Application
import com.example.di.CalmTaskAppContainer
import com.example.di.DefaultCalmTaskAppContainer

class CalmTaskApplication : Application() {
    lateinit var container: CalmTaskAppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultCalmTaskAppContainer(this)
    }
}
