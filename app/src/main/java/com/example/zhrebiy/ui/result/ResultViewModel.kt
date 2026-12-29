package com.example.zhrebiy.ui.result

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
import com.example.zhrebiy.ZhrebiyApp
import com.example.zhrebiy.data.SetDao
import kotlinx.coroutines.launch

class ResultViewModel(private val dao: SetDao, private val state: SavedStateHandle) : ViewModel() {
    var title by mutableStateOf("")
        private set
    var picked by mutableStateOf(state.get<String>("picked"))
        private set
    var attempt by mutableStateOf(state.get<Int>("attempt") ?: 1)
        private set
    private var options = emptyList<String>()

    init {
        viewModelScope.launch {
            val stored = dao.find(checkNotNull(state.get<Long>("id")))
            title = stored?.set?.name ?: ""
            options = stored?.texts ?: emptyList()
            if (picked == null) pick()
        }
    }

    fun again() {
        if (options.isEmpty()) return
        attempt++
        state["attempt"] = attempt
        pick()
    }

    private fun pick() {
        picked = options.randomOrNull()
        state["picked"] = picked
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                ResultViewModel((this[APPLICATION_KEY] as ZhrebiyApp).dao, createSavedStateHandle())
            }
        }
    }
}
