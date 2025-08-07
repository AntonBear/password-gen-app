package com.anton.password_gen_app.presentation.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.anton.password_gen_app.R
import com.anton.password_gen_app.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_Passwordgenappp)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
