package com.example.assistant.presentation.features.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.assistant.R
import com.example.assistant.domain.model.Subject
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.shared.createMockSubject
import java.time.DayOfWeek

@Composable
fun SubjectListPage(
    subjects: List<Subject>,
    onSubjectClick: (Subject) -> Unit,
    modifier: Modifier = Modifier,
) {
    SubjectList(
        subjects = subjects,
        onSubjectClick = onSubjectClick,
        modifier = modifier,
    )
}

@Preview(showSystemUi = true)
@Composable
private fun SubjectListPagePreview() {
    AppTheme {
        SubjectListPage(
            subjects = listOf(
                createMockSubject(),
                createMockSubject(),
            ),
            onSubjectClick = {},
        )
    }
}

@Composable
private fun SubjectList(
    subjects: List<Subject>,
    onSubjectClick: (Subject) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sorted = remember(subjects) {
        subjects.sortedWith(
            comparator = compareBy(String.CASE_INSENSITIVE_ORDER) { it.name.value },
        )
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier.padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 48.dp),
    ) {
        itemsIndexed(sorted) { index, subject ->
            SubjectListItem(
                subject = subject, onClick = {
                    onSubjectClick(subject)
                }, modifier = Modifier.clipToSection(
                    first = index == 0, last = index == sorted.lastIndex,
                )
            )
        }
    }
}

@Composable
private fun SubjectListItem(
    subject: Subject,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        content = {
            Text(subject.name.value)
        },
        supportingContent = {
            Text(
                text = getSubjectOccurrenceLabel(subject),
            )
        },
        onClick = onClick,
        modifier = modifier,
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    )
}

@Composable
fun getSubjectOccurrenceLabel(subject: Subject): String = with(subject) {
    val resources = LocalResources.current

    val label = remember(subject, resources) {
        val dayOfWeekResourceId = when (day) {
            DayOfWeek.MONDAY -> R.string.every_monday
            DayOfWeek.TUESDAY -> R.string.every_tuesday
            DayOfWeek.WEDNESDAY -> R.string.every_wednesday
            DayOfWeek.THURSDAY -> R.string.every_thursday
            DayOfWeek.FRIDAY -> R.string.every_friday
            DayOfWeek.SATURDAY -> R.string.every_saturday
            DayOfWeek.SUNDAY -> R.string.every_sunday
        }

        val dayOfWeekText = resources.getString(dayOfWeekResourceId)

        resources.getString(
            R.string.subject_list_supporting_text,
            dayOfWeekText,
            startTime.toString(),
            endTime.toString(),
        )
    }

    label
}
