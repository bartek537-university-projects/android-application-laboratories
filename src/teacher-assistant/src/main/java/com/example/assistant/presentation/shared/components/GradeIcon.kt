package com.example.assistant.presentation.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.assistant.R
import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.model.Grade.Value.Numeric
import com.example.assistant.domain.model.Grade.Value.Points
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.design.LocalGradeColors
import java.text.DecimalFormat

@Composable
fun Grade.Value.representation(): String {
    val resources = LocalResources.current

    val representation = remember(this, resources) {
        when (this) {
            is Numeric -> {
                val format = DecimalFormat("0.#")
                format.format(value)
            }

            is Points -> resources.getString(
                R.string.grade_points_format,
                points,
            )
        }
    }

    return representation
}

@Composable
fun Grade.Value.colors(): Pair<Color, Color> {
    val colors = LocalGradeColors.current

    val palette = remember(this, colors) {
        with(colors) {
            when (this@colors) {
                Numeric.FIVE -> colorExcellentContainer to colorOnExcellentContainer
                Numeric.FOUR_PLUS, Numeric.FOUR -> colorGoodContainer to colorOnGoodContainer
                Numeric.THREE_PLUS, Numeric.THREE -> colorAverageContainer to colorOnAverageContainer
                Numeric.TWO -> colorFailingContainer to colorOnFailingContainer
                is Points -> colorPointsContainer to colorOnPointsContainer
            }
        }
    }

    return palette // background color to foreground color
}

@Composable
fun GradeIcon(
    grade: Grade.Value,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
) {
    val text = grade.representation()
    val (backgroundColor, foregroundColor) = grade.colors()

    Text(
        text = text,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(backgroundColor)
            .padding(horizontal = 3.dp)
            .wrapContentSize(Alignment.Center),
        style = style.copy(
            platformStyle = PlatformTextStyle(
                includeFontPadding = false,
            ),
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.Both,
            ),
        ),
        letterSpacing = 0.sp,
        color = foregroundColor,
    )
}

@Preview
@Composable
private fun GradeIconPreview() {
    AppTheme {
        Column {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(4.dp),
            ) {
                Numeric.entries.forEach {
                    GradeIcon(
                        grade = it,
                    )
                }
                GradeIcon(
                    grade = Points(22),
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                GradeIcon(
                    grade = Numeric.FIVE,
                    style = MaterialTheme.typography.displayMedium,
                    modifier = Modifier.size(100.dp),
                )
                GradeIcon(
                    grade = Points(22),
                    style = MaterialTheme.typography.displayMedium,
                    modifier = Modifier.height(100.dp),
                )
            }
        }
    }
}
