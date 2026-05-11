package com.example.myapplication.ui.screens.auth

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.components.DateVisualTransformation
import com.example.myapplication.ui.theme.*
import com.example.myapplication.utils.ValidationUtils

/**
 * FILE: app/src/main/java/com/example/myapplication/ui/screens/auth/RegisterScreen.kt
 *
 * Màn hình đăng ký 3 bước:
 * Bước 1: Thông tin cá nhân (tên, ngày sinh, nghề nghiệp)
 * Bước 2: Thông tin liên hệ (email, số điện thoại)
 * Bước 3: Bảo mật (mật khẩu, xác nhận mật khẩu)
 * API: POST /api/User/Create
 */
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    viewModel: RegisterViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentStep by remember { mutableStateOf(1) }

    // Step 1
    var firstName  by remember { mutableStateOf("") }
    var lastName   by remember { mutableStateOf("") }
    var birthday   by remember { mutableStateOf("") }
    var occupation by remember { mutableStateOf("") }

    // Step 2
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    // Step 3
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

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Header gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primaryContainer
                        )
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
            Spacer(Modifier.height(52.dp))

            // Back button + icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    if (currentStep > 1) currentStep-- else onNavigateToLogin()
                }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = Color.White
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = "Đăng ký",
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(Modifier.height(30.dp))

            // Form card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Đăng ký",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = when (currentStep) {
                                    1 -> "Thông tin cá nhân"
                                    2 -> "Thông tin liên hệ"
                                    else -> "Bảo mật tài khoản"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                        // Step indicators
                        StepIndicator(currentStep = currentStep, totalSteps = 3)
                    }

                    Spacer(Modifier.height(4.dp))

                    // Step content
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
                                firstName = firstName, onFirstNameChange = { firstName = it },
                                lastName = lastName, onLastNameChange = { lastName = it },
                                birthday = birthday, onBirthdayChange = { birthday = it },
                                occupation = occupation, onOccupationChange = { occupation = it }
                            )

                            2 -> Step2Content(
                                email = email, onEmailChange = { email = it },
                                phone = phone, onPhoneChange = { phone = it }
                            )

                            3 -> Step3Content(
                                password = password, onPasswordChange = { password = it },
                                confirmPassword = confirmPassword, onConfirmPasswordChange = { confirmPassword = it }
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))

                    val isStep1Valid = firstName.isNotBlank() && lastName.isNotBlank() && ValidationUtils.isValidDate(birthday)
                    val isStep2Valid = ValidationUtils.isValidEmail(email) && ValidationUtils.isValidPhone(phone)
                    val isStep3Valid = ValidationUtils.isStrongPassword(password) && password == confirmPassword

                    // Error message display for all steps
                    errorMessage?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall.copy(color = Expense))
                    }

                    if (currentStep < 3) {
                        PrimaryButton(
                            text = "Tiếp tục",
                            onClick = { 
                                when(currentStep) {
                                    1 -> if (isStep1Valid) {
                                        errorMessage = null
                                        currentStep++
                                    } else {
                                        errorMessage = "Vui lòng nhập đúng thông tin và định dạng ngày sinh"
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
                                    val fullName = "$firstName $lastName".trim()
                                    viewModel.register(email, password, fullName.ifEmpty { null })
                                } else {
                                    errorMessage = if (password != confirmPassword) "Mật khẩu không khớp" else "Mật khẩu chưa đủ mạnh"
                                }
                            },
                            isLoading = isLoading
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Đã có tài khoản? ",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        TextButton(onClick = onNavigateToLogin, contentPadding = PaddingValues(0.dp)) {
                            Text(
                                text = "Đăng nhập ngay",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(40.dp))
        }

        LoadingOverlay(isVisible = isLoading)
    }
}

@Composable
private fun StepIndicator(currentStep: Int, totalSteps: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(totalSteps) { index ->
            val step = index + 1
            val isActive = step == currentStep
            val isCompleted = step < currentStep
            
            Box(
                modifier = Modifier
                    .size(if (isActive) 30.dp else 24.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCompleted -> Income
                            isActive -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceVariant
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
                        text = "$step",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                        )
                    )
                }
            }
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
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppTextField(
                value = firstName,
                onValueChange = onFirstNameChange,
                placeholder = "Tên",
                leadingIcon = Icons.Default.Person,
                modifier = Modifier.weight(1f)
            )
            AppTextField(
                value = lastName,
                onValueChange = onLastNameChange,
                placeholder = "Họ",
                modifier = Modifier.weight(1f)
            )
        }
        AppTextField(
            value = birthday,
            onValueChange = { if (it.length <= 8) onBirthdayChange(it) },
            placeholder = "Ngày sinh (VD: 01/01/2000)",
            leadingIcon = Icons.Default.CalendarMonth,
            keyboardType = KeyboardType.Number,
            visualTransformation = DateVisualTransformation()
        )
        AppTextField(
            value = occupation,
            onValueChange = onOccupationChange,
            placeholder = "Nghề nghiệp",
            leadingIcon = Icons.Default.Work,
            imeAction = ImeAction.Done
        )
    }
}

@Composable
private fun Step2Content(
    email: String, onEmailChange: (String) -> Unit,
    phone: String, onPhoneChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AppTextField(
            value = email,
            onValueChange = onEmailChange,
            placeholder = "Email",
            leadingIcon = Icons.Default.Email,
            keyboardType = KeyboardType.Email
        )
        AppTextField(
            value = phone,
            onValueChange = { if (it.length <= 10) onPhoneChange(it) },
            placeholder = "Số điện thoại (10 số)",
            leadingIcon = Icons.Default.Phone,
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Done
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
        AppTextField(
            value = password,
            onValueChange = onPasswordChange,
            placeholder = "Mật khẩu",
            leadingIcon = Icons.Default.Lock,
            isPassword = true
        )
        AppTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            placeholder = "Nhập lại mật khẩu",
            leadingIcon = Icons.Default.Lock,
            isPassword = true,
            imeAction = ImeAction.Done,
            isError = !passwordsMatch,
            errorMessage = "Mật khẩu không khớp"
        )
        // Password requirements
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(horizontal = 4.dp)) {
            PasswordRule(text = "Ít nhất 8 ký tự", met = password.length >= 8)
            PasswordRule(text = "Có ít nhất 1 chữ hoa", met = password.any { it.isUpperCase() })
            PasswordRule(text = "Có ít nhất 1 ký tự đặc biệt", met = password.any { !it.isLetterOrDigit() })
            PasswordRule(text = "Có ít nhất 1 chữ số", met = password.any { it.isDigit() })
        }
    }
}

@Composable
private fun PasswordRule(text: String, met: Boolean) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (met) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (met) Income else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f),
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (met) Income else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
