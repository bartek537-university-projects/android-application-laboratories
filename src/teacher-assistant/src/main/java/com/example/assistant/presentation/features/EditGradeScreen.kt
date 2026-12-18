package com.example.assistant.presentation.features

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.then
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.R
import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.usecase.CreateGradeUseCase
import com.example.assistant.getContainer
import com.example.assistant.presentation.shared.components.ConnectedButtonGroup
import com.example.assistant.presentation.shared.components.representation
import com.example.assistant.presentation.design.AppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Composable
fun EditGradeScreen(
    subjectId: Subject.Id,
    studentId: Student.Id,
    onDismissClick: () -> Unit,
    onGradeSave: () -> Unit,
    viewModel: EditGradeScreenViewModel = viewModel(
        key = "edit_grade_${studentId.value}_${subjectId.value}",
        factory = EditGradeScreenViewModel.create(
            studentId = studentId,
            subjectId = subjectId,
            onGradeSave = onGradeSave,
        )
    ),
) {
    val state by viewModel.state.collectAsState()

    EditGradeScreenContent(
        mode = state.mode,
        form = viewModel.form,
        onDismissClick = onDismissClick,
        onSaveClick = { viewModel.save() },
    )
}

@Composable
private fun EditGradeScreenContent(
    mode: EditGradeMode,
    form: EditGradeFormState,
    onDismissClick: () -> Unit,
    onSaveClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            EditGradeScreenTopBar(
                mode = mode,
                onDismissClick = onDismissClick,
                onSaveClick = onSaveClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) { padding ->
        EditGradeScreenForm(
            state = form,
            onSubmit = onSaveClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding)
                .padding(horizontal = 16.dp)
        )
    }
}

@Preview
@Composable
private fun EditGradeScreenContentPreview() {
    AppTheme {
        EditGradeScreenContent(
            mode = EditGradeMode.CREATE,
            form = remember { EditGradeFormState() },
            onDismissClick = {},
            onSaveClick = {},
        )
    }
}

@Composable
private fun EditGradeScreenTopBar(
    mode: EditGradeMode,
    onDismissClick: () -> Unit,
    onSaveClick: () -> Unit,
) {
    val title = when (mode) {
        EditGradeMode.CREATE -> stringResource(R.string.edit_grade_screen_title_create)
        EditGradeMode.EDIT -> stringResource(R.string.edit_grade_screen_title_edit)
    }

    TopAppBar(
        navigationIcon = {
            IconButton(
                onClick = onDismissClick,
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_close_24),
                    contentDescription = stringResource(R.string.back),
                )
            }
        },
        title = {
            Text(
                text = title,
            )
        },
        actions = {
            Button(
                onClick = onSaveClick,
                modifier = Modifier.padding(end = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.save),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    )
}

@Composable
private fun EditGradeScreenForm(
    state: EditGradeFormState,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GradeTypePicker(
            type = state.gradeType,
            onTypeChange = { state.gradeType = it },
        )

        if (state.gradeType == GradeType.Numeric) {
            NumericGradePicker(
                value = state.gradeValueNumeric,
                onValueChange = { state.gradeValueNumeric = it },
                modifier = Modifier.heightIn(min = 56.dp)
            )
        } else {
            PointsGradeInputField(
                state = state.gradeValuePointsText,
            )
        }

        CommentTextField(
            state = state.commentText,
            onSubmit = onSubmit,
        )
    }
}

