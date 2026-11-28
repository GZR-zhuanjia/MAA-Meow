package com.aliothmoon.maameow.remote

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class PreviewTouchLogEntry(
    val orderNanos: Long,
    val timestampMillis: Long,
    val message: String,
) : Parcelable
