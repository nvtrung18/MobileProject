package com.example.myapplication.ui.screens.auth

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import androidx.compose.material3.MaterialTheme

/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/auth/LoginScreen.kt
 *
 * Màn hình đăng nhập người dùng.
 * Nhập: email + mật khẩu
 * Điều hướng: Dashboard (đăng nhập thành công) | RegisterScreen
 */
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit = {},
    onNavigateToRegister: () -> Unit = {},
    viewModel: LoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var email         by remember { mutableStateOf("") }
    var password      by remember { mutableStateOf("") }
    var emailError    by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var apiError      by remember { mutableStateOf<String?>(null) }

    val isLoading = uiState is LoginUiState.Loading

    // Navigate on success, show error on failure
    LaunchedEffect(uiState) {
        when (val s = uiState) {
            is LoginUiState.Success -> { viewModel.resetState(); onLoginSuccess() }
            is LoginUiState.Error   -> { apiError = s.message; viewModel.resetState() }
            else -> {}
        }
    }

    fun validate(): Boolean {
        var valid = true
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError = "Email không đúng định dạng"; valid = false
        } else emailError = ""
        if (password.length < 6) {
            passwordError = "Mật khẩu phải có ít nhất 6 ký tự"; valid = false
        } else passwordError = ""
        return valid
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Gradient background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Primary, PrimaryLight)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(60.dp))

            // Logo + App name
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = "Logo",
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Chi Tiêu Thông Minh".tr,
                style = MaterialTheme.typography.displaySmall.copy(
                    color = Color.White,
                    letterSpacing = (-0.5).sp
                )
            )
            Text(
                text = "Quản lý tài chính cá nhân".tr,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.8f)
                )
            )

            Spacer(Modifier.height(40.dp))

            // Card form
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        text = "Đăng nhập".tr,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Nhập email và mật khẩu".tr,
                        style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )

                    Spacer(Modifier.height(4.dp))

                    AppTextField(
                        value = email,
                        onValueChange = { email = it; emailError = "" },
                        placeholder = "Email".tr,
                        leadingIcon = Icons.Outlined.Email,
                        keyboardType = KeyboardType.Email,
                        isError = emailError.isNotEmpty(),
                        errorMessage = emailError
                    )

                    AppTextField(
                        value = password,
                        onValueChange = { password = it; passwordError = "" },
                        placeholder = "Mật khẩu".tr,
                        leadingIcon = Icons.Default.Lock,
                        isPassword = true,
                        imeAction = ImeAction.Done,
                        isError = passwordError.isNotEmpty(),
                        errorMessage = passwordError
                    )

                    Spacer(Modifier.height(4.dp))

                    // API error banner
                    apiError?.let { err ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Expense.copy(alpha = 0.1f))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Expense, modifier = Modifier.size(18.dp))
                            Text(err, style = MaterialTheme.typography.bodySmall.copy(color = Expense))
                        }
                    }

                    PrimaryButton(
                        text = "Đăng nhập".tr,
                        onClick = {
                            apiError = null
                            if (validate()) viewModel.login(email, password)
                        },
                        isLoading = isLoading
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Chưa có tài khoản? ".tr,
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        TextButton(onClick = onNavigateToRegister, contentPadding = PaddingValues(0.dp)) {
                            Text(
                                text = "Đăng ký ngay".tr,
                                style = MaterialTheme.typography.labelLarge,
                                color = Primary
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
        }

        LoadingOverlay(isVisible = isLoading)
    }
}