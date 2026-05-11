package com.example.myapplication.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import com.example.myapplication.ui.theme.*

val LocalCurrency = compositionLocalOf { "VND (₫)" }

// Data class đại diện cho danh mục
data class CategoryInfo(
    val id: String,
    val name: String,
    val emoji: String,
    val color: Color,
    val isExpense: Boolean = true
)

// Danh sách danh mục mặc định
val defaultCategories: List<CategoryInfo>
    get() = listOf(
    CategoryInfo("1", "Ăn uống".tr, "🍜", CatFood, true),
    CategoryInfo("2", "Đi lại".tr, "🚗", CatTransport, true),
    CategoryInfo("3", "Mua sắm".tr, "🛍️", CatShopping, true),
    CategoryInfo("4", "Y tế".tr, "💊", CatHealth, true),
    CategoryInfo("5", "Giải trí".tr, "🎬", CatEntertain, true),
    CategoryInfo("6", "Giáo dục".tr, "📚", CatEducation, true),
    CategoryInfo("7", "Nhà ở".tr, "🏠", CatHome, true),
    CategoryInfo("8", "Điện nước".tr, "💡", CatElectric, true),
    CategoryInfo("9", "Đầu tư".tr, "📈", CatInvestment, false),
    CategoryInfo("10", "Khác".tr, "📌", CatOther, true)
)

// Saving goal presets
data class SavingPreset(
    val name: String,
    val emoji: String
)

val savingPresets: List<SavingPreset>
    get() = listOf(
    SavingPreset("mua nhà".tr, "🏠"),
    SavingPreset("mua xe".tr, "🚗"),
    SavingPreset("du lịch".tr, "✈️"),
    SavingPreset("khẩn cấp".tr, "🆘"),
    SavingPreset("đám cưới".tr, "💍"),
    SavingPreset("học tập".tr, "🎓")
)

// Format tiền Việt Nam
@Composable
fun formatCurrency(amount: Long): String {
    val currencyStr = LocalCurrency.current
    val symbol = currencyStr.substringAfter("(").substringBefore(")")
    val rate = when {
        currencyStr.contains("USD") -> 25000L
        currencyStr.contains("EUR") -> 27000L
        else -> 1L
    }
    val converted = amount / rate

    return when {
        converted >= 1_000_000_000 -> "${converted / 1_000_000_000}B $symbol"
        converted >= 1_000_000 -> {
            val m = converted / 1_000_000
            val r = (converted % 1_000_000) / 100_000
            if (r > 0) "${m}.${r}M $symbol" else "${m}M $symbol"
        }
        converted >= 1_000 -> "${converted / 1_000}K $symbol"
        else -> "$converted $symbol"
    }
}

@Composable
fun formatCurrencyFull(amount: Long): String {
    val currencyStr = LocalCurrency.current
    val symbol = currencyStr.substringAfter("(").substringBefore(")")
    val rate = when {
        currencyStr.contains("USD") -> 25000L
        currencyStr.contains("EUR") -> 27000L
        else -> 1L
    }
    val converted = amount / rate
    
    val formatted = String.format("%,d", converted).replace(',', '.')
    return if (symbol == "₫") "$formatted $symbol" else "$symbol$formatted"
}


var currentAppLanguage by mutableStateOf("vi")

