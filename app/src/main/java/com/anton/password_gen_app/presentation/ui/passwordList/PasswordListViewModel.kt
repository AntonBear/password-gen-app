package com.anton.password_gen_app.presentation.ui.passwordList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anton.password_gen_app.R
import com.anton.password_gen_app.data.local.dao.ResourcesProvider
import com.anton.password_gen_app.di.IoDispatcher
import com.anton.password_gen_app.data.local.dao.model.Password
import com.anton.password_gen_app.data.local.dao.model.SourceType
import com.anton.password_gen_app.data.repository.PasswordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException
import javax.inject.Inject


@HiltViewModel
class PasswordListViewModel @Inject constructor(
    private val repository: PasswordRepository,
    private val resourcesProvider: ResourcesProvider,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    // Текущий фильтр по источнику паролей (null — все пароли)
    private val _currentFilter = MutableStateFlow<SourceType?>(null)

    // Поток паролей, обновляется при изменении фильтра
    val passwords: StateFlow<List<Password>> = _currentFilter
        .flatMapLatest { filter ->
            repository.getAll()
                .map { allPasswords ->
                    when (filter) {
                        null -> allPasswords // без фильтра: отображаем все
                        else -> allPasswords.filter { it.source == filter } // применяем фильтр
                    }
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Поток сообщений для UI (например, для отображения Toast)
    private val _uiMessage = MutableSharedFlow<String>()
    val uiMessage: SharedFlow<String> = _uiMessage.asSharedFlow()

    // Устанавливает активный фильтр (импортированные/сгенерированные/все)
    fun setFilter(filter: SourceType?) {
        _currentFilter.value = filter
    }

    // Удаляет пароль из базы данных
    fun deletePassword(password: Password) {
        viewModelScope.launch(ioDispatcher) {
            repository.delete(password)
        }
    }

    // Экспортирует пароли в файл в зависимости от фильтра
    fun exportPasswords(
        dir: File,
        filter: SourceType? = null
    ) {
        viewModelScope.launch(ioDispatcher) {
            try {
                // Получаем все пароли и фильтруем, если нужно
                val allPasswords = repository.getAll().first()
                val filteredPasswords = when (filter) {
                    null -> allPasswords
                    else -> allPasswords.filter { it.source == filter }
                }

                // Выбираем имя файла по типу
                val fileName = when (filter) {
                    SourceType.IMPORTED -> "imported_passwords.txt"
                    SourceType.GENERATED -> "generated_passwords.txt"
                    null -> "all_passwords.txt"
                }

                // Записываем пароли в файл
                val file = File(dir, fileName)
                val content = filteredPasswords.joinToString("\n") { it.value }
                file.writeText(content)

                // Уведомляем UI об успешном сохранении
                _uiMessage.emit(
                    resourcesProvider.getString(R.string.file_saved, file.absolutePath)
                )
            } catch (e: IOException) {
                // Уведомляем UI об ошибке
                _uiMessage.emit(resourcesProvider.getString(R.string.file_save_error))
            }
        }
    }

    // Уведомляет UI, что пароль скопирован в буфер обмена
    fun notifyClipboardCopied() {
        viewModelScope.launch {
            _uiMessage.emit(resourcesProvider.getString(R.string.password_copied))
        }
    }

    // Уведомляет UI, что не удалось получить доступ к директории
    fun notifyNoAccessToDir() {
        viewModelScope.launch {
            _uiMessage.emit(resourcesProvider.getString(R.string.no_access_to_folder))
        }
    }
}


