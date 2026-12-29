package com.example.zhrebiy.ui.result

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.zhrebiy.ZhrebiyApp
import com.example.zhrebiy.data.SetDao

class ResultViewModel(private val dao: SetDao, private val state: SavedStateHandle) : ViewModel() {
    val id: Long = checkNotNull(state.get<Long>("id"))
    var title by mutableStateOf("")
        private set

    /** null - набор ещё загружается. */
    var options by mutableStateOf<List<String>?>(null)
        private set

    /** Номер выпавшего варианта в options. */
    var winner by mutableStateOf(state.get<Int>("winner"))
        private set

    /** Перечитывает набор (его могли изменить). Возвращает false, если набор удалён. */
    suspend fun load(): Boolean {
        val stored = dao.find(id) ?: return false
        title = stored.set.name
        val texts = stored.texts
        val previous: List<String>? = state.get<ArrayList<String>>("options")
        if (previous != null && previous != texts) updateWinner(null)
        state["options"] = ArrayList(texts)
        options = texts
        return true
    }

    /** Результат определяется до анимации, анимация только показывает его. */
    fun choose(): Int? {
        val count = options?.size ?: 0
        if (count == 0) return null
        return (0 until count).random().also { updateWinner(it) }
    }

    private fun updateWinner(value: Int?) {
        winner = value
        state["winner"] = value
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                ResultViewModel((this[APPLICATION_KEY] as ZhrebiyApp).dao, createSavedStateHandle())
            }
        }
    }
}
