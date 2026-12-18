package com.example.assistant

import android.content.Context
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.assistant.data.repository.RoomEnrollmentRepository
import com.example.assistant.data.repository.RoomGradeRepository
import com.example.assistant.data.repository.RoomMaintenanceRepository
import com.example.assistant.data.repository.RoomStudentRepository
import com.example.assistant.data.repository.RoomSubjectRepository
import com.example.assistant.data.source.AssistantDatabase
import com.example.assistant.data.source.createAssistantDatabase
import com.example.assistant.domain.repository.EnrollmentRepository
import com.example.assistant.domain.repository.GradeRepository
import com.example.assistant.domain.repository.MaintenanceRepository
import com.example.assistant.domain.repository.StudentRepository
import com.example.assistant.domain.repository.SubjectRepository
import com.example.assistant.domain.usecase.CreateGradeUseCase
import com.example.assistant.domain.usecase.CreateStudentUseCase
import com.example.assistant.domain.usecase.CreateSubjectUseCase
import com.example.assistant.domain.usecase.DeleteGradeUseCase
import com.example.assistant.domain.usecase.DeleteStudentUseCase
import com.example.assistant.domain.usecase.DeleteSubjectUseCase
import com.example.assistant.domain.usecase.EnrollStudentUseCase
import com.example.assistant.domain.usecase.GetGradeUseCase
import com.example.assistant.domain.usecase.GetStudentEnrollmentsUseCase
import com.example.assistant.domain.usecase.GetStudentListUseCase
import com.example.assistant.domain.usecase.GetStudentUseCase
import com.example.assistant.domain.usecase.GetSubjectEnrollmentsUseCase
import com.example.assistant.domain.usecase.GetSubjectListUseCase
import com.example.assistant.domain.usecase.GetSubjectUseCase
import com.example.assistant.domain.usecase.ObserveGradesUseCase
import com.example.assistant.domain.usecase.ObserveStudentUseCase
import com.example.assistant.domain.usecase.ObserveStudentsWithGradesUseCase
import com.example.assistant.domain.usecase.ObserveSubjectUseCase
import com.example.assistant.domain.usecase.ObserveSubjectsWithGradesUseCase
import com.example.assistant.domain.usecase.ResetDatabaseUseCase
import com.example.assistant.domain.usecase.UnenrollStudentUseCase
import com.example.assistant.domain.usecase.UpdateGradeUseCase
import com.example.assistant.domain.usecase.UpdateStudentUseCase
import com.example.assistant.domain.usecase.UpdateSubjectUseCase

interface AppContainer {
    val maintenanceRepository: MaintenanceRepository
    val enrollmentRepository: EnrollmentRepository
    val gradeRepository: GradeRepository
    val studentRepository: StudentRepository
    val subjectRepository: SubjectRepository

    val resetDatabaseUseCase: ResetDatabaseUseCase
    val getStudentListUseCase: GetStudentListUseCase
    val getStudentUseCase: GetStudentUseCase
    val observeStudentUseCase: ObserveStudentUseCase
    val createStudentUseCase: CreateStudentUseCase
    val updateStudentUseCase: UpdateStudentUseCase
    val deleteStudentUseCase: DeleteStudentUseCase
    val getSubjectListUseCase: GetSubjectListUseCase
    val getSubjectUseCase: GetSubjectUseCase
    val observeSubjectUseCase: ObserveSubjectUseCase
    val createSubjectUseCase: CreateSubjectUseCase
    val updateSubjectUseCase: UpdateSubjectUseCase
    val deleteSubjectUseCase: DeleteSubjectUseCase
    val observeSubjectsWithGradesUseCase: ObserveSubjectsWithGradesUseCase
    val observeStudentsWithGradesUseCase: ObserveStudentsWithGradesUseCase
    val getSubjectEnrollmentsUseCase: GetSubjectEnrollmentsUseCase
    val enrollStudentUseCase: EnrollStudentUseCase
    val unenrollStudentUseCase: UnenrollStudentUseCase
    val getStudentEnrollmentsUseCase: GetStudentEnrollmentsUseCase
    val observeGradesUseCase: ObserveGradesUseCase
    val createGradeUseCase: CreateGradeUseCase
    val getGradeUseCase: GetGradeUseCase
    val updateGradeUseCase: UpdateGradeUseCase
    val deleteGradeUseCase: DeleteGradeUseCase
}

