package com.example.assistant.presentation.features.settings

import android.content.ClipData
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.assistant.R
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.features.main.clipToSection
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    viewModel: SettingsScreenViewModel = viewModel(
        factory = SettingsScreenViewModel.Factory,
    ),
) {
    val scope = rememberCoroutineScope()

    val clipboard = LocalClipboard.current
    val uriHandler = LocalUriHandler.current

    val gitHubLinkUri = stringResource(R.string.settings_github_link_uri)
    val versionClipEntryLabel = stringResource(R.string.settings_version_title)
    val version = viewModel.version

    fun onResetClick() {
        viewModel.reset()
    }

    fun onGitHubLinkClick() {
        uriHandler.openUri(gitHubLinkUri)
    }

    fun onVersionClick() {
        scope.launch {
            val data = ClipData.newPlainText(versionClipEntryLabel, version)
            clipboard.setClipEntry(ClipEntry(data))
        }
    }

    SettingsScreenContent(
        onBackClick = onBackClick,
        version = version,
        onResetClick = ::onResetClick,
        onGitHubLinkClick = ::onGitHubLinkClick,
        onVersionClick = ::onVersionClick,
    )
}

@Composable
private fun SettingsScreenContent(
    onBackClick: () -> Unit,
    version: String,
    onResetClick: () -> Unit,
    onGitHubLinkClick: () -> Unit,
    onVersionClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            SettingsTopBar(
                onBackClick = onBackClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) { padding ->
        SettingsList(
            version = version,
            onResetClick = onResetClick,
            onGitHubLinkClick = onGitHubLinkClick,
            onVersionClick = onVersionClick,
            modifier = Modifier.padding(padding),
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun SettingsScreenContentPreview() {
    AppTheme {
        SettingsScreenContent(
            onBackClick = {},
            version = "v1.0.0",
            onResetClick = {},
            onGitHubLinkClick = {},
            onVersionClick = {},
        )
    }
}

@Composable
private fun SettingsTopBar(
    onBackClick: () -> Unit,
) {
    MediumFlexibleTopAppBar(
        navigationIcon = {
            IconButton(
                onClick = onBackClick,
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_back_24),
                    contentDescription = stringResource(R.string.back),
                )
            }
        },
        title = {
            Text(text = stringResource(R.string.settings_title))
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    )
}

@Composable
private fun SettingsList(
    version: String,
    onResetClick: () -> Unit,
    onGitHubLinkClick: () -> Unit,
    onVersionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier.padding(horizontal = 16.dp),
    ) {
        SettingsListHeader(
            label = "Maintenance",
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 16.dp),
        )
        SettingsListItem(
            title = stringResource(R.string.settings_reset_title),
            content = stringResource(R.string.settings_reset_content),
            onClick = onResetClick,
            modifier = Modifier.clipToSection(first = true, last = true),
        )
        SettingsListHeader(
            label = "About",
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 16.dp),
        )
        SettingsListItem(
            title = stringResource(R.string.settings_github_title),
            content = stringResource(R.string.settings_github_content),
            onClick = onGitHubLinkClick,
            modifier = Modifier.clipToSection(first = true, last = false),
        )
        SettingsListItem(
            title = stringResource(R.string.settings_version_title),
            content = version,
            onClick = onVersionClick,
            modifier = Modifier.clipToSection(first = false, last = true),
        )
    }
}

@Composable
fun SettingsListHeader(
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
private fun SettingsListItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: String? = null,
) {
    val supportingContent = content?.let { content ->
        @Composable {
            Text(text = content)
        }
    }

    ListItem(
        content = {
            Text(title)
        },
        supportingContent = supportingContent,
        onClick = onClick,
        modifier = modifier,
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    )
}
