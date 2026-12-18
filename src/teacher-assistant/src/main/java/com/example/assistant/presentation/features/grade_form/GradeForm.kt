package com.example.assistant.presentation.features.grade_form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.input.then
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.text.isDigitsOnly
import com.example.assistant.R
import com.example.assistant.domain.model.Grade
import com.example.assistant.presentation.shared.components.ConnectedButtonGroup
import com.example.assistant.presentation.shared.components.representation

enum class GradeType {
    Numeric, Points,
}

@Stable
class GradeFormState {
    var gradeType by mutableStateOf(value = GradeType.Numeric)
    var gradeValueNumeric by mutableStateOf(value = Grade.Value.Numeric.FIVE)
    val gradeValuePointsText = TextFieldState()
    val commentText = TextFieldState()

    val gradeValue: Grade.Value
        get() = when (gradeType) {
            GradeType.Numeric -> gradeValueNumeric
            GradeType.Points -> gradeValuePoints
        }

    val comment: String
        get() = commentText.text.toString()

    val isValid: Boolean
        get() = gradeType == GradeType.Numeric || pointsOrNull != null

    private val pointsOrNull: Int?
        get() = gradeValuePointsText.text.toString().toIntOrNull()

    private val gradeValuePoints: Grade.Value.Points
        get() = Grade.Value.Points(pointsOrNull ?: 0)

    fun setFrom(grade: Grade) {
        when (val value = grade.value) {
            is Grade.Value.Numeric -> {
                gradeType = GradeType.Numeric
                gradeValueNumeric = value
            }

            is Grade.Value.Points -> {
                gradeType = GradeType.Points
                gradeValuePointsText.setTextAndPlaceCursorAtEnd(value.points.toString())
            }
        }
        commentText.setTextAndPlaceCursorAtEnd(grade.comment)
    }
}

@Composable
fun GradeForm(
    state: GradeFormState,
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

        when (state.gradeType) {
            GradeType.Numeric -> NumericGradePicker(
                value = state.gradeValueNumeric,
                onValueChange = { state.gradeValueNumeric = it },
                modifier = Modifier.heightIn(min = 56.dp),
            )

            GradeType.Points -> PointsGradeInputField(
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
        modifier = modifier,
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
        modifier = modifier,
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
        ),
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
