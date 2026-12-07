package com.example.board.support

object Quota {
    fun totalBytes(count: Int, size: Int): Long {
        var total = 0L
        // [BadCode][NUM-08] Int 곱셈 결과를 Long 에 누적 (곱셈에서 이미 오버플로 가능)
        total += count * size
        return total
    }

    fun pageOffset(page: Int, size: Int): Long {
        var offset = 0L
        // [BadCode][NUM-08] Int 곱셈 결과를 Long 에 누적 (곱셈에서 이미 오버플로 가능)
        offset += page * size
        return offset
    }

    fun blockBytes(blocks: Int, blockSize: Int): Long {
        var bytes = 0L
        // [BadCode][NUM-08] Int 곱셈 결과를 Long 에 누적 (곱셈에서 이미 오버플로 가능)
        bytes += blocks * blockSize
        return bytes
    }

    fun reservedBytes(flags: Int): Int {
        // [BadCode][STY-15] 항상 0 이 되는 비트 연산
        return flags and 0
    }

    fun spillBlocks(count: Int): Int {
        // [BadCode][STY-15] 항상 0 이 되는 나머지 연산
        return count % 1
    }

    fun windowEnd(start: Int, length: Int, step: Int): Int {
        // [BadCode][STY-04] 공백이 연산자 우선순위와 다르게 보이는 식
        return start+length * step
    }

    fun slotMask(slot: Int): Int {
        // [BadCode][STY-15] 항상 0 이 되는 비트 연산
        return slot and 0
    }
}
