package com.example.assistant.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.assistant.domain.model.Student
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.shared.createSampleStudent

@Composable
fun StudentListPage(
    students: List<Student>,
    onStudentClick: (Student) -> Unit,
    modifier: Modifier = Modifier,
) {
    StudentList(
        students = students,
        onStudentClick = onStudentClick,
        modifier = modifier,
    )
}

@Preview(showSystemUi = true)
@Composable
private fun StudentListPagePreview() {
    AppTheme {
        StudentListPage(
            students = listOf(
                createSampleStudent(),
                createSampleStudent(),
            ),
            onStudentClick = {},
        )
    }
}

@Composable
private fun StudentList(
    students: List<Student>,
    onStudentClick: (Student) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groups = remember(students) {
        // @formatter:off
        students
            .sortedWith(
                comparator = compareBy<Student> { it.lastName.value }
                    .thenBy { it.firstName.value },
            )
            .groupBy {
                it.lastName.value.first()
            }
        // @formatter:on
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier.padding(horizontal = 16.dp),
    ) {
        groups.forEach { (initial, students) ->
            stickyHeader {
                StudentListHeader(
                    label = initial.toString(),
                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 16.dp)
                )
            }
            itemsIndexed(students) { index, student ->
                StudentListItem(
                    student = student,
                    onClick = {
                        onStudentClick(student)
                    },
                    modifier = Modifier.clipToSection(
                        first = index == 0,
                        last = index == students.lastIndex,
                    ),
                )
            }
        }
    }
}

@Composable
private fun StudentListHeader(
    label: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Composable
private fun StudentListItem(
    student: Student,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        leadingContent = {
            Monogram(
                text = student.initials,
            )
        },
        content = {
            Text(student.fullName)
        },
        supportingContent = {
            Text(student.albumNumber.value)
        },
        onClick = onClick,
        modifier = modifier,
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    )
}

private fun Modifier.clipToSection(
    first: Boolean = false,
    last: Boolean = false,
    higher: Dp = 16.dp,
    lower: Dp = 0.dp,
): Modifier {
    if (!first && !last) {
        return Modifier
    }

    val topRadius = if (first) higher else lower
    val bottomRadius = if (last) higher else lower

    val shape = RoundedCornerShape(
        topStart = topRadius, topEnd = topRadius,
        bottomStart = bottomRadius, bottomEnd = bottomRadius,
    )

    return clip(shape)
}

@Composable
private fun Monogram(
    text: String,
    modifier: Modifier = Modifier,
) {
    val initials = text.take(2)

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(100))
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Normal,
        )
    }
}
