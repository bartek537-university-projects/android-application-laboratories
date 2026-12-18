package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.model.values.Name
import com.example.assistant.domain.repository.SubjectRepository
import java.time.DayOfWeek
import java.time.LocalTime

class UpdateSubjectUseCase(
    private val subjectRepository: SubjectRepository,
) {
    suspend operator fun invoke(
        id: Subject.Id,
        name: String,
        weekday: DayOfWeek,
        startTime: LocalTime,
        endTime: LocalTime,
    ): Subject? {
        val original = subjectRepository //
            .findSingleById(subjectId = id) ?: return null

        val updated = original.copy(
            name = Name(name),
            day = weekday,
            startTime = startTime,
            endTime = endTime,
        )

        subjectRepository.upsert(updated)

        return updated
    }
}
