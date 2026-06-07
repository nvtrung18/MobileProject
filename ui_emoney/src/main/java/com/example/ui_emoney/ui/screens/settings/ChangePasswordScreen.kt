package com.example.ui_emoney.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui_emoney.ui.components.PrimaryButton
import com.example.ui_emoney.ui.components.AppTopBar
import com.example.ui_emoney.utils.L

@Composable
fun ChangePasswordScreen(
    onBack: () -> Unit = {},
    viewModel: SettingsViewModel = viewModel()
) {
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    
    var oldVisible by remember { mutableStateOf(false) }
    var newVisible by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { AppTopBar(title = L.s("change_password"), onBackClick = onBack) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PasswordField(
                value = oldPassword,
                onValueChange = { oldPassword = it },
                label = L.s("change_pw_current"),
                visible = oldVisible,
                onToggleVisibility = { oldVisible = !oldVisible }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)

            PasswordField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = L.s("change_pw_new"),
                visible = newVisible,
                onToggleVisibility = { newVisible = !newVisible }
            )

            PasswordField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = L.s("change_pw_confirm"),
                visible = newVisible,
                onToggleVisibility = { newVisible = !newVisible }
            )

            Spacer(Modifier.weight(1f))

            PrimaryButton(
                text = L.s("change_pw_update"),
                onClick = { 
                    viewModel.changePassword(oldPassword, newPassword)
                    onBack() 
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = newPassword.isNotEmpty() && newPassword == confirmPassword
            )
        }
    }
}


@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = onToggleVisibility) {
                Icon(
                    imageVector = if (visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = null
                )
            }
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )
}
