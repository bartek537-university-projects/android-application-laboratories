package com.example.assistant.data.source.converters

import androidx.room3.ColumnTypeConverter
import java.time.LocalTime

class LocalTimeConverter {
    @ColumnTypeConverter
    fun fromLocalTime(time: LocalTime?): Long? {
        return time?.toNanoOfDay()
    }

    @ColumnTypeConverter
    fun toLocalTime(secondOfDay: Long?): LocalTime? {
        return secondOfDay?.let { LocalTime.ofSecondOfDay(it) }
    }
}
