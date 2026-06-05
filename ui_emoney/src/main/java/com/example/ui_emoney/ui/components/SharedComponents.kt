package com.example.ui_emoney.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.example.ui_emoney.data.network.model.TransactionResponse
import com.example.ui_emoney.ui.theme.*
import com.example.ui_emoney.utils.L
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// ─── DATE VISUAL TRANSFORMATION ──────────────────────────────────────────────
class DateVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        // DD/MM/YYYY
        val trimmed = if (text.text.length >= 8) text.text.substring(0..7) else text.text
        var out = ""
        for (i in trimmed.indices) {
            out += trimmed[i]
            if (i == 1 || i == 3) out += "/"
        }

        val dateOffsetTranslator = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 1) return offset
                if (offset <= 3) return offset + 1
                if (offset <= 8) return offset + 2
                return 10
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 2) return offset
                if (offset <= 5) return offset - 1
                if (offset <= 10) return offset - 2
                return 8
            }
        }

        return TransformedText(AnnotatedString(out), dateOffsetTranslator)
    }
}

// ─── PRIMARY BUTTON ───────────────────────────────────────────────────────────
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 2.dp
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

// ─── OUTLINE BUTTON ──────────────────────────────────────────────────────────
@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    icon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, color),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = color
        )
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 16.sp
            )
        )
    }
}

// ─── APP TEXT FIELD ────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    isPassword: Boolean = false,
    isError: Boolean = false,
    errorMessage: String = "",
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            },
            leadingIcon = if (leadingIcon != null) {
                {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (value.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else null,
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff
                            else Icons.Filled.Visibility,
                            contentDescription = if (passwordVisible) L.s("password") else L.s("password"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else trailingIcon,
            visualTransformation = if (isPassword && !passwordVisible)
                PasswordVisualTransformation() else visualTransformation,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
                imeAction = imeAction
            ),
            isError = isError,
            singleLine = singleLine,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                errorBorderColor = Expense,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        )
        AnimatedVisibility(visible = isError && errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = Expense,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

// ─── CARD CONTAINER ───────────────────────────────────────────────────────────
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
    } else {
        modifier
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
    }

    Column(
        modifier = cardModifier.padding(16.dp),
        content = content
    )
}

// ─── SECTION HEADER ───────────────────────────────────────────────────────────
@Composable
fun SectionHeader(
    title: String,
    actionText: String = "",
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(color = MaterialTheme.colorScheme.onSurface)
        )
        if (actionText.isNotEmpty() && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// ─── AMOUNT DISPLAY ───────────────────────────────────────────────────────────
@Composable
fun AmountText(
    amount: Long,
    isExpense: Boolean = true,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleLarge,
    showSign: Boolean = true
) {
    val color = if (isExpense) Expense else Income
    val sign = when {
        !showSign -> ""
        isExpense -> "-"
        else -> "+"
    }
    
    val settingsStore = remember { com.example.ui_emoney.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")
    
    Text(
        text = "$sign${formatAmountFull(amount, currency)}",
        style = style.copy(
            color = color,
            fontWeight = FontWeight.SemiBold
        )
    )
}

// ─── CATEGORY CHIP ─────────────────────────────────────────────────────────────
@Composable
fun CategoryChip(
    category: CategoryInfo,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) category.color else category.color.copy(alpha = 0.12f)
    val textColor = if (isSelected) Color.White else category.color

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = category.name,
                style = MaterialTheme.typography.labelMedium.copy(color = textColor)
            )
        }
    }
}

// ─── TOP APP BAR ───────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        navigationIcon = if (onBackClick != null) {
            {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = L.s("cancel"),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        } else ({}),
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

