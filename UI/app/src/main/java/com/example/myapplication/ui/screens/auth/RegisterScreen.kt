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

    Box(modifier = Modifier.fillMaxSize()) {
        // Header gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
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
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = "Đăng ký",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(Modifier.height(40.dp))

            // Form card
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
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Đăng ký".tr,
                                style = MaterialTheme.typography.headlineMedium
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

                    if (currentStep < 3) {
                        PrimaryButton(text = "Tiếp tục", onClick = { currentStep++ })
                    } else {
                        // Error snackbar
                        errorMessage?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall.copy(color = Expense))
                        }
                        PrimaryButton(
                            text = "Đăng ký".tr,
                            onClick = {
                                if (password == confirmPassword && password.length >= 6) {
                                    val fullName = "$firstName $lastName".trim()
                                    viewModel.register(email, password, fullName.ifEmpty { null })
                                } else {
                                    errorMessage = "Mật khẩu không khớp hoặc quá ngắn"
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
                            text = "Đã có tài khoản? ".tr,
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        TextButton(onClick = onNavigateToLogin, contentPadding = PaddingValues(0.dp)) {
                            Text(
                                text = "Đăng nhập".tr,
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

@Composable
private fun StepIndicator(currentStep: Int, totalSteps: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(totalSteps) { index ->
            val step = index + 1
            Box(
                modifier = Modifier
                    .size(if (step == currentStep) 28.dp else 24.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            step < currentStep -> Income
                            step == currentStep -> Primary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (step < currentStep) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                } else {
                    Text(
                        text = "$step",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (step == currentStep) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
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
                placeholder = "Tên".tr,
                leadingIcon = Icons.Default.Person,
                modifier = Modifier.weight(1f)
            )
            AppTextField(
                value = lastName,
                onValueChange = onLastNameChange,
                placeholder = "Họ".tr,
                modifier = Modifier.weight(1f)
            )
        }
        AppTextField(
            value = birthday,
            onValueChange = onBirthdayChange,
            placeholder = "Ngày sinh (VD: 01/01/2000)".tr,
            leadingIcon = Icons.Default.CalendarMonth,
            keyboardType = KeyboardType.Number
        )
        AppTextField(
            value = occupation,
            onValueChange = onOccupationChange,
            placeholder = "Nghề nghiệp".tr,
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
            placeholder = "Email".tr,
            leadingIcon = Icons.Default.Email,
            keyboardType = KeyboardType.Email
        )
        AppTextField(
            value = phone,
            onValueChange = { if (it.length <= 10) onPhoneChange(it) },
            placeholder = "Số điện thoại (10 số, bắt đầu bằng 0)".tr,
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
            placeholder = "Mật khẩu".tr,
            leadingIcon = Icons.Default.Lock,
            isPassword = true
        )
        AppTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            placeholder = "Nhập lại mật khẩu".tr,
            leadingIcon = Icons.Default.Lock,
            isPassword = true,
            imeAction = ImeAction.Done,
            isError = !passwordsMatch,
            errorMessage = "Mật khẩu không khớp"
        )
        // Password requirements
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PasswordRule(text = "Ít nhất 8 ký tự".tr, met = password.length >= 8)
            PasswordRule(text = "Có ít nhất 1 chữ hoa".tr, met = password.any { it.isUpperCase() })
            PasswordRule(text = "Có ít nhất 1 ký tự đặc biệt".tr, met = password.any { !it.isLetterOrDigit() })
            PasswordRule(text = "Có ít nhất 1 chữ số".tr, met = password.any { it.isDigit() })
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
            tint = if (met) Income else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (met) Income else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}