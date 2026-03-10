// File: app/src/main/java/com/invent/ui/settings/SettingsScreen.kt
package com.invent.ui.settings

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.invent.repository.ThemePreference

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {

    val savedIpAddress by viewModel.ipAddress.collectAsStateWithLifecycle()
    var currentIpInput by remember(savedIpAddress) { mutableStateOf(savedIpAddress) }

    val themePreference by viewModel.themePreference.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                "Configure ESP32 IP Address",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = currentIpInput,
                onValueChange = { currentIpInput = it },
                label = { Text("ESP32 IP Address") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    viewModel.saveIpAddress(currentIpInput)
                    Toast.makeText(
                        context,
                        "IP Address Saved!",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            Text(
                "Appearance",
                style = MaterialTheme.typography.titleLarge
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                ThemeToggleButton(
                    text = "Light",
                    selected = themePreference == ThemePreference.LIGHT,
                    onClick = {
                        viewModel.saveThemePreference(ThemePreference.LIGHT)
                    }
                )

                ThemeToggleButton(
                    text = "Dark",
                    selected = themePreference == ThemePreference.DARK,
                    onClick = {
                        viewModel.saveThemePreference(ThemePreference.DARK)
                    }
                )

                ThemeToggleButton(
                    text = "System",
                    selected = themePreference == ThemePreference.SYSTEM,
                    onClick = {
                        viewModel.saveThemePreference(ThemePreference.SYSTEM)
                    }
                )
            }
        }
    }
}

@Composable
fun RowScope.ThemeToggleButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    val colors = if (selected) {
        ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    } else {
        ButtonDefaults.outlinedButtonColors()
    }

    OutlinedButton(
        onClick = onClick,
        colors = colors,
        modifier = Modifier.weight(1f)
    ) {
        Text(text)
    }
}
