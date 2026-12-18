package com.example.assistant.presentation.features.main

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.assistant.R

enum class MainScreenDestination(
    @DrawableRes val iconActiveRes: Int,
    @DrawableRes val iconInactiveRes: Int,
    @StringRes val labelStringRes: Int,
) {
    STUDENT_LIST(
        iconActiveRes = R.drawable.ic_person_fill_24,
        iconInactiveRes = R.drawable.ic_person_outline_24,
        labelStringRes = R.string.main_students_tab_title,
    ),
    SUBJECT_LIST(
        iconActiveRes = R.drawable.ic_book_fill_24,
        iconInactiveRes = R.drawable.ic_book_outline_24,
        labelStringRes = R.string.main_subjects_tab_title,
    ),
}
