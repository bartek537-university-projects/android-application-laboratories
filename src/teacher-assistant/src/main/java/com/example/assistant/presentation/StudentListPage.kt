package com.example.assistant.presentation

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.assistant.domain.model.Student
import com.example.assistant.presentation.design.AppTheme

@Composable
fun StudentListPage(
    students: List<Student>,
    onStudentClick: (Student) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
    ) {
        items(students) { student ->
            StudentListItem(
                student = student,
                onClick = { onStudentClick(student) },
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun StudentListPagePreview() {
    AppTheme {
        StudentListPage(
            students = listOf(
                Student(id = Student.Id()),
            ),
            onStudentClick = {},
        )
    }
}

@Composable
private fun StudentListItem(
    student: Student,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
    ) {
        Text(student.toString())
    }
}
