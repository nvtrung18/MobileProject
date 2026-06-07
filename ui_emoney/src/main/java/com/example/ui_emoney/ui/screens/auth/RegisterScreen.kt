package com.example.ui_emoney.ui.screens.auth

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui_emoney.ui.components.*
import com.example.ui_emoney.ui.theme.*
import com.example.ui_emoney.utils.L
import com.example.ui_emoney.utils.ValidationUtils

/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/auth/RegisterScreen.kt
 *
 * Màn hình đăng ký 3 bước theo hệ thống EMoney Design System:
 * Bước 1: Thông tin cá nhân (Họ, Tên, Ngày sinh)
 * Bước 2: Thông tin liên hệ (Email, Số điện thoại)
 * Bước 3: Bảo mật (Mật khẩu, Xác nhận mật khẩu + Checklist thời gian thực)
 */
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    viewModel: RegisterViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentStep by remember { mutableStateOf(1) }

    // Step 1: Personal Info
    var firstName  by remember { mutableStateOf("") }
    var lastName   by remember { mutableStateOf("") }
    var birthday   by remember { mutableStateOf("") }

    // Step 2: Contact Info
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    // Step 3: Security
    var password        by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val errStep1 = L.s("err_step1")
    val errStep2 = L.s("err_step2")
    val errPasswordMismatch = L.s("err_password_mismatch")
    val errPasswordWeak = L.s("err_password_weak")

    val isLoading = uiState is RegisterUiState.Loading

    // Navigate on success
    LaunchedEffect(uiState) {
        when (val s = uiState) {
            is RegisterUiState.Success -> {
                viewModel.resetState()
                onRegisterSuccess()
            }
            is RegisterUiState.Error -> {
                errorMessage = s.message
                viewModel.resetState()
            }
            else -> {}
        }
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
            Spacer(Modifier.height(52.dp))

            // ── Step Indicator Bar ────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back Button (Square 40x40dp, border, rounded 12dp)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .border(
                            width = 1.5.dp,
                            color = MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            if (currentStep > 1) {
                                currentStep--
                                errorMessage = null
                            } else {
                                onNavigateToLogin()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(Modifier.width(16.dp))

                // 3 Circles connected by 2dp lines
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    StepCircle(step = 1, currentStep = currentStep)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(if (currentStep > 1) Color(0xFF4ECDC4) else MaterialTheme.colorScheme.outline)
                    )

                    StepCircle(step = 2, currentStep = currentStep)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(if (currentStep > 2) Color(0xFF4ECDC4) else MaterialTheme.colorScheme.outline)
                    )

                    StepCircle(step = 3, currentStep = currentStep)
                }
            }

            Spacer(Modifier.height(32.dp))

            // ── Header Title & Subtitle ──────────────────────────────
            Text(
                text = L.s("register"),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = when (currentStep) {
                    1 -> L.s("personal_info")
                    2 -> L.s("contact_info")
                    else -> L.s("security_info")
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Spacer(Modifier.height(32.dp))

            // ── Step Content ──────────────────────────────────────────
            AnimatedContent(
                targetState = currentStep,
                label = "stepAnimation",
                transitionSpec = {
                    if (targetState > initialState) {
                        slideInHorizontally { it } + fadeIn() togetherWith
                                slideOutHorizontally { -it } + fadeOut()
                    } else {
                        slideInHorizontally { -it } + fadeIn() togetherWith
                                slideOutHorizontally { it } + fadeOut()
                    }
                }
            ) { step ->
                when (step) {
                    1 -> Step1Content(
                        firstName = firstName, onFirstNameChange = { firstName = it; errorMessage = null },
                        lastName = lastName, onLastNameChange = { lastName = it; errorMessage = null },
                        birthday = birthday, onBirthdayChange = { birthday = it; errorMessage = null }
                    )

                    2 -> Step2Content(
                        email = email, onEmailChange = { email = it; errorMessage = null },
                        phone = phone, onPhoneChange = { phone = it; errorMessage = null }
                    )

                    3 -> Step3Content(
                        password = password, onPasswordChange = { password = it; errorMessage = null },
                        confirmPassword = confirmPassword, onConfirmPasswordChange = { confirmPassword = it; errorMessage = null }
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            val isStep1Valid = firstName.isNotBlank() && lastName.isNotBlank() && ValidationUtils.isValidDate(birthday.replace("/", ""))
            val isStep2Valid = ValidationUtils.isValidEmail(email) && ValidationUtils.isValidPhone(phone)
            val isStep3Valid = ValidationUtils.isStrongPassword(password) && password == confirmPassword

            // ── Error Message Banner ──────────────────────────────────
            errorMessage?.let { err ->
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
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = Expense,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(err, style = MaterialTheme.typography.bodySmall.copy(color = Expense))
                }
                Spacer(Modifier.height(16.dp))
            }

            // ── Navigation Buttons ────────────────────────────────────
            if (currentStep < 3) {
                PrimaryButton(
                    text = L.s("continue_btn"),
                    onClick = {
                        when(currentStep) {
                            1 -> if (isStep1Valid) {
                                errorMessage = null
                                currentStep++
                            } else {
                                errorMessage = errStep1
                            }
                            2 -> if (isStep2Valid) {
                                errorMessage = null
                                currentStep++
                            } else {
                                errorMessage = errStep2
                            }
                        }
                    }
                )
            } else {
                PrimaryButton(
                    text = L.s("finish_register"),
                    onClick = {
                        if (isStep3Valid) {
                            errorMessage = null
                            val fullName = "$lastName $firstName".trim()
                            viewModel.register(email, password, fullName.ifEmpty { null })
                        } else {
                            errorMessage = if (password != confirmPassword) errPasswordMismatch else errPasswordWeak
                        }
                    },
                    isLoading = isLoading
                )
            }

            Spacer(Modifier.height(24.dp))

            // ── Already have an account? ──────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = L.s("already_account"),
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                TextButton(onClick = onNavigateToLogin, contentPadding = PaddingValues(0.dp)) {
                    Text(
                        text = L.s("login_now"),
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

@Composable
private fun StepCircle(step: Int, currentStep: Int) {
    val isCompleted = step < currentStep
    val isActive = step == currentStep
    val isUpcoming = step > currentStep

    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(
                when {
                    isCompleted -> Color(0xFF4ECDC4)
                    isActive -> Color(0xFF8B7FE8)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            )
            .then(
                if (isUpcoming) {
                    Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isCompleted) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        } else {
            Text(
                text = step.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Step1Content(
    firstName: String, onFirstNameChange: (String) -> Unit,
    lastName: String, onLastNameChange: (String) -> Unit,
    birthday: String, onBirthdayChange: (String) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val dpState = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dpState.selectedDateMillis?.let {
                        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.US)
                        onBirthdayChange(sdf.format(java.util.Date(it)))
                    }
                    showDatePicker = false
                }) { Text(L.s("date_confirm")) }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text(L.s("date_cancel")) } }
        ) {
            DatePicker(state = dpState)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EMoneyTextField(
                value = lastName,
                onValueChange = onLastNameChange,
                label = L.s("last_name"),
                placeholder = L.s("last_name_hint"),
                leadingIcon = Icons.Default.Person,
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )
            EMoneyTextField(
                value = firstName,
                onValueChange = onFirstNameChange,
                label = L.s("first_name"),
                placeholder = L.s("first_name_hint"),
                leadingIcon = Icons.Default.Person,
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )
        }
        EMoneyTextField(
            value = birthday,
            onValueChange = { },
            label = L.s("birthday"),
            placeholder = L.s("birthday_hint"),
            leadingIcon = Icons.Default.CalendarMonth,
            readOnly = true,
            onClick = { showDatePicker = true }
        )
    }
}

@Composable
private fun Step2Content(
    email: String, onEmailChange: (String) -> Unit,
    phone: String, onPhoneChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        EMoneyTextField(
            value = email,
            onValueChange = onEmailChange,
            label = L.s("email"),
            placeholder = "example@gmail.com",
            leadingIcon = Icons.Default.Email,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
        )
        EMoneyTextField(
            value = phone,
            onValueChange = { if (it.length <= 10) onPhoneChange(it) },
            label = L.s("phone"),
            placeholder = L.s("phone_hint"),
            leadingIcon = Icons.Default.Phone,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Done
            )
        )
    }
}

@Composable
private fun Step3Content(
    password: String, onPasswordChange: (String) -> Unit,
    confirmPassword: String, onConfirmPasswordChange: (String) -> Unit
) {
    val passwordsMatch = password == confirmPassword || confirmPassword.isEmpty()
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        EMoneyTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = L.s("password"),
            placeholder = L.s("password_hint"),
            leadingIcon = Icons.Default.Lock,
            isPassword = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            )
        )
        EMoneyTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = L.s("confirm_password"),
            placeholder = L.s("confirm_password_hint"),
            leadingIcon = Icons.Default.Lock,
            isPassword = true,
            isError = !passwordsMatch,
            errorMessage = L.s("err_password_mismatch"),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            )
        )

        Spacer(Modifier.height(4.dp))

        PasswordChecklist(password = password)
    }
}

@Composable
private fun PasswordChecklist(password: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PasswordRule(text = L.s("pw_rule_length"), met = password.length >= 8)
        PasswordRule(text = L.s("pw_rule_upper"), met = password.any { it.isUpperCase() })
        PasswordRule(text = L.s("pw_rule_special"), met = password.any { !it.isLetterOrDigit() })
        PasswordRule(text = L.s("pw_rule_digit"), met = password.any { it.isDigit() })
    }
}

@Composable
private fun PasswordRule(text: String, met: Boolean) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(if (met) Color(0xFF4ECDC4) else Color.Transparent)
                .then(
                    if (!met) Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape) else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            if (met) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                color = if (met) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}
