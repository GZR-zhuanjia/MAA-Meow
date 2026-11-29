package com.aliothmoon.maameow.maa

/**
 * 由当前按下的 contact 集合，算出这一次 down/move/up 该发哪种 MotionEvent
 *
 * 与 `android.view.MotionEvent` 的 `ACTION_*` 同值；纯逻辑无 Android 依赖，便于单测
 */
object TouchPointerSequence {

    /** Android MotionEvent pointer id 取值 0..15，与 MaaFramework validate_contact 一致 */
    const val MAX_CONTACTS = 16

    const val ACTION_DOWN = 0
    const val ACTION_UP = 1
    const val ACTION_MOVE = 2
    const val ACTION_CANCEL = 3
    const val ACTION_POINTER_DOWN = 5
    const val ACTION_POINTER_UP = 6

    enum class Kind { Down, Move, Up }

    data class Pointer(
        val contact: Int,
        val x: Float,
        val y: Float,
        val pointerId: Int = contact,
    )

    data class Step(
        val ok: Boolean,
        val actionMasked: Int = 0,
        val changingIndex: Int = 0,
        val pointers: List<Pointer> = emptyList(),
        val cancelFirst: Boolean = false,
        val noop: Boolean = false,
    )

    fun plan(
        kind: Kind,
        current: List<Pointer>,
        contact: Int,
        x: Float,
        y: Float,
        fromPreview: Boolean = false,
    ): Step {
        if (contact !in 0..<MAX_CONTACTS) return Step(ok = false)
        val idx = current.indexOfFirst { it.contact == contact }
        // 预览的 DOWN 若未送达，后续 MOVE / UP 不构造新的触点。
        if (kind != Kind.Down && idx < 0) return Step(ok = fromPreview, noop = fromPreview)

        val startsGesture = kind == Kind.Down && (idx >= 0 || current.isEmpty())
        val pointerId = when {
            startsGesture -> if (fromPreview) 0 else contact
            idx >= 0 -> current[idx].pointerId
            current.size >= MAX_CONTACTS -> return Step(ok = false)
            !fromPreview && current.none { it.pointerId == contact } -> contact
            else -> (0..<MAX_CONTACTS).firstOrNull { id -> current.none { it.pointerId == id } }
                ?: return Step(ok = false)
        }
        val nextPointer = Pointer(contact, x, y, pointerId)

        return when (kind) {
            Kind.Down -> if (startsGesture) {
                // 同一手指重复按下：上一序列未正常结束，先整体 CANCEL 再开新手势
                Step(
                    ok = true,
                    actionMasked = ACTION_DOWN,
                    pointers = listOf(nextPointer),
                    cancelFirst = idx >= 0,
                )
            } else {
                val next = current + nextPointer
                Step(
                    ok = true,
                    actionMasked = ACTION_POINTER_DOWN,
                    changingIndex = next.lastIndex,
                    pointers = next,
                )
            }

            Kind.Move -> {
                val next = current.toMutableList()
                next[idx] = nextPointer
                Step(ok = true, actionMasked = ACTION_MOVE, changingIndex = idx, pointers = next)
            }

            Kind.Up -> {
                val next = current.toMutableList()
                next[idx] = nextPointer
                if (current.size == 1) {
                    Step(ok = true, actionMasked = ACTION_UP, pointers = next)
                } else {
                    Step(
                        ok = true,
                        actionMasked = ACTION_POINTER_UP,
                        changingIndex = idx,
                        pointers = next,
                    )
                }
            }
        }
    }
}
