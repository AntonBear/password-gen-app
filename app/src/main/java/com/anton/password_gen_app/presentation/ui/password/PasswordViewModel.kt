package com.anton.password_gen_app.presentation.ui.password

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.password_gen_app.R
import com.anton.password_gen_app.data.local.dao.ResourcesProvider
import com.anton.password_gen_app.domain.usecase.GeneratePasswordUseCase
import com.anton.password_gen_app.data.local.dao.model.Password
import com.anton.password_gen_app.data.local.dao.model.SourceType
import com.anton.password_gen_app.data.repository.PasswordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.log2


@HiltViewModel
class PasswordViewModel @Inject constructor(
    private val resourcesProvider: ResourcesProvider,
    private val repository: PasswordRepository,
    private val generatePasswordUseCase: GeneratePasswordUseCase,
    ) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _importStatus = MutableSharedFlow<String>()
    val importStatus: SharedFlow<String> = _importStatus.asSharedFlow()

    fun generatePassword(length: Int, charSet: String) {
        viewModelScope.launch {
            generatePasswordUseCase.invoke(length, charSet)
        }
    }

    fun importPasswordsFromFile(list: List<String>) {
        viewModelScope.launch {
            _isLoading.emit(true)
            try {
                list.filter { it.isNotBlank() }.forEach { line ->
                    val trimmed = line.trim()
                    val entropy = calculateEntropy(trimmed)
                    repository.insert(
                        Password(
                            value = trimmed,
                            entropy = entropy,
                            source = SourceType.IMPORTED,
                            charSet = null
                        )
                    )
                }
                _importStatus.emit(resourcesProvider.getString(R.string.import_success))
            } catch (e: Exception) {
                _importStatus.emit(resourcesProvider.getString(R.string.import_failed))
            } finally {
                _isLoading.emit(false)
            }
        }
    }

    private fun calculateEntropy(password: String): Double {
        val uniqueChars = password.toSet().size
        if (uniqueChars <= 1 || password.isEmpty()) return 0.0
        return (log2(uniqueChars.toDouble()) * password.length).roundTo2Decimals()
    }

    private fun Double.roundTo2Decimals(): Double = "%,.2f".format(this).toDouble()
}

