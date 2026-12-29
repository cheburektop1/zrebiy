package com.example.zhrebiy

data class Errors(val emptyName: Boolean, val emptyOptions: Set<Int>) {
    val isValid: Boolean get() = !emptyName && emptyOptions.isEmpty()
}

fun validate(name: String, options: List<String>) = Errors(
    emptyName = name.isBlank(),
    emptyOptions = options.indices.filter { options[it].isBlank() }.toSet(),
)

fun plural(count: Int): String {
    val word = when {
        count % 100 in 11..14 -> "вариантов"
        count % 10 == 1 -> "вариант"
        count % 10 in 2..4 -> "варианта"
        else -> "вариантов"
    }
    return "$count $word"
}