// ─── BOTTOM NAV BAR ──────────────────────────────────────────────────────────
data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun getBottomNavItems() = listOf(
    BottomNavItem(
        route = "dashboard",
        label = L.s("dashboard"),
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavItem(
        route = "report",
        label = L.s("reports"),
        selectedIcon = Icons.Filled.BarChart,
        unselectedIcon = Icons.Outlined.BarChart
    ),
    BottomNavItem(
        route = "saving",
        label = L.s("savings"),
        selectedIcon = Icons.Filled.Savings,
        unselectedIcon = Icons.Outlined.Savings
    ),
    BottomNavItem(
        route = "settings",
        label = L.s("settings"),
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)

@Composable
fun AppBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onAddTransaction: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            getBottomNavItems().forEachIndexed { index, item ->
                // Tạo khoảng trống ở giữa cho FAB
                if (index == 2) {
                    NavigationBarItem(
                        selected = false,
                        onClick = {},
                        icon = { Spacer(Modifier.width(56.dp)) },
                        enabled = false
                    )
                }
                NavigationBarItem(
                    selected = currentRoute == item.route,
                    onClick = { onNavigate(item.route) },
                    icon = {
                        Icon(
                            imageVector = if (currentRoute == item.route) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }

        // FAB nằm giữa bottom nav
        FloatingActionButton(
            onClick = onAddTransaction,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-20).dp)
                .size(56.dp),
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            elevation = FloatingActionButtonDefaults.elevation(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = L.s("add_tx"),
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

// ─── PROGRESS BAR ─────────────────────────────────────────────────────────────
@Composable
fun BudgetProgressBar(
    current: Long,
    total: Long,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val progress = if (total > 0) (current.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    val isOverBudget = progress >= 0.8f
    
    val settingsStore = remember { com.example.ui_emoney.data.AppDependencies.getSettingsStore() }
    val currency by settingsStore.currency.collectAsState(initial = "VND")

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = if (isOverBudget) Warning else color,
            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${(progress * 100).toInt()}% đã dùng",
                style = MaterialTheme.typography.labelSmall,
                color = if (isOverBudget) Warning else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${formatAmount(current, currency)} / ${formatAmount(total, currency)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ─── EMPTY STATE ──────────────────────────────────────────────────────────────
@Composable
fun AppIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    containerColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
    iconColor: Color = MaterialTheme.colorScheme.primary,
    shape: Shape = RoundedCornerShape(14.dp)
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun EmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Info
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppIconBadge(
            icon = icon,
            size = 56.dp,
            iconSize = 28.dp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.onSurface),
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
            textAlign = TextAlign.Center
        )
    }
}

// ─── LOADING OVERLAY ──────────────────────────────────────────────────────────
@Composable
fun LoadingOverlay(isVisible: Boolean) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionApiRow(transaction: TransactionResponse, currency: String, onClick: () -> Unit) {
    val isExpense = transaction.type == "EXPENSE"
    val iconStyle = categoryIconStyleForName(transaction.categoryName)
    val dateObj = try {
        LocalDate.parse(transaction.transactionDate)
    } catch (_: Exception) { null }

    val dateLabel = when {
        dateObj == null -> transaction.transactionDate
        dateObj == LocalDate.now() -> L.s("today")
        dateObj == LocalDate.now().minusDays(1) -> L.s("yesterday")
        else -> dateObj.format(DateTimeFormatter.ofPattern("dd/MM"))
    }

    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surface).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            AppIconBadge(
                icon = iconStyle.icon,
                containerColor = iconStyle.containerColor,
                iconColor = iconStyle.iconColor
            )
            Column {
                Text(L.translateCategory(transaction.categoryName), style = MaterialTheme.typography.titleSmall.copy(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium))
                Text(transaction.note ?: "—", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${if (isExpense) "-" else "+"} ${formatAmount(transaction.amount.toLong(), currency)}",
                style = MaterialTheme.typography.titleSmall.copy(color = if (isExpense) Expense else Income, fontWeight = FontWeight.SemiBold)
            )
            Text(dateLabel, style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
        }
    }
}

fun categoryIconForName(name: String?): ImageVector = when {
    name == null -> Icons.Default.Payment
    name.contains("Ăn") || name.contains("Food")       -> Icons.Default.Restaurant
    name.contains("Đi lại") || name.contains("Transport") || name.contains("Xe") -> Icons.Default.DirectionsCar
    name.contains("Mua sắm") || name.contains("Shopping") -> Icons.Default.ShoppingBag
    name.contains("Nhà") || name.contains("Home")      -> Icons.Default.Home
    name.contains("Lương") || name.contains("Salary") || name.contains("Thu nhập") -> Icons.Default.AttachMoney
    name.contains("Hóa đơn") || name.contains("Bill") || name.contains("Điện") -> Icons.Default.ReceiptLong
    name.contains("Y tế") || name.contains("Health") || name.contains("Medical") -> Icons.Default.MedicalServices
    name.contains("Giải trí") || name.contains("Entertain") || name.contains("Game") -> Icons.Default.SportsEsports
    name.contains("Giáo dục") || name.contains("Education") || name.contains("Học") -> Icons.Default.School
    name.contains("Du lịch") || name.contains("Travel") || name.contains("Lịch") -> Icons.Default.Flight
    name.contains("Cưới") || name.contains("Wed") || name.contains("Hôn") -> Icons.Default.Favorite
    else -> Icons.Default.Category
}

data class CategoryIconStyle(
    val icon: ImageVector,
    val iconColor: Color,
    val containerColor: Color
)

fun categoryIconStyleForName(name: String?): CategoryIconStyle {
    val normalized = name.orEmpty()
    val color = when {
        normalized.contains("Ä‚n") || normalized.contains("Ăn") ||
            normalized.contains("Food", ignoreCase = true) ||
            normalized.contains("Drink", ignoreCase = true) ||
            normalized.contains("Dining", ignoreCase = true) -> Color(0xFFFD7B4A)
        normalized.contains("Äi") || normalized.contains("Đi") ||
            normalized.contains("Xe", ignoreCase = true) ||
            normalized.contains("Transport", ignoreCase = true) ||
            normalized.contains("Travel", ignoreCase = true) -> Color(0xFF5390F5)
        normalized.contains("Mua") ||
            normalized.contains("Shopping", ignoreCase = true) -> Color(0xFF6C5CE7)
        normalized.contains("NhÃ ") || normalized.contains("Nhà") ||
            normalized.contains("Home", ignoreCase = true) ||
            normalized.contains("Housing", ignoreCase = true) ||
            normalized.contains("Rent", ignoreCase = true) -> Color(0xFF00B894)
        normalized.contains("LÆ°Æ¡ng") || normalized.contains("Lương") ||
            normalized.contains("Thu") ||
            normalized.contains("Salary", ignoreCase = true) ||
            normalized.contains("Income", ignoreCase = true) -> Color(0xFF00B894)
        normalized.contains("HÃ³a") || normalized.contains("Hóa") ||
            normalized.contains("Äiá»‡n") || normalized.contains("Điện") ||
            normalized.contains("Bill", ignoreCase = true) ||
            normalized.contains("Utilit", ignoreCase = true) ||
            normalized.contains("Electric", ignoreCase = true) -> Color(0xFFE17055)
        normalized.contains("Y táº¿") || normalized.contains("Y tế") ||
            normalized.contains("Health", ignoreCase = true) ||
            normalized.contains("Medical", ignoreCase = true) -> Color(0xFFE17055)
        normalized.contains("Giáº£i") || normalized.contains("Giải") ||
            normalized.contains("Entertain", ignoreCase = true) ||
            normalized.contains("Game", ignoreCase = true) -> Color(0xFF6C5CE7)
        normalized.contains("GiÃ¡o") || normalized.contains("Giáo") ||
            normalized.contains("Há»c") || normalized.contains("Học") ||
            normalized.contains("Education", ignoreCase = true) -> Color(0xFF5390F5)
        normalized.contains("Du") ||
            normalized.contains("Flight", ignoreCase = true) -> Color(0xFF5390F5)
        normalized.contains("CÆ°á»›i") || normalized.contains("Cưới") ||
            normalized.contains("HÃ´n") || normalized.contains("Hôn") ||
            normalized.contains("Gift", ignoreCase = true) ||
            normalized.contains("Wed", ignoreCase = true) -> Color(0xFFE17055)
        else -> Color(0xFF6C5CE7)
    }
    return CategoryIconStyle(
        icon = categoryIconForName(name),
        iconColor = color,
        containerColor = color.copy(alpha = 0.14f)
    )
}
