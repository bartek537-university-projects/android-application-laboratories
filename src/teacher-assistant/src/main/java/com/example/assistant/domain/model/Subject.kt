package com.example.assistant.domain.model

import com.example.assistant.domain.model.values.Name
import java.time.DayOfWeek
import java.time.LocalTime
import kotlin.uuid.Uuid

data class Subject(
    val id: Id,
    val name: Name,
    val day: DayOfWeek,
    val startTime: LocalTime,
    val endTime: LocalTime,
) {
    @JvmInline
    value class Id(
        val value: Uuid = Uuid.random(),
    )

    init {
        require(startTime <= endTime) {
            "Start time must precede end time."
        }
    }
}