@Composable
private fun GradeTypePicker(
    type: GradeType,
    onTypeChange: (GradeType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = GradeType.entries

    ConnectedButtonGroup(
        checked = { it == type },
        onCheckedChange = onTypeChange,
        values = options,
        modifier = modifier
    ) {
        val text = when (it) {
            GradeType.Numeric -> stringResource(R.string.edit_grade_screen_type_numeric_label)
            GradeType.Points -> stringResource(R.string.edit_grade_screen_type_points_label)
        }
        Text(text = text)
    }
}

@Composable
private fun NumericGradePicker(
    value: Grade.Value.Numeric,
    onValueChange: (Grade.Value.Numeric) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = remember {
        val entries = Grade.Value.Numeric.entries
        entries.sortedByDescending { it.value }
    }

    ConnectedButtonGroup(
        checked = { it == value },
        onCheckedChange = onValueChange,
        values = options,
        modifier = modifier
    ) {
        Text(text = it.representation())
    }
}

@Composable
private fun PointsGradeInputField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        state = state,
        lineLimits = TextFieldLineLimits.SingleLine,
        label = {
            Text(text = stringResource(R.string.edit_grade_screen_points_label))
        },
        shape = OutlinedTextFieldDefaults.roundedShape,
        labelPosition = TextFieldLabelPosition.Inside(),
        inputTransformation = InputTransformation.then {
            if (!asCharSequence().isDigitsOnly()) {
                revertAllChanges()
            }
        },
        modifier = modifier,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Next,
        )
    )
}

@Composable
private fun CommentTextField(
    state: TextFieldState,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    maxLength: Int = 24,
) {
    val regex = remember {
        Regex("""[\p{L}\p{M}'`\- ]*""")
    }

    OutlinedTextField(
        state = state,
        lineLimits = TextFieldLineLimits.SingleLine,
        label = {
            Text(text = stringResource(R.string.edit_grade_screen_comment_label))
        },
        supportingText = {
            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Spacer(Modifier.weight(1f))
                Text(
                    text = stringResource(
                        R.string.edit_grade_screen_comment_length_hint, state.text.length, maxLength
                    )
                )
            }
        },
        shape = OutlinedTextFieldDefaults.roundedShape,
        labelPosition = TextFieldLabelPosition.Inside(),
        inputTransformation = InputTransformation //
            .maxLengthTrim(maxLength) //
            .then {
                if (!asCharSequence().matches(regex)) {
                    revertAllChanges()
                }
            },
        modifier = modifier,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Done,
        ),
        onKeyboardAction = { action ->
            action() // Hide keyboard.
            onSubmit()
        },
    )
}

enum class EditGradeMode {
    CREATE, EDIT,
}

enum class GradeType {
    Numeric, Points,
}

data class EditGradeScreenState(
    val mode: EditGradeMode = EditGradeMode.CREATE,
)

@Stable
class EditGradeFormState {
    var gradeType by mutableStateOf(value = GradeType.Numeric)
    var gradeValueNumeric by mutableStateOf(value = Grade.Value.Numeric.FIVE)
    var gradeValuePointsText = TextFieldState()
    var commentText = TextFieldState()

    val gradeValuePoints: Grade.Value.Points
        get() {
            val count = gradeValuePointsText.text.toString().toIntOrNull() ?: 0
            return Grade.Value.Points(count)
        }
}

class EditGradeScreenViewModel(
    private val subjectId: Subject.Id,
    private val studentId: Student.Id,
    private val onGradeSave: () -> Unit,
    private val createGradeUseCase: CreateGradeUseCase,
) : ViewModel() {

    companion object {
        fun create(studentId: Student.Id, subjectId: Subject.Id, onGradeSave: () -> Unit) =
            viewModelFactory {
                initializer {
                    with(getContainer()) {
                        EditGradeScreenViewModel(
                            subjectId = subjectId,
                            studentId = studentId,
                            onGradeSave = onGradeSave,
                            createGradeUseCase = createGradeUseCase,
                        )
                    }
                }
            }
    }

    private val _state = MutableStateFlow(EditGradeScreenState())

    val state: StateFlow<EditGradeScreenState> = _state.asStateFlow()
    val form: EditGradeFormState = EditGradeFormState()

    fun save() {
        val value = getGradeValue()

        viewModelScope.launch {

            createGradeUseCase(
                studentId = studentId,
                subjectId = subjectId,
                value = value,
                comment = form.commentText.text.toString(),
            )

            onGradeSave()
        }
    }

    fun getGradeValue() = when (form.gradeType) {
        GradeType.Numeric -> form.gradeValueNumeric
        GradeType.Points -> form.gradeValuePoints
    }

    // TODO: And editing...
}
