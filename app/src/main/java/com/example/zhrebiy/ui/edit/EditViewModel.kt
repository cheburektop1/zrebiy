package com.example.zhrebiy.ui.edit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.zhrebiy.Errors
import com.example.zhrebiy.ZhrebiyApp
import com.example.zhrebiy.data.SetDao
import com.example.zhrebiy.validate
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface EditEvent {
    data object Close : EditEvent
    data class Roll(val id: Long) : EditEvent
}

class EditViewModel(private val dao: SetDao, private val state: SavedStateHandle) : ViewModel() {
    var id by mutableStateOf(state.get<Long>("savedId") ?: state.get<Long>("id") ?: 0L)
        private set
    var name by mutableStateOf("")
        private set
    var options by mutableStateOf(emptyList<String>())
        private set
    var newOption by mutableStateOf(state.get<String>("newOption") ?: "")
        private set
    var loading by mutableStateOf(true)
        private set
    var busy by mutableStateOf(false)
        private set
    var errors by mutableStateOf(Errors(false, emptySet()))
        private set
    var message by mutableStateOf<String?>(null)
        private set

    private var savedName = ""
    private var savedOptions = emptyList<String>()

    private val eventChannel = Channel<EditEvent>(Channel.BUFFERED)
    val events = eventChannel.receiveAsFlow()

    val isDirty: Boolean
        get() = name != savedName || options != savedOptions || newOption.isNotBlank()

    init {
        viewModelScope.launch {
            val stored = if (id != 0L) dao.find(id) else null
            savedName = stored?.set?.name ?: ""
            savedOptions = stored?.texts ?: emptyList()
            // Черновик из SavedStateHandle переживает перезапуск процесса системой.
            name = state.get<String>("name") ?: savedName
            options = state.get<ArrayList<String>>("options") ?: savedOptions
            loading = false
        }
    }

    fun changeName(value: String) {
        name = value
        state["name"] = value
        errors = errors.copy(emptyName = false)
        message = null
    }

    fun changeOption(index: Int, value: String) {
        updateOptions(options.mapIndexed { i, old -> if (i == index) value else old })
        errors = errors.copy(emptyOptions = errors.emptyOptions - index)
    }

    fun removeOption(index: Int) {
        updateOptions(options.filterIndexed { i, _ -> i != index })
        errors = errors.copy(emptyOptions = emptySet())
    }

    fun changeNewOption(value: String) {
        newOption = value
        state["newOption"] = value
        message = null
    }

    fun addOption() {
        if (newOption.isBlank()) {
            message = "Введите текст варианта"
            return
        }
        updateOptions(options + newOption.trim())
        changeNewOption("")
    }

    private fun updateOptions(value: List<String>) {
        options = value
        state["options"] = ArrayList(value)
        message = null
    }

    fun save() = persist(roll = false)

    fun roll() = persist(roll = true)

    private fun persist(roll: Boolean) {
        if (loading || busy) return
        // Набранный, но не добавленный вариант тоже сохраняем, чтобы он не потерялся.
        if (newOption.isNotBlank()) addOption()
        errors = validate(name, options)
        if (!errors.isValid) {
            message = "Заполните пустые поля"
            return
        }
        if (roll && options.isEmpty()) {
            message = "Добавьте хотя бы один вариант"
            return
        }
        busy = true
        viewModelScope.launch {
            try {
                changeName(name.trim())
                updateOptions(options.map { it.trim() })
                id = dao.save(id, name, options)
                state["savedId"] = id
                savedName = name
                savedOptions = options
                eventChannel.send(if (roll) EditEvent.Roll(id) else EditEvent.Close)
            } catch (e: android.database.SQLException) {
                message = "Не удалось сохранить набор"
            } finally {
                busy = false
            }
        }
    }

    fun delete() {
        if (busy || id == 0L) return
        busy = true
        viewModelScope.launch {
            dao.deleteSet(id)
            eventChannel.send(EditEvent.Close)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                EditViewModel((this[APPLICATION_KEY] as ZhrebiyApp).dao, createSavedStateHandle())
            }
        }
    }
}
