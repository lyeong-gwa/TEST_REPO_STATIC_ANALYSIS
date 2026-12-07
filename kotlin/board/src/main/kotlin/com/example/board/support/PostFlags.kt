package com.example.board.support

object PostFlags {
    val NOTICE: Long = 1L
    val PINNED: Long = 1L shl 1

    // [GoodCode][NUM-07] Long 으로 시프트
    val ARCHIVED: Long = 1L shl 32

    // [GoodCode][NUM-07] Long 으로 시프트
    val LOCKED: Long = 1L shl 33

    // [GoodCode][NUM-07] Long 으로 시프트
    val HIDDEN: Long = 1L shl 34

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
