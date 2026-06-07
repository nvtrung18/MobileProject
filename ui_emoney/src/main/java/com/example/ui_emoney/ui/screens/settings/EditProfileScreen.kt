package com.example.ui_emoney.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui_emoney.ui.components.PrimaryButton
import com.example.ui_emoney.ui.components.AppTopBar
import com.example.ui_emoney.utils.L

@Composable
fun EditProfileScreen(
    onBack: () -> Unit = {},
    viewModel: SettingsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    var name by remember(uiState.fullName) { mutableStateOf(uiState.fullName) }
    var email by remember(uiState.email) { mutableStateOf(uiState.email) }
    var threshold by remember(uiState.budgetThreshold) { mutableStateOf(uiState.budgetThreshold.toFloat()) }

    Scaffold(
        topBar = { AppTopBar(title = L.s("edit_profile"), onBackClick = onBack) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(L.s("full_name")) },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(L.s("email")) },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = false // Usually email isn't changeable easily
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "${L.s("budget_warning_threshold")}: ${threshold.toInt()}%",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = L.s("budget_warning_desc"),
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )

            Slider(
                value = threshold,
                onValueChange = { threshold = it },
                valueRange = 50f..100f,
                steps = 9,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.weight(1f))

            PrimaryButton(
                text = L.s("save_changes"),
                onClick = { 
                    viewModel.updateProfile(name, threshold.toInt())
                    onBack() 
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

