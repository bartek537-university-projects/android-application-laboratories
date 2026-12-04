package com.example.assistant.presentation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.assistant.presentation.design.AppTheme

@Composable
fun MainScreen() {
    Text("Main Screen")
}

@Preview
@Composable
private fun MainScreenPreview() {
    AppTheme {
        MainScreen()
    }
}
