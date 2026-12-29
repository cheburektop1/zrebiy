package com.example.zhrebiy.ui.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.zhrebiy.ui.BackButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    onBack: () -> Unit,
    onToList: () -> Unit,
    model: ResultViewModel = viewModel(factory = ResultViewModel.Factory),
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Твой результат") }, navigationIcon = { BackButton(onBack) }) },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(model.title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Card(Modifier.fillMaxWidth()) {
                Text(
                    model.picked ?: "",
                    style = MaterialTheme.typography.displaySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                )
            }
            Text("Попытка ${model.attempt}")
            Button(onClick = model::again, modifier = Modifier.fillMaxWidth()) { Text("Выбрать ещё раз") }
            OutlinedButton(onClick = onToList, modifier = Modifier.fillMaxWidth()) { Text("К списку наборов") }
        }
    }
}
