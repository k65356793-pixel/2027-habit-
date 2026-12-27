package com.mission2027.app.feature.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.mission2027.app.R

@Composable
fun SettingsScreen() {
    val current = AppCompatDelegate.getApplicationLocales().toLanguageTags().substringBefore('-')
    Text(stringResource(R.string.language), style = MaterialTheme.typography.titleLarge)
    val options = listOf("" to stringResource(R.string.language_system), "hi" to "हिन्दी", "en" to "English")
    options.forEach { (tag, label) ->
        val select = {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectable(selected = current == tag, role = Role.RadioButton, onClick = select),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RadioButton(selected = current == tag, onClick = null)
            Text(label)
        }
    }
}
