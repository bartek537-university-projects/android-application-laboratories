package com.example.assistant

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AppBarWithSearch
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarScrollBehavior
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.assistant.ui.theme.StudentAssistantTheme

@Composable
fun MainScreen() {
    val scrollBehavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MainSearchBar(
                modifier = Modifier.fillMaxWidth(),
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            MainFloatingActionButton()
        },
        bottomBar = {
            MainNavigationBar(modifier = Modifier.fillMaxWidth())
        },
        content = { padding ->
        },
    )
}

@Composable
@Preview(showSystemUi = true)
private fun MainScreenPreview() {
    StudentAssistantTheme {
        MainScreen()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainSearchBar(
    modifier: Modifier = Modifier,
    scrollBehavior: SearchBarScrollBehavior? = null,
) {
    val searchBarState = rememberSearchBarState()
    val textFieldState = rememberTextFieldState()

    AppBarWithSearch(
        state = searchBarState,
        inputField = @Composable {
            MainSearchBarInputField(
                searchBarState = searchBarState,
                textFieldState = textFieldState,
            )
        },
        actions = @Composable {
            MainDropdownMenu(
                onOpenSettingsClick = {},
            )
        },
        modifier = modifier
            .padding(vertical = 12.dp)
            .padding(start = 12.dp),
        scrollBehavior = scrollBehavior,
    )
}

@Composable
@Preview
private fun MainSearchBarPreview() {
    StudentAssistantTheme {
        MainSearchBar()
    }
}

@Composable
private fun MainSearchBarInputField(
    searchBarState: SearchBarState, textFieldState: TextFieldState, modifier: Modifier = Modifier
) = SearchBarDefaults.InputField(
    textFieldState = textFieldState,
    searchBarState = searchBarState,
    onSearch = {
        TODO()
    },
    placeholder = {
        Text(
            text = stringResource(R.string.main_search_placeholder),
        )
    },
    leadingIcon = {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_search_outline_24),
            contentDescription = null,
        )
    },
    modifier = modifier,
)

@Composable
fun MainDropdownMenu(
    onOpenSettingsClick: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(
            onClick = { expanded = true },
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_more_vertical_outline_24),
                contentDescription = stringResource(R.string.main_menu_more_options),
            )
        }
        DropdownMenuPopup(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuGroup(
                shapes = MenuDefaults.groupShapes(),
            ) {
                DropdownMenuItem(
                    text = {
                        Text(stringResource(R.string.settings))
                    },
                    onClick = onOpenSettingsClick,
                )
            }
        }
    }
}

@Composable
@Preview(showSystemUi = true)
private fun MainDropdownMenuPreview() {
    StudentAssistantTheme {
        MainDropdownMenu(
            onOpenSettingsClick = {},
        )
    }
}

enum class MainDestination(
    @DrawableRes val iconActiveRes: Int,
    @DrawableRes val iconInactiveRes: Int,
    @StringRes val labelStringRes: Int,
) {
    STUDENT_LIST(
        iconActiveRes = R.drawable.ic_person_fill_24,
        iconInactiveRes = R.drawable.ic_person_outline_24,
        labelStringRes = R.string.students,
    ),
    SUBJECT_LIST(
        iconActiveRes = R.drawable.ic_book_fill_24,
        iconInactiveRes = R.drawable.ic_book_outline_24,
        labelStringRes = R.string.subjects,
    ),
}

@Composable
fun MainFloatingActionButton(
    modifier: Modifier = Modifier,
) {
    // TODO: Based on current destination, display different things...

    FloatingActionButton(
        onClick = {
            TODO()
        }
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_add_outline_24),
            contentDescription = null, // TODO:
        )
    }
}

@Composable
fun MainNavigationBar(
    modifier: Modifier = Modifier,
) {
    val nav = MainDestination.SUBJECT_LIST // TODO:
    // onNavigate TODO:

    NavigationBar(
        modifier = modifier,
        windowInsets = NavigationBarDefaults.windowInsets,
    ) {
        MainDestination.entries.forEach { destination ->
            val selected = nav == destination

            NavigationBarItem(
                selected = selected,
                onClick = {
                    TODO()
                },
                icon = {
                    val resource = if (selected) {
                        destination.iconActiveRes
                    } else {
                        destination.iconInactiveRes
                    }

                    Icon(
                        imageVector = ImageVector.vectorResource(resource),
                        contentDescription = null,
                    )
                },
                label = {
                    Text(stringResource(destination.labelStringRes))
                },
            )
        }
    }
}

@Composable
@Preview
private fun MainNavigationBarPreview() {
    MainNavigationBar()
}
