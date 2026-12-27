package com.mission2027.app.feature.check

import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.mission2027.app.R

@Composable
fun PhoneCheckScreen() {
    val context = LocalContext.current
    var usage by remember { mutableStateOf(false) }
    var overlay by remember { mutableStateOf(false) }
    var accessibility by remember { mutableStateOf(false) }
    var usageResult by remember { mutableStateOf<String?>(null) }

    // Permissions change in system Settings, so check again each time the screen returns
    LifecycleResumeEffect(Unit) {
        usage = hasUsageAccess(context)
        overlay = Settings.canDrawOverlays(context)
        accessibility = isAccessibilityOn(context)
        onPauseOrDispose { }
    }

    Text(stringResource(R.string.check_intro))

    PermissionCard(R.string.usage_title, usage, { openUsageSettings(context) }) {
        val none = stringResource(R.string.usage_none)
        Button(enabled = usage, onClick = { usageResult = readLastOtherApp(context) ?: "" }) {
            Text(stringResource(R.string.usage_test))
        }
        usageResult?.let {
            Text(if (it.isEmpty()) none else stringResource(R.string.usage_result, it))
        }
    }

    PermissionCard(R.string.overlay_title, overlay, { openOverlaySettings(context) }) {
        Button(enabled = overlay, onClick = { showTestOverlay(context) }) {
            Text(stringResource(R.string.overlay_test))
        }
    }

    if (isLabBuild(context)) {
        PermissionCard(R.string.a11y_title, accessibility, { openAccessibilitySettings(context) }) { }
    }

    Text(stringResource(R.string.restricted_help), color = MaterialTheme.colorScheme.onSurfaceVariant)
    OutlinedButton(onClick = { openAppInfo(context) }) { Text(stringResource(R.string.open_app_info)) }
}

@Composable
private fun PermissionCard(
    title: Int,
    granted: Boolean,
    onOpen: () -> Unit,
    content: @Composable () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(if (granted) R.string.granted else R.string.not_granted),
                color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
            OutlinedButton(onClick = onOpen) { Text(stringResource(R.string.open_settings)) }
            content()
        }
    }
}
