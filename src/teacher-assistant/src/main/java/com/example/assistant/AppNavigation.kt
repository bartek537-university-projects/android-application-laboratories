package com.example.assistant

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.presentation.features.student_assign_subjects.AssignStudentSubjectsScreen
import com.example.assistant.presentation.features.subject_assign_students.AssignSubjectStudentsScreen
import com.example.assistant.presentation.features.student_profile.StudentProfileScreen
import com.example.assistant.presentation.features.student_subject_profile.StudentSubjectProfileScreen
import com.example.assistant.presentation.features.subject_profile.SubjectProfileScreen
import com.example.assistant.presentation.features.grade_form.CreateGradeScreen
import com.example.assistant.presentation.features.grade_form.EditGradeScreen
import com.example.assistant.presentation.features.main.MainScreen
import com.example.assistant.presentation.features.settings.SettingsScreen
import com.example.assistant.presentation.features.student_form.CreateStudentScreen
import com.example.assistant.presentation.features.student_form.EditStudentScreen
import com.example.assistant.presentation.features.subject_form.CreateSubjectScreen
import com.example.assistant.presentation.features.subject_form.EditSubjectScreen
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data object Main : NavKey

@Serializable
data object Settings : NavKey

@Serializable
data object CreateStudentForm : NavKey

@Serializable
data class EditStudentForm(val studentId: Uuid) : NavKey

@Serializable
data object CreateSubjectForm : NavKey

@Serializable
data class EditSubjectForm(val subjectId: Uuid) : NavKey

@Serializable
data class StudentProfile(val studentId: Uuid) : NavKey

@Serializable
data class SubjectProfile(val subjectId: Uuid) : NavKey

@Serializable
data class AssignStudentSubjects(val studentId: Uuid) : NavKey

@Serializable
data class AssignSubjectStudents(val subjectId: Uuid) : NavKey

@Serializable
data class StudentSubjectProfile(val studentId: Uuid, val subjectId: Uuid) : NavKey

@Serializable
data class AddGrade(val studentId: Uuid, val subjectId: Uuid) : NavKey

@Serializable
data class EditGrade(val gradeId: Uuid) : NavKey


// TODO: Remove targets from event listener signatures in screens,
//       where that information could be read from the nav key.

