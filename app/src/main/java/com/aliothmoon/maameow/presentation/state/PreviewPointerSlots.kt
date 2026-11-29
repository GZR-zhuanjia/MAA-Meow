package com.aliothmoon.maameow.presentation.state

import com.aliothmoon.maameow.maa.TouchPointerSequence

/**
 * 手动预览从高位分配 contact，降低与自动任务常用低位 contact 冲突的机会。
 * contact 用于跟踪触点，发给 Android 的 pointerId 由 TouchPointerSequence 分配。
 */
class PreviewPointerSlots {

    private val owners = LongArray(TouchPointerSequence.MAX_CONTACTS) { NONE }
    private val lastX = IntArray(owners.size)
    private val lastY = IntArray(owners.size)

    /** 幂等；满了返回 -1 */
    fun acquire(pointerId: Long): Int {
        val existing = indexOf(pointerId)
        if (existing >= 0) return existing
        val free = owners.indexOfLast { it == NONE }
        if (free >= 0) owners[free] = pointerId
        return free
    }

    fun indexOf(pointerId: Long): Int = owners.indexOf(pointerId)

    /** 未占有返回 -1 */
    fun release(pointerId: Long): Int {
        val index = indexOf(pointerId)
        if (index >= 0) owners[index] = NONE
        return index
    }

    fun rememberPosition(contact: Int, x: Int, y: Int) {
        lastX[contact] = x
        lastY[contact] = y
    }

    fun releaseHeld(action: (contact: Int, x: Int, y: Int) -> Unit) {
        for (contact in owners.indices) {
            if (owners[contact] == NONE) continue
            owners[contact] = NONE
            action(contact, lastX[contact], lastY[contact])
        }
    }

    private companion object {
        const val NONE = -1L
    }
}