fun CreationExtras.getContainer(): AppContainer {
    return (this[APPLICATION_KEY] as AssistantApplication).container
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val database: AssistantDatabase = createAssistantDatabase(context)

    override val maintenanceRepository: MaintenanceRepository by lazy {
        RoomMaintenanceRepository(database.maintenanceDao())
    }
    override val enrollmentRepository: EnrollmentRepository by lazy {
        RoomEnrollmentRepository(database.enrollmentDao())
    }
    override val gradeRepository: GradeRepository by lazy {
        RoomGradeRepository(database.gradeDao())
    }
    override val studentRepository: StudentRepository by lazy {
        RoomStudentRepository(database.studentDao())
    }
    override val subjectRepository: SubjectRepository by lazy {
        RoomSubjectRepository(database.subjectDao())
    }

    override val resetDatabaseUseCase: ResetDatabaseUseCase
        get() = ResetDatabaseUseCase(maintenanceRepository)
    override val getStudentListUseCase: GetStudentListUseCase
        get() = GetStudentListUseCase(studentRepository)
    override val getStudentUseCase: GetStudentUseCase
        get() = GetStudentUseCase(studentRepository)
    override val observeStudentUseCase: ObserveStudentUseCase
        get() = ObserveStudentUseCase(studentRepository)
    override val createStudentUseCase: CreateStudentUseCase
        get() = CreateStudentUseCase(studentRepository)
    override val updateStudentUseCase: UpdateStudentUseCase
        get() = UpdateStudentUseCase(studentRepository)
    override val deleteStudentUseCase: DeleteStudentUseCase
        get() = DeleteStudentUseCase(studentRepository)
    override val getSubjectListUseCase: GetSubjectListUseCase
        get() = GetSubjectListUseCase(subjectRepository)
    override val getSubjectUseCase: GetSubjectUseCase
        get() = GetSubjectUseCase(subjectRepository)
    override val observeSubjectUseCase: ObserveSubjectUseCase
        get() = ObserveSubjectUseCase(subjectRepository)
    override val createSubjectUseCase: CreateSubjectUseCase
        get() = CreateSubjectUseCase(subjectRepository)
    override val updateSubjectUseCase: UpdateSubjectUseCase
        get() = UpdateSubjectUseCase(subjectRepository)
    override val deleteSubjectUseCase: DeleteSubjectUseCase
        get() = DeleteSubjectUseCase(subjectRepository)
    override val observeSubjectsWithGradesUseCase: ObserveSubjectsWithGradesUseCase
        get() = ObserveSubjectsWithGradesUseCase(enrollmentRepository)
    override val observeStudentsWithGradesUseCase: ObserveStudentsWithGradesUseCase
        get() = ObserveStudentsWithGradesUseCase(enrollmentRepository)
    override val getSubjectEnrollmentsUseCase: GetSubjectEnrollmentsUseCase
        get() = GetSubjectEnrollmentsUseCase(enrollmentRepository)
    override val enrollStudentUseCase: EnrollStudentUseCase
        get() = EnrollStudentUseCase(enrollmentRepository)
    override val unenrollStudentUseCase: UnenrollStudentUseCase
        get() = UnenrollStudentUseCase(enrollmentRepository)
    override val getStudentEnrollmentsUseCase: GetStudentEnrollmentsUseCase
        get() = GetStudentEnrollmentsUseCase(enrollmentRepository)
    override val observeGradesUseCase: ObserveGradesUseCase
        get() = ObserveGradesUseCase(gradeRepository)
    override val createGradeUseCase: CreateGradeUseCase
        get() = CreateGradeUseCase(gradeRepository)
    override val getGradeUseCase: GetGradeUseCase
        get() = GetGradeUseCase(gradeRepository)
    override val updateGradeUseCase: UpdateGradeUseCase
        get() = UpdateGradeUseCase(gradeRepository)
    override val deleteGradeUseCase: DeleteGradeUseCase
        get() = DeleteGradeUseCase(gradeRepository)
}
