# Personal Finance App - Mobile Design System

## 1. Design Philosophy

Ứng dụng quản lý chi tiêu cá nhân sử dụng:

* Material Design 3
* Jetpack Compose
* Material Icons Extended
* Dynamic Theme Support
* Responsive Layout

Không sử dụng icon PNG.

Không hardcode màu trong Composable.

Không hardcode text trong UI.

---

# 2. Color System

## Primary Gradient

Header sử dụng gradient:

Start Color:

```kotlin
Color(0xFF8B7FE8)
```

End Color:

```kotlin
Color(0xFF4ECDC4)
```

Gradient:

```kotlin
Brush.horizontalGradient(
    listOf(
        PurplePrimary,
        MintPrimary
    )
)
```

---

## Semantic Colors

Success

```kotlin
Color(0xFF2E7D32)
```

Warning

```kotlin
Color(0xFFFF8F00)
```

Info

```kotlin
Color(0xFF8B7FE8)
```

Error

```kotlin
MaterialTheme.colorScheme.error
```

---

# 3. Shape System

Small

```kotlin
RoundedCornerShape(12.dp)
```

Medium

```kotlin
RoundedCornerShape(16.dp)
```

Large

```kotlin
RoundedCornerShape(24.dp)
```

Header Bottom Radius

```kotlin
RoundedCornerShape(
    bottomStart = 32.dp,
    bottomEnd = 32.dp
)
```

---

# 4. Spacing System

```kotlin
4.dp
8.dp
12.dp
16.dp
24.dp
32.dp
```

Không dùng spacing ngẫu nhiên.

---

# 5. Typography

Display

```kotlin
MaterialTheme.typography.headlineMedium
```

Title

```kotlin
MaterialTheme.typography.titleLarge
```

Body

```kotlin
MaterialTheme.typography.bodyLarge
```

Label

```kotlin
MaterialTheme.typography.labelMedium
```

---

# 6. Icons

Sử dụng Material Icons.

Không dùng SVG ngoài nếu có icon Material tương đương.

## Settings

```kotlin
Icons.Outlined.Settings
```

## User

```kotlin
Icons.Outlined.Person
```

## Password

```kotlin
Icons.Outlined.Lock
```

## Theme

```kotlin
Icons.Outlined.DarkMode
```

## Notification

```kotlin
Icons.Outlined.Notifications
```

## Language

```kotlin
Icons.Outlined.Language
```

## Currency

```kotlin
Icons.Outlined.AttachMoney
```

## Info

```kotlin
Icons.Outlined.Info
```

## Privacy

```kotlin
Icons.Outlined.Security
```

## Logout

```kotlin
Icons.AutoMirrored.Outlined.Logout
```

---

# 7. Screen Structure

Mỗi màn hình:

```text
Scaffold
 ├─ TopBar
 ├─ Content
 ├─ FloatingActionButton (nếu có)
 └─ BottomNavigation
```

Không dùng Column toàn màn hình.

---

# 8. Settings Screen

## Layout

Scaffold

```text
Top Header
    Avatar
    User Name
    Email

LazyColumn
    Profile Section
    Appearance Section
    App Section
    Logout Button
```

---

## Section Card

Sử dụng:

```kotlin
ElevatedCard
```

hoặc

```kotlin
Card
```

shape:

```kotlin
RoundedCornerShape(24.dp)
```

---

## Menu Item

Thành phần tái sử dụng:

```kotlin
SettingItem(
    icon,
    title,
    subtitle,
    onClick
)
```

Không lặp code Row nhiều lần.

---

## Toggle Item

Dùng:

```kotlin
Switch(
    checked = state,
    onCheckedChange = {}
)
```

Không custom switch thủ công.

---

# 9. Navigation

Sử dụng:

```kotlin
Navigation Compose
```

Routes:

```text
home
transactions
report
savings
settings
```

---

# 10. State Management

ViewModel

```kotlin
SettingsViewModel
```

State:

```kotlin
StateFlow<SettingsUiState>
```

Không lưu state trong Composable.

---


---

# 12. Reusable Components

Tạo package:

```text
ui/components
```

Bao gồm:

HeaderGradient.kt

ProfileCard.kt

SectionCard.kt

SettingItem.kt

AppSwitch.kt

AppTopBar.kt

FinanceBottomBar.kt

EmptyState.kt

LoadingState.kt

CurrencyCard.kt

TransactionCard.kt

StatisticCard.kt

---

# 13. Performance Rules

Luôn dùng:

```kotlin
LazyColumn
```

thay vì:

```kotlin
Column + verticalScroll
```

cho danh sách dài.

---

# 14. Accessibility

Mọi icon phải có:

```kotlin
contentDescription
```

Font tối thiểu:

```kotlin
14.sp
```

Touch target:

```kotlin
48.dp
```

---

