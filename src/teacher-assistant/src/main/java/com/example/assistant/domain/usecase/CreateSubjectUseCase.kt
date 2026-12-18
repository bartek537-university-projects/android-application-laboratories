package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.model.values.Name
import com.example.assistant.domain.repository.SubjectRepository
import java.time.DayOfWeek
import java.time.LocalTime

class CreateSubjectUseCase(
    private val subjectRepository: SubjectRepository,
) {
    suspend operator fun invoke(
        name: String,
        day: DayOfWeek,
        startTime: LocalTime,
        endTime: LocalTime,
    ): Subject {
        val subject = Subject(
            id = Subject.Id(),
            name = Name(name),
            day = day,
            startTime = startTime,
            endTime = endTime,
        )

        subjectRepository.upsert(subject)

        return subject
    }
}
