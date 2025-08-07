package com.anton.password_gen_app.domain.usecase

import com.anton.password_gen_app.di.IoDispatcher
import com.anton.password_gen_app.data.local.dao.model.Password
import com.anton.password_gen_app.data.local.dao.model.SourceType
import com.anton.password_gen_app.data.repository.PasswordRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.log2

class GeneratePasswordUseCase @Inject constructor(
    private val repository: PasswordRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(length: Int, charSet: String) = withContext(ioDispatcher) {
        if (length <= 0 || charSet.isEmpty()) return@withContext

        val password = buildString {
            repeat(length) {
                append(charSet.random())
            }
        }

        val entropy = calculateEntropy(charSet.length, length)

        repository.insert(
            Password(
                value = password,
                entropy = entropy,
                source = SourceType.GENERATED,
                charSet = charSet
            )
        )
    }

    private fun calculateEntropy(alphabetSize: Int, length: Int): Double {
        if (alphabetSize <= 1 || length <= 0) return 0.0
        return (length * log2(alphabetSize.toDouble())).roundTo2Decimals()
    }

    private fun Double.roundTo2Decimals(): Double = "%.2f".format(this).toDouble()
}