package com.example.assistant.data.source.converters

import androidx.room3.ColumnTypeConverter
import kotlin.time.Instant

class InstantConverter {
    @ColumnTypeConverter
    fun fromInstant(instant: Instant?): Long? {
        return instant?.epochSeconds
    }

    @ColumnTypeConverter
    fun toInstant(epochSeconds: Long?): Instant? {
        return epochSeconds?.let { Instant.fromEpochSeconds(epochSeconds) }
    }
}
