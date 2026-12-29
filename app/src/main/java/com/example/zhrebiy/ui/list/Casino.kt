package com.example.zhrebiy.ui.list

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private val Red = Color(0xFFB0001E)
private val Gold = Color(0xFFFFC83D)
private val Cell = 88.dp

private enum class Fruit(val emoji: String) {
    APPLE("🍎"),
    PLUM(""), // у сливы нет эмодзи, поэтому она рисуется вручную
    GRAPES("🍇"),
    BANANA("🍌"),
}

private val Prizes = listOf("зарплату", "айфон", "макбук", "машину", "квартиру")

/** Пока есть проигрыши, ни в одной строке не будет трёх одинаковых фруктов. Затем выигрышны все три. */
private fun result(win: Boolean): List<List<Fruit>> {
    if (win) return Fruit.entries.shuffled().take(3).map { fruit -> List(3) { fruit } }
    return List(3) {
        var row: List<Fruit>
        do {
            row = List(3) { Fruit.entries.random() }
        } while (row.distinct().size == 1)
        row
    }
}

@Composable
fun CasinoScreen(onClose: () -> Unit) {
    var finished by rememberSaveable { mutableStateOf(0) } // сколько прокруток завершено
    var showResult by rememberSaveable { mutableStateOf(false) }
    var spinning by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // В каждом барабане 4 символа: верхний спрятан над окном, три видны.
    val reels = remember {
        List(3) { mutableStateOf(List(4) { i -> Fruit.entries[(i + it) % 4] }) }
    }
    val shifts = remember { List(3) { Animatable(0f) } }

    fun spin() {
        if (spinning) return
        spinning = true
        showResult = false
        val target = result(win = finished >= Prizes.size)
        scope.launch {
            coroutineScope {
                reels.forEachIndexed { column, reel ->
                    launch {
                        // Барабаны останавливаются по очереди, слева направо.
                        val queue = List(18 + column * 8) { Fruit.entries.random() } +
                                listOf(target[2][column], target[1][column], target[0][column], Fruit.entries.random())
                        queue.forEachIndexed { step, next ->
                            val left = queue.size - step
                            val duration = if (left > 6) 60 else 60 + (7 - left) * 35
                            shifts[column].animateTo(1f, tween(duration, easing = LinearEasing))
                            reel.value = listOf(next) + reel.value.take(3)
                            shifts[column].snapTo(0f)
                        }
                    }
                }
            }
            finished++
            spinning = false
            showResult = true
        }
    }

    BackHandler(onBack = onClose)

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box {
            Column(
                modifier = Modifier.fillMaxSize().safeDrawingPadding()
                    .verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                TextButton(onClick = onClose, modifier = Modifier.align(Alignment.Start)) {
                    Text("← Назад", color = Red)
                }
                Text(
                    "Казино смерть в нищете",
                    color = Red,
                    fontSize = 32.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                )
                Row(
                    modifier = Modifier
                        .background(Red, RoundedCornerShape(20.dp))
                        .border(5.dp, Gold, RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    reels.forEachIndexed { column, reel ->
                        Box(
                            Modifier.size(width = Cell, height = Cell * 3)
                                .background(Color(0xFFFFF3CF), RoundedCornerShape(10.dp))
                                .clipToBounds(),
                        ) {
                            reel.value.forEachIndexed { i, fruit ->
                                Box(
                                    Modifier.size(Cell).offset(y = Cell * (i - 1 + shifts[column].value)),
                                    Alignment.Center,
                                ) { FruitIcon(fruit) }
                            }
                        }
                    }
                }
                CasinoButton("Депнуть", enabled = !spinning && !showResult, onClick = ::spin)
            }

            if (showResult) {
                val win = finished > Prizes.size
                Column(
                    modifier = Modifier.fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.85f))
                        // перехватываем нажатия, чтобы они не проходили к кнопкам под слоем
                        .clickable(remember { MutableInteractionSource() }, indication = null) {}
                        .safeDrawingPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (win) {
                        Text("Jackpot", color = Gold, fontSize = 56.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(16.dp))
                        OverlayText("Вы выиграли путевку на СВО, немедленно пройдите в военкомат!")
                        Spacer(Modifier.height(32.dp))
                        CasinoButton("Вернуться", onClick = onClose)
                    } else {
                        OverlayText("Вы проиграли ${Prizes[(finished - 1).coerceIn(0, Prizes.lastIndex)]}")
                        Spacer(Modifier.height(32.dp))
                        CasinoButton("Додеп", onClick = ::spin)
                    }
                }
            }
        }
    }
}

@Composable
private fun OverlayText(text: String) {
    Text(
        text,
        color = Gold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun CasinoButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(containerColor = Red, contentColor = Gold),
        modifier = Modifier.border(3.dp, Gold, RoundedCornerShape(50)),
    ) {
        Text(text, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 24.dp))
    }
}

@Composable
private fun FruitIcon(fruit: Fruit) {
    if (fruit != Fruit.PLUM) {
        Text(fruit.emoji, fontSize = 48.sp)
        return
    }
    Canvas(Modifier.size(56.dp)) {
        val w = size.width
        drawOval(Color(0xFF6A2C91), Offset(w * 0.15f, w * 0.18f), Size(w * 0.7f, w * 0.78f))
        drawOval(Color(0x66FFFFFF), Offset(w * 0.27f, w * 0.3f), Size(w * 0.14f, w * 0.24f))
        drawLine(Color(0xFF5D4037), Offset(w * 0.5f, w * 0.22f), Offset(w * 0.56f, 0f), strokeWidth = w * 0.06f)
        drawOval(Color(0xFF43A047), Offset(w * 0.56f, w * 0.03f), Size(w * 0.3f, w * 0.15f))
    }
}