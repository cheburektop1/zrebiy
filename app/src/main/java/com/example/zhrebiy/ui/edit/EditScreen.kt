package com.example.zhrebiy.ui.edit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.zhrebiy.ui.BackButton
import com.example.zhrebiy.ui.ConfirmDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    onClose: () -> Unit,
    onRoll: (Long) -> Unit,
    model: EditViewModel = viewModel(factory = EditViewModel.Factory),
) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var confirmExit by rememberSaveable { mutableStateOf(false) }
    val back = { if (!model.loading && model.isDirty) confirmExit = true else onClose() }

    BackHandler(onBack = back)
    LaunchedEffect(model) {
        model.events.collect { event ->
            when (event) {
                EditEvent.Close -> onClose()
                is EditEvent.Roll -> onRoll(event.id)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (model.id == 0L) "Новый набор" else "Редактирование") },
                navigationIcon = { BackButton(back) },
            )
        },
    ) { padding ->
        if (model.loading) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                OutlinedTextField(
                    value = model.name,
                    onValueChange = model::changeName,
                    label = { Text("Название набора") },
                    isError = model.errors.emptyName,
                    supportingText = if (model.errors.emptyName) {
                        { Text("Введите название") }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item { Text("Варианты", style = MaterialTheme.typography.titleMedium) }
            if (model.options.isEmpty()) {
                item { Text("Набор пуст. Добавьте первый вариант ниже.") }
            }
            itemsIndexed(model.options) { index, option ->
                val isError = index in model.errors.emptyOptions
                OutlinedTextField(
                    value = option,
                    onValueChange = { model.changeOption(index, it) },
                    isError = isError,
                    supportingText = if (isError) {
                        { Text("Введите текст или удалите вариант") }
                    } else null,
                    trailingIcon = {
                        IconButton(onClick = { model.removeOption(index) }) {
                            Icon(Icons.Default.Close, "Удалить вариант")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                OutlinedTextField(
                    value = model.newOption,
                    onValueChange = model::changeNewOption,
                    label = { Text("Новый вариант") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { model.addOption() }),
                    trailingIcon = {
                        IconButton(onClick = model::addOption) {
                            Icon(Icons.Default.Add, "Добавить вариант")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            model.message?.let {
                item { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            item {
                Button(onClick = model::save, enabled = !model.busy, modifier = Modifier.fillMaxWidth()) {
                    Text("Сохранить")
                }
            }
            item {
                OutlinedButton(onClick = model::roll, enabled = !model.busy, modifier = Modifier.fillMaxWidth()) {
                    Text("Выбрать случайно")
                }
            }
            if (model.id != 0L) {
                item {
                    TextButton(onClick = { confirmDelete = true }, enabled = !model.busy) {
                        Text("Удалить набор", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = "Удалить набор?",
            confirmText = "Удалить",
            onConfirm = { confirmDelete = false; model.delete() },
            onDismiss = { confirmDelete = false },
        )
    }
    if (confirmExit) {
        ConfirmDialog(
            title = "Выйти без сохранения?",
            confirmText = "Выйти",
            onConfirm = { confirmExit = false; onClose() },
            onDismiss = { confirmExit = false },
        )
    }
}
