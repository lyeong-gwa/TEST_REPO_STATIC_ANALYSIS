package com.example.board.support

object PostFlags {
    val NOTICE: Long = 1L
    val PINNED: Long = 1L shl 1

    // [BadCode][NUM-07] Int 폭(32비트)보다 큰 값만큼 shl
    val ARCHIVED: Long = (1 shl 32).toLong()

    // [BadCode][NUM-07] Int 폭(32비트)보다 큰 값만큼 shl
    val LOCKED: Long = (1 shl 33).toLong()

    // [BadCode][NUM-07] Int 폭(32비트)보다 큰 값만큼 shl
    val HIDDEN: Long = (1 shl 34).toLong()

    fun has(flags: Long, flag: Long): Boolean = (flags and flag) != 0L

    fun describe(flags: Long): String {
        val names = ArrayList<String>()
        if (has(flags, NOTICE)) names.add("notice")
        if (has(flags, PINNED)) names.add("pinned")
        if (has(flags, ARCHIVED)) names.add("archived")
        if (has(flags, LOCKED)) names.add("locked")
        if (has(flags, HIDDEN)) names.add("hidden")
        return names.joinToString(",")
    }
}
