package com.example.myapplication.ui.screens.auth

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import com.example.myapplication.utils.ValidationUtils

/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/auth/RegisterScreen.kt
 *
 * Màn hình đăng ký 3 bước theo hệ thống EMoney Design System:
 * Bước 1: Thông tin cá nhân (Họ, Tên, Ngày sinh, Nghề nghiệp)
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
    var occupation by remember { mutableStateOf("") }

    // Step 2: Contact Info
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    // Step 3: Security
    var password        by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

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

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA))) {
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
                            color = Color(0xFFE5E7EB),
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
                        tint = Color(0xFF111827),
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
                            .background(if (currentStep > 1) Color(0xFF4ECDC4) else Color(0xFFE5E7EB))
                    )

                    StepCircle(step = 2, currentStep = currentStep)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(if (currentStep > 2) Color(0xFF4ECDC4) else Color(0xFFE5E7EB))
                    )

                    StepCircle(step = 3, currentStep = currentStep)
                }
            }

            Spacer(Modifier.height(32.dp))

            // ── Header Title & Subtitle ──────────────────────────────
            Text(
                text = "Đăng ký",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                    color = Color(0xFF111827)
                )
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = when (currentStep) {
                    1 -> "Thông tin cá nhân"
                    2 -> "Thông tin liên hệ"
                    else -> "Bảo mật tài khoản"
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    color = Color(0xFF6B7280)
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
                        birthday = birthday, onBirthdayChange = { birthday = it; errorMessage = null },
                        occupation = occupation, onOccupationChange = { occupation = it; errorMessage = null }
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
                    text = "Tiếp tục",
                    onClick = { 
                        when(currentStep) {
                            1 -> if (isStep1Valid) {
                                errorMessage = null
                                currentStep++
                            } else {
                                errorMessage = "Vui lòng nhập đầy đủ họ tên và đúng định dạng ngày sinh"
                            }
                            2 -> if (isStep2Valid) {
                                errorMessage = null
                                currentStep++
                            } else {
                                errorMessage = "Vui lòng nhập đúng email và số điện thoại (10 số)"
                            }
                        }
                    }
                )
            } else {
                PrimaryButton(
                    text = "Hoàn tất đăng ký",
                    onClick = {
                        if (isStep3Valid) {
                            errorMessage = null
                            val fullName = "$lastName $firstName".trim()
                            viewModel.register(email, password, fullName.ifEmpty { null })
                        } else {
                            errorMessage = if (password != confirmPassword) "Mật khẩu không khớp" else "Mật khẩu chưa đủ mạnh"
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
                    text = "Đã có tài khoản? ",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF6B7280))
                )
                TextButton(onClick = onNavigateToLogin, contentPadding = PaddingValues(0.dp)) {
                    Text(
                        text = "Đăng nhập ngay",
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
                    else -> Color(0xFFF3F4F6)
                }
            )
            .then(
                if (isUpcoming) {
                    Modifier.border(1.5.dp, Color(0xFFE5E7EB), CircleShape)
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
                    color = if (isActive) Color.White else Color(0xFF9CA3AF),
                    fontSize = 14.sp
                )
            )
        }
    }
}

@Composable
private fun Step1Content(
    firstName: String, onFirstNameChange: (String) -> Unit,
    lastName: String, onLastNameChange: (String) -> Unit,
    birthday: String, onBirthdayChange: (String) -> Unit,
    occupation: String, onOccupationChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EMoneyTextField(
                value = lastName,
                onValueChange = onLastNameChange,
                label = "Họ",
                placeholder = "Nhập họ",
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
                label = "Tên",
                placeholder = "Nhập tên",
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
            onValueChange = { input ->
                val clean = input.filter { it.isDigit() }
                val formatted = buildString {
                    for (i in clean.indices) {
                        append(clean[i])
                        if (i == 1 && clean.length > 2) {
                            append('/')
                        }
                        if (i == 3 && clean.length > 4) {
                            append('/')
                        }
                        if (length >= 10) break
                    }
                }
                onBirthdayChange(formatted.take(10))
            },
            label = "Ngày sinh",
            placeholder = "Ngày/Tháng/Năm (VD: 01/01/2000)",
            leadingIcon = Icons.Default.CalendarMonth,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            )
        )
        EMoneyTextField(
            value = occupation,
            onValueChange = onOccupationChange,
            label = "Nghề nghiệp",
            placeholder = "Sinh viên, nhân viên văn phòng...",
            leadingIcon = Icons.Default.Work,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            )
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
            label = "Email",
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
            label = "Số điện thoại",
            placeholder = "0912 345 678",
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
            label = "Mật khẩu",
            placeholder = "Nhập mật khẩu",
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
            label = "Xác nhận mật khẩu",
            placeholder = "Nhập lại mật khẩu",
            leadingIcon = Icons.Default.Lock,
            isPassword = true,
            isError = !passwordsMatch,
            errorMessage = "Mật khẩu không khớp",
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
            .background(Color(0xFFF9F8FF))
            .border(1.5.dp, Color(0xFFEDE9FD), RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PasswordRule(text = "Ít nhất 8 ký tự", met = password.length >= 8)
        PasswordRule(text = "Có ít nhất 1 chữ hoa", met = password.any { it.isUpperCase() })
        PasswordRule(text = "Có ít nhất 1 ký tự đặc biệt", met = password.any { !it.isLetterOrDigit() })
        PasswordRule(text = "Có ít nhất 1 chữ số", met = password.any { it.isDigit() })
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
                    if (!met) Modifier.border(1.5.dp, Color(0xFFD1D5DB), CircleShape) else Modifier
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
                color = if (met) Color(0xFF111827) else Color(0xFF6B7280)
            )
        )
    }
}
