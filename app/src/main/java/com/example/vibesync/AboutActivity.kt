package com.example.vibesync

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.vibesync.databinding.ActivityAboutBinding

class AboutActivity : BaseActivity() {

    private lateinit var binding: ActivityAboutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set up the toolbar's back button
        binding.toolbar.setNavigationOnClickListener {
            finish() // Close this activity and go back
        }
    }
}