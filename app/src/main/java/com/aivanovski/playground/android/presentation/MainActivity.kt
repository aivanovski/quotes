package com.aivanovski.playground.android.presentation

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.aivanovski.playground.android.R

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Add the fragment to the container
        if (savedInstanceState == null) {
            // supportFragmentManager.beginTransaction()
            //     .replace(R.id.fragmentContainer, MainFragment.newInstance())
            //     .commit()
        }
    }
}

