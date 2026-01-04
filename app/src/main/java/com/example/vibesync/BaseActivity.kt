package com.example.vibesync

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

// All activities in the app should extend this instead of AppCompatActivity
abstract class BaseActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // This MUST be called before super.onCreate()
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
    }
}