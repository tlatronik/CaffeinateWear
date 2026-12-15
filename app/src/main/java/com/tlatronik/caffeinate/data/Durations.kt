package com.tlatronik.caffeinate.data

/** Keep-awake presets. [minutes] = 0 means "No timeout": stay awake until stopped. */
data class KeepAwakeOption(val label: String, val minutes: Int)

val KeepAwakeOptions: List<KeepAwakeOption> = listOf(
    KeepAwakeOption("No timeout", 0),
    KeepAwakeOption("1 min", 1),
    KeepAwakeOption("2 min", 2),
    KeepAwakeOption("3 min", 3),
    KeepAwakeOption("5 min", 5),
    KeepAwakeOption("10 min", 10),
    KeepAwakeOption("15 min", 15),
    KeepAwakeOption("30 min", 30),
)
