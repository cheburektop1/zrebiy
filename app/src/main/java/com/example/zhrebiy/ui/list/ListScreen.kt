package com.example.zhrebiy.ui.list

import android.os.SystemClock
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.zhrebiy.plural
import com.example.zhrebiy.ui.ConfirmDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    onOpen: (Long) -> Unit,
    onRoll: (Long) -> Unit,
    model: ListViewModel = viewModel(factory = ListViewModel.Factory)) {
    val sets by model.sets.collectAsStateWithLifecycle()
    var deleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showCasino by rememberSaveable { mutableStateOf(false) }
    var taps by remember { mutableStateOf(0) }
    var lastTap by remember { mutableStateOf(0L) }
    val titleInteraction = remember { MutableInteractionSource() }

    if (showCasino) {
        CasinoScreen(onClose = { showCasino = false })
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(title = {
                Text(
                    "Мои наборы",
                    modifier = Modifier.clickable(interactionSource = titleInteraction, indication = null) {
                        val now = SystemClock.elapsedRealtime()
                        taps = if (now - lastTap < 500) taps + 1 else 1
                        lastTap = now
                        if (taps == 5) {
                            taps = 0
                            showCasino = true
                        }
                    },
                )
            })
        },
        bottomBar = {
            Button(
                onClick = { onOpen(0L) },
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
            ) { Text("+ Новый набор") }
        },
    ) { padding ->
        val items = sets
        when {
            items == null -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                CircularProgressIndicator()
            }
            items.isEmpty() -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Наборов пока нет", style = MaterialTheme.typography.titleLarge)
                    Text("Создайте первый набор кнопкой внизу")
                }
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items, key = { it.set.id }) { item ->
                    Card(onClick = { onRoll(item.set.id) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 17.dp, top = 12.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(item.set.name, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    plural(item.options.size),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { onOpen(item.set.id) }) {
                                Icon(Icons.Default.Edit, "Редактировать «${item.set.name}»")
                            }
                            IconButton(onClick = { deleteId = item.set.id }) {
                                Icon(Icons.Default.Delete, "Удалить «${item.set.name}»")
                            }
                        }
                    }
                }
            }
        }
    }

    deleteId?.let { id ->
        ConfirmDialog(
            title = "Удалить набор?",
            confirmText = "Удалить",
            onConfirm = { model.delete(id); deleteId = null },
            onDismiss = { deleteId = null },
        )
    }
}
