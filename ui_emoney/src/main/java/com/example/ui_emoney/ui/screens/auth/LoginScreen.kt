package com.example.ui_emoney.ui.screens.auth

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui_emoney.ui.components.EMoneyTextField
import com.example.ui_emoney.ui.components.LoadingOverlay
import com.example.ui_emoney.ui.components.PrimaryButton
import com.example.ui_emoney.ui.theme.*
import com.example.ui_emoney.utils.ValidationUtils
import com.example.ui_emoney.utils.L

/**
 * FILE: app/src/main/java/com/example/ui_emoney/ui/screens/auth/LoginScreen.kt
 *
 * Màn hình đăng nhập người dùng.
 * Nhập: email + mật khẩu
 * Điều hướng: Dashboard (đăng nhập thành công) | RegisterScreen
 *
 * UI theo EMoney Design System:
 * - Header: gradient logo 44x44dp + "EMoney" text, paddingTop 64dp
 * - Welcome title 32.sp Bold
 * - EMoneyTextField cho cả email và password
 * - PrimaryButton với shadow effect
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

    val isVi = L.isVi()
    fun validate(): Boolean {
        var valid = true
        if (!ValidationUtils.isValidEmail(email)) {
            emailError = if (isVi) "Email không đúng định dạng" else "Invalid email format"; valid = false
        } else emailError = ""
        if (password.length < 8) {
            passwordError = if (isVi) "Mật khẩu phải ít nhất 8 ký tự" else "Password must be at least 8 chars"; valid = false
        } else passwordError = ""
        return valid
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LoadingOverlay(isVisible = isLoading)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(Modifier.height(64.dp))

            // ── Brand Header ──────────────────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Gradient logo box 44x44dp
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Primary, Accent)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Rounded.AccountBalanceWallet,
                        contentDescription = "EMoney Logo",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Brand name
                Text(
                    text = "EMoney",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
            }

            Spacer(Modifier.height(40.dp))

            // ── Welcome Title ─────────────────────────────────────────
            Text(
                text = L.s("app_motto"),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = L.s("login_subtitle"),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Spacer(Modifier.height(40.dp))

            // ── Form Fields ───────────────────────────────────────────
            // Email field
            EMoneyTextField(
                value = email,
                onValueChange = { email = it; emailError = "" },
                label = if (isVi) "Email" else "Email",
                placeholder = "example@gmail.com",
                leadingIcon = Icons.Outlined.Email,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                isError = emailError.isNotEmpty(),
                errorMessage = emailError
            )

            Spacer(Modifier.height(20.dp))

            // Password field
            EMoneyTextField(
                value = password,
                onValueChange = { password = it; passwordError = "" },
                label = if (isVi) "Mật khẩu" else "Password",
                placeholder = if (isVi) "Nhập mật khẩu" else "Enter your password",
                leadingIcon = Icons.Default.Lock,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                isPassword = true,
                isError = passwordError.isNotEmpty(),
                errorMessage = passwordError
            )

            Spacer(Modifier.height(12.dp))

            // ── API Error Banner ──────────────────────────────────────
            apiError?.let { err ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Expense.copy(alpha = 0.08f))
                        .border(
                            width = 1.dp,
                            color = Expense.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = Expense,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(err, style = MaterialTheme.typography.bodySmall.copy(color = Expense))
                }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(8.dp))

            // ── Login Button ──────────────────────────────────────────
            PrimaryButton(
                text = L.s("login"),
                onClick = {
                    apiError = null
                    if (validate()) viewModel.login(email, password)
                },
                isLoading = isLoading
            )

            Spacer(Modifier.height(24.dp))

            // ── Navigate to Register ──────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = L.s("no_account"),
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                TextButton(onClick = onNavigateToRegister, contentPadding = PaddingValues(0.dp)) {
                    Text(
                        text = L.s("register_now"),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Primary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}