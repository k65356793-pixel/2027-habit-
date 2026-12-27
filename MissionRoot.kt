package com.mission2027.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mission2027.app.feature.check.PhoneCheckScreen
import com.mission2027.app.feature.settings.SettingsScreen

private enum class Tab(val label: Int, val mark: String) {
    HOME(R.string.tab_home, "◎"),
    EXAMS(R.string.tab_exams, "▤"),
    CHECK(R.string.tab_check, "✓"),
    SETTINGS(R.string.tab_settings, "⚙"),
}

@Composable
fun MissionRoot() {
    var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = { Text(item.mark) },
                        label = { Text(stringResource(item.label), maxLines = 1) },
                    )
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (tab) {
                Tab.HOME -> HomeScreen()
                Tab.EXAMS -> Text(stringResource(R.string.exams_empty))
                Tab.CHECK -> PhoneCheckScreen()
                Tab.SETTINGS -> SettingsScreen()
            }
        }
    }
}

@Composable
private fun HomeScreen() {
    val context = LocalContext.current
    val version = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    Text(stringResource(R.string.home_title), style = MaterialTheme.typography.headlineMedium)
    Text(stringResource(R.string.home_body), color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(stringResource(R.string.version, version), color = MaterialTheme.colorScheme.primary)
}
