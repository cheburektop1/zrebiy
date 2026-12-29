package com.example.zhrebiy.ui.result

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.zhrebiy.ui.BackButton
import kotlin.math.ceil
import kotlin.random.Random
import kotlinx.coroutines.launch

/** До этого числа вариантов включительно показываем колесо, дальше - барабан. */
private const val WHEEL_LIMIT = 10
private val SlowDown = CubicBezierEasing(0.15f, 0.7f, 0.1f, 1f)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    onEdit: (Long) -> Unit,
    onBack: () -> Unit,
    onToList: () -> Unit,
    model: ResultViewModel = viewModel(factory = ResultViewModel.Factory),
) {
    LaunchedEffect(model) { if (!model.load()) onToList() }

    Scaffold(
        topBar = { TopAppBar(title = { Text(model.title) }, navigationIcon = { BackButton(onBack) }) },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val options = model.options ?: return@Column
            if (options.isEmpty()) {
                Text("В наборе пока нет вариантов", textAlign = TextAlign.Center)
                Button(onClick = { onEdit(model.id) }) { Text("Добавить вариант") }
            } else {
                Picker(options, model)
            }
            OutlinedButton(onClick = onToList, modifier = Modifier.fillMaxWidth()) { Text("К списку наборов") }
        }
    }
}

@Composable
private fun Picker(options: List<String>, model: ResultViewModel) {
    val useWheel = options.size <= WHEEL_LIMIT
    val wheel = remember(options) { sectors(options) }
    // Один аниматор: для колеса это угол, для барабана - номер слова.
    val animation = remember(options) {
        val winner = model.winner
        Animatable(
            when {
                winner == null -> 0f
                useWheel -> angleFor(wheel.first { it.text == options[winner] })
                else -> winner.toFloat()
            }
        )
    }
    var spinning by remember(options) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (useWheel) Wheel(wheel) { animation.value } else Drum(options, animation.value)

    val winner = model.winner
    Text(
        if (!spinning && winner != null) "Выпало: ${options[winner]}" else " ",
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
    )
    Button(
        enabled = !spinning,
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            val chosen = model.choose() ?: return@Button
            spinning = true
            scope.launch {
                val target = if (useWheel) {
                    animation.snapTo(animation.value.mod(360f))
                    val shift = Random.nextFloat() * 0.7f - 0.35f
                    val angle = angleFor(wheel.first { it.text == options[chosen] }, shift)
                    animation.value + 360f * 5 + (angle - animation.value).mod(360f)
                } else {
                    animation.snapTo(animation.value.mod(options.size.toFloat()))
                    // Не меньше 30 слов прокрутки, остановка точно на выбранном.
                    val minimum = ceil(animation.value).toInt() + 30
                    (minimum + (chosen - minimum).mod(options.size)).toFloat()
                }
                animation.animateTo(target, tween(4000, easing = SlowDown))
                spinning = false
            }
        },
    ) { Text(if (winner == null) "Выбрать" else "Выбрать ещё раз") }
}
