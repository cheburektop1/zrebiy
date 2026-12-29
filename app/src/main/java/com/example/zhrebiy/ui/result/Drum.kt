package com.example.zhrebiy.ui.result

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.floor

private val Row = 72.dp

/** position растёт при вращении: слова уходят вверх, новые появляются снизу. */
@Composable
fun Drum(options: List<String>, position: Float) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.fillMaxWidth().height(Row * 3)
            .border(2.dp, colors.primary, RoundedCornerShape(16.dp))
            .clipToBounds(),
    ) {
        Box(Modifier.fillMaxWidth().offset(y = Row).height(Row).background(colors.primaryContainer))
        val current = floor(position).toInt()
        for (i in current - 1..current + 3) {
            Box(
                Modifier.fillMaxWidth().offset(y = Row * (i - position + 1)).height(Row).padding(horizontal = 16.dp),
                Alignment.Center,
            ) {
                Text(
                    options[i.mod(options.size)],
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