@Composable
fun AppNavigation() {
    val backstack = rememberNavBackStack(Main)

    NavDisplay(
        backStack = backstack,
        onBack = {
            backstack.removeLastOrNull()
        },
        entryDecorators = listOf(
            rememberViewModelStoreNavEntryDecorator(),
        ),
        sceneStrategies = listOf(
            remember { DialogSceneStrategy() },
        ),
        entryProvider = entryProvider {
            entry<Main> {
                MainScreen(
                    onSettingsClick = {
                        backstack.add(Settings)
                    },
                    onStudentClick = { studentId ->
                        backstack.add(StudentProfile(studentId.value))
                    },
                    onSubjectClick = { subjectId ->
                        backstack.add(SubjectProfile(subjectId.value))
                    },
                    onAddStudentClick = {
                        backstack.add(CreateStudentForm)
                    },
                    onAddSubjectClick = {
                        backstack.add(CreateSubjectForm)
                    },
                )
            }
            entry<Settings> {
                SettingsScreen(
                    onBackClick = {
                        backstack.removeLastOrNull()
                    })
            }
            entry<CreateStudentForm>(
                metadata = DialogSceneStrategy.dialog(
                    dialogProperties = DialogProperties(
                        usePlatformDefaultWidth = false,
                        decorFitsSystemWindows = false,
                    ),
                ),
            ) {
                CreateStudentScreen(
                    onDismissClick = {
                        backstack.removeLastOrNull()
                    },
                    onStudentSave = { studentId ->
                        backstack.removeLastOrNull()
                        backstack.add(StudentProfile(studentId.value))
                    },
                )
            }
            entry<EditStudentForm>(
                metadata = DialogSceneStrategy.dialog(
                    dialogProperties = DialogProperties(
                        usePlatformDefaultWidth = false,
                        decorFitsSystemWindows = false,
                    ),
                ),
            ) { key ->
                val studentId = Student.Id(value = key.studentId)

                EditStudentScreen(
                    studentId = studentId,
                    onDismissClick = {
                        backstack.removeLastOrNull()
                    },
                    onStudentUpdate = {
                        backstack.removeLastOrNull()
                    },
                )
            }
            entry<CreateSubjectForm>(
                metadata = DialogSceneStrategy.dialog(
                    dialogProperties = DialogProperties(
                        usePlatformDefaultWidth = false,
                        decorFitsSystemWindows = false,
                    ),
                ),
            ) {
                CreateSubjectScreen(
                    onDismissClick = {
                        backstack.removeLastOrNull()
                    },
                    onSubjectSave = { subjectId ->
                        backstack.removeLastOrNull()
                        backstack.add(SubjectProfile(subjectId.value))
                    },
                )
            }
            entry<EditSubjectForm>(
                metadata = DialogSceneStrategy.dialog(
                    dialogProperties = DialogProperties(
                        usePlatformDefaultWidth = false,
                        decorFitsSystemWindows = false,
                    ),
                ),
            ) { key ->
                val subjectId = Subject.Id(value = key.subjectId)

                EditSubjectScreen(
                    subjectId = subjectId,
                    onDismissClick = {
                        backstack.removeLastOrNull()
                    },
                    onSubjectUpdate = {
                        backstack.removeLastOrNull()
                    },
                )
            }
            entry<StudentProfile> { key ->
                val studentId = Student.Id(value = key.studentId)

                StudentProfileScreen(
                    studentId = studentId,
                    onBackClick = {
                        backstack.removeLastOrNull()
                    },
                    onEditStudentClick = {
                        backstack.add(EditStudentForm(studentId.value))
                    },
                    onStudentDeleted = {
                        backstack.clear()
                        backstack.add(Main)
                    },
                    onAssignSubjectClick = {
                        backstack.add(AssignStudentSubjects(studentId.value))
                    },
                    onSubjectClick = { subjectId ->
                        backstack.add(StudentSubjectProfile(studentId.value, subjectId.value))
                    },
                )
            }
            entry<SubjectProfile> { key ->
                val subjectId = Subject.Id(value = key.subjectId)

                SubjectProfileScreen(
                    subjectId = subjectId,
                    onBackClick = {
                        backstack.removeLastOrNull()
                    },
                    onEditSubjectClick = {
                        backstack.add(EditSubjectForm(subjectId.value))
                    },
                    onSubjectDeleted = {
                        backstack.clear()
                        backstack.add(Main)
                    },
                    onAssignStudentClick = {
                        backstack.add(AssignSubjectStudents(subjectId.value))
                    },
                    onStudentClick = { studentId ->
                        backstack.add(StudentSubjectProfile(studentId.value, subjectId.value))
                    },
                )
            }
            entry<AssignStudentSubjects>(
                metadata = DialogSceneStrategy.dialog(
                    dialogProperties = DialogProperties(
                        usePlatformDefaultWidth = false,
                        decorFitsSystemWindows = false,
                    ),
                ),
            ) { key ->
                AssignStudentSubjectsScreen(
                    studentId = Student.Id(value = key.studentId),
                    onSubjectsAssign = {
                        backstack.removeLastOrNull()
                    },
                    onDismissClick = {
                        backstack.removeLastOrNull()
                    },
                )
            }
            entry<AssignSubjectStudents>(
                metadata = DialogSceneStrategy.dialog(
                    dialogProperties = DialogProperties(
                        usePlatformDefaultWidth = false,
                        decorFitsSystemWindows = false,
                    ),
                ),
            ) { key ->
                AssignSubjectStudentsScreen(
                    subjectId = Subject.Id(value = key.subjectId),
                    onStudentsAssign = {
                        backstack.removeLastOrNull()
                    },
                    onDismissClick = {
                        backstack.removeLastOrNull()
                    },
                )
            }
            entry<StudentSubjectProfile> { key ->
                val studentId = Student.Id(value = key.studentId)
                val subjectId = Subject.Id(value = key.subjectId)

                StudentSubjectProfileScreen(
                    studentId = studentId,
                    subjectId = subjectId,
                    onBackClick = {
                        backstack.removeLastOrNull()
                    },
                    onOpenStudentProfileClick = {
                        // TODO: Think of this flow.
                        backstack.add(StudentProfile(studentId.value))
                    },
                    onOpenSubjectProfileClick = {
                        // TODO: Think of this flow.
                        backstack.add(SubjectProfile(subjectId.value))
                    },
                    onStudentUnenroll = {
                        // TODO: Think of this flow - we should teleport back to subject profile.
                        backstack.removeLastOrNull()
                    },
                    onAddGradeClick = {
                        backstack.add(AddGrade(studentId.value, subjectId.value))
                    },
                    onEditGradeClick = { gradeId ->
                        backstack.add(EditGrade(gradeId.value))
                    },
                )
            }
            entry<AddGrade>(
                metadata = DialogSceneStrategy.dialog(
                    dialogProperties = DialogProperties(
                        usePlatformDefaultWidth = false,
                        decorFitsSystemWindows = false,
                    ),
                ),
            ) { key ->
                val studentId = Student.Id(value = key.studentId)
                val subjectId = Subject.Id(value = key.subjectId)

                CreateGradeScreen(
                    studentId = studentId,
                    subjectId = subjectId,
                    onDismissClick = {
                        backstack.removeLastOrNull()
                    },
                    onGradeSave = {
                        backstack.removeLastOrNull()
                    },
                )
            }
            entry<EditGrade>(
                metadata = DialogSceneStrategy.dialog(
                    dialogProperties = DialogProperties(
                        usePlatformDefaultWidth = false,
                        decorFitsSystemWindows = false,
                    ),
                ),
            ) { key ->
                val gradeId = Grade.Id(value = key.gradeId)

                EditGradeScreen(
                    gradeId = gradeId,
                    onDismissClick = {
                        backstack.removeLastOrNull()
                    },
                    onGradeUpdate = {
                        backstack.removeLastOrNull()
                    },
                )
            }
        },
    )
}