val EnTranslations = mapOf(
    "mua nhà" to "buy house",
    "mua xe" to "buy car",
    "du lịch" to "travel",
    "khẩn cấp" to "emergency",
    "đám cưới" to "wedding",
    "học tập" to "study",
    "Xóa giao dịch?" to "Delete transaction?",
    "Hủy" to "Cancel",
    "Mật khẩu" to "Password",
    "Chưa có ngân sách" to "No budget yet",
    "Tài khoản ngân hàng" to "Bank account",
    "Tên ngân sách" to "Budget name",
    "Xuất báo cáo" to "Export report",
    "Thử lại" to "Retry",
    "Mục tiêu tiết kiệm" to "Saving goals",
    "Báo cáo hoàn chỉnh, dùng để in" to "Complete report, printable",
    "Đóng" to "Close",
    "Dữ liệu cục bộ sẽ bị xóa. Bạn vẫn có thể đăng nhập lại." to "Local data will be deleted. You can still log in again.",
    "Về ứng dụng" to "About application",
    "Nhấn + để thêm giao dịch đầu tiên" to "Tap + to add your first transaction",
    "Rút ra" to "Withdraw",
    "Thêm ngân sách" to "Add budget",
    "Dữ liệu dạng bảng, dễ chỉnh sửa" to "Tabular data, easy to edit",
    "Chọn định dạng file bạn muốn xuất:" to "Select the file format to export:",
    "Chọn đơn vị tiền tệ" to "Select currency",
    "Chưa có mục tiêu" to "No goals yet",
    "Huỷ" to "Cancel",
    "Lưu thay đổi" to "Save changes",
    "Tài khoản" to "Account",
    "Mật khẩu mới" to "New password",
    "Xóa" to "Delete",
    "Nhà ở" to "Housing",
    "Nghề nghiệp" to "Occupation",
    "Chi tiêu" to "Expense",
    "Xuất file Excel (.xlsx)" to "Export Excel file (.xlsx)",
    "AI hỗ trợ" to "AI Assistant",
    "📷 Chụp & quét" to "📷 Capture & scan",
    "Không có thông báo" to "No notifications",
    "Loại" to "Type",
    "Đã có tài khoản? " to "Already have an account? ",
    "Chỉnh sửa ngân sách" to "Edit budget",
    "Có ít nhất 1 chữ số" to "At least 1 digit",
    "Quét lại" to "Scan again",
    "Nhập lại mật khẩu" to "Re-enter password",
    "Danh mục" to "Category",
    "Tên" to "Name",
    "Chính sách bảo mật" to "Privacy Policy",
    "Trợ giúp & Phản hồi" to "Help & Feedback",
    "Không nhận diện được hoá đơn" to "Cannot recognize receipt",
    "🚪 Đăng xuất" to "🚪 Log out",
    "Bạn không thể hoàn tác hành động này." to "You cannot undo this action.",
    "Chưa có tài khoản? " to "Don't have an account? ",
    "Điện nước" to "Utilities",
    "Ăn uống" to "Food & Dining",
    "Giao dịch được đề xuất" to "Suggested transactions",
    "Tiết kiệm" to "Savings",
    "Báo cáo" to "Report",
    "AI đang đọc và xử lý dữ liệu từ ảnh của bạn" to "AI is reading and processing your image",
    "Nhập mục tiêu của bạn..." to "Enter your goal...",
    "Email" to "Email",
    "Đơn vị tiền tệ" to "Currency",
    "Đăng ký" to "Sign Up",
    "Chưa đọc" to "Unread",
    "🗑 Xóa mục tiêu" to "🗑 Delete goal",
    "Nhập tin nhắn..." to "Type a message...",
    "Tiếp tục" to "Continue",
    "Bạn đã đọc tất cả thông báo" to "You have read all notifications",
    "Cập nhật số tiền" to "Update amount",
    "Quét hoá đơn thành công!" to "Receipt scanned successfully!",
    "Tạo mục tiêu tiết kiệm đầu tiên của bạn" to "Create your first saving goal",
    "Tổng chi tiêu tháng này" to "Total expense this month",
    "Lưu giao dịch" to "Save transaction",
    "Đang xử lý..." to "Processing...",
    "Thêm danh mục mới" to "Add new category",
    "Quét thành công" to "Scan successful",
    "Đổi mật khẩu" to "Change password",
    "Tổng tiền" to "Total amount",
    "Thêm mục tiêu tiết kiệm" to "Add saving goal",
    "Y tế" to "Health",
    "Ngân sách tháng này" to "This month's budget",
    "Chưa liên kết – sẽ hỗ trợ sau" to "Not linked yet - coming soon",
    "Ghi chú" to "Note",
    "Nhập email và mật khẩu" to "Enter email and password",
    "Đã đọc" to "Read",
    "Số dư cuối kỳ" to "Ending balance",
    "Tất cả giao dịch" to "All transactions",
    "AI Hỗ trợ" to "AI Assistant",
    "Số tiền (VND)" to "Amount (VND)",
    "🗑 Xoá ngân sách" to "🗑 Delete budget",
    "Quản lý tài chính cá nhân" to "Personal Finance Management",
    "Mua sắm" to "Shopping",
    "Ít nhất 8 ký tự" to "At least 8 characters",
    "Vui lòng thử lại với ảnh rõ hơn hoặc nhập thủ công" to "Please try again with a clearer image or enter manually",
    "Đi lại" to "Transportation",
    "1.0.0 (build 1)" to "1.0.0 (build 1)",
    "Giáo dục" to "Education",
    "Ngôn ngữ" to "Language",
    "Số dư hiện tại" to "Current balance",
    "Đang phân tích hoá đơn..." to "Analyzing receipt...",
    "Chế độ tối" to "Dark mode",
    "Có ít nhất 1 ký tự đặc biệt" to "At least 1 special character",
    "Quét hoá đơn" to "Scan receipt",
    "Xác nhận mật khẩu mới" to "Confirm new password",
    "Cập nhật tổng ngân sách (VND)" to "Update total budget (VND)",
    "Chọn danh mục" to "Select category",
    "Trang chủ" to "Home",
    "Tạo mục tiêu" to "Create goal",
    "Chọn ngày hoàn thành (dd/MM/yyyy, tuỳ chọn)" to "Select completion date (dd/MM/yyyy, optional)",
    "Đầu tư" to "Investment",
    "Thông báo" to "Notifications",
    "Chỉnh sửa hồ sơ" to "Edit profile",
    "Chi tiêu theo ngày" to "Daily expense",
    "Thu nhập" to "Income",
    "Số điện thoại" to "Phone number",
    "Không tìm thấy" to "Not found",
    "Tổng ngân sách (đ)" to "Total budget (đ)",
    "Đăng xuất?" to "Log out?",
    "Thêm giao dịch" to "Add transaction",
    "Giao dịch gần đây" to "Recent transactions",
    "Đăng ký ngay" to "Sign up now",
    "Họ" to "Last name",
    "Thử tìm với từ khóa khác" to "Try searching with a different keyword",
    "Thêm tiền" to "Add money",
    "Nhấn 'Thêm danh mục mới' để bắt đầu" to "Tap 'Add new category' to start",
    "Lưu" to "Save",
    "Số điện thoại (10 số, bắt đầu bằng 0)" to "Phone number (10 digits, starts with 0)",
    "Nhập số tiền..." to "Enter amount...",
    "Chọn ngôn ngữ" to "Select language",
    "Khác" to "Other",
    "Đăng xuất" to "Log out",
    "Bạn có thể hỏi mình:" to "You can ask me:",
    "Cài đặt" to "Settings",
    "Ngày sinh (VD: 01/01/2000)" to "Date of birth (Ex: 01/01/2000)",
    "✅ Hoàn thành" to "✅ Completed",
    "Số tiền mục tiêu" to "Target amount",
    "Chi Tiêu Thông Minh" to "Smart Spending",
    "Đang hoạt động" to "Active",
    "Phiên bản" to "Version",
    "Theo danh mục" to "By category",
    "Mẹo quét hiệu quả:" to "Scanning tips:",
    "Đăng nhập" to "Log in",
    "Chưa có giao dịch" to "No transactions yet",
    "Xin chào 👋" to "Hello 👋",
    "Xuất file PDF" to "Export PDF",
    "Tuỳ chỉnh" to "Customization",
    "Tìm kiếm giao dịch..." to "Search transactions...",
    "Xem tất cả" to "View all",
    "Đặt hoá đơn vào khung" to "Place receipt in frame",
    "Đọc tất cả" to "Read all",
    "Họ và tên" to "Full name",
    "Chọn biểu tượng" to "Select icon",
    "Số tiền" to "Amount",
    "Giải trí" to "Entertainment",
    "Mục tiêu phổ biến" to "Popular goals",
    "Mật khẩu hiện tại" to "Current password",
    "Chi tiết" to "Details",
    "Tạo ngân sách" to "Create budget",
    "Ngày" to "Date",
    "Nhập ghi chú..." to "Enter note...",
    "Ngày giao dịch" to "Transaction date",
    "Có ít nhất 1 chữ hoa" to "At least 1 uppercase letter",
    "Thông tin giao dịch" to "Transaction info",
    "Ngân sách" to "Budget",
)

val String.tr: String
    get() {
        if (currentAppLanguage == "vi" || currentAppLanguage == "Tiếng Việt") return this
        return EnTranslations[this] ?: this
    }
