package com.anton.password_gen_app.presentation.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.password_gen_app.data.repository.PasswordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val repository: PasswordRepository
) : ViewModel() {

    fun startInitialization(onComplete: () -> Unit) {
        viewModelScope.launch {
            delay(3000) // симулируем инициализацию


            onComplete()
        }
    }
}