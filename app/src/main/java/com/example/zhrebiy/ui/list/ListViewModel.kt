package com.example.zhrebiy.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.zhrebiy.ZhrebiyApp
import com.example.zhrebiy.data.SetDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ListViewModel(private val dao: SetDao) : ViewModel() {
    /** null - данные ещё загружаются. */
    val sets = dao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun delete(id: Long) {
        viewModelScope.launch { dao.deleteSet(id) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { ListViewModel((this[APPLICATION_KEY] as ZhrebiyApp).dao) }
        }
    }
}
